# Memory Allocation System - Implementation Guide

## Architecture Overview

### System Layers

```
┌─────────────────────────────────────────────┐
│              UI Layer (JavaFX)              │
│  View components for user interaction        │
├─────────────────────────────────────────────┤
│          Controller Layer                    │
│  MemoryController - bridges UI and Manager   │
├─────────────────────────────────────────────┤
│          Manager Layer                       │
│  MemoryManager - core business logic         │
├─────────────────────────────────────────────┤
│          Strategy Layer                      │
│  Allocation algorithms (First-Fit/Best-Fit)  │
├─────────────────────────────────────────────┤
│          Model Layer                         │
│  Domain objects (Segment, Hole, Process)     │
└─────────────────────────────────────────────┘
```

## Core Concepts

### 1. Segmentation

The system uses **variable partitioning segmentation** where:
- Each process is divided into multiple logical **segments** (Code, Data, Stack, etc.)
- Each segment has:
  - **Base Address**: Physical starting location in memory
  - **Limit**: Size of the segment
  - Logical accesses must satisfy: `offset < limit`

### 2. Memory Organization

Memory is organized as:
- **OS Block**: Reserved at address 0 (typically 100 units)
- **Allocated Segments**: Owned by processes
- **Free Holes**: Unallocated space available for allocation

### 3. Allocation Strategies

#### First-Fit
```
algorithm FIRST_FIT(holes, segmentSize):
    for each hole in holes:
        if hole.size >= segmentSize:
            return hole
    return null
Time: O(n)
Space: O(1)
```

#### Best-Fit
```
algorithm BEST_FIT(holes, segmentSize):
    bestHole = null
    minSize = infinity
    for each hole in holes:
        if hole.size >= segmentSize AND hole.size < minSize:
            bestHole = hole
            minSize = hole.size
    return bestHole
Time: O(n)
Space: O(1)
```

### 4. Hole Coalescing

After deallocation, adjacent free holes are merged:
```
algorithm COALESCE(holes):
    sort holes by start address
    for i = 0 to holes.length - 2:
        if holes[i].end == holes[i+1].start:
            holes[i].size += holes[i+1].size
            remove holes[i+1]
            decrement i
Time: O(m log m) where m is number of holes
Space: O(1)
```

## Component Details

### Model Layer (com.mmu.model)

#### Segment
- **Purpose**: Represents logical segment of a process
- **Fields**:
  - `name`: Segment identifier (e.g., "Code")
  - `size`: Requested size
  - `baseAddress`: Physical start address (assigned during allocation)
  - `limit`: Segment size (same as requested size)
- **Methods**:
  - `validateOffset(int offset)`: Check if offset within bounds

#### Hole
- **Purpose**: Represents free memory block
- **Fields**:
  - `start`: Physical starting address
  - `size`: Available space
- **Derived Field**:
  - `end`: start + size (for coalescing)

#### Process
- **Purpose**: Container for related segments
- **Fields**:
  - `pid`: Process identifier
  - `segments`: List of segments
- **Methods**:
  - `getTotalSize()`: Sum of all segment sizes

#### SegmentTable
- **Purpose**: Display table of allocated segments
- **Contains**: List of SegmentEntry (name, baseAddress, limit)
- **Used By**: SegmentTablePanel for visualization

#### MemoryBlock (DTO)
- **Purpose**: Data transfer object for memory visualization
- **Fields**:
  - `start`, `end`: Address range
  - `label`: Display text
  - `type`: OS / ALLOCATED / HOLE
  - `pid`: Owner process (if allocated)

### Strategy Layer (com.mmu.strategy)

#### AllocationStrategy (Interface)
```java
public interface AllocationStrategy {
    Hole findHole(List<Hole> holes, int segmentSize);
    String getStrategyName();
}
```

#### FirstFitStrategy
- Scans holes in order
- Returns first hole that fits
- Good for: Simplicity, minimal fragmentation initially

#### BestFitStrategy
- Scans all holes
- Returns smallest hole that fits
- Good for: Minimizing external fragmentation

### Manager Layer (com.mmu.manager)

#### MemoryManager (Singleton)

**State Management**:
```java
private List<Hole> freeHoles;              // Free Partitions Table
private Map<String, List<Segment>> allocated; // Allocated Segments (PID → Segments)
private AllocationStrategy strategy;        // Current strategy
private int totalMemory;                    // Total memory available
private int osSize = 100;                   // OS reserved space
```

**Key Operations**:

1. **initialize(totalMemory, holes)**
   - Sets up memory system
   - Initializes hole list
   - Called once at startup

2. **allocate(process)**
   ```
   for each segment in process:
       find suitable hole using strategy
       if not found: rollback all previous allocations
       else: assign baseAddress, shrink hole
   add process to allocated table
   return success/failure
   ```
   - Time: O(p×n) where p = segments, n = holes
   - Atomic operation: all-or-nothing

3. **deallocate(pid)**
   ```
   retrieve all segments for pid
   convert each segment to hole
   add holes to free list
   remove pid from allocated table
   coalesce holes
   return number of holes merged
   ```
   - Time: O(n log n) due to coalescing

