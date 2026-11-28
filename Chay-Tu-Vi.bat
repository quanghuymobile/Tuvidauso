@echo off
chcp 65001 >nul
title Tu Vi Dau So Chan Truyen - Server (Port 8088)
cd /d "D:\tuvi-dau-so"
echo ========================================================
echo   DANG KHOI DONG HE THONG TU VI DAU SO CHAN TRUYEN...
echo   Truy cap tai: http://localhost:8088
echo ========================================================
start http://localhost:8088
mvn spring-boot:run
pause
