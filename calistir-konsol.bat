@echo off
cd /d "%~dp0"
rem chcp 65001: konsol Turkce harfleri dogru gostersin
call "%~dp0derle.bat"
chcp 65001 >nul <nul
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.ui.Main
