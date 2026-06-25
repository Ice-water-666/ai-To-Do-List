@REM Maven Wrapper for Windows
@REM Run from project root: .\mvnw.cmd spring-boot:run

@echo off
@setlocal

set ERROR_CODE=0

if not exist "%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9-bin" (
    echo [INFO] Downloading Maven 3.9.9 ...
    if not exist "%USERPROFILE%\.m2\wrapper\dists" mkdir "%USERPROFILE%\.m2\wrapper\dists"
    powershell -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip' -OutFile '%TEMP%\maven.zip'; Expand-Archive -Path '%TEMP%\maven.zip' -DestinationPath '%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9-bin' -Force"
)

set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9-bin\apache-maven-3.9.9
set MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd

if not exist "%MAVEN_CMD%" (
    echo [ERROR] Maven not found at %MAVEN_CMD%
    exit /b 1
)

"%MAVEN_CMD%" %*
set ERROR_CODE=%ERRORLEVEL%

endlocal & set ERROR_CODE=%ERROR_CODE%
exit /B %ERROR_CODE%
