@echo off
setlocal

echo ===================================================
echo   Build Nest - Stopping Backend ^& Frontend
echo ===================================================

powershell -NoProfile -Command "Get-NetTCPConnection -LocalPort 8080,5000 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }"

echo Backend (port 8080) and Frontend (port 5000) stopped.
endlocal
