# Build & Compilation Guide

## Complete Build Instructions

### Prerequisites Verification

Before building, verify all prerequisites are installed:

```powershell
# Check Java version (must be 17+)
java -version

# Expected output similar to:
# java version "25" 2025-09-16 LTS
# Java(TM) SE Runtime Environment (build 25+37-LTS-3491)

# Optional: Check Maven (needed for Maven build option)
mvn -version

# Optional: Check for JavaFX
dir $env:JAVAFX_HOME\lib  # If JAVAFX_HOME is set
```

## Build Option 1: Maven (Recommended)

### Requirements
- Maven 3.6.0 or later
- Java 17 or later
- JavaFX 17+ (bundled in POM)

### Build Steps

```bash
# Navigate to project
cd "D:\Operating system\project 2"

# Clean previous builds
mvn clean

# Compile source code
mvn compile

# Run tests
mvn test

# Package as JAR
mvn package

# Run application
mvn javafx:run
```

### Maven Command Reference

| Command | Purpose |
|---------|---------|
| `mvn clean` | Remove previous build artifacts |
| `mvn compile` | Compile source code only |
| `mvn test` | Run all unit tests |
| `mvn package` | Create JAR file |
| `mvn javafx:run` | Compile and run application |
| `mvn site` | Generate project documentation |
| `mvn clean javafx:run` | Clean, compile, and run |

### Expected Output (Successful Compile)
```
[INFO] Building Memory Allocation System - JavaFX GUI 1.0.0
[INFO] -------------------------------------------------------
[INFO] ...
[INFO] BUILD SUCCESS
[INFO] -------------------------------------------------------
```

## Build Option 2: PowerShell Script

### Requirements
- PowerShell 5.0 or later
- Java 17 or later
- javac (Java compiler)

### Build Steps

```powershell
# Navigate to project
cd "D:\Operating system\project 2"

# Simple compile
.\build.ps1

# Clean and compile
.\build.ps1 -clean
.\build.ps1

# Compile and run tests
.\build.ps1 -test

# Compile and launch application
.\build.ps1 -run
```

### PowerShell Script Options

| Switch | Purpose |
|--------|---------|
| (none) | Clean, compile, create JAR |
| `-clean` | Remove all build artifacts and exit |
| `-test` | Compile and run unit tests |
| `-run` | Compile and launch application |
| `-javafxPath "C:\path"` | Specify JavaFX location |

### Setting JAVAFX_HOME for Scripts
```powershell
# Temporary (current session only)
$env:JAVAFX_HOME = "C:\path\to\javafx-sdk-17"

# Permanent (add to profile)
Add-Content $profile "`$env:JAVAFX_HOME = 'C:\path\to\javafx-sdk-17'"
```

## Build Option 3: Batch Script

### Requirements
- Windows Command Prompt or PowerShell
- Java 17 or later
- javac (Java compiler)

### Build Steps

```cmd
# Navigate to project
cd "D:\Operating system\project 2"

# Run build script
build.bat

# Then run application
run.bat
```

### Batch Build Process
1. Creates `bin/` directory
2. Compiles all Java files from `src/main/java`
3. Creates manifest file
4. Packages into JAR: `dist/memory-allocation-system.jar`

## Build Option 4: Manual Compilation

### Requirements (Minimal)
- Java 17+ (javac compiler)
- No external build tools needed

### Step-by-Step Manual Compilation

```bash
# Step 1: Create output directory
mkdir bin
mkdir dist

# Step 2: Collect all source files
# Can use PowerShell or manually list files

