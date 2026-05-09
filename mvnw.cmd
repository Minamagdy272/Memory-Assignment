@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF)
@REM Maven Wrapper script for Windows
@REM ----------------------------------------------------------------------------

@echo off
setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_PROPERTIES="%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"

@REM Execute Maven Wrapper
"%JAVA_HOME%\bin\java.exe" -jar %WRAPPER_JAR% %* 2>NUL
if %ERRORLEVEL% NEQ 0 (
    java -jar %WRAPPER_JAR% %*
)
