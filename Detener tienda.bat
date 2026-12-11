@echo off
cd /d "%~dp0"
call configuracion\conexion.bat
powershell -NoProfile -Command "$f=Join-Path (Get-Location) 'logs/backend.pid'; if(Test-Path $f) { $idBackend=[int](Get-Content $f); $proceso=Get-CimInstance Win32_Process -Filter ('ProcessId='+$idBackend); if($proceso -and $proceso.CommandLine -like '*AleYLeo-Servidor-1.0.0.jar*') {Stop-Process -Id $idBackend} }"
echo El backend se detuvo. MySQL permanece disponible para consultar los datos.
pause