# Step 3: Compile all Java files
javac -d bin \
    -sourcepath src/main/java \
    src/main/java/com/mmu/model/*.java \
    src/main/java/com/mmu/strategy/*.java \
    src/main/java/com/mmu/manager/*.java \
    src/main/java/com/mmu/controller/*.java \
    src/main/java/com/mmu/ui/*.java

# Step 4: Verify successful compilation
dir bin\com\mmu  # Should show subdirectories with .class files

# Step 5: Create MANIFEST.MF
# Create file: bin/MANIFEST.MF with content:
#   Manifest-Version: 1.0
#   Main-Class: com.mmu.ui.MainWindow
#   Class-Path: .

# Step 6: Create JAR (optional)
jar cfm dist/memory-allocation-system.jar bin/MANIFEST.MF -C bin .
```

### PowerShell Version (No Dependencies)

```powershell
# One-liner to find and compile all Java files
$javaFiles = @(Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | 
              ForEach-Object { $_.FullName })

javac -d bin -sourcepath "src/main/java" $javaFiles

# Verify
Get-ChildItem -Path "bin\com\mmu" -Recurse -Filter "*.class" | Measure-Object
```

## Running the Application

### After Maven Build
```bash
mvn javafx:run
# OR
java -jar dist/memory-allocation-system.jar
```

### After PowerShell Build
```powershell
.\build.ps1 -run
# OR manually
java -cp bin `
    --module-path "$env:JAVAFX_HOME\lib" `
    --add-modules javafx.controls,javafx.graphics,javafx.fxml `
    com.mmu.ui.MainWindow
```

### After Batch Build
```cmd
run.bat
# OR manually
java -cp bin com.mmu.ui.MainWindow
```

### Manual Run (Compiled Classes)
```bash
java -cp bin com.mmu.ui.MainWindow
```

### Run from JAR
```bash
java -jar dist/memory-allocation-system.jar
```

## Troubleshooting Build Issues

### Issue: "javac: command not found"
**Cause**: Java compiler not in PATH
**Solution**:
```powershell
# Find Java installation
Get-Command java
# Add to PATH if needed
$env:Path += ";C:\Program Files\Java\jdk-25\bin"
```

### Issue: "Maven is not installed"
**Cause**: Maven not installed or not in PATH
**Solution**: 
- Install Maven or use PowerShell script instead
- Or use manual compilation

### Issue: "JavaFX not found"
**Cause**: JAVAFX_HOME not set
**Solution**:
```powershell
# Set environment variable
$env:JAVAFX_HOME = "C:\path\to\javafx-sdk-17"

# Verify
echo $env:JAVAFX_HOME
```

### Issue: "Symbol not found: class com.mmu.model.Segment"
**Cause**: Wrong sourcepath or incomplete file list
**Solution**: Ensure all source files are compiled:
```powershell
# Verify all files exist
Get-ChildItem -Path "src\main\java\com\mmu" -Filter "*.java" -Recurse | 
Measure-Object

# Should show 17 files
```

### Issue: Build succeeds but JAR is empty
**Cause**: Compiled classes not in correct location
**Solution**:
```bash
# Verify bin directory contents
dir bin\com\mmu
# Should show model, strategy, manager, controller, ui subdirectories

# If empty, delete and recompile
rmdir bin /s
# Then rebuild
```

### Issue: "Main class not found: com.mmu.ui.MainWindow"
**Cause**: Incorrect main class or missing class path
**Solution**:
```bash
# Verify main class compiles
javac -d bin -sourcepath src/main/java src/main/java/com/mmu/ui/MainWindow.java

# Verify class exists
dir bin\com\mmu\ui\MainWindow.class

# Run with explicit classpath
java -cp bin com.mmu.ui.MainWindow
```

## Build Verification

### Successful Build Checklist
- [ ] No compilation errors
- [ ] All files compiled to `bin/`
- [ ] Can list `bin/com/mmu/` subdirectories
- [ ] MANIFEST.MF created (if making JAR)
- [ ] JAR file created in `dist/`

### Successful Compile Indicators
```
✓ No error messages
✓ bin/com/mmu/ directory exists
✓ Contains model/, strategy/, manager/, controller/, ui/ subdirectories
✓ Each subdirectory contains .class files
✓ dist/memory-allocation-system.jar created (200-300 KB)
```

### Test Compilation
```bash
# Compile tests
javac -d test-bin \
    -cp "bin;lib/junit-4.13.2.jar;lib/hamcrest-core-1.3.jar" \
    -sourcepath src/test/java \
    src/test/java/com/mmu/**/*.java

