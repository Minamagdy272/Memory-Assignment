# Memory Allocation System — Design Document
## Segmentation-Based MMU Simulation in Java (JavaFX GUI)

---

## 1. Project Overview

This system simulates a **Memory Management Unit (MMU)** that uses **Segmentation with Variable Partitioning**. It supports dynamic allocation and deallocation of process segments using either the **First-Fit** or **Best-Fit** strategy, with automatic hole coalescing on deallocation and on allocation rollback.

The system is delivered as a **JavaFX desktop GUI application**, providing a graphical memory map, interactive forms for process input, a holes table showing aggregated free space by original hole region, and a real-time segment table display — all rendered visually after every operation.

---

## 2. System Architecture

The system follows a layered MVC architecture with a clear separation between the GUI, control logic, allocation strategy, and domain model:

```
┌──────────────────────────────────────────────────────┐
│                  JavaFX GUI Layer                     │
│  MainWindow · MemoryMapCanvas · ProcessFormDialog     │
│  RightPanel · ControlPanel · StatusBar                │
│  SegmentTablePanel · HoleFormDialog                   │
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
│          MemoryBlock (layout DTO + BlockType enum)    │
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
│   ├── Segment.java          # name, size, baseAddress, limit (private fields w/ getters/setters)
│   ├── Hole.java             # start, size, getEnd() (start + size)
│   ├── Process.java          # pid, List<Segment>, getSegmentCount(), getTotalSize()
│   ├── SegmentTable.java     # pid, List<SegmentEntry> (inner class: segmentName, base, limit)
│   └── MemoryBlock.java      # DTO: start, end, label, BlockType enum (OS/ALLOCATED/HOLE/UNAVAILABLE), pid
│
├── strategy
│   ├── AllocationStrategy.java   # Interface: findHole(holes, size), getStrategyName()
│   ├── FirstFitStrategy.java     # First hole that fits
│   └── BestFitStrategy.java      # Smallest hole that fits
│
├── manager
│   └── MemoryManager.java    # Singleton: initialize(), allocate(), deallocate(), coalesce()
│                              #   + originalHoles tracking, validateMemoryState(), reset()
│
├── controller
│   └── MemoryController.java # Bridges GUI events → MemoryManager; triggers UI refresh
│                              #   Uses RightPanel (not SegmentTablePanel directly)
│
└── ui
    ├── MainWindow.java           # JavaFX Application entry; BorderPane layout + MenuBar
    ├── MemoryMapCanvas.java      # JavaFX Canvas: graphical vertical memory bar (two-param draw)
    ├── ControlPanel.java         # VBox: inline hole fields, strategy radios, Add Process, Deallocate
    ├── RightPanel.java           # VBox: Holes Table (top) + Segment Table with process ComboBox (bottom)
    ├── ProcessFormDialog.java    # Dialog<Process>: enter PID + dynamic segment rows
    ├── HoleFormDialog.java       # Dialog<List<Hole>>: enter initial holes (standalone, not used in main flow)
    ├── SegmentTablePanel.java    # Standalone TableView wrapper (used by RightPanel internally)
    └── StatusBar.java            # Extends Label: showSuccess(), showError(), showInfo()
```

---

## 5. GUI Layout & Components

### 5.1 Main Window Layout (`MainWindow.java`)

The `MainWindow` extends `Application` and uses a `BorderPane` as the root layout. The center contains an `HBox` holding three panels side by side. A `MenuBar` (File, Help) sits at the top. The `StatusBar` sits at the bottom. Scene size: **1400×700**.

