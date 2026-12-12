@echo off
rem ============================================================
rem  Rodaje - Gestion de taller mecanico: compila la aplicacion y
rem  genera Rodaje\Rodaje.exe (con su propio Java).
rem  Requiere un JDK 21 o superior (con jpackage para el .exe).
rem ============================================================
setlocal EnableExtensions
cd /d "%~dp0"

rem --- localizar el JDK -------------------------------------------------
set "JDK="
for /d %%D in ("%ProgramFiles%\Java\jdk-2*") do if exist "%%~D\bin\jpackage.exe" set "JDK=%%~D"
if not defined JDK if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK=%JAVA_HOME%"
if not defined JDK (
  for %%J in (javac.exe) do if not "%%~$PATH:J"=="" for %%P in ("%%~dp$PATH:J..") do set "JDK=%%~fP"
)
if not defined JDK (
  echo No se ha encontrado un JDK. Instala Java 21 o superior: https://adoptium.net
  pause
  exit /b 1
)
echo Usando JDK: %JDK%

rem --- compilar --------------------------------------------------------
if exist build rmdir /s /q build
mkdir build\clases build\jar build\herramientas
"%JDK%\bin\javac" -encoding UTF-8 --release 21 -nowarn -d build\clases src\tallermecanico\*.java src\taller\*.java src\taller\modelo\*.java src\taller\ui\*.java src\taller\ui\documento\*.java src\taller\ui\vistas\*.java
if errorlevel 1 goto error
"%JDK%\bin\jar" --create --file build\jar\Rodaje.jar --main-class taller.App -C build\clases .
if errorlevel 1 goto error
echo JAR generado: build\jar\Rodaje.jar

rem --- icono -----------------------------------------------------------
if not exist recursos mkdir recursos
"%JDK%\bin\javac" -encoding UTF-8 --release 21 -nowarn -cp build\clases -d build\herramientas herramientas\taller\herramientas\GenerarIcono.java
if errorlevel 1 goto error
"%JDK%\bin\java" -cp build\clases;build\herramientas taller.herramientas.GenerarIcono recursos\icono.ico
if errorlevel 1 goto error

rem --- ejecutable (.exe) ----------------------------------------------
if not exist "%JDK%\bin\jpackage.exe" (
  echo Este JDK no incluye jpackage: se usara el JAR con "Abrir Rodaje.bat".
  goto fin
)
if exist Rodaje rmdir /s /q Rodaje
"%JDK%\bin\jpackage" --type app-image --name Rodaje --app-version 1.0 ^
  --vendor "Modelado y Diseno del Software - UMA" ^
  --description "Rodaje - Gestion de taller mecanico" ^
  --input build\jar --main-jar Rodaje.jar --main-class taller.App ^
  --icon recursos\icono.ico --add-modules java.base,java.desktop,jdk.localedata ^
  --jlink-options "--strip-debug --no-header-files --no-man-pages --strip-native-commands" ^
  --java-options -ea --java-options -Dfile.encoding=UTF-8 --java-options -Dsun.java2d.uiScale.enabled=true ^
  --dest .
if errorlevel 1 goto error
echo.
echo Listo: Rodaje\Rodaje.exe

:fin
echo.
echo Compilacion terminada. Abre la aplicacion con "Abrir Rodaje.bat".
if not "%~1"=="/q" pause
exit /b 0

:error
echo.
echo *** Ha fallado la compilacion ***
if not "%~1"=="/q" pause
exit /b 1
