# PowerShell build script for Memory Allocation System

param(
    [switch]$test,
    [switch]$run,
    [switch]$clean,
    [string]$javafxPath = ""
)

$projectRoot = Get-Location
$srcPath = "$projectRoot\src\main\java"
$testPath = "$projectRoot\src\test\java"
$binPath = "$projectRoot\bin"
$distPath = "$projectRoot\dist"
$testBinPath = "$projectRoot\test-bin"

# Ensure directories exist
if (-not (Test-Path $binPath)) {
    New-Item -ItemType Directory -Path $binPath | Out-Null
}
if (-not (Test-Path $distPath)) {
    New-Item -ItemType Directory -Path $distPath | Out-Null
}
if (-not (Test-Path $testBinPath)) {
    New-Item -ItemType Directory -Path $testBinPath | Out-Null
}

# Clean
if ($clean) {
    Write-Host "Cleaning build artifacts..." -ForegroundColor Yellow
    Remove-Item -Path $binPath -Recurse -Force -ErrorAction SilentlyContinue
    Remove-Item -Path $testBinPath -Recurse -Force -ErrorAction SilentlyContinue
    Remove-Item -Path $distPath -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host "Clean complete." -ForegroundColor Green
    exit
}

# Determine JavaFX path
if ([string]::IsNullOrEmpty($javafxPath)) {
    $javafxPath = $env:JAVAFX_HOME
}

# Compile main source
Write-Host "Compiling main source files..." -ForegroundColor Yellow

$javaFiles = @(Get-ChildItem -Path $srcPath -Filter "*.java" -Recurse | ForEach-Object { $_.FullName })

if ($javaFiles.Count -eq 0) {
    Write-Host "No Java files found!" -ForegroundColor Red
    exit 1
}

if ([string]::IsNullOrEmpty($javafxPath)) {
    javac -d $binPath -sourcepath $srcPath @javaFiles 2>&1
} else {
    javac -d $binPath `
        -sourcepath $srcPath `
        --module-path "$javafxPath\lib" `
        --add-modules javafx.controls,javafx.graphics,javafx.fxml `
        @javaFiles 2>&1
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "Main compilation successful!" -ForegroundColor Green

# Compile tests if requested
if ($test) {
    Write-Host "Compiling test files..." -ForegroundColor Yellow

    $testFiles = @(Get-ChildItem -Path $testPath -Filter "*.java" -Recurse | ForEach-Object { $_.FullName })

    if ($testFiles.Count -gt 0) {
        javac -d $testBinPath `
            -cp "$binPath;$env:JUNIT_HOME\junit.jar;$env:JUNIT_HOME\hamcrest.jar" `
            -sourcepath $testPath `
            @testFiles 2>&1

        if ($LASTEXITCODE -ne 0) {
            Write-Host "Test compilation failed!" -ForegroundColor Red
            exit 1
        }

        Write-Host "Test compilation successful!" -ForegroundColor Green

        # Run tests
        Write-Host "Running tests..." -ForegroundColor Yellow
        java -cp "$binPath;$testBinPath;$env:JUNIT_HOME\junit.jar;$env:JUNIT_HOME\hamcrest.jar" `
            org.junit.runner.JUnitCore `
            com.mmu.manager.MemoryManagerTest `
            com.mmu.strategy.AllocationStrategyTest `
            com.mmu.model.ModelTest 2>&1

        Write-Host "Tests completed!" -ForegroundColor Green
    }
}

# Create JAR manifest
Write-Host "Creating manifest..." -ForegroundColor Yellow
@"
Manifest-Version: 1.0
Main-Class: com.mmu.ui.MainWindow
Class-Path: .
"@ | Out-File -FilePath "$binPath\MANIFEST.MF" -Encoding ASCII

# Create JAR
Write-Host "Creating JAR file..." -ForegroundColor Yellow
jar cfm "$distPath\memory-allocation-system.jar" "$binPath\MANIFEST.MF" -C $binPath .

if ($LASTEXITCODE -ne 0) {
    Write-Host "JAR creation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "Build successful!" -ForegroundColor Green
Write-Host "JAR file created: $distPath\memory-allocation-system.jar" -ForegroundColor Cyan

# Run if requested
if ($run) {
    Write-Host "`nStarting application..." -ForegroundColor Yellow
    if ([string]::IsNullOrEmpty($javafxPath)) {
        java -cp $binPath com.mmu.ui.MainWindow
    } else {
        java -cp $binPath `
            --module-path "$javafxPath\lib" `
            --add-modules javafx.controls,javafx.graphics,javafx.fxml `
            com.mmu.ui.MainWindow
    }
}

