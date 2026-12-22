@echo off
setlocal
cd /d "%~dp0"
for /d %%J in ("%ProgramFiles%\Java\jdk-21*") do if exist "%%~fJ\bin\javac.exe" set "JAVA_HOME=%%~fJ"
echo Building Angular with the locked npm dependencies...
pushd frontend || goto failed
call npm.cmd ci
if errorlevel 1 goto failed
call npm.cmd run build
if errorlevel 1 goto failed
call npm.cmd test -- --watch=false
if errorlevel 1 goto failed
popd
echo Testing Spring Boot and packaging the application...
pushd librarymanagement || goto failed
call mvnw.cmd clean package
if errorlevel 1 goto failed
popd
echo Build passed. Double-click Start-Library.cmd or Start-MySQL.cmd.
pause
exit /b 0
:failed
echo Build stopped. Review the first error above.
pause
exit /b 1
