# Memory Allocation System — Design Document
## Segmentation-Based MMU Simulation in Java (JavaFX GUI)

---

## 1. Project Overview

This system simulates a **Memory Management Unit (MMU)** that uses **Segmentation with Variable Partitioning**. It supports dynamic allocation and deallocation of process segments using either the **First-Fit** or **Best-Fit** strategy, with automatic hole coalescing on deallocation.

The system is delivered as a **JavaFX desktop GUI application**, providing a graphical memory map, interactive forms for process input, and real-time segment table display — all rendered visually after every operation.

---

## 2. System Architecture

The system follows a layered MVC architecture with a clear separation between the GUI, control logic, allocation strategy, and domain model:

```
┌──────────────────────────────────────────────────────┐
│                  JavaFX GUI Layer                     │
│  MainWindow · MemoryMapCanvas · ProcessFormDialog     │
│  SegmentTablePanel · ControlPanel · StatusBar         │
├──────────────────────────────────────────────────────┤
│               Controller Layer                        │
│         MemoryController  ←→  MemoryManager           │
├──────────────────────────────────────────────────────┤
│               Strategy Layer                          │
│     AllocationStrategy · FirstFitStrategy             │
│                         · BestFitStrategy             │
├──────────────────────────────────────────────────────┤
│               Entity / Model Layer                    │
│      Segment · Hole · Process · SegmentTable          │
│               MemoryBlock (layout DTO)                │
└──────────────────────────────────────────────────────┘
```

---

## 3. Design Patterns Applied

| Pattern       | Class(es)                                                   | Purpose                                                                  |
|---------------|-------------------------------------------------------------|--------------------------------------------------------------------------|
| **Strategy**  | `AllocationStrategy`, `FirstFitStrategy`, `BestFitStrategy` | Swap allocation algorithms at runtime via GUI radio button               |
| **Singleton** | `MemoryManager`                                             | Single source of truth for both partition tables                         |
| **Composite** | `Process` → `List<Segment>`                                 | Model a process as a collection of logical segments                      |
| **Observer**  | `MemoryController` notifies JavaFX UI components            | Decouple backend state changes from GUI refresh                          |
| **MVC**       | `MainWindow` (View) · `MemoryController` (Controller) · `MemoryManager` (Model) | Clean separation of concerns for the GUI application |

---

## 4. Package / Class Structure

```
com.mmu
├── model
│   ├── Segment.java          # Base address, limit (size), name
│   ├── Hole.java             # Start address, size
│   ├── Process.java          # PID, list of Segments, SegmentTable
│   ├── SegmentTable.java     # Map of segment name → (base, limit)
│   └── MemoryBlock.java      # DTO: address range, label, type (ALLOCATED/HOLE/OS)
│
├── strategy
│   ├── AllocationStrategy.java   # Interface: findHole(holes, size)
│   ├── FirstFitStrategy.java     # First hole that fits
│   └── BestFitStrategy.java      # Smallest hole that fits
│
├── manager
│   └── MemoryManager.java    # Singleton: allocate(), deallocate(), coalesce()
│
├── controller
│   └── MemoryController.java # Bridges GUI events → MemoryManager; triggers UI refresh
│
└── ui
    ├── MainWindow.java           # JavaFX Application entry; root BorderPane layout
    ├── MemoryMapCanvas.java      # JavaFX Canvas: graphical vertical memory bar
    ├── ProcessFormDialog.java    # JavaFX Dialog: enter PID, segment names & sizes
    ├── HoleFormDialog.java       # JavaFX Dialog: enter initial holes (start + size)
    ├── SegmentTablePanel.java    # JavaFX TableView: per-process segment table
    ├── ControlPanel.java         # JavaFX VBox: buttons, radio buttons, combo box
    └── StatusBar.java            # JavaFX Label: operation result / error messages
```

---

## 5. GUI Layout & Components

### 5.1 Main Window Layout (`MainWindow.java`)

