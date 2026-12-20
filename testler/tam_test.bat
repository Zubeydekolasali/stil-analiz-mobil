@echo off
set RAPOR=%~dp0tam_test_sonucu.txt
echo ===== TAM TEST %date% %time% ===== > "%RAPOR%"
rem --- Sunucu kapaliysa ac ---
curl -s http://127.0.0.1:8000/health >nul 2>&1 || (start "Stil Analiz Sunucusu" /min "%USERPROFILE%\stil-analiz-goruntu-isleme\baslat.bat" & timeout /t 40 /nobreak >nul)
rem --- Goruntu isleme testleri ---
call "%USERPROFILE%\stil-analiz-goruntu-isleme\testler\python_testleri.bat"
rem --- Mobil: birim testleri, kurulum, arayuz ve kamera testleri ---
cd /d "%~dp0.."
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
call gradlew.bat testDebugUnitTest --console=plain > testler\birim_log.txt 2>&1
echo mobil birim testleri cikis kodu %ERRORLEVEL% (0 = hepsi gecti) >> "%RAPOR%"
call "%~dp0emulator_test.bat"
type testler\arayuz_testi_sonuc.txt >> "%RAPOR%"
call "%~dp0kamera_testi.bat"
type testler\kamera_testi_log.txt >> "%RAPOR%"
echo ===== BITTI ===== >> "%RAPOR%"
