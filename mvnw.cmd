@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF)
@REM Maven Wrapper script for Windows
@REM ----------------------------------------------------------------------------

@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set MVN_HOME=

@REM Check if Maven was already downloaded by the wrapper
for /f "delims=" %%i in ('dir /b /s "%USERPROFILE%\.m2\wrapper\dists\apache-maven-*\bin\mvn.cmd" 2^>NUL') do set MVN_CMD=%%i

if defined MVN_CMD (
    "%MVN_CMD%" %*
) else (
    @REM Use wrapper JAR to download Maven first
    java -cp %WRAPPER_JAR% org.apache.maven.wrapper.MavenWrapperMain %*
)
