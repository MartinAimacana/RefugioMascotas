@echo off
setlocal
cd /d "%~dp0"
if not exist bin mkdir bin
powershell -NoProfile -Command "$fuentes = @(Get-ChildItem -LiteralPath 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }); & javac -encoding UTF-8 -d bin $fuentes; exit $LASTEXITCODE"
if errorlevel 1 (
 pause
 exit /b 1
)
java -cp bin Main
pause