4. **coalesce()**
   - Sorts holes by address
   - Merges adjacent holes
   - Called after each deallocation
   - Time: O(m log m) where m = holes

5. **getMemoryLayout()**
   - Returns sorted list of MemoryBlock
   - Used by canvas for visualization
   - Combines OS block, allocated segments, holes

6. **getSegmentTable(pid)**
   - Returns SegmentTable for process
   - Maps segment names to (base, limit)
   - Used by segment table panel

### Controller Layer (com.mmu.controller)

#### MemoryController

**Responsibilities**:
- Bridges GUI events to MemoryManager
- Updates all UI components after state changes
- Handles error/success messaging

**Event Handlers**:
1. `onMemoryInitialize(totalMemory, holes)`
   - Initializes memory system
   - Refreshes UI

2. `onAllocate(process)`
   - Calls manager.allocate()
   - Updates status message
   - Refreshes canvas and tables

3. `onDeallocate(pid)`
   - Calls manager.deallocate()
   - Updates status and PID list
   - Refreshes UI

4. `onStrategyChange(strategy)`
   - Updates manager strategy
   - Shows confirmation message

**refreshUI()**
- Redraws memory canvas
- Updates segment table
- Refreshes PID dropdown

### UI Layer (com.mmu.ui)

#### MainWindow (extends Application)
- **Purpose**: Main application window
- **Layout**: BorderPane with menu, content, status
- **Responsibilities**:
  - Initializes all UI components
  - Creates controller
  - Shows/hides menu options
  - Handles window lifecycle

#### MemoryMapCanvas (extends Canvas)
- **Purpose**: Visual representation of memory
- **Implementation**:
  - Uses Canvas and GraphicsContext for drawing
  - Draws proportional colored blocks
  - Color-codes by process or block type
  - Each block shows label and size
  - Scales to fit total memory
