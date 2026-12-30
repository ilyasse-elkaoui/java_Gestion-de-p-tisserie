
@echo off
chcp 65001 > nul
cd /d "%~dp0"

if not exist out mkdir out

echo Preparation des fichiers Java...

REM Generate relative paths without spaces
powershell -NoProfile -Command "$files = Get-ChildItem 'src\main\java' -Recurse -Filter '*.java' | Where-Object { $_.FullName -notmatch '[\\/]ui[\\/]fx[\\/]' }; $files | ForEach-Object { (Resolve-Path -Relative $_.FullName).Replace('\','/') } | Set-Content -Encoding ASCII 'sources.txt'"

if errorlevel 1 (
    echo Erreur de preparation.
    pause
    exit /b 1
)

echo Compilation du projet...

javac -encoding UTF-8 -d out @sources.txt

if errorlevel 1 (
    echo Erreur de compilation.
    pause
    exit /b 1
)

echo.
echo Lancement de Gestion Patisserie...

java -Dfile.encoding=UTF-8 -cp "out;lib\*" patisserie.app.Main

pause
