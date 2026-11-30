@echo off
setlocal
set "APP_HOME=%~dp0.."
if defined JAVA_HOME (
  set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
  set "JAVA_EXE=java.exe"
)
"%JAVA_EXE%" -version >nul 2>&1
if errorlevel 1 (
  echo ERRO: Java nao encontrado. Instale JDK 17 e configure JAVA_HOME.
  exit /b 1
)
"%JAVA_EXE%" -cp "%APP_HOME%\lib\*" %LWJGL3_OPTS% missaomarte.lwjgl3.Lwjgl3Launcher
exit /b %ERRORLEVEL%
