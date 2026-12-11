@echo off
cd /d "%~dp0"
if not exist "configuracion\conexion.bat" (
 echo Copia configuracion\conexion.ejemplo.bat como configuracion\conexion.bat y configura Java 21.
 pause
 exit /b 1
)
call configuracion\conexion.bat
if not exist "%JAVA_HOME%\bin\java.exe" (
 echo Revisa JAVA_HOME en configuracion\conexion.bat.
 pause
 exit /b 1
)
powershell -NoProfile -Command "if (-not (Test-NetConnection 127.0.0.1 -Port 3306 -InformationLevel Quiet -WarningAction SilentlyContinue)) { Write-Host 'Inicia el servicio MySQL84 antes de ejecutar el backend.'; exit 1 }"
if errorlevel 1 (
 pause
 exit /b 1
)
if not exist "entregables\AleYLeo-Servidor-1.0.0.jar" (
 pushd AleYLeoBackend
 call gradlew.bat bootJar --no-daemon
 if errorlevel 1 (
  popd
  pause
  exit /b 1
 )
 popd
 if not exist entregables mkdir entregables
 copy /y "AleYLeoBackend\build\libs\ale-y-leo-backend-1.0.0.jar" "entregables\AleYLeo-Servidor-1.0.0.jar" >nul
)
if not exist logs mkdir logs
powershell -NoProfile -Command "$ruta=Get-Location; if (-not (Test-NetConnection 127.0.0.1 -Port 8080 -InformationLevel Quiet -WarningAction SilentlyContinue)) { $p=Start-Process -FilePath ($env:JAVA_HOME+'/bin/java.exe') -ArgumentList @('-jar',([char]34+(Join-Path $ruta 'entregables/AleYLeo-Servidor-1.0.0.jar')+[char]34)) -WorkingDirectory (Join-Path $ruta 'AleYLeoBackend') -RedirectStandardOutput (Join-Path $ruta 'logs/backend.log') -RedirectStandardError (Join-Path $ruta 'logs/backend-error.log') -WindowStyle Hidden -PassThru; Set-Content (Join-Path $ruta 'logs/backend.pid') $p.Id }"
echo El backend esta iniciando con tu servicio MySQL.
echo Comprueba http://localhost:8080/api/salud
pause
