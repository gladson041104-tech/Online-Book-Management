@echo off
setlocal
cd /d "%~dp0"
set "APPJAR=librarymanagement\target\LibraryPro.jar"
if not exist "%APPJAR%" set "APPJAR=LibraryPro.jar"
if not exist "%APPJAR%" (
  echo Run Build-Library.cmd first to generate LibraryPro.jar.
  pause
  exit /b 1
)
set "JAVA_BIN="
for /d %%J in ("%ProgramFiles%\Java\jdk-21*") do if exist "%%~fJ\bin\java.exe" set "JAVA_BIN=%%~fJ\bin\java.exe"
if not defined JAVA_BIN if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_BIN=%JAVA_HOME%\bin\java.exe"
if not defined JAVA_BIN (
  where java.exe >nul 2>&1
  if errorlevel 1 (
    echo Install JDK 21 and make java available in PATH.
    pause
    exit /b 1
  )
  set "JAVA_BIN=java.exe"
)
echo LibraryPro - leave this window open while using the app.
echo On first use, enter a NEW administrator email and a password of 12 or more characters.
echo No characters appear while you type your password.
echo When ready, open http://127.0.0.1:8080 in your browser. Stop with Ctrl+C.
echo.
echo Using the local library in your user profile.
"%JAVA_BIN%" -jar "%APPJAR%" --spring.profiles.active=default
if errorlevel 1 (
  echo LibraryPro stopped. Check the preceding message and ensure port 8080 is available.
  pause
  exit /b 1
)
endlocal
