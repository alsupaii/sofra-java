@echo off
cd /d "%~dp0"
rem Once derle, sonra pencereyi javaw ile ac (siyah konsol penceresi cikmaz).
call "%~dp0derle.bat"
start "" javaw -Dfile.encoding=UTF-8 -cp out sofra.ui.PencereMain
