@echo off
REM ================================================================
REM  Lance les TESTS automatiques sans Maven (Windows).
REM  Le test JDBC est fait seulement si MySQL est démarré (XAMPP)
REM  et si le pilote mysql-connector-j-*.jar est dans le dossier lib.
REM ================================================================
chcp 65001 > nul
cd /d "%~dp0"
if not exist out mkdir out

dir /s /b src\main\java\*.java src\test\java\*.java | findstr /v /i "ui.fx" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo Erreur de compilation.
    pause
    exit /b 1
)

java -Dfile.encoding=UTF-8 -cp "out;lib\*" patisserie.TestsPatisserie
pause