- **Color Scheme**:
  - OS: Dark gray (#424242)
  - Allocated: Unique color per PID
  - Holes: Light gray (#e0e0e0)

#### ControlPanel (extends VBox)
- **Components**:
  1. Memory Setup Section
     - Total memory TextField
     - "Add Holes" button
  2. Strategy Section
     - RadioButtons: First-Fit / Best-Fit
  3. Allocation Section
     - "Add Process" button
  4. Deallocation Section
     - PID ComboBox
     - "Deallocate" button
- **Event Handling**: Connected to MemoryController

#### SegmentTablePanel (extends VBox)
- **Purpose**: Display segment table for selected process
- **TableView Columns**:
  - Segment Name
  - Base Address
  - Limit
- **Updates**: When process selected or reallocated

#### ProcessFormDialog (extends Dialog)
- **Purpose**: Dynamic form for entering process segments
- **Features**:
  - PID TextField
  - Dynamic segment rows (Name + Size)
  - Add/Remove segment buttons
  - Input validation
- **Validation**:
  - PID required and non-empty
  - At least one segment required
  - Sizes must be positive integers

#### HoleFormDialog (extends Dialog)
- **Purpose**: Dynamic form for entering initial holes
- **Features**:
  - Dynamic hole rows (Start + Size)
  - Add/Remove hole buttons
  - Input validation
- **Validation**:
  - Start address non-negative
  - Size positive
  - At least one hole required

#### StatusBar (extends Label)
- **Purpose**: Display operation results
- **Styling**:
  - Green for success
  - Red for error
  - Blue for info
- **Messages**:
  - Allocation: "✓ Process [PID] allocated successfully ([Strategy])"
  - Deallocation: "✓ Process [PID] deallocated — [N] hole(s) merged"
  - Errors: "❌ [Error message]"

## Workflow Examples

### Workflow 1: Allocate Process with Best-Fit

```
User: Click "Add Process"
  → ProcessFormDialog opens
  
User: Enter P1, segments: Code(50), Data(100), Stack(75)
  → Dialog validates input
  
User: Confirm
  → ProcessFormDialog returns Process(P1)
  → MemoryController.onAllocate(P1)
    → MemoryManager.setStrategy(BestFitStrategy)
    → MemoryManager.allocate(P1)
      → For Code(50):
        - BestFitStrategy.findHole() scans all holes
        - Returns smallest hole ≥ 50 (e.g., 100-size hole)
        - Assigns baseAddress = 100, limit = 50
        - Shrinks hole to 50-size
      → For Data(100):
        - Finds best hole for 100 units
        - Assigns baseAddress and shrinks hole
      → For Stack(75):
        - Finds and assigns as before
      → Adds P1→[segments] to allocated table
      → Returns true
    → StatusBar: "✓ Process P1 allocated successfully (Best-Fit)"
    → refreshUI():
      - MemoryMapCanvas draws new memory layout with colored blocks
      - SegmentTablePanel shows P1's segments
      - ControlPanel updates PID dropdown with "P1"
```

### Workflow 2: Deallocate and Coalesce

```
User: Select P1 from dropdown, click "Deallocate"
  → MemoryController.onDeallocate("P1")
    → MemoryManager.deallocate("P1")
      → Retrieve P1's segments: [Code, Data, Stack]
      → Create holes from each:
        - Hole(100, 50) from Code
        - Hole(200, 100) from Data
        - Hole(400, 75) from Stack
      → Add holes to freeHoles
      → Remove P1 from allocated
      → coalesce():
        - Sort: [Hole(100,50), Hole(200,100), Hole(400,75)]
        - Check 100+50=150 vs 200? Yes! Merge: Hole(100,150)
        - Check 100+150=250 vs 400? No
        - Result: [Hole(100,150), Hole(400,75)]
        - Return 1 (one merge)
    → StatusBar: "✓ Process P1 deallocated — 1 hole(s) merged"
    → refreshUI():
      - Canvas redraws with merged hole
      - Table clears
      - Dropdown updates to remove P1
```

## Design Patterns Applied

### 1. Strategy Pattern
**Location**: `com.mmu.strategy` package
**Purpose**: Swap allocation algorithms at runtime
**Implementation**:
- Interface: `AllocationStrategy`
- Concrete: `FirstFitStrategy`, `BestFitStrategy`
- Client: `MemoryManager` uses `strategy.findHole()`

### 2. Singleton Pattern
**Location**: `MemoryManager`
**Purpose**: Single source of truth for memory state
**Implementation**: Private constructor, static `getInstance()`

### 3. MVC Pattern
**Layers**:
- Model: `MemoryManager` + Domain models
- View: UI components (`MainWindow`, `Canvas`, panels)
- Controller: `MemoryController`

### 4. Composite Pattern
**Purpose**: Process as collection of segments
**Implementation**: `Process` contains `List<Segment>`

### 5. Observer Pattern (implicit)
**Purpose**: UI responds to state changes
**Implementation**: `MemoryController` triggers `refreshUI()`

## Testing

### Unit Tests (src/test/java)

#### MemoryManagerTest
- `testInitialization`: Verify memory setup
- `testSimpleAllocation`: Basic allocation
- `testAllocationFailure`: Rollback on failure
- `testDeallocation`: Process deallocation
- `testCoalescing`: Hole merging
- `testMultipleProcesses`: Multiple concurrent allocations
- `testRollbackOnFailure`: State preservation on error

#### AllocationStrategyTest
- `testFirstFitBasic`: First-Fit selection
- `testBestFitMinimizeWaste`: Best-Fit optimization
- `testComparisonFirstVsBestFit`: Strategy differences
- `testLargeHoleList`: Performance with many holes

#### ModelTest
- `testSegmentCreation`: Object creation
- `testSegmentOffsetValidation`: Bounds checking
- `testProcessAddSegments`: Composite structure
- `testMemoryBlockTypes`: DTO creation

### Running Tests
```bash
# Using Maven
mvn test

# Using build.ps1
.\build.ps1 -test

# Manual
javac -cp "junit.jar;hamcrest.jar" ...
java -cp "bin;test-bin;junit.jar;hamcrest.jar" org.junit.runner.JUnitCore ...
```

## Performance Analysis

| Operation | Best | Average | Worst | Space |
|-----------|------|---------|-------|-------|
| Allocate (First-Fit) | O(1) | O(n) | O(n) | O(k) |
| Allocate (Best-Fit) | O(n) | O(n) | O(n) | O(k) |
| Deallocate | O(k) | O(k) | O(k) | O(k) |
| Coalesce | O(m log m) | O(m log m) | O(m log m) | O(1) |

Where:
- n = number of holes
- k = number of segments
- m = holes after deallocation

## Memory & Profiling

### Recommended Heap Size
```bash
java -Xmx512m -Xms256m -cp bin com.mmu.ui.MainWindow
```

### Memory Footprint
- Fixed: ~20 MB (JavaFX + JVM)
- Per hole: ~40 bytes
- Per segment: ~80 bytes
- Typical system: <100 MB

## Extensibility

### Adding New Strategy
```java
public class NextFitStrategy implements AllocationStrategy {
    private int lastHoleIndex = 0;
    
    public Hole findHole(List<Hole> holes, int size) {
        // Start search from last used hole
        // Reduces external fragmentation in rotation
    }
}
```

### Adding Memory Statistics
```java
public class MemoryStats {
    public int getFragmentationRatio()
    public int getLargestContiguousHole()
    public double getUtilizationRatio()
}
```

### Custom Visualization
Extend `MemoryMapCanvas` to add:
- Fragmentation bar chart
- Allocation timeline
- Statistics dashboard

## Troubleshooting

### Issue: Application won't start
**Solution**: Verify JavaFX path and modules

### Issue: Memory not drawing
**Solution**: Ensure holes initialized before allocation

### Issue: Strategy not switching
**Solution**: Check RadioButton event handlers in ControlPanel

### Issue: Memory leak
**Solution**: Ensure proper ArrayList cleanup in coalesce()

---

**Document Version**: 1.0
**Last Updated**: May 9, 2026

