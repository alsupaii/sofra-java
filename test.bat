@echo off
cd /d "%~dp0"
rem chcp 65001: konsol Turkce harfleri dogru gostersin
call "%~dp0derle.bat"
chcp 65001 >nul <nul
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.Testler
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.DolapTestleri
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.KayitTestleri
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.SiparisDolapTestleri
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.DolapSepetTestleri
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.FiyatKaynagiTestleri
java -Djava.awt.headless=true -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out sofra.KullanimTestleri