```
┌─────────────────────────────────────────────────────────────────┐
│  [MenuBar]  File | Help                                          │
├──────────────────┬──────────────────────┬───────────────────────┤
│  Control Panel   │  Memory Map Canvas   │   Right Panel          │
│  (ControlPanel)  │ (MemoryMapCanvas)    │   (RightPanel)         │
│                  │                      │                        │
│ Memory Setup     │  ┌─────────────┐     │  ── Holes Table ──     │
│ Total Memory:    │  │ Unavailable │     │  ┌──────┬─────┬───┬──┐│
│ [           ]    │  │─────────────│     │  │Hole  │Start│End│Sz││
│                  │  │ H1 (HOLE)   │     │  │ H1   │ 0   │199│50││
│ Holes:           │  │─────────────│     │  │ H2   │ 300 │499│80││
│    Start  Size   │  │ P1:Code     │     │  └──────┴─────┴───┴──┘│
│ H1 [   ] [   ]   │  │─────────────│     │                        │
│ H2 [   ] [   ]   │  │ P1:Data     │     │  ── Segment Table ──   │
│ H3 [   ] [   ]   │  │─────────────│     │  Process: [P1 ▼]       │
│                  │  │ H2 (HOLE)   │     │  ┌────────┬──────┬───┐ │
│ [Initialize Setup]│  │─────────────│     │  │ Seg    │ Base │ L │ │
│                  │  │ Unavailable │     │  │ Code   │ 200  │50 │ │
│ ─────────────    │  └─────────────┘     │  │ Data   │ 250  │80 │ │
│ Allocation       │                      │  └────────┴──────┴───┘ │
│ Strategy         │                      │                        │
│ ○ First-Fit      │                      │                        │
│ ● Best-Fit       │                      │                        │
│                  │                      │                        │
│ ─────────────    │                      │                        │
│ Allocate Process │                      │                        │
│ [  Add Process ] │                      │                        │
│                  │                      │                        │
│ ─────────────    │                      │                        │
│ Deallocate       │                      │                        │
│ Process: [P1 ▼]  │                      │                        │
│ [ Deallocate ]   │                      │                        │
├──────────────────┴──────────────────────┴───────────────────────┤
│  Status: ✓ Process P1 allocated successfully (Best-Fit)          │
└─────────────────────────────────────────────────────────────────┘
```

### 5.2 GUI Component Responsibilities

| Component             | JavaFX Class Used            | Responsibility                                               |
|-----------------------|------------------------------|--------------------------------------------------------------|
| `MainWindow`          | `Application` + `BorderPane`| Root layout; creates all panels + controller; launches stage |
| `MemoryMapCanvas`     | `Canvas` + `GraphicsContext` | Draws proportional colored blocks for segments, holes, and unavailable regions |
| `ControlPanel`        | `VBox`                       | Inline hole fields (H1–H3), strategy `RadioButton`s, "Add Process" button, deallocation `ComboBox` + button |
| `RightPanel`          | `VBox`                       | Top: Holes `TableView` (aggregated by original regions); Bottom: Segment `TableView` with process `ComboBox` selector |
| `ProcessFormDialog`   | `Dialog<Process>`            | Form with `TextField` for PID, dynamic segment rows (name + size + Remove button) |
| `HoleFormDialog`      | `Dialog<List<Hole>>`         | Standalone form for holes (start + size); not used in the main ControlPanel flow |
| `SegmentTablePanel`   | `VBox` + `TableView`         | Standalone segment table component (the `RightPanel` builds its own inline version) |
| `StatusBar`           | extends `Label`              | Displays success (green), error (red), or info (blue) messages |

### 5.3 Memory Map Color Coding

| Block Type     | Color Code     | Description                                          |
|----------------|----------------|------------------------------------------------------|
| OS / Reserved  | `#424242`      | Fixed system memory (currently osSize = 0)           |
| Unavailable    | `#616161`      | Gap regions not covered by any hole or allocation    |
| Free Hole      | `#e0e0e0`      | Unallocated or freed space (light gray)              |
| Allocated Seg  | HSB per PID    | Each process gets a unique color (random hue, S=0.7, B=0.9, fixed seed) |

Each block is labeled with its text (e.g., `P1 : Code`) and size in parentheses (if the block is tall enough).

---

## 6. Entity Descriptions

### 6.1 `Segment`
Represents a single logical unit of a process (Code, Data, Stack, etc.). All fields are private with getters/setters.

| Field         | Type     | Description                                    |
|---------------|----------|------------------------------------------------|
| `name`        | `String` | Segment label (e.g., "Code")                   |
| `size`        | `int`    | Requested size in memory units                 |
| `baseAddress` | `int`    | Physical start address (initialized to -1, set on alloc) |
| `limit`       | `int`    | Size used for bounds checking (initialized to -1, set on alloc) |

