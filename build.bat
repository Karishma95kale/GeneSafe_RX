@echo off
setlocal
set "PROJECT_ROOT=%~dp0"
set "SRC=%PROJECT_ROOT%src"
set "OUT=%PROJECT_ROOT%bin\WEB-INF\classes"
set "APP_LIB=%PROJECT_ROOT%lib\gson-2.10.1.jar;%PROJECT_ROOT%lib\jbcrypt-0.4.jar;%PROJECT_ROOT%lib\mysql-connector-j-8.3.0.jar"
set "SERVLET_LIB=%PROJECT_ROOT%lib\servlet-api.jar"
set "JAVAC=C:\Program Files\Java\jdk-24\bin\javac.exe"
set "SOURCES_FILE=%TEMP%\genesafe_sources.txt"

if not exist "%JAVAC%" set "JAVAC=javac"
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"

dir /b /s "%SRC%\*.java" > "%SOURCES_FILE%"
"%JAVAC%" --release 21 -d "%OUT%" -classpath "%APP_LIB%;%SERVLET_LIB%" @"%SOURCES_FILE%"
set "ERR=%errorlevel%"
if exist "%SOURCES_FILE%" del /f /q "%SOURCES_FILE%"
if %ERR% neq 0 (
    echo Compilation failed with exit code %ERR%
    exit /b %ERR%
)
echo Production compilation succeeded into "%OUT%".
