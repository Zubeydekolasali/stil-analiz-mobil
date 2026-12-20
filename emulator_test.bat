@echo off
cd /d "%USERPROFILE%\stil-analiz-mobil"
set SDK=%LOCALAPPDATA%\Android\Sdk
set ADB="%SDK%\platform-tools\adb.exe"
set LOG=emulator_test_log.txt
echo ===== EMULATOR ===== > %LOG%
%ADB% devices | findstr /r "emulator-[0-9]*.device" >nul || start "" "%SDK%\emulator\emulator.exe" -avd Pixel_8 -gpu swiftshader_indirect
%ADB% wait-for-device
:bekle
for /f %%b in ('%ADB% shell getprop sys.boot_completed 2^>nul') do set BOOT=%%b
if not "%BOOT%"=="1" ( timeout /t 3 /nobreak >nul & goto bekle )
timeout /t 10 /nobreak >nul
echo emulator hazir >> %LOG%
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
call gradlew.bat installDebug --console=plain >> %LOG% 2>&1
echo kurulum cikis kodu %ERRORLEVEL% >> %LOG%
%ADB% reverse tcp:8000 tcp:8000 >> %LOG% 2>&1
call "%USERPROFILE%\anaconda3\Scripts\activate.bat" stilanaliz
python -X utf8 arayuz_testi.py >> %LOG% 2>&1
echo ===== BITTI ===== >> %LOG%
