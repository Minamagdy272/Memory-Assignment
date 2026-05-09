# Memory Allocation System - Build & Run Guide

## System Overview
This is a **Segmentation-based Memory Management Unit (MMU) Simulator** with a JavaFX GUI. It implements:
- Dynamic memory allocation with segmentation
- First-Fit and Best-Fit allocation strategies
- Automatic hole coalescing on deallocation
- Real-time visual memory map
- Interactive segment table display

## Prerequisites
- **Java 17 or later** (tested with Java 25)
- **JavaFX 17+** (if not bundled with your JDK)

## Project Structure
```
project 2/
├── pom.xml                          # Maven configuration (optional)
├── build.bat                        # Windows build script
├── README.md                        # This file
├── src/main/java/com/mmu/
│   ├── model/                       # Domain models
│   │   ├── Segment.java
│   │   ├── Hole.java
│   │   ├── Process.java
│   │   ├── SegmentTable.java
│   │   └── MemoryBlock.java
│   ├── strategy/                    # Allocation strategies
│   │   ├── AllocationStrategy.java  # Interface
│   │   ├── FirstFitStrategy.java
│   │   └── BestFitStrategy.java
│   ├── manager/                     # Core memory manager
│   │   └── MemoryManager.java       # Singleton
│   ├── controller/                  # MVC Controller
│   │   └── MemoryController.java
│   └── ui/                          # JavaFX GUI
│       ├── MainWindow.java          # Application entry
│       ├── MemoryMapCanvas.java     # Visual memory map
│       ├── ControlPanel.java        # Control buttons
│       ├── ProcessFormDialog.java   # Process input form
│       ├── HoleFormDialog.java      # Hole input form
│       ├── SegmentTablePanel.java   # Segment table view
│       └── StatusBar.java           # Status messages
├── bin/                             # Compiled classes
└── dist/                            # JAR artifact
```

## Compilation Methods

### Method 1: Using Maven (Recommended)
```bash
mvn clean compile
mvn javafx:run
```

### Method 2: Using Windows Batch Script
```cmd
cd "D:\Operating system\project 2"
build.bat
```

### Method 3: Manual Javac Compilation
```bash
# Create output directory
mkdir bin

# Compile all Java files
javac -d bin ^
    -sourcepath src/main/java ^
    --module-path "%JAVAFX_HOME%\lib" ^
    --add-modules javafx.controls,javafx.graphics,javafx.fxml ^
    src/main/java/com/mmu/**/*.java

# Run the application
java -cp bin ^
    --module-path "%JAVAFX_HOME%\lib" ^
    --add-modules javafx.controls,javafx.graphics,javafx.fxml ^
    com.mmu.ui.MainWindow
```

## Running the Application

### From JAR (after successful build)
```bash
java --module-path "%JAVAFX_HOME%\lib" ^
    --add-modules javafx.controls,javafx.graphics,javafx.fxml ^
    -jar dist/memory-allocation-system.jar
```

### From Compiled Classes
```bash
java -cp bin ^
    --module-path "%JAVAFX_HOME%\lib" ^
    --add-modules javafx.controls,javafx.graphics,javafx.fxml ^
    com.mmu.ui.MainWindow
```

## Usage Guide

### Step 1: Initialize Memory
1. Enter total memory size in the "Memory Setup" section (e.g., 1000)
2. Click "Add Holes" button
3. Enter starting address and size for each free hole
4. Click OK

Example holes:
- Start: 100, Size: 200
- Start: 400, Size: 150
- Start: 700, Size: 150

### Step 2: Create a Process
1. Click "Add Process" button
2. Enter Process ID (e.g., P1, P2)
3. Add segments with names and sizes:
   - Code: 50
   - Data: 200
   - Stack: 100
4. Click OK

### Step 3: Choose Allocation Strategy
Select one of the radio buttons:
- **First-Fit**: Allocates to the first hole that fits
- **Best-Fit**: Allocates to the smallest hole that fits (default)

### Step 4: Allocate Process
Process is automatically allocated after clicking OK in the form. The system will:
- Find suitable holes for each segment
- Show success/error in the status bar
- Update the memory map visualization
- Display segment table if successful

### Step 5: Monitor Memory
- **Memory Map Canvas** (center): Shows colored blocks for allocated segments and gray blocks for free holes
- **Segment Table Panel** (right): Shows segment details (name, base address, limit) for selected process
- **Status Bar** (bottom): Displays operation results

