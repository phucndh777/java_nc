@echo off
rem F13: dong goi hai jar may-chu.jar va may-khach.jar bang mot lenh (can JDK 21).
chcp 65001 >nul
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

if exist out rmdir /s /q out
mkdir out

rem javac khong tu tim tep trong thu muc con: ghi danh sach tep .java ra out\nguon.txt.
for /r src %%f in (*.java) do (
    set "tep=%%f"
    echo "!tep:\=/!">>out\nguon.txt
)

javac -encoding UTF-8 --release 21 -d out\classes @out\nguon.txt
if errorlevel 1 (
    echo Biên dịch thất bại. Kiểm tra JDK 21: javac -version
    exit /b 1
)

jar --create --file may-chu.jar --main-class de28.giaodien.ChayMayChu -C out\classes .
if errorlevel 1 exit /b 1
jar --create --file may-khach.jar --main-class de28.giaodien.ChayMayKhach -C out\classes .
if errorlevel 1 exit /b 1

echo Đã tạo may-chu.jar và may-khach.jar
echo   java -jar may-chu.jar 5000
echo   java -jar may-khach.jar localhost 5000
