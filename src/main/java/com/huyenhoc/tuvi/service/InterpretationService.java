package com.huyenhoc.tuvi.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.huyenhoc.tuvi.algorithm.ZiweiEngine;
import com.huyenhoc.tuvi.model.TuViModels.*;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tầng Dịch Vụ Lưu Trữ & Luận Giải Tử Vi Đẩu Số (Interpretation & Database Service)
 * Khởi tạo bảng H2 Database lưu trữ tri thức luận giải 14 Chính Tinh, 12 Cung, Cách Cục
 * và Lưu lịch sử lá số đã lập.
 */
@Service
public class InterpretationService {

    private final JdbcTemplate jdbcTemplate;
    private final ZiweiEngine ziweiEngine;
    private final ObjectMapper objectMapper;

    public InterpretationService(JdbcTemplate jdbcTemplate, ZiweiEngine ziweiEngine, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.ziweiEngine = ziweiEngine;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void initDatabase() {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS star_knowledge (
                star_name VARCHAR(64) PRIMARY KEY,
                element VARCHAR(32),
                title VARCHAR(128),
                personality TEXT,
                career TEXT,
                wealth TEXT,
                love TEXT,
                health TEXT
            )
        """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS palace_knowledge (
                palace_name VARCHAR(64) PRIMARY KEY,
                domain_desc TEXT,
                advice TEXT
            )
        """);

        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS chart_history (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                user_id BIGINT,
                full_name VARCHAR(128),
                gender VARCHAR(16),
                solar_date VARCHAR(32),
                lunar_date VARCHAR(32),
                hour_can_chi VARCHAR(32),
                ban_menh VARCHAR(128),
                cuc_name VARCHAR(64),
                request_json CLOB,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """);

        try {
            jdbcTemplate.execute("ALTER TABLE chart_history ADD COLUMN IF NOT EXISTS user_id BIGINT");
        } catch (Exception ignored) {
        }

        seedKnowledgeBase();
        seedDefaultHistoryIfEmpty();
    }

    // Cặp Nhị Hợp Địa Chi chuẩn: Tý-Sửu(0-1), Dần-Hợi(2-11), Mão-Tuất(3-10), Thìn-Dậu(4-9), Tỵ-Thân(5-8), Ngọ-Mùi(6-7)
    private static final int[] NHI_HOP_MAP = {1, 0, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2};

    // Sắc thái tâm lý & hành động khi Chính Tinh Đắc địa (M/V/Đ) vs Hãm địa (H) — tinh lọc theo tư duy Hàm Số (độ sáng × cung vị)
    private static final Map<String, String[]> BRIGHTNESS_NUANCE = Map.ofEntries(
        Map.entry("Tử Vi", new String[]{
            "Đắc vị giúp phát huy trọn vẹn tài tổ chức, thuật dụng người, tạo thời thế và uy tín dẫn dắt tập thể.",
            "Ở thế kém thuận cần tránh sự chủ quan hoặc cô độc quyền lực; lấy sự lắng nghe và đội ngũ phò tá (Tả Hữu, Xương Khúc) làm gốc."
        }),
        Map.entry("Thiên Cơ", new String[]{
            "Tư duy chiến lược sắc bén, giàu sáng kiến và đa nghệ; dễ thành chuyên gia cố vấn, kỹ thuật hoặc hoạch định.",
            "Dễ rơi vào trạng thái suy tư quá độ, đổi hướng liên tục hoặc căng thẳng tâm lý; nên kiên định một lộ trình cốt lõi."
        }),
        Map.entry("Thái Dương", new String[]{
            "Quang minh, uy tín xã hội rộng và giàu năng lượng cống hiến; dù đắc địa vẫn cần giữ nhịp nghỉ để tránh căng thẳng thần kinh, mất ngủ.",
            "Ánh sáng bị che lấp khiến công danh buổi đầu vất vả, dễ hao tâm cho người khác; lấy chuyên môn sâu và sự bền bỉ để tỏa sáng về sau."
        }),
        Map.entry("Vũ Khúc", new String[]{
            "Cương nghị, thực tế, năng lực quản trị dòng tiền và thực thi kỷ luật vượt trội, dễ tạo dựng cơ nghiệp vững.",
            "Tính cứng rắn dễ tạo áp lực trong quan hệ hoặc biến động tài chính ngắn hạn; nên mềm hóa giao tiếp và phòng ngừa rủi ro."
        }),
        Map.entry("Thiên Đồng", new String[]{
            "Nhân hậu, lạc quan, giàu cảm quan nghệ thuật và khả năng dung hòa con người; hậu vận an nhàn, phúc khí dày.",
            "Dễ thiếu tính quyết liệt hoặc hay thay đổi môi trường buổi đầu; rèn kỷ luật cá nhân sẽ chuyển hóa tốt phúc tinh này."
        }),
        Map.entry("Liêm Trinh", new String[]{
            "Kỷ cương, sắc sảo, nhiệt huyết và có sức hút cá nhân mạnh; giỏi quản trị quy chuẩn, pháp lý hoặc lĩnh vực đòi hỏi bản lĩnh.",
            "Cảm xúc mạnh và cái tôi cao dễ sinh thị phi, va chạm nguyên tắc; cần tiết chế nóng nảy và minh bạch trong mọi giao dịch."
        }),
        Map.entry("Thiên Phủ", new String[]{
            "Phong thái điềm đạm, giỏi giữ nguồn lực, tích sản bền vững và điều hành ổn định như một kho tàng vững chắc.",
            "Ở thế kém lực dễ có xu hướng cầu toàn hoặc thụ động bảo thủ; cần chủ động mở rộng cơ hội thay vì chỉ phòng thủ."
        }),
        Map.entry("Thái Âm", new String[]{
            "Nội tâm sâu sắc, giàu mỹ cảm lãng mạn, trực giác tinh tế và rất có duyên tích lũy tài sản, bất động sản dài hạn.",
            "Dễ nhạy cảm, lo âu về gia đạo hoặc hao lực vào chuyện tình cảm; nên nuôi dưỡng sự độc lập tinh thần và tài chính."
        }),
        Map.entry("Tham Lang", new String[]{
            "Hoạt bát, giao thiệp rộng, đa tài đa nghệ và nhạy bén nắm bắt xu hướng xã hội; dễ bật lên mạnh mẽ trong kinh doanh, truyền thông.",
            "Ham muốn trải nghiệm lớn dễ phân tán sức lực hoặc sa đà hưởng thụ; giữ kỷ luật mục tiêu là chìa khóa thành công."
        }),
        Map.entry("Cự Môn", new String[]{
            "Khẩu tài sắc bén, tư duy phản biện chặt chẽ; rất hợp vai trò luật sư, chính trị gia, giảng viên, diễn giả hoặc nhà nghiên cứu.",
            "Lời nói thẳng dễ gây hiểu lầm, thị phi hoặc hoài nghi nội tâm; dùng ngôn từ để kiến tạo giá trị thay vì tranh thắng thua."
        }),
        Map.entry("Thiên Tướng", new String[]{
            "Chính trực, lịch thiệp, trọng chữ tín và có năng lực phò tá, điều phối tổ chức cực tốt.",
            "Dễ bị cuốn vào rắc rối của người khác hoặc chịu áp lực từ cấp trên; cần giữ ranh giới rõ ràng khi đứng ra bảo lãnh."
        }),
        Map.entry("Thiên Lương", new String[]{
            "Điềm đạm, thanh cao, giàu tinh thần che chở và có năng lực hóa giải tai ách; hợp giáo dục, y dược, thanh tra, cố vấn.",
            "Đôi khi quá nguyên tắc hoặc tự gánh vác phần thiệt về mình; nên linh hoạt hơn với bối cảnh thực tế."
        }),
        Map.entry("Thất Sát", new String[]{
            "Bản lĩnh tiên phong, quyết đoán, chịu áp lực cực tốt; càng ở môi trường cạnh tranh cao càng dễ lập đại công.",
            "Tính quyết liệt quá mức dễ gây cô lập hoặc biến cố đột ngột; cần kết hợp mưu lược dài hạn và tránh hành động cảm tính."
        }),
        Map.entry("Phá Quân", new String[]{
            "Tư duy cách tân mạnh mẽ, dám phá bỏ lối mòn cũ để mở đường mới; hợp khởi nghiệp, tái cấu trúc và đổi mới sáng tạo.",
            "Biên độ thăng trầm lớn, dễ hao tổn công sức trước khi thành quả định hình; cần hoạch định nguồn lực dự phòng chặt chẽ."
        })
    );

    private void seedKnowledgeBase() {
        Object[][] stars = {
            {"Tử Vi", "Thổ", "Đế Tinh - Chủ Quyền Uy, Tổ Chức & Thuật Dụng Người",
                "Khí chất đĩnh đạc, thông tuệ, có tầm nhìn chiến lược, tài tổ chức, thuật dụng người và khả năng tạo thời thế dẫn dắt tập thể.",
                "Hợp các vị trí quản lý cấp cao, hoạch định chính sách, điều hành doanh nghiệp, lãnh đạo tổ chức hoặc làm chủ độc lập.",
                "Tài lộc vững vàng từ địa vị và uy tín; biết quản trị nguồn vốn lớn, hậu vận tích lũy thịnh vượng.",
                "Trọng chữ tín và lễ nghĩa trong hôn nhân; người phối ngẫu thường có bản lĩnh, cần sự tôn trọng lẫn nhau.",
                "Chú ý hệ tiêu hóa, dạ dày (Thổ) và áp lực tinh thần do gánh vác trọng trách."},
            {"Thiên Cơ", "Mộc", "Thiện Tinh - Chủ Trí Tuệ, Mưu Lược & Đa Nghệ",
                "Tư duy nhạy bén, linh hoạt, hiếu học, giàu sáng kiến, giỏi phân tích hệ thống và thích nghi nhanh với biến động thời cuộc.",
                "Thích hợp công nghệ, kỹ thuật, cơ khí, y dược, cố vấn chiến lược, nghiên cứu, thiết kế, lập trình và hoạch định dự án.",
                "Tiền bạc luân chuyển linh hoạt từ trí óc và chuyên môn sâu; hợp đầu tư đa kênh hoặc kinh doanh tri thức.",
                "Tình cảm tinh tế, giàu sự thấu cảm nhưng đôi khi suy nghĩ nhiều; hợp bạn đời tri kỷ cùng chí hướng.",
                "Lưu ý hệ thần kinh, chứng mất ngủ do suy tư nhiều, gan mật và xương khớp vai gáy."},
            {"Thái Dương", "Hỏa", "Quyền Quý Tinh - Chủ Quang Minh, Công Danh & Năng Lượng",
                "Quang minh lỗi lạc, hào sảng, nhiệt huyết, trọng công lý và luôn hướng tới sự cống hiến, lan tỏa giá trị cho cộng đồng.",
                "Phát lộ sớm trên con đường công danh, ngoại giao, truyền thông, quản trị, chính trị hoặc thương mại quốc tế.",
                "Danh đi trước lợi theo sau; khi uy tín và thương hiệu cá nhân vững chắc thì tài lộc tự khắc dồi dào.",
                "Nhiệt thành và trách nhiệm với gia đình; nếu miếu vượng thì nhân duyên rạng rỡ, vợ chồng tương trợ.",
                "Chú ý thị lực (mắt), tim mạch, huyết áp và tình trạng căng thẳng thần kinh, mất ngủ do cường độ làm việc cao."},
            {"Vũ Khúc", "Kim", "Tài Tinh - Chủ Tài Chính, Kỷ Luật & Thực Thi",
                "Cương nghị, thực tế, quyết đoán, trọng hiệu quả thực tiễn, có kỷ luật cao và ý chí kiên cường trước thử thách.",
                "Xuất sắc trong lĩnh vực tài chính, ngân hàng, đầu tư, kinh doanh thương mại, kiểm toán hoặc kỹ thuật công nghiệp.",
                "Chính Tài Tinh đệ nhất của Tử Vi: giỏi kiếm tiền, nắm bắt cơ hội đầu tư nhạy bén và tích lũy tài sản lớn.",
                "Chân thành nhưng ít lời hoa mỹ; nên chia sẻ cảm xúc mềm mỏng hơn để gia đạo thêm ấm áp.",
                "Chú ý hệ hô hấp, phổi, thanh quản và xương khớp."},
            {"Thiên Đồng", "Thủy", "Phúc Tinh - Chủ Phúc Đức, Nhân Hòa & Mỹ Cảm",
                "Ôn hòa, nhân hậu, cởi mở, giàu lòng trắc ẩn, yêu nghệ thuật và biết tận hưởng giá trị tinh thần.",
                "Thuận lợi trong dịch vụ, văn hóa, du lịch, nhân sự, giáo dục, ẩm thực, nghệ thuật và quan hệ công chúng.",
                "Bạch thủ thành gia hoặc từ hai bàn tay trắng dựng nên cơ nghiệp; càng về trung và hậu vận càng sung túc.",
                "Đào hoa, lãng mạn, dễ được lòng người khác phái; gia đạo êm ấm khi biết giữ sự kiên định.",
                "Lưu ý hệ bài tiết, thận, bàng quang và cân bằng dinh dưỡng."},
            {"Liêm Trinh", "Hỏa", "Đào Hoa & Hình Tinh - Chủ Kỷ Cương & Nhiệt Huyết",
                "Thẳng thắn, sắc sảo, nguyên tắc rõ ràng, có sức hút cá nhân mạnh mẽ và tinh thần trách nhiệm cao.",
                "Thành công trong pháp luật, hành chính, kiểm soát nội bộ, quân sự, công nghệ cao hoặc nghệ thuật biểu diễn.",
                "Tài lộc đến từ sự cạnh tranh công bằng và năng lực chuyên môn sắc bén.",
                "Tình cảm sâu sắc, nồng nhiệt nhưng có tính độc lập cao; cần sự thấu hiểu để hóa giải cái tôi.",
                "Chú ý tuần hoàn máu, nhiệt độc trong người và giấc ngủ."},
            {"Thiên Phủ", "Thổ", "Lệnh Tinh & Tài Khố - Chủ Kho Tàng & Bao Dung",
                "Khoan hòa, điềm đạm, cẩn trọng, giỏi thu vén và quản trị nguồn lực, có phong thái ung dung đáng tin cậy.",
                "Hợp quản trị tài sản, bất động sản, ngân khố, điều hành tổ chức bền vững và cố vấn cấp cao.",
                "Kho lộc trời ban (Thiên Khố): giỏi giữ tiền, tích sản bền vững, ít khi rơi vào cảnh thiếu thốn.",
                "Gia đạo ổn định, bạn đời đảm đang, hiền hậu, biết vun vén tổ ấm lâu dài.",
                "Sức khỏe dồi dào, chỉ cần lưu ý dạ dày và tránh tăng cân do ẩm thực phong phú."},
            {"Thái Âm", "Thủy", "Phú Tinh - Chủ Điền Sản, Mỹ Cảm & Nội Tâm",
                "Điềm tĩnh, sâu sắc, giàu mỹ cảm lãng mạn, nội tâm phong phú, chu đáo và có trực giác nhạy bén.",
                "Thuận lợi trong bất động sản, tài chính, nghệ thuật, thiết kế, y dược, văn hóa và thương mại dịch vụ.",
                "Chủ về Phú và Điền trạch: rất có duyên tích lũy nhà đất, bất động sản và tài sản dài hạn.",
                "Nhân duyên sâu nặng, dịu dàng; nam mệnh đắc Thái Âm miếu vượng thường được nhờ vợ hiền tài.",
                "Lưu ý mắt, nội tiết, thận và chất lượng giấc ngủ."},
            {"Tham Lang", "Thủy", "Đào Hoa & Đa Nghệ Tinh - Chủ Khát Vọng & Giao Tiếp",
                "Hoạt bát, giao thiệp rộng, đa tài đa nghệ, dám nghĩ dám làm, nhạy bén với xu hướng văn hóa và thị trường mới.",
                "Phát triển mạnh trong kinh doanh, giải trí, truyền thông, ngoại giao, thương mại tự do và khởi nghiệp.",
                "Có cơ hội phát tài nhanh (đặc biệt khi hội Hỏa Tinh, Linh Tinh); cần quản trị rủi ro tài chính.",
                "Sức quyến rũ tự nhiên rất lớn; kết hôn muộn hoặc chọn bạn đời chín chắn sẽ bền vững hơn.",
                "Chú ý gan mật, thận và hạn chế tiệc tùng quá độ."},
            {"Cự Môn", "Thủy", "Ám Tinh & Ngôn Tinh - Chủ Hùng Biện & Phản Biện",
                "Tư duy phân tích sắc sảo, lập luận chặt chẽ, có tài ăn nói, vận động quần chúng, nghiên cứu sâu và tìm tòi chân lý.",
                "Rất hợp luật sư, chính trị gia, giảng viên, diễn giả, ngoại giao, nghiên cứu khoa học, truyền thông và tư vấn chuyên môn.",
                "Khẩu thiệt sinh tài: dùng lời nói, tri thức và uy tín chuyên gia để tạo dựng nguồn thu nhập lớn.",
                "Cần sự lắng nghe và tránh tranh luận thắng thua trong gia đình để giữ hòa khí êm đẹp.",
                "Lưu ý đường tiêu hóa, cổ họng và thanh quản."},
            {"Thiên Tướng", "Thủy", "Ấn Tinh - Chủ Chính Trực & Phò Tá",
                "Trọng nghĩa khí, công tâm, lịch thiệp, có tinh thần trượng nghĩa và uy tín cao trong tập thể.",
                "Nắm giữ ấn tín, quyền lực điều hành, nhân sự, ngoại giao, y tế hoặc vị trí phó tướng/giám đốc điều hành.",
                "Tài lộc ổn định, y lộc phong túc, thường hưởng bổng lộc từ chức vụ và danh tiếng chuyên môn.",
                "Chung thủy, có trách nhiệm lớn với gia đình; bạn đời là người đoan chính, biết đối nhân xử thế.",
                "Chú ý hệ bài tiết, da liễu và cân bằng nước trong cơ thể."},
            {"Thiên Lương", "Mộc", "Ấm Tinh & Thọ Tinh - Chủ Phúc Thọ & Thanh Cao",
                "Từ bi, nguyên tắc, điềm đạm, có tâm thiện nguyện, luôn che chở và dẫn dắt người khác.",
                "Phù hợp y dược, giáo dục, thanh tra, giám sát, nghiên cứu học thuật, từ thiện và cố vấn cao cấp.",
                "Thanh bạch sinh tài: không quá đặt nặng tranh đoạt nhưng lộc tự đến nhờ phúc đức và danh tiếng.",
                "Tình cảm chân thành, bền bỉ theo năm tháng; luôn biết nhường nhịn và bảo bọc người thương.",
                "Có năng lực giải trừ bệnh tật (phùng hung hóa cát), tuổi thọ cao; chú ý tiêu hóa và điều độ sinh hoạt."},
            {"Thất Sát", "Kim", "Quyền Sát Tinh - Chủ Uy Dũng & Tiên Phong",
                "Bản lĩnh phi thường, độc lập, quyết liệt, không ngại thử thách, càng trong nghịch cảnh càng tỏa sáng.",
                "Khai mở thị trường mới, điều hành dự án đột phá, lực lượng vũ trang, kỹ thuật công nghệ hoặc đầu tư mạo hiểm.",
                "Tài lộc bứt phá mạnh mẽ sau những bước ngoặt lớn; cần tích lũy tài sản cố định để giữ thành quả.",
                "Cá tính mạnh mẽ nên cần sự bao dung và thấu hiểu từ người bạn đời để giữ lửa hôn nhân.",
                "Lưu ý phổi, hệ hô hấp và cẩn trọng va chạm khi vận động."},
            {"Phá Quân", "Thủy", "Hao Tinh & Tiên Phong - Chủ Cách Tân & Đột Phá",
                "Táo bạo, sáng tạo không ngừng, dám phá bỏ lối mòn cũ để kiến tạo giá trị mới mẻ.",
                "Tiên phong trong khởi nghiệp, cải tổ doanh nghiệp, sáng tạo công nghệ, logistics và sản xuất.",
                "Tiền tài thường trải qua giai đoạn đầu tư lớn rồi mới thu hoạch thành quả đột phá.",
                "Tình duyên nhiều cung bậc cảm xúc mãnh liệt; hợp với người bạn đời năng động, biết đồng hành.",
                "Chú ý hệ tuần hoàn, thận và xương khớp."}
        };

        for (Object[] row : stars) {
            jdbcTemplate.update("""
                MERGE INTO star_knowledge (star_name, element, title, personality, career, wealth, love, health)
                KEY (star_name)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """, row);
        }

        Object[][] palaces = {
            {"MỆNH", "Cung cốt lõi quyết định tư chất, bản lĩnh, tâm lý nền tảng và xu hướng vận thế tổng quát cả cuộc đời.", "Phát huy ưu điểm của chính tinh tọa thủ, tu dưỡng tâm tính và hành động thực tế để chuyển hóa nghịch cảnh thành cơ hội."},
            {"PHỤ MẪU", "Phản ánh duyên phận với cha mẹ, nền tảng gia giáo và sự nâng đỡ của bậc trưởng bối, cấp trên.", "Hiếu kính song thân và xây dựng mối quan hệ hài hòa với người dẫn dắt sẽ mở rộng phúc khí."},
            {"PHÚC ĐỨC", "Gốc rễ âm đức dòng họ, đời sống tinh thần và nền tảng phúc ấm chi phối toàn bộ hàm số Mệnh – Thân – Hạn.", "Nuôi dưỡng 'Phúc đức thực tại' qua hành động thiện lành và tâm an định chính là chìa khóa gia tăng phúc thọ lâu bền."},
            {"ĐIỀN TRẠCH", "Thể hiện cơ nghiệp nhà cửa, bất động sản, môi trường sinh sống và khả năng tích sản.", "Ưu tiên tích lũy tài sản hữu hình vào các đại vận cát lợi để củng cố hậu phương vững chắc."},
            {"QUAN LỘC", "Con đường công danh, sự nghiệp, năng lực chuyên môn và uy tín xã hội (quan trọng ngang nhau ở cả nam và nữ trong xã hội hiện đại).", "Kiên trì theo đuổi chuyên môn thế mạnh, kết hợp kỷ luật và đổi mới để vươn tới đỉnh cao."},
            {"NÔ BỘC", "Mối quan hệ với bạn bè, cộng sự, đồng nghiệp, cấp dưới và mạng lưới xã giao.", "Chọn bạn mà chơi, đãi người bằng sự chân thành và minh bạch trong hợp tác."},
            {"THIÊN DI", "Môi trường xã hội bên ngoài, cơ hội xuất ngoại, di chuyển và ấn tượng của thế giới đối với đương số.", "Chủ động mở rộng tầm nhìn, linh hoạt thích ứng khi bước ra môi trường lớn."},
            {"TẬT ÁCH", "Thể trạng sức khỏe, cơ địa bẩm sinh, tâm lý áp lực và những lưu ý phòng tránh bệnh tật, tai ách.", "Duy trì lối sống điều độ, khám sức khỏe định kỳ và cân bằng thân – tâm mỗi ngày."},
            {"TÀI BẠCH", "Năng lực kiếm tiền, phương thức quản lý tài chính, nguồn thu nhập và vận may tiền bạc.", "Đa dạng hóa nguồn thu, kiểm soát rủi ro và tránh đầu cơ nóng vội trong năm hạn xung động."},
            {"TỬ TỨC", "Duyên phận con cái, hậu duệ, học trò và thành quả sáng tạo để lại cho đời sau.", "Giáo dục con cái bằng sự thấu cảm và làm gương sáng về nhân cách."},
            {"PHU THÊ", "Nhân duyên vợ chồng, hình mẫu người phối ngẫu và sự hòa hợp trong đời sống hôn nhân.", "Lấy sự tôn trọng, lắng nghe và sẻ chia làm nền tảng giữ gìn hạnh phúc trăm năm."},
            {"HUYNH ĐỆ", "Tình cảm anh chị em trong gia đình và sự tương trợ của bằng hữu thân thiết.", "Hòa thuận, tương thân tương ái sẽ tạo nên sức mạnh đoàn kết vững bền."}
        };

        for (Object[] row : palaces) {
            jdbcTemplate.update("""
                MERGE INTO palace_knowledge (palace_name, domain_desc, advice)
                KEY (palace_name)
                VALUES (?, ?, ?)
            """, row);
        }
    }

    private void seedDefaultHistoryIfEmpty() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM chart_history", Integer.class);
        if (count != null && count > 0) return;

        ChartRequest sample = new ChartRequest();
        sample.fullName = "Nguyễn Minh Quân";
        sample.gender = "NAM";
        sample.day = 15;
        sample.month = 8;
        sample.year = 1996;
        sample.isLunar = false;
        sample.isLeapMonth = false;
        sample.hourBranch = 4; // Giờ Thìn (07:00 - 09:00)
        sample.viewYear = 2026;
        generateAndSaveChart(sample, true);
    }

    public ChartResponse generateAndSaveChart(ChartRequest req, boolean saveToHistory) {
        return generateAndSaveChart(req, saveToHistory, null);
    }

    public ChartResponse generateAndSaveChart(ChartRequest req, boolean saveToHistory, Long userId) {
        ChartResponse chart = ziweiEngine.calculateChart(req);
        enrichPalaceInterpretations(chart);
        chart.overallInterpretation = buildOverallInterpretation(chart);

        if (saveToHistory) {
            try {
                String reqJson = objectMapper.writeValueAsString(req);
                KeyHolder keyHolder = new GeneratedKeyHolder();
                jdbcTemplate.update(con -> {
                    PreparedStatement ps = con.prepareStatement("""
                        INSERT INTO chart_history (user_id, full_name, gender, solar_date, lunar_date, hour_can_chi, ban_menh, cuc_name, request_json)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """, new String[]{"ID"});
                    if (userId != null) {
                        ps.setLong(1, userId);
                    } else {
                        ps.setNull(1, java.sql.Types.BIGINT);
                    }
                    ps.setString(2, chart.thienBan.fullName);
                    ps.setString(3, chart.thienBan.genderVi);
                    ps.setString(4, chart.thienBan.solarDateStr);
                    ps.setString(5, chart.thienBan.lunarDateStr);
                    ps.setString(6, chart.thienBan.hourCanChi);
                    ps.setString(7, chart.thienBan.banMenhName);
                    ps.setString(8, chart.thienBan.cucName);
                    ps.setString(9, reqJson);
                    return ps;
                }, keyHolder);
                Map<String, Object> keys = keyHolder.getKeys();
                if (keys != null && keys.get("ID") instanceof Number num) {
                    chart.chartId = num.longValue();
                } else if (keyHolder.getKey() != null) {
                    chart.chartId = keyHolder.getKey().longValue();
                }
            } catch (Exception ignored) {
            }
        }
        return chart;
    }

    private void enrichPalaceInterpretations(ChartResponse chart) {
        Map<String, Map<String, Object>> starDb = new HashMap<>();
        jdbcTemplate.queryForList("SELECT * FROM star_knowledge").forEach(row ->
            starDb.put((String) row.get("STAR_NAME"), row)
        );

        Map<String, Map<String, Object>> palaceDb = new HashMap<>();
        jdbcTemplate.queryForList("SELECT * FROM palace_knowledge").forEach(row ->
            palaceDb.put((String) row.get("PALACE_NAME"), row)
        );

        // Bước 1: Tính điểm cục bộ (nội lực từng cung) trước để dùng cho phối chiếu Hàm số 5 cung
        double[] localDelta = new double[12];
        for (PalaceInfo p : chart.palaces) {
            localDelta[p.branchIndex] = computeLocalPalaceDelta(p, chart);
        }

        // Bước 2: Luận giải chi tiết từng cung theo Hàm số 5 cung (Chính 1.0 + Xung 0.45 + 2 Tam hợp 0.30 + Nhị hợp 0.15)
        for (PalaceInfo p : chart.palaces) {
            Map<String, Object> pMeta = palaceDb.getOrDefault(p.palaceName, Collections.emptyMap());
            String domainDesc = (String) pMeta.getOrDefault("DOMAIN_DESC", "Cung trọng yếu trên lá số Tử Vi.");
            String advice = (String) pMeta.getOrDefault("ADVICE", "Giữ tâm chính trực, phát huy cát tinh.");

            int oppIdx = Math.floorMod(p.branchIndex + 6, 12);
            int tri1Idx = Math.floorMod(p.branchIndex + 4, 12);
            int tri2Idx = Math.floorMod(p.branchIndex + 8, 12);
            int nhiHopIdx = NHI_HOP_MAP[p.branchIndex];

            PalaceInfo opp = chart.palaces.get(oppIdx);
            PalaceInfo tri1 = chart.palaces.get(tri1Idx);
            PalaceInfo tri2 = chart.palaces.get(tri2Idx);
            PalaceInfo nhiHop = chart.palaces.get(nhiHopIdx);

            // Công thức Hàm số 5 cung: Chính(1.0) + Xung(0.45) + Tam hợp 1(0.30) + Tam hợp 2(0.30) + Nhị hợp(0.15)
            double externalDelta = 0.45 * localDelta[oppIdx]
                    + 0.30 * localDelta[tri1Idx]
                    + 0.30 * localDelta[tri2Idx]
                    + 0.15 * localDelta[nhiHopIdx];

            double rawScore = 66.0 + localDelta[p.branchIndex] + externalDelta;

            // Hệ số khuếch đại (Tả Phù / Hữu Bật / Tràng Sinh / Đế Vượng) theo tư duy "hệ số" của Tử Vi Hàm Số
            boolean hasTaHuuLocal = hasStar(p, "Tả Phù") || hasStar(p, "Hữu Bật");
            boolean isStrongTrangSinh = "Tràng Sinh".equals(p.trangSinhStar) || "Đế Vượng".equals(p.trangSinhStar) || "Lâm Quan".equals(p.trangSinhStar);
            if (hasTaHuuLocal) {
                rawScore += (localDelta[p.branchIndex] >= 0) ? 3.5 : -1.5;
            }
            if (isStrongTrangSinh) {
                rawScore += (localDelta[p.branchIndex] >= -4) ? 2.5 : -1.0;
            }

            List<String> bullets = new ArrayList<>();
            bullets.add("Ý nghĩa cung " + ZiweiEngine.formatPalaceTitle(p.palaceName) + " (tại " + p.branchName + " - hành " + p.branchElement + "): " + domainDesc);

            if (p.majorStars.isEmpty()) {
                String borrowed = opp.majorStars.stream()
                        .map(s -> s.name + (s.brightness.isEmpty() ? "" : " (" + s.brightness + ")"))
                        .collect(Collectors.joining(", "));
                p.interpretationSummary = "Cung Vô Chính Diệu tại " + p.branchName + " — Linh hoạt, nhạy bén, mượn ánh sáng bộ sao [" + borrowed + "] từ cung xung chiếu (" + ZiweiEngine.formatPalaceTitle(opp.palaceName) + ").";
                bullets.add("Cách cục Vô Chính Diệu: Phối chiếu chính tinh cung đối diện (" + borrowed + ")."
                        + ((p.hasTuan || p.hasTriet)
                            ? " Có Tuần/Triệt án ngữ giúp ổn định nền tảng, chuyển nguy thành an và vững vàng hơn từ trung vận."
                            : " Tính thích nghi cao, nên dựa vào tam phương tứ chính và nỗ lực tự thân để định hình bản sắc."));
            } else {
                String majorNames = p.majorStars.stream()
                        .map(s -> s.name + (s.brightnessFull.isEmpty() ? "" : " [" + s.brightnessFull + "]"))
                        .collect(Collectors.joining(" + "));
                p.interpretationSummary = "Chính tinh tọa thủ: " + majorNames + " tại cung " + p.branchName + ".";

                for (StarInfo ms : p.majorStars) {
                    Map<String, Object> sInfo = starDb.get(ms.name);
                    if (sInfo != null) {
                        String aspect = switch (p.palaceName) {
                            case "QUAN LỘC" -> (String) sInfo.get("CAREER");
                            case "TÀI BẠCH", "ĐIỀN TRẠCH" -> (String) sInfo.get("WEALTH");
                            case "PHU THÊ", "TỬ TỨC" -> (String) sInfo.get("LOVE");
                            case "TẬT ÁCH" -> (String) sInfo.get("HEALTH");
                            default -> (String) sInfo.get("PERSONALITY");
                        };
                        String[] nuances = BRIGHTNESS_NUANCE.get(ms.name);
                        String nuanceNote = "";
                        if (nuances != null) {
                            boolean isBright = "M".equals(ms.brightness) || "V".equals(ms.brightness) || "Đ".equals(ms.brightness);
                            nuanceNote = " " + (isBright ? nuances[0] : ("H".equals(ms.brightness) ? nuances[1] : ""));
                        }
                        bullets.add("Sao " + ms.name + " (" + sInfo.get("TITLE") + " - " + ms.brightnessFull + "): " + aspect + nuanceNote);
                    }
                }
            }

            // Phân tích Cát Tinh, Quý Tinh & Hệ số khuếch đại
            List<String> keyGood = p.goodStars.stream()
                    .filter(s -> "LUC_CAT".equals(s.category) || "TU_HOA".equals(s.category) || "LOC_TON".equals(s.category)
                            || s.name.equals("Thiên Mã") || s.name.equals("Đào Hoa") || s.name.equals("Hồng Loan"))
                    .map(s -> s.name)
                    .toList();
            if (!keyGood.isEmpty()) {
                bullets.add("Cát tinh & Quý tinh tọa thủ (" + String.join(", ", keyGood) + "): Gia tăng trợ lực, mở rộng cơ hội và nâng đỡ vận khí cung này.");
            }

            // Phân loại 3 cơ chế Cứu Giải (tự thân trí tuệ / phúc ấm / trợ lực xã hội) trong Tam phương tứ chính
            Set<String> allTriadStars = collectStarNames(List.of(p, opp, tri1, tri2));
            List<String> rescueNotes = new ArrayList<>();
            if (allTriadStars.contains("Hóa Khoa")) {
                rescueNotes.add("Hóa Khoa (tự thân trí tuệ, uy tín và phương pháp hóa giải)");
            }
            List<String> spiritualRescue = filterPresent(allTriadStars, List.of("Ân Quang", "Thiên Quý", "Thiên Giải", "Địa Giải"));
            if (!spiritualRescue.isEmpty()) {
                rescueNotes.add(String.join(", ", spiritualRescue) + " (phúc ấm và sự che chở đúng lúc)");
            }
            List<String> socialRescue = filterPresent(allTriadStars, List.of("Thiên Quan", "Thiên Phúc", "Giải Thần", "Thiên Khôi", "Thiên Việt"));
            if (!socialRescue.isEmpty()) {
                rescueNotes.add(String.join(", ", socialRescue) + " (quý nhân và trợ lực xã hội)");
            }
            if (!rescueNotes.isEmpty()) {
                bullets.add("Cơ chế cứu giải & nâng đỡ (Tam phương tứ chính): " + String.join("; ", rescueNotes) + ".");
            }

            // Phân tích Sát Tinh / Kỵ Tinh
            List<String> keyBad = p.badStars.stream()
                    .filter(s -> "LUC_SAT".equals(s.category) || "TU_HOA".equals(s.category))
                    .map(s -> s.name)
                    .toList();
            if (!keyBad.isEmpty()) {
                bullets.add("Sát/Kỵ tinh đồng độ (" + String.join(", ", keyBad) + "): Tạo áp lực rèn luyện bản lĩnh vượt khó; cần giữ kỷ luật và kiểm soát rủi ro trước quyết định lớn.");
            }

            // Phối chiếu Hàm số 5 cung (Xung – Tam hợp – Nhị hợp)
            String triadVerdict;
            if (externalDelta >= 4.0) {
                triadVerdict = "rất cát lợi, tạo thế nâng đỡ mạnh mẽ cho chính cung";
            } else if (externalDelta >= 0.0) {
                triadVerdict = "tương đối hài hòa, hỗ trợ ổn định cho chính cung";
            } else {
                triadVerdict = "có lực xung động/áp lực từ bên ngoài, đòi hỏi sự chủ động và bản lĩnh thích ứng";
            }
            bullets.add(String.format(
                "Phối chiếu 5 cung (Xung: %s | Tam hợp: %s, %s | Nhị hợp: %s): Hệ ngoại lực %s.",
                ZiweiEngine.formatPalaceTitle(opp.palaceName),
                ZiweiEngine.formatPalaceTitle(tri1.palaceName),
                ZiweiEngine.formatPalaceTitle(tri2.palaceName),
                ZiweiEngine.formatPalaceTitle(nhiHop.palaceName),
                triadVerdict
            ));

            if (p.hasTuan || p.hasTriet) {
                String tt = (p.hasTuan && p.hasTriet) ? "Tuần - Triệt đồng lâm" : (p.hasTuan ? "Tuần Trung Không Vong" : "Triệt Lộ Không Vong");
                String ttEffect = p.hasTriet
                        ? "tạo bước ngoặt hoặc cản trở khá rõ ở giai đoạn đầu (trước 30 tuổi), giúp rèn sức bật để ổn định dần về sau."
                        : "làm dịu bớt thái cực tốt–xấu, tiến độ chậm chắc ở buổi đầu rồi vững bền theo thời gian.";
                bullets.add("Ảnh hưởng của " + tt + ": " + ttEffect);
            }

            bullets.add("Đại vận tại cung (" + p.majorPeriodStart + " - " + p.majorPeriodEnd + " tuổi) | Vòng Tràng Sinh: " + p.trangSinhStar + ". Lời khuyên: " + advice);
            p.detailedBullets = bullets;
            p.auspiciousScore = Math.clamp((int) Math.round(rawScore), 38, 98);
        }
    }

    private double computeLocalPalaceDelta(PalaceInfo p, ChartResponse chart) {
        double delta = 0.0;
        if (p.majorStars.isEmpty()) {
            // Vô Chính Diệu: mượn 50% độ sáng chính tinh xung chiếu + cộng điểm nếu đắc Tuần/Triệt
            PalaceInfo opp = chart.palaces.get(Math.floorMod(p.branchIndex + 6, 12));
            for (StarInfo ms : opp.majorStars) {
                delta += 0.5 * majorStarScore(ms.brightness);
            }
            if (p.hasTuan || p.hasTriet) delta += 6.0;
        } else {
            for (StarInfo ms : p.majorStars) {
                delta += majorStarScore(ms.brightness);
            }
            // Nếu chính tinh sáng bị Triệt án ngữ giảm nhẹ điểm khởi đầu; nếu hãm gặp Tuần/Triệt lại đỡ xấu
            boolean anyBright = p.majorStars.stream().anyMatch(s -> "M".equals(s.brightness) || "V".equals(s.brightness));
            boolean allDim = p.majorStars.stream().allMatch(s -> "H".equals(s.brightness));
            if (p.hasTriet && anyBright) delta -= 4.0;
            else if ((p.hasTuan || p.hasTriet) && allDim) delta += 4.5;
        }

        long goodCount = p.goodStars.stream()
                .filter(s -> "LUC_CAT".equals(s.category) || "TU_HOA".equals(s.category) || "LOC_TON".equals(s.category)
                        || s.name.equals("Thiên Mã") || s.name.equals("Ân Quang") || s.name.equals("Thiên Quý")
                        || s.name.equals("Đào Hoa") || s.name.equals("Hồng Loan"))
                .count();
        delta += Math.min(12.0, goodCount * 2.5);

        // Song Lộc đồng cung (Hóa Lộc + Lộc Tồn) — chuẩn kinh điển là đại cát cách Song Lộc giao trì
        if (hasStar(p, "Hóa Lộc") && hasStar(p, "Lộc Tồn")) {
            delta += 5.0;
        }

        long badCount = p.badStars.stream()
                .filter(s -> "LUC_SAT".equals(s.category) || "TU_HOA".equals(s.category))
                .count();
        delta -= Math.min(14.0, badCount * 3.0);

        return delta;
    }

    private double majorStarScore(String brightness) {
        return switch (brightness == null ? "" : brightness) {
            case "M" -> 9.0;
            case "V" -> 7.5;
            case "Đ" -> 5.0;
            case "B" -> 1.5;
            case "H" -> -6.5;
            default -> 0.0;
        };
    }

    private boolean hasStar(PalaceInfo p, String starName) {
        return p.majorStars.stream().anyMatch(s -> starName.equals(s.name))
                || p.goodStars.stream().anyMatch(s -> starName.equals(s.name))
                || p.badStars.stream().anyMatch(s -> starName.equals(s.name));
    }

    private boolean hasMajorStar(PalaceInfo p, String starName) {
        return p.majorStars.stream().anyMatch(s -> starName.equals(s.name));
    }

    private StarInfo findMajorStar(List<PalaceInfo> palaces, String starName) {
        for (PalaceInfo p : palaces) {
            for (StarInfo s : p.majorStars) {
                if (starName.equals(s.name)) return s;
            }
        }
        return null;
    }

    private boolean isBright(String brightness) {
        return "M".equals(brightness) || "V".equals(brightness) || "Đ".equals(brightness);
    }

    private Set<String> collectStarNames(List<PalaceInfo> palaces) {
        Set<String> names = new LinkedHashSet<>();
        for (PalaceInfo p : palaces) {
            p.majorStars.forEach(s -> names.add(s.name));
            p.goodStars.forEach(s -> names.add(s.name));
            p.badStars.forEach(s -> names.add(s.name));
        }
        return names;
    }

    private List<String> filterPresent(Set<String> present, List<String> targets) {
        return targets.stream().filter(present::contains).toList();
    }

    private OverallInterpretation buildOverallInterpretation(ChartResponse chart) {
        OverallInterpretation ov = new OverallInterpretation();
        ThienBanInfo tb = chart.thienBan;

        PalaceInfo menh = chart.palaces.get(tb.menhBranchIndex);
        PalaceInfo than = chart.palaces.get(tb.thanBranchIndex);
        PalaceInfo phuc = findPalaceByName(chart.palaces, "PHÚC ĐỨC");
        PalaceInfo quan = findPalaceByName(chart.palaces, "QUAN LỘC");
        PalaceInfo tai = findPalaceByName(chart.palaces, "TÀI BẠCH");
        PalaceInfo dien = findPalaceByName(chart.palaces, "ĐIỀN TRẠCH");
        PalaceInfo phuThe = findPalaceByName(chart.palaces, "PHU THÊ");
        PalaceInfo tatAch = findPalaceByName(chart.palaces, "TẬT ÁCH");
        PalaceInfo di = findPalaceByName(chart.palaces, "THIÊN DI");

        PalaceInfo tuTuc = findPalaceByName(chart.palaces, "TỬ TỨC");

        // Tập hợp Chính Tinh & Phụ Tinh trong Tam Phương Tứ Chính của Mệnh
        Set<String> tamHopMajor = new LinkedHashSet<>();
        for (PalaceInfo p : List.of(menh, tai, quan)) {
            p.majorStars.forEach(s -> tamHopMajor.add(s.name));
        }
        if (tamHopMajor.isEmpty()) {
            di.majorStars.forEach(s -> tamHopMajor.add(s.name));
        }
        Set<String> menhTriadAll = collectStarNames(List.of(menh, tai, quan, di));

        // Kiểm tra bộ Nhật Nguyệt sáng (Nhật Nguyệt Tịnh Minh) và Nhật Nguyệt Sửu Mùi
        StarInfo nhatInTriad = findMajorStar(List.of(menh, tai, quan, di), "Thái Dương");
        StarInfo nguyetInTriad = findMajorStar(List.of(menh, tai, quan, di), "Thái Âm");
        boolean isNhatNguyetTinhMinh = nhatInTriad != null && nguyetInTriad != null
                && isBright(nhatInTriad.brightness) && isBright(nguyetInTriad.brightness);
        boolean isNhatNguyetDongCungMenh = (hasMajorStar(menh, "Thái Dương") && hasMajorStar(menh, "Thái Âm"))
                || (menh.majorStars.isEmpty() && hasMajorStar(di, "Thái Dương") && hasMajorStar(di, "Thái Âm"));

        // Nhận diện Cách Cục lớn (Tam Hợp Mệnh - Tài - Quan) chuẩn kinh điển
        if (tamHopMajor.contains("Tử Vi") || tamHopMajor.contains("Thiên Phủ")
                || (tamHopMajor.contains("Vũ Khúc") && tamHopMajor.contains("Thiên Tướng"))) {
            ov.patternTitle = "Cách Cục: Tử Phủ Vũ Tướng Cách";
            ov.patternDescription = "Tam hợp Mệnh - Tài - Quan hội tụ bộ Đế Tinh & Tài Ấn (Tử Vi, Thiên Phủ, Vũ Khúc, Thiên Tướng). Đây là bộ sao mẫu mực của khí chất lãnh đạo, tài tổ chức, quản trị tài chính vững vàng và năng lực gánh vác đại sự.";
        } else if (tamHopMajor.contains("Thất Sát") || tamHopMajor.contains("Phá Quân") || tamHopMajor.contains("Tham Lang")) {
            ov.patternTitle = "Cách Cục: Sát Phá Tham (Trúc La Tam Hạn)";
            ov.patternDescription = "Tam hợp Mệnh - Tài - Quan thuộc bộ Sát - Phá - Tham đầy bản lĩnh tiên phong, quyết đoán và giàu khát vọng đột phá. Đương số là người dám nghĩ dám làm, lập nghiệp từ thực chiến và tỏa sáng mạnh mẽ trong thời đại đổi mới.";
        } else if (tamHopMajor.contains("Cự Môn") && tamHopMajor.contains("Thái Dương")) {
            ov.patternTitle = "Cách Cục: Cự Nhật Đồng Lâm / Cự Nhật Chiếu Mệnh";
            ov.patternDescription = "Tam hợp Mệnh - Tài - Quan hội tụ Cự Môn và Thái Dương. Chủ về trí tuệ sắc sảo, tài hùng biện, tư duy phản biện chặt chẽ, ngoại giao rộng mở và dễ tạo dựng danh tiếng nhờ chuyên môn, ngôn ngữ hoặc luật pháp.";
        } else if (isNhatNguyetDongCungMenh) {
            ov.patternTitle = "Cách Cục: Nhật Nguyệt Đồng Lâm (Trục Sửu – Mùi)";
            ov.patternDescription = "Cặp Thái Dương – Thái Âm đồng cung tại trục Sửu – Mùi ảnh hưởng trực tiếp tới Mệnh. Đương số dung hòa hai sắc thái lý trí quang minh và nội tâm tinh tế; tuy buổi đầu dễ biến động để tự định vị, càng về trung hậu vận càng vững vàng.";
        } else if (isNhatNguyetTinhMinh) {
            ov.patternTitle = "Cách Cục: Nhật Nguyệt Tịnh Minh";
            ov.patternDescription = "Thái Dương và Thái Âm đều ở thế sáng sủa (Miếu/Vượng/Đắc) cùng hội chiếu Tam phương tứ chính Mệnh. Chủ về tư chất quang minh, danh vọng và tài sản song toàn, dễ gặp thời vận tốt và quý nhân nâng đỡ.";
        } else if (tamHopMajor.contains("Thiên Cơ") || tamHopMajor.contains("Thiên Đồng") || tamHopMajor.contains("Thiên Lương")) {
            ov.patternTitle = "Cách Cục: Cơ Nguyệt Đồng Lương";
            ov.patternDescription = "Tam hợp Mệnh - Tài - Quan hội tụ bộ sao trí tuệ, mưu lược và phúc thọ (Thiên Cơ, Thái Âm, Thiên Đồng, Thiên Lương). Chủ về tư duy sâu sắc, giỏi hoạch định, hợp làm chuyên gia, tham mưu, quản lý hoặc phát triển bền vững.";
        } else {
            ov.patternTitle = "Cách Cục: Cự Cơ / Âm Dương Hội Chiếu";
            ov.patternDescription = "Tam hợp Mệnh - Tài - Quan nổi bật bởi sự phối chiếu của nhóm sao trí tuệ và ánh sáng (Thái Dương, Thái Âm, Cự Môn, Thiên Cơ). Chủ về tư duy linh hoạt, giỏi phân tích và phát triển bền nhờ chuyên môn vững.";
        }

        // Các cách cục & tổ hợp đặc biệt chuẩn kinh điển
        ov.specialPatterns.add(tb.amDuongLy + " • " + tb.menhCucRelation);
        ov.specialPatterns.add(tb.thanCuPalace + " • Mệnh chủ: " + tb.menhChu + " • Thân chủ: " + tb.thanChu);
        if (!menh.majorStars.isEmpty()) {
            ov.specialPatterns.add("Mệnh tọa " + menh.branchName + " có " + menh.majorStars.stream().map(s -> s.name + "(" + s.brightness + ")").collect(Collectors.joining(", ")));
        } else {
            ov.specialPatterns.add("Mệnh Vô Chính Diệu tại " + menh.branchName + (menh.hasTuan || menh.hasTriet ? " (đắc Tuần/Triệt án ngữ)" : " (mượn ánh sáng cung Thiên Di)"));
        }

        // Nhật Nguyệt Chiếu Bích chuẩn: Nhật Nguyệt đồng cung tại Sửu/Mùi ở cung Điền Trạch (hoặc xung chiếu Điền Trạch VCD)
        boolean dienHasNhatNguyetSuuMui = (dien.branchIndex == 1 || dien.branchIndex == 7)
                && hasMajorStar(dien, "Thái Dương") && hasMajorStar(dien, "Thái Âm");
        boolean dienVcdBorrowedNhatNguyet = dien.majorStars.isEmpty()
                && (tuTuc.branchIndex == 1 || tuTuc.branchIndex == 7)
                && hasMajorStar(tuTuc, "Thái Dương") && hasMajorStar(tuTuc, "Thái Âm");
        if (dienHasNhatNguyetSuuMui || dienVcdBorrowedNhatNguyet) {
            ov.specialPatterns.add("Nhật Nguyệt Chiếu Bích (Nhật Nguyệt Sửu–Mùi chiếu cung Điền Trạch — đại phú cách về nhà đất, bất động sản)");
        }
        if (isNhatNguyetTinhMinh && !ov.patternTitle.contains("Nhật Nguyệt Tịnh Minh")) {
            ov.specialPatterns.add("Nhật Nguyệt Tịnh Minh (Thái Dương & Thái Âm đều sáng hội chiếu Mệnh)");
        }
        if (menhTriadAll.contains("Tham Lang") && (menhTriadAll.contains("Hỏa Tinh") || menhTriadAll.contains("Linh Tinh"))) {
            ov.specialPatterns.add("Tham Hỏa / Tham Linh Tương Phùng (dễ có bước ngoặt bứt phá tài lộc bất ngờ)");
        }
        if (menhTriadAll.contains("Hóa Lộc") && menhTriadAll.contains("Hóa Quyền") && menhTriadAll.contains("Hóa Khoa")) {
            ov.specialPatterns.add("Tam Kỳ Gia Hội (Khoa – Quyền – Lộc hội tụ Tam phương Mệnh)");
        }
        if (menhTriadAll.contains("Hóa Lộc") && menhTriadAll.contains("Lộc Tồn")) {
            ov.specialPatterns.add("Song Lộc Giao Trì (Hóa Lộc – Lộc Tồn hội chiếu, chủ tài lộc dồi dào)");
        }
        if (menhTriadAll.contains("Tả Phù") && menhTriadAll.contains("Hữu Bật")) {
            ov.specialPatterns.add("Tả Hữu Đồng Hội (hệ số trợ lực nhân hòa & đội ngũ phò tá mạnh)");
        }
        if (menhTriadAll.contains("Văn Xương") && menhTriadAll.contains("Văn Khúc")) {
            ov.specialPatterns.add("Xương Khúc Hội Chiếu (tư chất văn chương, học thuật & mỹ cảm cao)");
        }
        if (menhTriadAll.contains("Thiên Khôi") && menhTriadAll.contains("Thiên Việt")) {
            ov.specialPatterns.add("Khôi Việt Quý Nhân (hay gặp người nâng đỡ, cơ hội đắc thời)");
        }
        ov.specialPatterns.add("Cân Xương Tính Số: " + tb.canLuongWeight + " — " + tb.canLuongPoem);

        // Hàm số Cá nhân + Gốc Phúc Đức (y_phuc -> y_menh -> y_than)
        String phucEval = phuc.auspiciousScore >= 75
                ? "rất vượng (" + phuc.auspiciousScore + "/100), tạo nền tảng phúc ấm và sức bật tinh thần vững chắc cho toàn lá số"
                : (phuc.auspiciousScore >= 60
                    ? "ổn định (" + phuc.auspiciousScore + "/100), đủ độ cân bằng để nâng đỡ khi gặp biến động"
                    : "có nhiều thử thách (" + phuc.auspiciousScore + "/100), cần chủ động bồi đắp 'Phúc đức thực tại' qua hành động thiện lành và tu dưỡng nội tâm");

        ov.personalityAnalysis = String.format(
            "Đương số **%s** (%s) mang bản mệnh **%s**, cục **%s** (%s). Cung Mệnh an tại **%s** (điểm cát lợi **%d/100** — %s). %s "
            + "Xét gốc **Phúc Đức** tại **%s**: nền phúc khí tiên thiên %s. "
            + "Cung Thân an tại **%s** (%s), cho thấy từ sau tuổi 30 trở đi, trọng tâm cuộc sống và nghị lực chuyển mạnh sang lĩnh vực **%s**. "
            + "*(Lưu ý theo tư duy Hàm số Tử Vi: lá số phản ánh khuynh hướng tiên thiên, còn thành tựu cuối cùng luôn đồng biến với 'Phúc đức thực tại' và lựa chọn thực tế của bản thân.)*",
            tb.fullName, tb.amDuongNamNu, tb.banMenhName, tb.cucName, tb.menhCucRelation,
            menh.branchName, menh.auspiciousScore, menh.interpretationSummary,
            menh.detailedBullets.size() > 1 ? menh.detailedBullets.get(1) : "",
            phuc.branchName, phucEval,
            than.branchName, tb.thanCuPalace, ZiweiEngine.formatPalaceTitle(than.palaceName)
        );

        ov.careerAnalysis = String.format(
            "Cung **Quan Lộc** an tại **%s** (điểm cát lợi **%d/100**): %s %s "
            + "Phối chiếu với cung **Thiên Di** tại **%s** (%d/100 — %s), đương số có dư địa phát triển sự nghiệp độc lập (trong xã hội hiện đại, cung Quan Lộc giữ vai trò trọng yếu ngang nhau cho cả nam và nữ); càng đào sâu chuyên môn và giữ chữ tín thì uy tín xã hội càng bền vững.",
            quan.branchName, quan.auspiciousScore, quan.interpretationSummary,
            quan.detailedBullets.size() > 1 ? quan.detailedBullets.get(1) : "",
            di.branchName, di.auspiciousScore, di.interpretationSummary
        );

        ov.wealthAnalysis = String.format(
            "Cung **Tài Bạch** an tại **%s** (điểm cát lợi **%d/100**): %s %s "
            + "Kết hợp cung **Điền Trạch** tại **%s** (%d/100 — %s), cho thấy chiến lược tài chính phù hợp là %s.",
            tai.branchName, tai.auspiciousScore, tai.interpretationSummary,
            tai.detailedBullets.size() > 1 ? tai.detailedBullets.get(1) : "",
            dien.branchName, dien.auspiciousScore, dien.interpretationSummary,
            dien.auspiciousScore >= 72
                ? "chủ động tích sản dài hạn và bất động sản từ trung vận để khóa chặt thành quả"
                : "ưu tiên đa dạng hóa dòng tiền, giữ quỹ dự phòng an toàn trước khi mở rộng tài sản cố định"
        );

        ov.loveAnalysis = String.format(
            "Cung **Phu Thê** an tại **%s** (điểm cát lợi **%d/100**): %s %s "
            + "Sự tôn trọng cá tính, giao tiếp thẳng thắn và đồng hành cùng mục tiêu chung sẽ là yếu tố quyết định giúp gia đạo hưng vượng lâu dài.",
            phuThe.branchName, phuThe.auspiciousScore, phuThe.interpretationSummary,
            phuThe.detailedBullets.size() > 1 ? phuThe.detailedBullets.get(1) : ""
        );

        ov.healthAnalysis = String.format(
            "Cung **Tật Ách** an tại **%s** (điểm ổn định **%d/100**): %s %s "
            + "Bản mệnh hành **%s** nên chú ý cân bằng cả thể chất lẫn áp lực tâm lý/giấc ngủ, duy trì vận động và tầm soát định kỳ.",
            tatAch.branchName, tatAch.auspiciousScore, tatAch.interpretationSummary,
            tatAch.detailedBullets.size() > 1 ? tatAch.detailedBullets.get(1) : "",
            tb.banMenhElementVi
        );

        // Hàm số Vận Hạn năm xem: y_han = f(Phúc Đức, Đại Vận, Tiểu Hạn, Lưu Niên)
        PalaceInfo daiVanPalace = chart.palaces.stream().filter(p -> p.isCurrentMajorPeriod).findFirst().orElse(menh);
        PalaceInfo tieuHanPalace = chart.palaces.stream().filter(p -> p.isCurrentYearTieuHan).findFirst().orElse(menh);
        PalaceInfo luuNienPalace = chart.palaces.stream().filter(p -> p.isCurrentYearLuuNien).findFirst().orElse(chart.palaces.get(6));

        int yearScore = (int) Math.round(
            0.20 * phuc.auspiciousScore
            + 0.35 * daiVanPalace.auspiciousScore
            + 0.25 * tieuHanPalace.auspiciousScore
            + 0.20 * luuNienPalace.auspiciousScore
        );

        String yearVerdict;
        if (yearScore >= 76) {
            yearVerdict = "**Vận thế cát lợi – pha tăng tốc (" + yearScore + "/100):** Hội tụ nhiều trợ lực từ Đại vận và Lưu niên; rất thuận lợi để chủ động mở rộng sự nghiệp, ký kết dự án lớn hoặc triển khai kế hoạch đã ấp ủ.";
        } else if (yearScore >= 63) {
            yearVerdict = "**Vận thế bình ổn – pha tích lũy (" + yearScore + "/100):** Cơ hội và thử thách đan xen cân bằng; nên đi từng bước chắc chắn, tập trung nâng cao năng lực cốt lõi và tối ưu quản trị tài chính thay vì mạo hiểm dàn trải.";
        } else {
            yearVerdict = "**Vận thế nhiều biến động – pha phòng thủ & rèn luyện (" + yearScore + "/100):** Cần thận trọng trước các quyết định đầu tư lớn, thay đổi đột ngột hoặc tranh chấp thị phi; ưu tiên giữ sức khỏe, giữ dòng tiền an toàn và tận dụng quý nhân/cố vấn đáng tin cậy.";
        }

        ov.year2026Analysis = String.format(
            "Năm xem **%s** (Đương số **%d tuổi âm**, đang ở Đại vận **%s** tại cung **%s** [%d/100]): "
            + "Lưu niên Thái Tuế đóng tại cung **%s (%s)** [%d/100] (%s) và Tiểu hạn rơi vào cung **%s (%s)** [%d/100] (%s). "
            + "%s",
            tb.viewYearCanChi, tb.nominalAge, tb.currentMajorPeriodRange, tb.currentMajorPeriodPalace, daiVanPalace.auspiciousScore,
            ZiweiEngine.formatPalaceTitle(luuNienPalace.palaceName), luuNienPalace.branchName, luuNienPalace.auspiciousScore, luuNienPalace.interpretationSummary,
            ZiweiEngine.formatPalaceTitle(tieuHanPalace.palaceName), tieuHanPalace.branchName, tieuHanPalace.auspiciousScore, tieuHanPalace.interpretationSummary,
            yearVerdict
        );

        return ov;
    }

    private PalaceInfo findPalaceByName(List<PalaceInfo> palaces, String name) {
        return palaces.stream().filter(p -> name.equals(p.palaceName)).findFirst().orElse(palaces.get(0));
    }

    public List<Map<String, Object>> getSavedHistory(Long userId) {
        if (userId != null) {
            return jdbcTemplate.queryForList("""
                SELECT id, user_id, full_name, gender, solar_date, lunar_date, hour_can_chi, ban_menh, cuc_name, request_json, created_at
                FROM chart_history
                WHERE user_id = ? OR user_id IS NULL
                ORDER BY id DESC
                LIMIT 25
            """, userId);
        }
        return jdbcTemplate.queryForList("""
            SELECT id, user_id, full_name, gender, solar_date, lunar_date, hour_can_chi, ban_menh, cuc_name, request_json, created_at
            FROM chart_history
            WHERE user_id IS NULL
            ORDER BY id DESC
            LIMIT 25
        """);
    }

    public boolean deleteHistoryById(Long id, Long requesterUserId, boolean isAdmin) {
        if (isAdmin) {
            return jdbcTemplate.update("DELETE FROM chart_history WHERE id = ?", id) > 0;
        }
        if (requesterUserId != null) {
            return jdbcTemplate.update(
                    "DELETE FROM chart_history WHERE id = ? AND (user_id = ? OR user_id IS NULL)",
                    id, requesterUserId) > 0;
        }
        return jdbcTemplate.update("DELETE FROM chart_history WHERE id = ? AND user_id IS NULL", id) > 0;
    }
}
