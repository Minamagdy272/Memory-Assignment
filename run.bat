@echo off
REM Simple run script for Memory Allocation System

REM Check if bin directory exists (compiled code)
if not exist "bin" (
    echo Error: bin directory not found. Please run build.bat first.
    exit /b 1
)

REM Get JavaFX path from environment or use default
if "%JAVAFX_HOME%"=="" (
    echo Warning: JAVAFX_HOME not set. Attempting to run without explicit module path.
    echo If application fails to start, set JAVAFX_HOME environment variable.
    java -cp bin com.mmu.ui.MainWindow
) else (
    java -cp bin ^
        --module-path "%JAVAFX_HOME%\lib" ^
        --add-modules javafx.controls,javafx.graphics,javafx.fxml ^
        com.mmu.ui.MainWindow
)

if errorlevel 1 (
    echo Application failed to start.
    exit /b 1
)