> **Hardware Protection Rule:** Any logical access `offset` must satisfy `offset < limit`. Violation → error shown in Status Bar.

---

### 6.2 `Hole`
Represents a free block of memory. Provides getters, setters, and a computed `getEnd()`.

| Field   | Type  | Description                     |
|---------|-------|---------------------------------|
| `start` | `int` | Starting physical address       |
| `size`  | `int` | Available bytes/units           |
| *derived* | `getEnd()` | Returns `start + size`   |

---

### 6.3 `Process`
A named container for one or more segments. `getSegments()` returns a defensive copy.

| Field      | Type            | Description                        |
|------------|-----------------|------------------------------------|
| `pid`      | `String`        | Process identifier (e.g., P1)     |
| `segments` | `List<Segment>` | Ordered list of segments           |

Additional methods: `getSegmentCount()`, `getTotalSize()` (sum of segment sizes).

---

### 6.4 `SegmentTable`
Per-process table generated after successful allocation; displayed in `RightPanel`'s segment table section.

Contains an inner class `SegmentEntry` with fields: `segmentName`, `baseAddress`, `limit`.

| Segment Name | Base Address | Limit |
|-------------|-------------|-------|
| Code        | 200         | 50    |
| Data        | 250         | 80    |
| Stack       | 500         | 100   |

---

### 6.5 `MemoryBlock` (Layout DTO)
A flat sorted snapshot of memory used exclusively by `MemoryMapCanvas` to draw the layout.

| Field   | Type        | Description                                    |
|---------|-------------|------------------------------------------------|
| `start` | `int`       | Starting address                               |
| `end`   | `int`       | End address                                    |
| `label` | `String`    | Display text (e.g., "P1 : Data" or "HOLE" or "Unavailable") |
| `type`  | `BlockType` | `OS`, `ALLOCATED`, `HOLE`, `UNAVAILABLE`       |
| `pid`   | `String`    | Owner PID (null for holes, OS, and unavailable) |

`getSize()` is computed as `end - start`.

---

## 7. Core Classes

### 7.1 `AllocationStrategy` (Interface)
```java
public interface AllocationStrategy {
    Hole findHole(List<Hole> holes, int segmentSize);
    String getStrategyName();
}
```

### 7.2 `FirstFitStrategy`
- Iterates holes in list order.
- Returns the **first** hole whose `size >= segmentSize`.
- Also implements `getStrategyName()` → `"First-Fit"`.
- Time Complexity: O(n)

### 7.3 `BestFitStrategy`
- Scans **all** holes.
- Returns the hole with the **smallest size ≥ segmentSize** (minimizes wasted space).
- Also implements `getStrategyName()` → `"Best-Fit"`.
- Time Complexity: O(n)

### 7.4 `MemoryManager` (Singleton)

**State:**
```java
private static MemoryManager instance;
private List<Hole> freeHoles;                    // Free Partitions Table
private List<Hole> originalHoles;                // Snapshot of holes at initialization
private Map<String, List<Segment>> allocated;    // Allocated Partitions Table (PID → Segments)
private AllocationStrategy strategy;             // Current strategy (default: BestFit)
private int totalMemory;
private int osSize = 0;                          // OS reserved memory size (0 = disabled)
```

**Key Methods:**

