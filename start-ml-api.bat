@echo off
setlocal
set "PROJECT_ROOT=%~dp0"
set "PY=C:\Python313\python.exe"
if not exist "%PY%" set "PY=python"

cd /d "%PROJECT_ROOT%ml"
"%PY%" -m uvicorn api:app --host 127.0.0.1 --port 8000
