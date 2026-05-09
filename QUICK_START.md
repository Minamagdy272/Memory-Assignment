# Quick Start Guide - Memory Allocation System

## 🚀 Get Started in 5 Minutes

### Prerequisites Check
```powershell
# Check Java version (must be 17+)
java -version

# Check if Maven is installed (optional)
mvn -version
```

### Option 1: Using Maven (Recommended - Easiest)

```bash
# Navigate to project directory
cd "D:\Operating system\project 2"

# Compile the project
mvn clean compile

# Run the application
mvn javafx:run
```

### Option 2: Using PowerShell Script

```powershell
# Navigate to project directory
cd "D:\Operating system\project 2"

# Build and run in one command
.\build.ps1 -run

# Or just build
.\build.ps1

# Then run separately
.\run.bat
```

### Option 3: Manual Compilation (No Build Tools)

```bash
# Create output directory
mkdir bin

# Compile all Java files
javac -d bin -sourcepath src/main/java src/main/java/com/mmu/**/*.java

# Run the application
java -cp bin com.mmu.ui.MainWindow
```

---

## 📖 First Time Usage

### Step 1: Initialize Memory
1. The application opens with a blank canvas
2. In the left panel under "Memory Setup":
   - Enter **Total Memory**: `1000` (example)
   - Click **"Add Holes"** button

3. In the dialog that appears:
   - Add first hole: Start=`100`, Size=`200`
   - Add second hole: Start=`400`, Size=`150`
   - Add third hole: Start=`700`, Size=`150`
   - Click **OK**

4. You should see the memory map update on canvas with light gray blocks

### Step 2: Create and Allocate a Process
1. In the left panel under "Allocate Process":
   - Click **"Add Process"** button

2. In the dialog:
   - **Process ID**: Enter `P1`
   - **Add segments** (click rows):
     - Code: `50`
     - Data: `200`
     - Stack: `100`
   - Click **OK**

3. The system allocates automatically:
   - Status bar shows: "✓ Process P1 allocated successfully (Best-Fit)"
   - Canvas displays colored blocks for P1's segments
   - Right panel shows segment table with base addresses and limits

### Step 3: Try Different Allocation Strategy
1. Under "Allocation Strategy", select:
   - Try **First-Fit** (default is Best-Fit)
   - Status bar confirms change

2. Add another process (e.g., P2) to see different allocation behavior

### Step 4: Deallocate and Watch Coalescing
1. In "Deallocate Process" section:
   - Select **P1** from dropdown
   - Click **"Deallocate"**

2. Status bar shows: "✓ Process P1 deallocated — 2 hole(s) merged"
3. Canvas redraws with merged holes

---

## 🎯 Full Example Scenario

### Complete Walkthrough

**Setup Phase:**
```
Total Memory: 1000
Holes:
  - Start: 100, Size: 500
  - Start: 650, Size: 200
  - Start: 900, Size: 50
```

**Allocation Phase (Best-Fit):**
```
Process P1:
  - Code: 50 (allocated to 650-hole, best-fit for smallest fit)
  - Data: 150 (allocated to 900-hole, can't fit, rolls back!)
  
RESULT: P1 allocation FAILS due to Data segment needing 150 but largest remaining hole is 150.
Actually, let's allocate smaller process:

Process P1:
  - Code: 50
  - Data: 100
  - Stack: 75
  
All fit! Allocated successfully.

Memory state after P1:
  - [100-124] P1:Code
  - [125-224] P1:Data
  - [225-299] P1:Stack
  - [300-649] Hole
  - [650-249] Hole
  - [900-49] Hole
```

**Deallocation Phase:**
```
Deallocate P1:
  - Create holes from segments: [50, 100, 75]
  - Coalesce adjacent holes...
  1. Check [100-124] + [125-224] adjacent? YES → merge to [100-224]
  2. Check [100-224] + [225-299] adjacent? YES → merge to [100-299]
  3. Check [100-299] + [300-649] adjacent? YES → merge to [100-649]
  
Result: 3 holes merged into 2 holes total
```

---

## 💡 Tips & Tricks

### Memory Setup Tips
- Start simple: Use 3-4 holes initially
- Hole sizes: Mix small (50-100) and medium (200-300) for interesting fragmentation
- Leave OS block at start (automatically handled)

### Process Creation Tips
- Segment sizes matter: Use variety (small, medium, large)
- Good test case: Processes with 2-4 segments each
- Try this pattern:
  - P1: Code(50), Data(100)
  - P2: Code(40), Data(80), Stack(50)
  - P3: Data(200)

