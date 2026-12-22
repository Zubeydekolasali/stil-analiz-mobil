@echo off
cd /d "%~dp0.."
set ADB="%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
set LOG=testler\tablet_log.txt
echo ===== TABLET %date% %time% ===== > %LOG%
set ANDROID_SERIAL=
for /f "skip=1 tokens=1,2" %%a in ('%ADB% devices') do if "%%b"=="device" call :aday %%a
if not defined ANDROID_SERIAL ( echo tablet bulunamadi >> %LOG% & exit /b )
echo tablet: %ANDROID_SERIAL% >> %LOG%
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
call gradlew.bat installDebug --console=plain >> %LOG% 2>&1
echo kurulum cikis kodu %ERRORLEVEL% >> %LOG%
%ADB% -s %ANDROID_SERIAL% reverse tcp:8000 tcp:8000 >> %LOG% 2>&1
call "%USERPROFILE%\anaconda3\Scripts\activate.bat" stilanaliz
python -X utf8 testler\tablet_goruntu.py >> %LOG% 2>&1
echo ===== BITTI ===== >> %LOG%
goto :eof

:aday
rem Emulator olmayan ilk cihaz = tablet
echo %1| findstr /b emulator- >nul || set ANDROID_SERIAL=%1
exit /b
