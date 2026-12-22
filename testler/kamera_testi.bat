@echo off
cd /d "%~dp0.."
set SDK=%LOCALAPPDATA%\Android\Sdk
set ADB="%SDK%\platform-tools\adb.exe"
%ADB% devices | findstr /r "emulator-[0-9]*.device" >nul || start "" "%SDK%\emulator\emulator.exe" -avd Pixel_8 -gpu swiftshader_indirect
rem Tablet/telefon da takiliysa adb komutlari cihaz adi ister: testler yalnizca emulatorde calissin (ANDROID_SERIAL)
set ANDROID_SERIAL=
:emulator_bul
for /f "tokens=1,2" %%a in ('%ADB% devices ^| findstr /b emulator-') do if "%%b"=="device" set ANDROID_SERIAL=%%a
if not defined ANDROID_SERIAL ( timeout /t 3 /nobreak >nul & goto emulator_bul )
:bekle
for /f %%b in ('%ADB% shell getprop sys.boot_completed 2^>nul') do set BOOT=%%b
if not "%BOOT%"=="1" ( timeout /t 3 /nobreak >nul & goto bekle )
timeout /t 30 /nobreak >nul
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
call gradlew.bat installDebug --console=plain > testler\kamera_derleme_log.txt 2>&1
echo kurulum cikis kodu %ERRORLEVEL% >> testler\kamera_derleme_log.txt
call "%USERPROFILE%\anaconda3\Scripts\activate.bat" stilanaliz
python -X utf8 testler\kamera_testi.py > testler\kamera_testi_log.txt 2>&1
