@echo off
set RAPOR=%USERPROFILE%\Desktop\test_raporu_20aralik.txt
echo ===== TAM TEST %date% %time% ===== > "%RAPOR%"
rem --- Sunucu kapaliysa ac ---
curl -s http://127.0.0.1:8000/health >nul 2>&1 || (start "Stil Analiz Sunucusu" /min "%USERPROFILE%\stil-analiz-goruntu-isleme\baslat.bat" & timeout /t 40 /nobreak >nul)
rem --- Goruntu isleme testleri ---
call "%USERPROFILE%\stil-analiz-goruntu-isleme\python_testleri.bat"
cd /d "%USERPROFILE%\stil-analiz-goruntu-isleme"
rem --- Mobil: birim testleri, kurulum, arayuz ve kamera testleri ---
cd /d "%USERPROFILE%\stil-analiz-mobil"
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
call gradlew.bat testDebugUnitTest --console=plain > birim_log.txt 2>&1
echo mobil birim testleri cikis kodu %ERRORLEVEL% (0 = hepsi gecti) >> "%RAPOR%"
call "%USERPROFILE%\stil-analiz-mobil\emulator_test.bat"
type arayuz_testi_sonuc.txt >> "%RAPOR%"
call "%USERPROFILE%\stil-analiz-mobil\kamera_testi.bat"
type kamera_testi_log.txt >> "%RAPOR%"
echo ===== BITTI ===== >> "%RAPOR%"
