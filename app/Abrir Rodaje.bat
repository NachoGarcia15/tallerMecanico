@echo off
rem Abre Rodaje - Gestion de taller mecanico.
setlocal
cd /d "%~dp0"
if exist "Rodaje\Rodaje.exe" (
  start "" "Rodaje\Rodaje.exe"
  exit /b 0
)
if not exist "build\jar\Rodaje.jar" (
  echo Primera ejecucion: compilando la aplicacion...
  call compilar.bat /q
  if exist "Rodaje\Rodaje.exe" (
    start "" "Rodaje\Rodaje.exe"
    exit /b 0
  )
)
where javaw >nul 2>nul
if errorlevel 1 (
  echo No se ha encontrado Java. Instala Java 21 o superior: https://adoptium.net
  pause
  exit /b 1
)
start "" javaw -ea -Dfile.encoding=UTF-8 -jar "build\jar\Rodaje.jar"