```
┌─────────────────────────────────────────────────────────────────┐
│  [MenuBar]  File | View | Help                                  │
├──────────────────┬──────────────────────┬───────────────────────┤
│  Control Panel   │  Memory Map Canvas   │  Segment Table Panel  │
│                  │                      │                        │
│ Total Memory:    │  ┌─────────────┐     │  Process: [P1 ▼]      │
│ [1000      ]     │  │  OS (100)   │     │  ┌────────┬──────┬───┐ │
│                  │  │─────────────│     │  │ Seg    │ Base │ L │ │
│ [Add Holes]      │  │ P1:Data(200)│     │  │ Code   │ 400  │50 │ │
│ [Add Process]    │  │─────────────│     │  │ Data   │ 100  │200│ │
│                  │  │  HOLE (100) │     │  │ Stack  │ 600  │100│ │
│ Strategy:        │  │─────────────│     │  └────────┴──────┴───┘ │
│ ○ First-Fit      │  │ P1:Code(50) │     │                        │
│ ● Best-Fit       │  │─────────────│     │                        │
│                  │  │P2:Stack(100)│     │                        │
│ [  Allocate  ]   │  │─────────────│     │                        │
│                  │  │  HOLE (50)  │     │                        │
│ Deallocate PID:  │  └─────────────┘     │                        │
│ [P1 ▼]           │                      │                        │
│ [ Deallocate ]   │                      │                        │
├──────────────────┴──────────────────────┴───────────────────────┤
│  Status: ✓ Process P1 allocated successfully (Best-Fit)          │
└─────────────────────────────────────────────────────────────────┘
```

### 5.2 GUI Component Responsibilities

| Component             | JavaFX Class Used            | Responsibility                                               |
|-----------------------|------------------------------|--------------------------------------------------------------|
| `MainWindow`          | `BorderPane` / `Application` | Root layout; initializes all panels; launches JavaFX stage   |
| `MemoryMapCanvas`     | `Canvas` + `GraphicsContext` | Draws proportional colored blocks for segments and holes     |
| `ProcessFormDialog`   | `Dialog<Process>`            | Form with `TextField` for PID, dynamic rows for segments     |
| `HoleFormDialog`      | `Dialog<List<Hole>>`         | Form to enter start address and size for each initial hole   |
| `SegmentTablePanel`   | `TableView<SegmentRow>`      | Tabular display of base/limit per segment for selected PID   |
| `ControlPanel`        | `VBox`                       | Houses buttons, strategy `RadioButton`s, PID `ComboBox`      |
| `StatusBar`           | `Label`                      | Displays success/error messages after every operation        |

### 5.3 Memory Map Color Coding

| Block Type     | Color          | Description                            |
|----------------|----------------|----------------------------------------|
| OS / Reserved  | Dark Gray      | Fixed system memory at address 0       |
| Allocated Seg  | Unique per PID | Each process gets a distinct color     |
| Free Hole      | Light Gray     | Unallocated or freed space             |

Each block is labeled: `[PID : SegmentName (size)]` for allocated, or `[HOLE (size)]` for free.

---

## 6. Entity Descriptions

### 6.1 `Segment`
Represents a single logical unit of a process (Code, Data, Stack, etc.).

| Field         | Type     | Description                           |
|---------------|----------|---------------------------------------|
| `name`        | `String` | Segment label (e.g., "Code")          |
| `size`        | `int`    | Requested size in memory units        |
| `baseAddress` | `int`    | Physical start address (set on alloc) |
| `limit`       | `int`    | Size (used for bounds checking)       |

> **Hardware Protection Rule:** Any logical access `offset` must satisfy `offset < limit`. Violation → red error shown in Status Bar.

---

### 6.2 `Hole`
Represents a free block of memory.

| Field   | Type  | Description               |
|---------|-------|---------------------------|
| `start` | `int` | Starting physical address |
| `size`  | `int` | Available bytes/units     |

---

### 6.3 `Process`
A named container for one or more segments.

| Field      | Type            | Description                    |
|------------|-----------------|--------------------------------|
| `pid`      | `String`        | Process identifier (e.g., P1) |
| `segments` | `List<Segment>` | Ordered list of segments       |

---

### 6.4 `SegmentTable`
Per-process table generated after successful allocation; displayed in `SegmentTablePanel`.