# Run tests
java -cp "bin;test-bin;lib/junit-4.13.2.jar" \
    org.junit.runner.JUnitCore \
    com.mmu.manager.MemoryManagerTest \
    com.mmu.strategy.AllocationStrategyTest \
    com.mmu.model.ModelTest
```

## Clean Build

### Clean Previous Artifacts
```bash
# Using Maven
mvn clean

# Using PowerShell
.\build.ps1 -clean

# Manual
rmdir bin /s /q
rmdir test-bin /s /q
rmdir dist /s /q
```

### Complete Fresh Build

```bash
# Option 1: Maven
mvn clean compile

# Option 2: PowerShell
.\build.ps1 -clean
.\build.ps1

# Option 3: Manual
rmdir bin /s /q
mkdir bin
javac -d bin -sourcepath src/main/java src/main/java/com/mmu/**/*.java
```

## Performance Optimization

### Faster Builds

```bash
# Use incremental compilation (don't clean every time)
javac -d bin -sourcepath src/main/java src/main/java/com/mmu/**/*.java

# For Maven, skip tests during development
mvn compile -DskipTests

# Or skip everything except compile
mvn compile -o  # -o for offline mode if deps cached
```

### Parallel Compilation
```bash
# Maven parallel threads
mvn -T 1C compile  # Use 1 thread per core
# or
mvn -T 4 compile   # Use 4 threads

# PowerShell uses single thread (default)
```

## Build Configuration

### Custom JVM Options
```bash
# More memory for faster compilation
java -Xmx1g -cp bin com.mmu.ui.MainWindow

# Enable verbose output
java -verbose:class -cp bin com.mmu.ui.MainWindow

# Debug mode
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 \
    -cp bin com.mmu.ui.MainWindow
```

### Maven Properties
```bash
# Skip tests
mvn clean compile -DskipTests

# Offline mode
mvn clean compile -o

# Increase memory
export MAVEN_OPTS=-Xmx1024m
mvn clean compile

# Verbose output
mvn clean compile -X
```

## Build Output Analysis

### Successful Build Artifacts
```
bin/
├── com/mmu/
│   ├── model/          (5 .class files)
│   ├── strategy/       (3 .class files)
│   ├── manager/        (1 .class file)
│   ├── controller/     (1 .class file)
│   ├── ui/             (7 .class files)
│   └── MANIFEST.MF
└── (17 total .class files)

dist/
└── memory-allocation-system.jar  (~300-500 KB)
```

### Build Statistics
```
Compile Time:        2-5 seconds
Artifact Size:       ~50 KB (classes)
JAR Size:           ~300-500 KB (with dependencies)
Memory Usage:       200-300 MB
```

---

## Build Scripts Content Reference

### build.bat (for documentation)
```batch
@echo off
REM Build script for Memory Allocation System
REM Usage: build.bat

set JAVAC=javac
REM Compiles all .java files to bin/
REM Creates JAR in dist/
```

### build.ps1 (for documentation)
```powershell
# PowerShell build script
# Usage: .\build.ps1 [-clean] [-test] [-run]

param(
    [switch]$test,
    [switch]$run,
    [switch]$clean
)

# Cleans, compiles, creates JAR
# Supports unit testing and immediate execution
```

### run.bat (for documentation)
```batch
@echo off
REM Run compiled application
REM Requires bin/ directory with compiled classes

java -cp bin com.mmu.ui.MainWindow
```

---

**Document Version**: 1.0  
**Last Updated**: May 9, 2026  
**Tested With**: Java 25, Maven 3.8.1, Windows 11  