### Step 6: Deallocate Process
1. Select process ID from the dropdown in "Deallocate Process" section
2. Click "Deallocate" button
3. The system will free all segments and automatically coalesce adjacent holes

## Design Patterns Used

| Pattern | Purpose |
|---------|---------|
| **Strategy** | Switch allocation algorithms at runtime |
| **Singleton** | Ensure single MemoryManager instance |
| **Composite** | Model process as collection of segments |
| **Observer** | GUI refreshes after state changes |
| **MVC** | Separation of model, view, and controller |

## Key Components

### MemoryManager (Singleton)
- Maintains free holes list
- Maintains allocated segments per process
- Executes allocation strategy
- Handles deallocation and coalescing
- Generates memory layout for visualization

### AllocationStrategy
- **FirstFitStrategy**: O(n) - scans holes sequentially
- **BestFitStrategy**: O(n) - finds smallest fitting hole

### UI Components
- **MemoryMapCanvas**: Draws colored memory blocks proportionally
- **SegmentTablePanel**: TableView with segment information
- **ControlPanel**: Buttons, radio buttons, combo boxes for user interaction
- **ProcessFormDialog**: Dynamic form for process segment entry
- **HoleFormDialog**: Dynamic form for initial hole definition

## Technical Details

### Memory Allocation Algorithm
1. Validate process has at least one segment
2. For each segment in process:
   - Use selected strategy to find suitable hole
   - If no hole found: rollback all previous allocations
   - If found: assign baseAddress, shrink/remove hole
3. Add process to allocated table
4. Return success/failure status

### Hole Coalescing
1. Sort holes by start address
2. Iterate through holes
3. Merge adjacent holes: if `hole[i].end == hole[i+1].start`
4. Continue until all holes checked

### Segmentation Protection
- Each segment has a base address and limit
- Logical access offset must satisfy: `offset < limit`
- Violation triggers segmentation fault error

## Error Handling

| Error | Response |
|-------|----------|
| Segment too large | Rollback allocation, show red error |
| Invalid process ID | Input validation in form |
| Empty segment name | Form validation prevents submission |
| No memory initialized | Instructions in status bar |
| PID not found on deallocation | Red error message |

## Performance Characteristics

| Operation | Time | Space |
|-----------|------|-------|
| First-Fit Allocation | O(n) | O(1) |
| Best-Fit Allocation | O(n) | O(1) |
| Deallocation | O(k) | O(k) |
| Coalescing | O(m log m) | O(1) |

Where n = number of holes, k = number of segments, m = holes after deallocation

## Troubleshooting

### JavaFX Not Found
Set JAVAFX_HOME environment variable:
```powershell
$env:JAVAFX_HOME = "C:\path\to\javafx-sdk-17"
```

### Compilation Errors
- Ensure Java 17+ is installed: `java -version`
- Verify all source files are in correct package directories
- Check that JavaFX modules are in classpath

### Runtime Issues
- If window won't appear: check JavaFX path configuration
- If buttons don't work: verify controller is properly initialized
- If memory doesn't display: ensure holes are initialized first

## Testing the System

### Test Case 1: Basic Allocation
1. Initialize: Total 1000, Holes: (100,200), (400,150), (700,150)
2. Create Process P1: Code(50), Data(100), Stack(75)
3. Allocate with Best-Fit
4. Expected: All segments fit, memory map shows colored blocks

### Test Case 2: Fragmentation Test
1. Allocate P1: Segment(200)
2. Allocate P2: Segment(200)
3. Deallocate P1
4. Expected: Two holes displayed, then merged into one

### Test Case 3: Rollback Test
1. Create Process P3: Segment(5000) - larger than available
2. Allocate with Best-Fit
3. Expected: Error message, memory unchanged

### Test Case 4: Best-Fit vs First-Fit
1. Same setup, compare memory utilization
2. Best-Fit should result in tighter packing

## Extending the System

To add more features:
1. **New allocation strategy**: Implement `AllocationStrategy` interface
2. **Memory statistics**: Add methods to `MemoryManager`
3. **Process prioritization**: Modify allocation logic
4. **Memory visualization options**: Extend `MemoryMapCanvas`

## References

- Design Document: `memory_allocation_system_design.md`
- UML/Diagrams: `memory_allocation_diagrams.md`
- Java Documentation: https://docs.oracle.com/en/java/
- JavaFX Documentation: https://openjfx.io/

## License

Academic project - Use for educational purposes.

---

**Last Updated**: May 9, 2026
**Version**: 1.0.0

