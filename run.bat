@echo off
chcp 65001 >nul
title CHATBOT HỖ TRỢ HỌC TẬP SINH VIÊN CNTT

echo =======================================================
echo    CHATBOT HỖ TRỢ HỌC TẬP SINH VIÊN CNTT
echo    Phiên bản: 1.0.0
echo =======================================================
echo.

:menu
echo [MENU CHÍNH]
echo 1. Kiểm tra môi trường
echo 2. Build project (Maven)
echo 3. Chạy ứng dụng
echo 4. Chạy tests
echo 5. Tạo database
echo 6. Backup database
echo 7. Xem log
echo 8. Dừng ứng dụng
echo 9. Thoát
echo.

set /p choice="Chọn chức năng (1-9): "

if "%choice%"=="1" goto check_env
if "%choice%"=="2" goto build
if "%choice%"=="3" goto run_app
if "%choice%"=="4" goto run_tests
if "%choice%"=="5" goto create_db
if "%choice%"=="6" goto backup_db
if "%choice%"=="7" goto view_log
if "%choice%"=="8" goto stop_app
if "%choice%"=="9" goto exit

echo Lựa chọn không hợp lệ!
echo.
goto menu

:check_env
echo.
echo [KIỂM TRA MÔI TRƯỜNG]
echo.

REM Kiểm tra Java
echo Kiểm tra Java...
where java >nul 2>nul
if %ERRORLEVEL% equ 0 (
    java -version 2>&1 | findstr /i "version"
    echo ✓ Java đã cài đặt
) else (
    echo ✗ Java chưa cài đặt!
    echo Vui lòng cài đặt Java JDK 21+
)

echo.

REM Kiểm tra Maven
echo Kiểm tra Maven...
where mvn >nul 2>nul
if %ERRORLEVEL% equ 0 (
    mvn -v | findstr /i "maven"
    echo ✓ Maven đã cài đặt
) else (
    echo ✗ Maven chưa cài đặt!
)

echo.

REM Kiểm tra MySQL
echo Kiểm tra MySQL...
where mysql >nul 2>nul
if %ERRORLEVEL% equ 0 (
    echo ✓ MySQL Client đã cài đặt
) else (
    echo ! MySQL Client chưa cài đặt (không bắt buộc)
)

echo.
echo Kiểm tra hoàn tất!
pause
goto menu

:build
echo.
echo [BUILD PROJECT]
echo Đang build project với Maven...
echo.

call mvn clean compile

if %ERRORLEVEL% equ 0 (
    echo ✓ Build thành công!
) else (
    echo ✗ Build thất bại!
)

pause
goto menu

:run_app
echo.
echo [CHẠY ỨNG DỤNG]
echo Đang khởi động ứng dụng Spring Boot...
echo.

REM Kiểm tra xem ứng dụng đã chạy chưa
netstat -ano | findstr :8080 >nul
if %ERRORLEVEL% equ 0 (
    echo ✗ Ứng dụng đang chạy trên cổng 8080
    echo Vui lòng dừng ứng dụng trước khi chạy lại
    pause
    goto menu
)

echo Ứng dụng sẽ khởi động trên:
echo - URL: http://localhost:8080
echo - API: http://localhost:8080/api
echo - Database: student_chatbot
echo.
echo Nhấn Ctrl+C để dừng ứng dụng
echo.

REM Chạy ứng dụng
start "Student Chatbot" mvn spring-boot:run

timeout /t 3 /nobreak >nul

REM Mở trình duyệt
start "" "http://localhost:8080"

echo.
echo ✓ Ứng dụng đang chạy!
echo.
pause
goto menu

:run_tests
echo.
echo [CHẠY TESTS]
echo Đang chạy unit tests...
echo.

call mvn test

if %ERRORLEVEL% equ 0 (
    echo ✓ Tất cả tests đều passed!
) else (
    echo ✗ Một số tests failed!
)

pause
goto menu

:create_db
echo.
echo [TẠO DATABASE]
set /p db_user="MySQL Username (mặc định: root): "
if "%db_user%"=="" set db_user=root

set /p db_pass="MySQL Password: "

echo.
echo Đang tạo database student_chatbot...

REM Kiểm tra file schema
if not exist "src\main\resources\database_schema.sql" (
    echo ✗ File database_schema.sql không tồn tại!
    pause
    goto menu
)

REM Chạy SQL script
mysql -u %db_user% -p%db_pass% -e "DROP DATABASE IF EXISTS student_chatbot; CREATE DATABASE student_chatbot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u %db_user% -p%db_pass% student_chatbot < src\main\resources\database_schema.sql

if %ERRORLEVEL% equ 0 (
    echo ✓ Database đã được tạo thành công!
    echo - Database: student_chatbot
    echo - User: %db_user%
    echo - Tables: students, subjects, semester_schedule, chat_history, uploaded_files
) else (
    echo ✗ Lỗi khi tạo database!
    echo Kiểm tra username/password của MySQL
)

pause
goto menu

:backup_db
echo.
echo [BACKUP DATABASE]
set /p db_user="MySQL Username (mặc định: root): "
if "%db_user%"=="" set db_user=root

set /p db_pass="MySQL Password: "

set backup_file=backup_student_chatbot_%date:~10,4%%date:~4,2%%date:~7,2%.sql

echo.
echo Đang backup database student_chatbot...
echo File backup: %backup_file%

mysqldump -u %db_user% -p%db_pass% student_chatbot > %backup_file%

if %ERRORLEVEL% equ 0 (
    echo ✓ Backup thành công!
    echo File: %cd%\%backup_file%
    dir %backup_file%
) else (
    echo ✗ Lỗi khi backup database!
)

pause
goto menu

:view_log
echo.
echo [XEM LOG]
if exist "logs\application.log" (
    echo Nội dung file log (20 dòng cuối):
    echo ========================================
    tail -20 logs\application.log 2>nul || (
        echo Sử dụng PowerShell để xem log...
        powershell -Command "Get-Content logs\application.log -Tail 20"
    )
) else (
    echo Chưa có file log. Ứng dụng chưa được chạy.
)

echo.
pause
goto menu

:stop_app
echo.
echo [DỪNG ỨNG DỤNG]

REM Tìm process Java đang chạy trên port 8080
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    set pid=%%a
)

if defined pid (
    echo Đang dừng process PID: %pid%
    taskkill /PID %pid% /F
    timeout /t 2 /nobreak >nul
    echo ✓ Ứng dụng đã được dừng
) else (
    echo ! Không tìm thấy ứng dụng đang chạy trên port 8080
)

pause
goto menu

:exit
echo.
echo Cảm ơn đã sử dụng Chatbot Hỗ trợ Học tập!
echo.
pause
exit