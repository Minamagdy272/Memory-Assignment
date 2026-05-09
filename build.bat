@echo off
REM Build script for Memory Allocation System

setlocal enabledelayedexpansion

REM Compile all Java files
echo Compiling Java source files...

set JAVAC=javac
set JAVA_FILES=
for /r "src\main\java" %%f in (*.java) do (
    set "JAVA_FILES=!JAVA_FILES! "%%f""
)

REM Create output directory
if not exist "bin" mkdir bin
if not exist "dist" mkdir dist

REM Compile
%JAVAC% -d bin ^
    -sourcepath src\main\java ^
    --module-path "%JAVAFX_HOME%\lib" ^
    --add-modules javafx.controls,javafx.graphics,javafx.fxml ^
    %JAVA_FILES%

if errorlevel 1 (
    echo Compilation failed!
    exit /b 1
)

echo Compilation successful!

REM Create manifest for JAR
(
    echo Manifest-Version: 1.0
    echo Main-Class: com.mmu.ui.MainWindow
    echo Class-Path: .
) > bin\MANIFEST.MF

REM Create JAR
echo Creating JAR file...
jar cfm "dist\memory-allocation-system.jar" bin\MANIFEST.MF -C bin .

if errorlevel 1 (
    echo JAR creation failed!
    exit /b 1
)

echo Build successful!
echo JAR file created: dist\memory-allocation-system.jar