| Segment Name | Base Address | Limit |
|-------------|-------------|-------|
| Code        | 400         | 50    |
| Data        | 100         | 200   |
| Stack       | 600         | 100   |

---

### 6.5 `MemoryBlock` (Layout DTO)
A flat sorted snapshot of memory used exclusively by `MemoryMapCanvas` to draw the layout.

| Field   | Type     | Description                                |
|---------|----------|--------------------------------------------|
| `start` | `int`    | Starting address                           |
| `end`   | `int`    | End address                                |
| `label` | `String` | Display text (e.g., "P1 : Data")           |
| `type`  | `enum`   | `OS`, `ALLOCATED`, `HOLE`                  |
| `pid`   | `String` | Owner PID (null for holes and OS blocks)   |

---

## 7. Core Classes

### 7.1 `AllocationStrategy` (Interface)
```java
public interface AllocationStrategy {
    Hole findHole(List<Hole> holes, int segmentSize);
}
```

### 7.2 `FirstFitStrategy`
- Iterates holes from address 0 upward.
- Returns the **first** hole whose `size >= segmentSize`.
- Time Complexity: O(n)

### 7.3 `BestFitStrategy`
- Scans **all** holes.
- Returns the hole with the **smallest size ≥ segmentSize** (minimizes wasted space).
- Time Complexity: O(n)

### 7.4 `MemoryManager` (Singleton)

**State:**
```java
private List<Hole> freeHoles;                    // Free Partitions Table
private Map<String, List<Segment>> allocated;    // Allocated Partitions Table (PID → Segments)
private AllocationStrategy strategy;             // Current strategy (switched from GUI)
private int totalMemory;
```

**Key Methods:**

| Method                              | Description                                                    |
|-------------------------------------|----------------------------------------------------------------|
| `allocate(Process p)`               | Allocates all segments; rolls back on failure                 |
| `deallocate(String pid)`            | Frees all segments; triggers coalescing                       |
| `coalesce()`                        | Merges adjacent free holes into a single larger block         |
| `setStrategy(AllocationStrategy s)` | Switches algorithm (called from GUI radio button handler)     |
| `getMemoryLayout()`                 | Returns sorted `List<MemoryBlock>` for the Canvas to render   |
| `getSegmentTable(String pid)`       | Returns `SegmentTable` for display in `SegmentTablePanel`     |

### 7.5 `MemoryController`
Bridges JavaFX event handlers and `MemoryManager`. Triggers canvas and table refresh after every state change.

```java
public class MemoryController {
    private MemoryManager manager;
    private MemoryMapCanvas canvas;
    private SegmentTablePanel tablePanel;
    private StatusBar statusBar;
    private ComboBox<String> pidSelector;

    public void onAllocate(Process p) { ... }
    public void onDeallocate(String pid) { ... }
    public void onStrategyChange(AllocationStrategy s) { ... }
    private void refreshUI() {
        canvas.draw(manager.getMemoryLayout());
        tablePanel.update(manager.getSegmentTable(pidSelector.getValue()));
        pidSelector.setItems(FXCollections.observableArrayList(manager.getAllocatedPIDs()));
    }
}
```

---

## 8. Functional Flow

### 8.1 Allocation Flow (GUI-Driven)
```
User clicks "Add Process" →
  ProcessFormDialog opens (PID field + dynamic segment rows with name + size)
  User fills form → clicks OK → Process object created

User selects strategy via RadioButton (First-Fit / Best-Fit)
User clicks "Allocate" →
  MemoryController.onAllocate(process) →
    MemoryManager.setStrategy(selected)
    MemoryManager.allocate(process):
      for each Segment:
        strategy.findHole(freeHoles, segment.size)
        if found → assign baseAddress, shrink/remove hole, add to allocated
        if not found → ROLLBACK all, return false
    if false → StatusBar: "❌ Process [PID] does not fit"
    if true  → StatusBar: "✓ Process [PID] allocated"
  refreshUI() → MemoryMapCanvas redraws + SegmentTablePanel updates
```

