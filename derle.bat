@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac --release 17 -Xlint:all -encoding UTF-8 -d out src\sofra\hata\*.java src\sofra\model\*.java src\sofra\servis\*.java src\sofra\ui\*.java test\sofra\*.java <nul
if errorlevel 1 (echo DERLEME HATASI) else (echo Derleme tamam.)
