@echo off
set APP_HOME=%~dp0
set GRADLE_VERSION=8.9
set GRADLE_HOME=%USERPROFILE%\.gradle\wrapper\dists\gradle-%GRADLE_VERSION%-bin\manual\gradle-%GRADLE_VERSION%
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  echo Downloading Gradle %GRADLE_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip'; $z=Join-Path $env:TEMP 'play4u-gradle.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive -Force $z (Split-Path '%GRADLE_HOME%');"
)
call "%GRADLE_HOME%\bin\gradle.bat" -p "%APP_HOME%" %*