### 8.2 Deallocation Flow (GUI-Driven)
```
User selects PID from ComboBox → clicks "Deallocate" →
  MemoryController.onDeallocate(pid) →
    MemoryManager.deallocate(pid):
      for each Segment → create Hole, add to freeHoles
      remove PID from allocated
      coalesce() → sort + merge adjacent holes
    StatusBar: "✓ Process [PID] deallocated — N holes merged"
  refreshUI() → canvas redraws (merged holes appear as larger gray blocks)
```

### 8.3 Coalescing Logic
```
Sort holes by start address
For i = 0 to holes.size - 1:
  if holes[i].start + holes[i].size == holes[i+1].start:
    Merge: holes[i].size += holes[i+1].size
    Remove holes[i+1]
```

---

## 9. Input Specification (GUI Forms)

| Step | GUI Element                                          | Input Collected                                  |
|------|------------------------------------------------------|--------------------------------------------------|
| 1    | `TextField` in `ControlPanel`                        | Total memory size                                |
| 2    | `HoleFormDialog` with dynamic rows                   | Each hole: start address + size                  |
| 3    | `ProcessFormDialog` with dynamic segment rows        | PID, each segment name and size                  |
| 4    | `RadioButton` group in `ControlPanel`                | First-Fit or Best-Fit strategy                   |
| 5    | "Allocate" `Button`                                  | Triggers allocation of the last entered process  |
| 6    | `ComboBox` + "Deallocate" `Button`                   | Selects PID to free                              |

---

## 10. Output Specification (GUI Panels)

### Memory Map (`MemoryMapCanvas`)
- Vertical bar divided into proportionally-sized colored blocks.
- Each block labeled: PID + segment name + size.
- Holes shown in light gray with their size.
- Fully redraws after every allocation or deallocation.

### Segment Table (`SegmentTablePanel`)
- `TableView` with three columns: **Segment Name**, **Base Address**, **Limit**.
- Updated when a new process is allocated or a PID is selected from the ComboBox.
- Cleared when a process is deallocated.

### Status Bar (`StatusBar`)
- Single-line label at window bottom.
- Green text on success, red text on error.
- Examples:
  - `✓ Process P1 allocated successfully (Best-Fit)`
  - `❌ Process P3 does not fit — no suitable hole found`
  - `✓ Process P1 deallocated — 2 holes merged`

---

## 11. Error & Edge Cases

| Scenario                              | GUI Response                                                    |
|---------------------------------------|-----------------------------------------------------------------|
| Segment too large for any hole        | Red StatusBar: "❌ Process [PID] does not fit" + rollback       |
| Deallocating non-existent PID         | Red StatusBar: "❌ PID not found"                               |
| All memory fragmented                 | Red StatusBar: "❌ Insufficient contiguous space"               |
| Empty PID or segment name in form     | Field highlighted red; OK button disabled until corrected      |
| Offset exceeds segment limit          | Red StatusBar: "❌ Segmentation Fault: offset exceeds limit"    |

---

## 12. Technology Stack

| Component      | Technology                                              |
|----------------|---------------------------------------------------------|
| Language       | Java 17+                                                |
| GUI Framework  | JavaFX 17+                                              |
| Build Tool     | Maven with `javafx-maven-plugin` or Gradle              |
| Data Structures| `ArrayList`, `LinkedList`, `HashMap`, `ObservableList`  |
| Design Patterns| Strategy, Singleton, Composite, Observer, MVC           |
| Packaging      | `jpackage` or runnable JAR with JavaFX modules bundled  |

---

## 13. Testing Strategy

| Test Case                                   | Expected Outcome                                                |
|---------------------------------------------|-----------------------------------------------------------------|
| First-Fit GUI: allocate 3 processes         | Segments fill first available holes; canvas redraws correctly   |
| Best-Fit GUI: fragmented memory             | Tighter packing; canvas shows denser allocation                 |
| Deallocate P1 → canvas holes merge          | Two adjacent gray blocks merge into one in canvas               |
| Oversized segment process                   | Red StatusBar; canvas unchanged (rollback verified visually)    |
| Rapid alloc/dealloc cycles                  | Canvas + table stay consistent; no orphaned segments            |
| Form validation: empty segment name         | OK button disabled; field border turns red                      |
