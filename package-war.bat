@echo off
setlocal
set "PROJECT_ROOT=%~dp0"
set "DEPLOY_DIR=%PROJECT_ROOT%deploy"
set "STAGE=%DEPLOY_DIR%\_war_stage"
set "OUT_WAR=%DEPLOY_DIR%\GeneSafeRx.war"
if not "%~1"=="" set "OUT_WAR=%~1"
set "JAR=C:\Program Files\Java\jdk-24\bin\jar.exe"

if not exist "%JAR%" set "JAR=jar"

call "%PROJECT_ROOT%build.bat"
if %errorlevel% neq 0 exit /b %errorlevel%

if not exist "%DEPLOY_DIR%" mkdir "%DEPLOY_DIR%"
if exist "%STAGE%" rmdir /s /q "%STAGE%"
mkdir "%STAGE%\WEB-INF\classes"
mkdir "%STAGE%\WEB-INF\lib"

xcopy "%PROJECT_ROOT%webcontent\*" "%STAGE%\" /e /i /y /q >nul
xcopy "%PROJECT_ROOT%bin\WEB-INF\classes\*" "%STAGE%\WEB-INF\classes\" /e /i /y /q >nul
copy /y "%PROJECT_ROOT%WEB-INF\web.xml" "%STAGE%\WEB-INF\web.xml" >nul

copy /y "%PROJECT_ROOT%lib\gson-2.10.1.jar" "%STAGE%\WEB-INF\lib\" >nul
copy /y "%PROJECT_ROOT%lib\jbcrypt-0.4.jar" "%STAGE%\WEB-INF\lib\" >nul
copy /y "%PROJECT_ROOT%lib\mysql-connector-j-8.3.0.jar" "%STAGE%\WEB-INF\lib\" >nul

if exist "%OUT_WAR%" (
    echo Note: Creating timestamped WAR to avoid overwriting existing "%OUT_WAR%".
    for /f %%i in ('powershell -NoProfile -Command "Get-Date -Format yyyyMMdd_HHmmss"') do set "TS=%%i"
    set "OUT_WAR=%DEPLOY_DIR%\GeneSafeRx_%TS%.war"
)

pushd "%STAGE%"
"%JAR%" -cf "%OUT_WAR%" .
set "JAR_ERR=%errorlevel%"
popd

rmdir /s /q "%STAGE%"
if %JAR_ERR% neq 0 (
    echo WAR packaging failed with exit code %JAR_ERR%
    exit /b %JAR_ERR%
)
echo Built "%OUT_WAR%" cleanly into separate deploy folder.