| Method                              | Return     | Description                                                              |
|-------------------------------------|------------|--------------------------------------------------------------------------|
| `getInstance()`                     | `MemoryManager` | Synchronized singleton accessor                                      |
| `initialize(int, List<Hole>)`       | `void`     | Sets total memory, validates/adds holes, saves originalHoles copy        |
| `allocate(Process p)`               | `boolean`  | Allocates all segments; validates bounds; rolls back on failure + coalesces |
| `deallocate(String pid)`            | `int`      | Frees all segments; triggers coalescing; returns merge count (-1 if PID not found) |
| `coalesce()`                        | `void`     | Sorts holes by start, merges adjacent (re-checks after each merge)       |
| `setStrategy(AllocationStrategy s)` | `void`     | Switches algorithm (called from GUI radio button handler)                |
| `getMemoryLayout()`                 | `List<MemoryBlock>` | Returns sorted layout; fills gaps with UNAVAILABLE blocks        |
| `getSegmentTable(String pid)`       | `SegmentTable` | Returns SegmentTable for display in RightPanel                       |
| `getAllocatedPIDs()`                | `List<String>` | Returns list of allocated process IDs                                |
| `getTotalMemory()`                  | `int`      | Returns total memory size                                                |
| `getTotalFreeSpace()`               | `int`      | Sum of all free hole sizes                                               |
| `getFreeHoleCount()`                | `int`      | Number of free holes                                                     |
| `getFreeHoles()`                    | `List<Hole>` | Returns defensive copy of current free holes                           |
| `getOriginalHoles()`               | `List<Hole>` | Returns defensive copy of holes defined at initialization              |
| `reset()`                           | `void`     | Clears all state, resets to BestFit, totalMemory = 0                    |
| `validateMemoryState()`             | `boolean`  | Checks total used ≤ totalMemory and no overlapping holes                |

### 7.5 `MemoryController`
Bridges JavaFX event handlers and `MemoryManager`. Updates `RightPanel` (holes table + segment table), `MemoryMapCanvas`, `ControlPanel` (PID combo), and `StatusBar` after every state change.

```java
public class MemoryController {
    private MemoryManager manager;
    private MemoryMapCanvas canvas;
    private RightPanel rightPanel;
    private StatusBar statusBar;
    private ControlPanel controlPanel;

    // Constructor wires up RightPanel's onProcessSelected callback
    public MemoryController(MemoryMapCanvas canvas, RightPanel rightPanel,
                           StatusBar statusBar, ControlPanel controlPanel) { ... }

    public void onMemoryInitialize(int totalMemory, List<Hole> holes) { ... }
    public void onAllocate(Process process) { ... }
    public void onDeallocate(String pid) { ... }
    public void onStrategyChange(AllocationStrategy strategy) { ... }

    public void refreshUI() {
        canvas.draw(manager.getMemoryLayout(), manager.getTotalMemory());
        rightPanel.updateHolesTable(manager.getFreeHoles(), manager.getOriginalHoles());
        rightPanel.updateProcessCombo(FXCollections.observableArrayList(manager.getAllocatedPIDs()));
        controlPanel.updatePidCombo(FXCollections.observableArrayList(manager.getAllocatedPIDs()));
        // Refresh segment table if a process is selected in RightPanel
        String selectedPid = rightPanel.getSelectedProcessId();
        if (selectedPid != null && !selectedPid.isEmpty()) {
            rightPanel.updateSegmentTable(manager.getSegmentTable(selectedPid));
        } else {
            rightPanel.clearSegmentTable();
        }
    }

    public MemoryManager getManager() { return manager; }
}
```

### 7.6 `RightPanel`
Composite panel with two sections:
- **Top — Holes Table**: A `TableView<HoleTableRow>` with columns: Hole (name), Start, End, Size. Holes are aggregated by their original regions (`originalHoles`). For each original hole, the total remaining free space within that region is summed and displayed as one row (e.g., H1, H2, H3).
- **Bottom — Segment Table**: A `ComboBox<String>` for process selection + a `TableView<SegmentTableRow>` with columns: Segment Name, Base Address, Limit.

Contains two static inner data classes: `HoleTableRow` and `SegmentTableRow`.

### 7.7 `ControlPanel`
A `VBox` with four sections separated by `Separator`s:

1. **Memory Setup** — `TextField` for total memory, a `GridPane` with 3 inline hole rows (H1–H3, each with Start + Size fields), and an "Initialize Setup" button.
2. **Allocation Strategy** — `ToggleGroup` with two `RadioButton`s: First-Fit and Best-Fit (Best-Fit selected by default).
3. **Allocate Process** — A single "Add Process" button that opens `ProcessFormDialog` and auto-allocates on OK.
4. **Deallocate Process** — A `ComboBox<String>` for PID selection + "Deallocate" button.

---

## 8. Functional Flow

