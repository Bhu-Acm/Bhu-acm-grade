@ECHO OFF
SETLOCAL

SET WRAPPER_DIR=%~dp0.mvn\wrapper
SET MAVEN_VERSION=3.9.9
SET MAVEN_HOME_DIR=%WRAPPER_DIR%\apache-maven-%MAVEN_VERSION%
SET MAVEN_ARCHIVE=%WRAPPER_DIR%\apache-maven-%MAVEN_VERSION%-bin.zip
SET MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip

IF NOT EXIST "%MAVEN_HOME_DIR%\bin\mvn.cmd" (
  powershell -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ErrorActionPreference='Stop';" ^
    "$wrapperDir = Join-Path '%~dp0' '.mvn\wrapper';" ^
    "New-Item -ItemType Directory -Force -Path $wrapperDir | Out-Null;" ^
    "$archive = Join-Path $wrapperDir 'apache-maven-%MAVEN_VERSION%-bin.zip';" ^
    "if (-not (Test-Path $archive)) { Invoke-WebRequest -UseBasicParsing -Uri '%MAVEN_URL%' -OutFile $archive; }" ^
    "Expand-Archive -Path $archive -DestinationPath $wrapperDir -Force;"
  IF ERRORLEVEL 1 EXIT /B 1
)

"%MAVEN_HOME_DIR%\bin\mvn.cmd" %*

