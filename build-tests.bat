@echo off
setlocal
set "PROJECT_ROOT=%~dp0"
set "TEST_SRC=%PROJECT_ROOT%testing"
set "PROD_CLASSES=%PROJECT_ROOT%bin\WEB-INF\classes"
set "TEST_OUT=%PROJECT_ROOT%bin_tests"
set "APP_LIB=%PROJECT_ROOT%lib\gson-2.10.1.jar;%PROJECT_ROOT%lib\jbcrypt-0.4.jar;%PROJECT_ROOT%lib\mysql-connector-j-8.3.0.jar;%PROJECT_ROOT%lib\servlet-api.jar"
set "JAVAC=C:\Program Files\Java\jdk-24\bin\javac.exe"
set "SOURCES_FILE=%TEMP%\genesafe_test_sources.txt"

if not exist "%JAVAC%" set "JAVAC=javac"
if not exist "%PROD_CLASSES%" (
    call "%PROJECT_ROOT%build.bat"
    if %errorlevel% neq 0 exit /b %errorlevel%
)

if exist "%TEST_OUT%" rmdir /s /q "%TEST_OUT%"
mkdir "%TEST_OUT%"

dir /b /s "%TEST_SRC%\*.java" > "%SOURCES_FILE%"
"%JAVAC%" --release 21 -d "%TEST_OUT%" -classpath "%PROD_CLASSES%;%APP_LIB%" @"%SOURCES_FILE%"
set "ERR=%errorlevel%"
if exist "%SOURCES_FILE%" del /f /q "%SOURCES_FILE%"
if %ERR% neq 0 (
    echo Test compilation failed with exit code %ERR%
    exit /b %ERR%
)
echo Test compilation succeeded into "%TEST_OUT%".