### 8.1 Initialization Flow (GUI-Driven)
```
User enters total memory in ControlPanel TextField
User fills inline hole rows (H1–H3: start address + size)
User clicks "Initialize Setup" →
  ControlPanel.onInitializeSetup() validates all inputs
  MemoryController.onMemoryInitialize(totalMemory, holes) →
    MemoryManager.initialize(totalMemory, holes):
      validates holes against OS block (osSize) and total memory
      populates freeHoles list
      saves deep copy in originalHoles
    StatusBar: "✓ Memory initialized (N units) — M hole(s) ready"
  refreshUI() → Canvas redraws + RightPanel holes table updates
```

### 8.2 Allocation Flow (GUI-Driven)
```
User selects strategy via RadioButton (First-Fit / Best-Fit)
  → MemoryController.onStrategyChange(strategy)
  → MemoryManager.setStrategy(strategy)

User clicks "Add Process" →
  ProcessFormDialog opens (PID field + dynamic segment rows with name + size)
  User fills form → clicks OK → Process object created and returned

  ControlPanel auto-calls MemoryController.onAllocate(process) →
    validates process is not null and has segments
    MemoryManager.allocate(process):
      for each Segment:
        strategy.findHole(freeHoles, segment.size)
        if found → validate proposedEnd ≤ totalMemory
          assign baseAddress, set limit, shrink/remove hole
        if not found (or bounds check fails) →
          ROLLBACK all: restore holes for allocated segments, coalesce()
          return false
    if false → StatusBar: "❌ Process [PID] does not fit — no suitable hole found"
    if true  → StatusBar: "✓ Process [PID] allocated successfully (Strategy)"
  refreshUI() → Canvas redraws + RightPanel updates holes & segments
```

### 8.3 Deallocation Flow (GUI-Driven)
```
User selects PID from ControlPanel ComboBox → clicks "Deallocate" →
  MemoryController.onDeallocate(pid) →
    validates PID is not null/empty
    MemoryManager.deallocate(pid):
      if PID not found → return -1
      remove PID from allocated, get segments
      for each Segment → create Hole, add to freeHoles
      record beforeCount, coalesce(), record afterCount
      return beforeCount - afterCount
    if mergedCount >= 0 → StatusBar: "✓ Process [PID] deallocated — N hole(s) merged"
    if mergedCount < 0  → StatusBar: "❌ PID not found"
  refreshUI() → canvas redraws (merged holes appear as larger light-gray blocks)
```

### 8.4 Coalescing Logic
```
if freeHoles.size() <= 1: return

Sort holes by start address

for i = 0 to holes.size - 2:
  current = holes[i], next = holes[i+1]
  if current.start + current.size == next.start:
    Merge: current.size += next.size
    Remove next from list
    i-- (recheck this position for chain merges)
```

---

## 9. Input Specification (GUI Forms)

| Step | GUI Element                                          | Input Collected                                  |
|------|------------------------------------------------------|--------------------------------------------------|
| 1    | `TextField` in `ControlPanel`                        | Total memory size                                |
| 2    | Inline `GridPane` rows H1–H3 in `ControlPanel`      | Each hole: start address + size (up to 3 holes)  |
| 3    | "Initialize Setup" `Button` in `ControlPanel`        | Triggers memory initialization                   |
| 4    | `RadioButton` group in `ControlPanel`                | First-Fit or Best-Fit strategy                   |
| 5    | "Add Process" `Button` → `ProcessFormDialog`         | PID, each segment name and size; auto-allocates   |
| 6    | `ComboBox` + "Deallocate" `Button` in `ControlPanel` | Selects PID to free                              |
| 7    | `ComboBox` in `RightPanel`                           | Selects PID to view segment table                |

---

## 10. Output Specification (GUI Panels)

### Memory Map (`MemoryMapCanvas`)
- Vertical bar divided into proportionally-sized colored blocks.
- Each block labeled: text label + size (if block height > 28px; label only if > 15px).
- Address labels drawn to the left of the block (monospaced font).
- Holes shown in light gray (`#e0e0e0`), unavailable regions in dark gray (`#616161`).
- Outer border drawn around the entire memory block.
- Fully redraws after every initialization, allocation, or deallocation.

