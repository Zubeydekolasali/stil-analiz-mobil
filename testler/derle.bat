@echo off
cd /d "%~dp0.."
set "JAVA_HOME=C:\Program Files\Android\Android Studio2\jbr"
echo ===== BIRIM TESTLERI ===== > testler\derle_log.txt
call gradlew.bat testDebugUnitTest --console=plain >> testler\derle_log.txt 2>&1
echo test cikis kodu %ERRORLEVEL% >> testler\derle_log.txt
echo ===== DERLE VE KUR ===== >> testler\derle_log.txt
call gradlew.bat installDebug --console=plain >> testler\derle_log.txt 2>&1
echo kurulum cikis kodu %ERRORLEVEL% >> testler\derle_log.txt
set ADB="%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
%ADB% reverse tcp:8000 tcp:8000 >> testler\derle_log.txt 2>&1
echo ===== BITTI ===== >> testler\derle_log.txt
