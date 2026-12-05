@echo off
rem Buoc 6: bien dich src va test roi chay toan bo kiem thu JUnit 5 bang mot lenh (can JDK 21).
rem Ma thoat: 0 khi moi kiem thu dat, khac 0 khi bien dich loi hoac co kiem thu that bai.
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
set "JUNIT=lib\junit-platform-console-standalone-1.11.4.jar"
set "RA=out\kiemthu"

if exist %RA% rmdir /s /q %RA%
mkdir %RA%

rem javac khong tu tim tep trong thu muc con: ghi danh sach tep .java ra %RA%\nguon.txt.
for /r src %%f in (*.java) do (
    set "tep=%%f"
    echo "!tep:\=/!">>%RA%\nguon.txt
)
for /r test %%f in (*.java) do (
    set "tep=%%f"
    echo "!tep:\=/!">>%RA%\nguon.txt
)

javac -encoding UTF-8 --release 21 -cp %JUNIT% -d %RA%\classes @%RA%\nguon.txt
if errorlevel 1 (
    echo Biên dịch thất bại. Kiểm tra JDK 21: javac -version
    exit /b 1
)

java -Dstdout.encoding=UTF-8 -jar %JUNIT% execute -cp %RA%\classes --scan-class-path --disable-banner
if errorlevel 1 (
    echo.
    echo KẾT QUẢ: CÓ KIỂM THỬ THẤT BẠI ^(xem các dòng có dấu ✘ ở trên^)
    exit /b 1
)
echo.
echo KẾT QUẢ: MỌI KIỂM THỬ ĐỀU ĐẠT
exit /b 0