### Holes Table (`RightPanel` — top section)
- `TableView` with four columns: **Hole** (name), **Start**, **End**, **Size**.
- Aggregates free space by original hole regions (H1, H2, H3…).
- Shows remaining free size within each original hole's boundary.
- Updated after every operation via `refreshUI()`.

### Segment Table (`RightPanel` — bottom section)
- `ComboBox` to select which process to inspect (independent of deallocation ComboBox).
- `TableView` with three columns: **Segment Name**, **Base Address**, **Limit**.
- Updated when a process is selected from the ComboBox.
- Cleared when the selected process is deallocated or no process is selected.

### Status Bar (`StatusBar`)
- Single-line label at window bottom, extends `Label` directly.
- Green text (`#2e7d32`) on success, red text (`#d32f2f`) on error, blue text (`#1976d2`) for info.
- Background: `#f5f5f5`.
- Examples:
  - `✓ Memory initialized (1000 units) — 3 hole(s) ready`
  - `✓ Process P1 allocated successfully (Best-Fit)`
  - `❌ Process P3 does not fit — no suitable hole found`
  - `✓ Process P1 deallocated — 2 hole(s) merged`
  - `❌ PID not found`
  - `System ready. Enter memory details and click 'Initialize Setup'.`

---

## 11. Error & Edge Cases

| Scenario                              | GUI Response                                                    |
|---------------------------------------|-----------------------------------------------------------------|
| Segment too large for any hole        | Red StatusBar: "❌ Process [PID] does not fit" + rollback + coalesce |
| Allocation would exceed total memory  | Red StatusBar: same as above + rollback + coalesce              |
| Deallocating non-existent PID         | Red StatusBar: "❌ PID not found"                               |
| Null or empty PID on deallocate       | Red StatusBar: "❌ Invalid PID"                                 |
| Null process or zero segments         | Red StatusBar: "❌ Invalid process"                             |
| Empty total memory field              | Alert dialog: "Please enter the total memory size."            |
| Missing start or size for a hole row  | Alert dialog: "H[N]: Both Start and Size are required."        |
| Hole exceeds total memory             | Alert dialog: "H[N]: Hole exceeds total memory."               |
| No holes defined                      | Alert dialog: "Please define at least one hole."               |
| Empty PID in process dialog           | Alert dialog: "Process ID cannot be empty"                     |
| No segments in process dialog         | Alert dialog: "Process must have at least one segment"         |
| Invalid number in any field           | Alert dialog: "Invalid number format" / "Invalid size"         |

---

## 12. Technology Stack

| Component      | Technology                                              |
|----------------|---------------------------------------------------------|
| Language       | Java 17+                                                |
| GUI Framework  | JavaFX 17+                                              |
| Build Tool     | Maven with `javafx-maven-plugin`                        |
| Data Structures| `ArrayList`, `HashMap`, `ObservableList`, `Comparator`  |
| Design Patterns| Strategy, Singleton, Composite, Observer, MVC           |
| Packaging      | Shade plugin (`dependency-reduced-pom.xml`) or runnable JAR |

---

## 13. Testing Strategy

| Test Case                                   | Expected Outcome                                                |
|---------------------------------------------|-----------------------------------------------------------------|
| Initialize with 3 holes → canvas shows layout | Holes appear as light-gray blocks; gaps as dark-gray UNAVAILABLE |
| First-Fit GUI: allocate 3 processes         | Segments fill first available holes; canvas redraws correctly   |
| Best-Fit GUI: fragmented memory             | Tighter packing; canvas shows denser allocation                 |
| Deallocate P1 → canvas holes merge          | Adjacent freed holes merge into one; holes table updates        |
| Oversized segment process                   | Red StatusBar; canvas unchanged (rollback + coalesce verified)  |
| Rapid alloc/dealloc cycles                  | Canvas + holes table + segment table stay consistent            |
| Form validation: empty segment name         | Alert dialog shown; process not created                         |
| Process selector in RightPanel              | Segment table updates independently of deallocation ComboBox   |
| validateMemoryState() after operations      | Total used ≤ totalMemory; no overlapping holes                  |
| Reset and reinitialize                      | All state cleared; UI shows fresh layout                        |