### Strategy Comparison Tips
- **First-Fit**: Quick, simple, may fragment more over time
- **Best-Fit**: Takes longer, packs memory tighter, reduces external fragmentation
- On same setup, you'll notice different free hole patterns

### Debugging Tips
- Check Status Bar for error messages (bottom)
- Red text = error, Green text = success
- Segment Table shows exact addresses and sizes
- Memory Map updates real-time - watch allocations happen

---

## 🧪 Test Scenarios

### Scenario 1: Successful Allocation
**Input**: 
- Memory: 1000
- Holes: (100,300), (500,300)
- P1: Code(50), Data(100)

**Expected**: P1 allocates, shows colored blocks

### Scenario 2: Failed Allocation with Rollback
**Input**:
- Memory: 1000
- Holes: (100,50), (200,75)
- P1: Code(100), Data(50)

**Expected**: Error message, memory unchanged

### Scenario 3: Hole Coalescing
**Input**:
- Memory: 1000
- Holes: (100,100), (300,100), (500,100)
- Allocate 3 processes (each 100-unit segments)
- Deallocate all

**Expected**: 
- Before coalesce: 3 separate holes
- After coalesce: 1 merged hole of 300 units

### Scenario 4: Strategy Comparison
**Input**: Same setup, run with First-Fit, then Best-Fit
**Compare**: Different hole fragmentation patterns

---

## ⚙️ Configuration

### Setting JavaFX Path (if needed)
```powershell
# Windows PowerShell
$env:JAVAFX_HOME = "C:\path\to\javafx-sdk-17"

# Windows CMD
set JAVAFX_HOME=C:\path\to\javafx-sdk-17
```

### Custom VM Options
```bash
# Run with more heap memory
java -Xmx1g -cp bin com.mmu.ui.MainWindow

# Run with debug output
java -verbose:class -cp bin com.mmu.ui.MainWindow
```

---

## 🔍 Verifying Installation

### Step 1: Check Java
```bash
java -version
# Output should show Java 17 or later
```

### Step 2: Build Test
```bash
mvn clean compile
# Should see "BUILD SUCCESS"
```

### Step 3: Run Test
```bash
mvn test
# Should see "Tests run: X"
```

### Step 4: Launch
```bash
mvn javafx:run
# Application window should appear
```

---

## 📚 Documentation Files

| File | Purpose |
|------|---------|
| `README.md` | Complete project overview and usage |
| `IMPLEMENTATION_GUIDE.md` | Architecture, design patterns, algorithms |
| `memory_allocation_system_design.md` | Detailed system design specification |
| `memory_allocation_diagrams.md` | UML and sequence diagrams |
| `QUICK_START.md` | This file - get started quickly |

---

## ❓ FAQ

**Q: Application window won't appear**
A: Check JAVAFX_HOME is set. Verify Java 17+. Check build.ps1 output for errors.

**Q: "No holes found" error**
A: Must add holes before allocating processes. Click "Add Holes" in Memory Setup first.

**Q: How do I reset the system?
A: Close and reopen the application. System resets automatically on startup.

**Q: Can I save/load memory states?**
A: Not in current version. Code is ready for extension - see IMPLEMENTATION_GUIDE.md

**Q: Why does allocation sometimes fail?**
A: Not enough contiguous space for all process segments. Try deallocating other processes first.

**Q: What's the maximum memory size?**
A: Limited by Java Integer (2^31 - 1). Practically, test with 1000-100,000 units.

---

## 🐛 Troubleshooting

| Problem | Solution |
|---------|----------|
| "javac: command not found" | Install Java JDK 17+ |
| "mvn: command not found" | Install Maven or use PowerShell script |
| Application crashes | Check Java version: `java -version` |
| Memory canvas blank | Initialize memory using "Add Holes" button |
| Buttons don't work | Verify MemoryController initialized |
| Tests fail | Ensure JUnit 4 is installed |

---

## 🚀 Next Steps

1. **Try all examples** in test scenarios
2. **Read IMPLEMENTATION_GUIDE.md** to understand architecture
3. **Look at source code** in `src/main/java`
4. **Run unit tests** with `mvn test`
5. **Modify code** to add features (see Extensibility in IMPLEMENTATION_GUIDE.md)

---

## 📞 Support

- Check status bar messages for operation results
- Review `README.md` for detailed usage information
- Study `IMPLEMENTATION_GUIDE.md` for technical details
- Examine source code with inline comments

---

**Document Version**: 1.0  
**Last Updated**: May 9, 2026  
**Tested On**: Java 25, Windows 11  

