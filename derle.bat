@echo off
cd /d "%USERPROFILE%\stil-analiz-mobil"
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
echo ===== BIRIM TESTLERI ===== > derle_log.txt
call gradlew.bat testDebugUnitTest --console=plain >> derle_log.txt 2>&1
echo test cikis kodu %ERRORLEVEL% >> derle_log.txt
echo ===== DERLE VE KUR ===== >> derle_log.txt
call gradlew.bat installDebug --console=plain >> derle_log.txt 2>&1
echo kurulum cikis kodu %ERRORLEVEL% >> derle_log.txt
set ADB="%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
%ADB% reverse tcp:8000 tcp:8000 >> derle_log.txt 2>&1
echo ===== BITTI ===== >> derle_log.txt
