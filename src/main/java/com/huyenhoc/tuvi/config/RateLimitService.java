package com.huyenhoc.tuvi.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Dịch vụ Rate-Limit tập trung theo IP & Endpoint (Sliding Window).
 * Tự động dọn dẹp bucket hết hạn để tránh rò rỉ bộ nhớ (OOM) khi chạy 24/7 trên 512MB RAM.
 */
@Service
public class RateLimitService {

    private static final int MAX_TRACKED_KEYS = 5_000;
    private static final long CLEANUP_INTERVAL_MS = 120_000L;

    private final ConcurrentHashMap<String, Deque<Long>> buckets = new ConcurrentHashMap<>();
    private final AtomicLong lastCleanupMs = new AtomicLong(System.currentTimeMillis());

    public boolean allow(String scope, String clientKey, int maxRequests, long windowMs) {
        long now = System.currentTimeMillis();
        maybeCleanup(now);

        String compositeKey = scope + ":" + (clientKey == null ? "unknown" : clientKey);
        Deque<Long> timestamps = buckets.computeIfAbsent(compositeKey, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() > windowMs) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                return false;
            }
            timestamps.addLast(now);
            return true;
        }
    }

    public String extractClientIp(HttpServletRequest req) {
        if (req == null) return "unknown";
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            if (!first.isEmpty() && first.length() <= 64) {
                return first;
            }
        }
        String remote = req.getRemoteAddr();
        return (remote == null || remote.isBlank()) ? "unknown" : remote;
    }

    private void maybeCleanup(long now) {
        long prev = lastCleanupMs.get();
        if (buckets.size() < MAX_TRACKED_KEYS && now - prev < CLEANUP_INTERVAL_MS) {
            return;
        }
        if (!lastCleanupMs.compareAndSet(prev, now)) {
            return;
        }
        long maxStaleMs = 15 * 60_000L;
        Iterator<Map.Entry<String, Deque<Long>>> it = buckets.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Deque<Long>> entry = it.next();
            Deque<Long> dq = entry.getValue();
            synchronized (dq) {
                if (dq.isEmpty() || now - dq.peekLast() > maxStaleMs) {
                    it.remove();
                }
            }
        }
    }
}
