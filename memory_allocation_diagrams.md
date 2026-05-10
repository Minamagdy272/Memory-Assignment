# Memory Allocation System — UML & Interaction Diagrams (Mermaid)
## JavaFX GUI Edition

---

## Diagram 1 — Class Diagram (UML)

```mermaid
classDiagram
    direction TB

    class Segment {
        -String name
        -int size
        -int baseAddress
        -int limit
        +Segment(String name, int size)
        +getName() String
        +getSize() int
        +getBaseAddress() int
        +setBaseAddress(int baseAddress)
        +getLimit() int
        +setLimit(int limit)
        +validateOffset(int offset) boolean
        +toString() String
    }

    class Hole {
        -int start
        -int size
        +Hole(int start, int size)
        +getStart() int
        +setStart(int start)
        +getSize() int
        +setSize(int size)
        +getEnd() int
        +toString() String
    }

    class MemoryBlock {
        -int start
        -int end
        -String label
        -BlockType type
        -String pid
        +MemoryBlock(int start, int end, String label, BlockType type, String pid)
        +getStart() int
        +getEnd() int
        +getSize() int
        +getLabel() String
        +getType() BlockType
        +getPid() String
        +toString() String
    }

    class BlockType {
        <<enumeration>>
        OS
        ALLOCATED
        HOLE
        UNAVAILABLE
    }

    class Process {
        -String pid
        -List~Segment~ segments
        +Process(String pid)
        +getPid() String
        +addSegment(Segment segment)
        +getSegments() List~Segment~
        +getSegmentCount() int
        +getTotalSize() int
        +toString() String
    }

    class SegmentTable {
        -String pid
        -List~SegmentEntry~ entries
        +SegmentTable(String pid)
        +getPid() String
        +addEntry(String segmentName, int baseAddress, int limit)
        +getEntries() List~SegmentEntry~
    }

    class SegmentEntry {
        -String segmentName
        -int baseAddress
        -int limit
        +SegmentEntry(String segmentName, int baseAddress, int limit)
        +getSegmentName() String
        +getBaseAddress() int
        +getLimit() int
    }

    class AllocationStrategy {
        <<interface>>
        +findHole(List~Hole~ holes, int segmentSize) Hole
        +getStrategyName() String
    }

    class FirstFitStrategy {
        +findHole(List~Hole~ holes, int segmentSize) Hole
        +getStrategyName() String
        +toString() String
    }

    class BestFitStrategy {
        +findHole(List~Hole~ holes, int segmentSize) Hole
        +getStrategyName() String
        +toString() String
    }

    class MemoryManager {
        -static MemoryManager instance
        -List~Hole~ freeHoles
        -List~Hole~ originalHoles
        -Map~String,List~Segment~~ allocated
        -AllocationStrategy strategy
        -int totalMemory
        -int osSize
        +getInstance() MemoryManager$
        +initialize(int totalMemory, List~Hole~ holes)
        +setStrategy(AllocationStrategy strategy)
        +allocate(Process process) boolean
        +deallocate(String pid) int
        +coalesce()
        +getMemoryLayout() List~MemoryBlock~
        +getSegmentTable(String pid) SegmentTable
        +getAllocatedPIDs() List~String~
        +getTotalMemory() int
        +getTotalFreeSpace() int
        +getFreeHoleCount() int
        +getFreeHoles() List~Hole~
        +getOriginalHoles() List~Hole~
        +reset()
        +validateMemoryState() boolean
    }

    class MemoryController {
        -MemoryManager manager
        -MemoryMapCanvas canvas
        -RightPanel rightPanel
        -StatusBar statusBar
        -ControlPanel controlPanel
        +MemoryController(MemoryMapCanvas, RightPanel, StatusBar, ControlPanel)
        +onMemoryInitialize(int totalMemory, List~Hole~ holes)
        +onAllocate(Process process)
        +onDeallocate(String pid)
        +onStrategyChange(AllocationStrategy strategy)
        +refreshUI()
        +getManager() MemoryManager
    }

    class MainWindow {
        -MemoryController controller
        +start(Stage primaryStage)
        -createMenuBar() MenuBar
        -showAbout()
        +main(String[] args)$
    }

    class MemoryMapCanvas {
        -Map~String,Color~ pidColorMap
        -Random random
        +MemoryMapCanvas()
        +draw(List~MemoryBlock~ layout, int totalMemory)
        -drawBlock(GraphicsContext gc, MemoryBlock block, double y, double height)
        -getBlockColor(MemoryBlock block) Color
        -generateColor(String pid) Color
    }

    class ProcessFormDialog {
        -TextField pidField
        -VBox segmentContainer
        +ProcessFormDialog()
        -addSegmentRow()
        -createProcess() Process
        -showAlert(String message)
    }

    class HoleFormDialog {
        -VBox holeContainer
        +HoleFormDialog()
        -addHoleRow()
        -createHoles() List~Hole~
        -showAlert(String message)
    }

    class RightPanel {
        -TableView~HoleTableRow~ holesTable
        -ComboBox~String~ processCombo
        -TableView~SegmentTableRow~ segmentTable
        -Runnable onProcessSelected
        +RightPanel()
        +updateHolesTable(List~Hole~ freeHoles, List~Hole~ originalHoles)
        +setOnProcessSelected(Runnable callback)
        +getSelectedProcessId() String
        +updateProcessCombo(ObservableList~String~ pids)
        +updateSegmentTable(SegmentTable segTable)
        +clearSegmentTable()
    }

    class SegmentTablePanel {
        -Label titleLabel
        -TableView~SegmentTableRow~ table
        +SegmentTablePanel()
        +update(SegmentTable segmentTable)
        +clear()
    }

    class ControlPanel {
        -TextField totalMemoryField
        -RadioButton firstFitBtn
        -RadioButton bestFitBtn
        -Button deallocateBtn
        -ComboBox~String~ pidCombo
        -MemoryController controller
        -TextField[] holeStartFields
        -TextField[] holeSizeFields
        +ControlPanel()
        +setController(MemoryController controller)
        +getSelectedPid() String
        +updatePidCombo(ObservableList~String~ pids)
        +getSelectedStrategy() AllocationStrategy
        -onInitializeSetup()
        -onAddProcess()
        -onDeallocate()
        -showAlert(String message)
    }

    class StatusBar {
        +StatusBar()
        +showSuccess(String message)
        +showError(String message)
        +showInfo(String message)
    }

    %% Model relationships
    Process "1" *-- "1..*" Segment : contains
    SegmentTable "1" *-- "1..*" SegmentEntry : contains
    MemoryBlock --> BlockType : has

    %% Strategy pattern
    AllocationStrategy <|.. FirstFitStrategy : implements
    AllocationStrategy <|.. BestFitStrategy : implements
    MemoryManager --> AllocationStrategy : uses
    MemoryManager "1" o-- "0..*" Hole : freeHoles
    MemoryManager "1" o-- "0..*" Hole : originalHoles
    MemoryManager "1" o-- "0..*" Segment : allocated
    MemoryManager ..> MemoryBlock : produces
    MemoryManager ..> SegmentTable : produces

    %% Controller wiring
    MemoryController --> MemoryManager : delegates to
    MemoryController --> MemoryMapCanvas : triggers draw
    MemoryController --> RightPanel : updates tables
    MemoryController --> StatusBar : shows result
    MemoryController --> ControlPanel : updates PID combo

    %% UI composition
    MainWindow *-- MemoryMapCanvas : contains
    MainWindow *-- ControlPanel : contains
    MainWindow *-- RightPanel : contains
    MainWindow *-- StatusBar : contains
    MainWindow --> MemoryController : creates
    ControlPanel --> ProcessFormDialog : opens
    ControlPanel --> MemoryController : receives events from
```

---

## Diagram 2 — Sequence Diagram: Memory Initialization (GUI Flow)

```mermaid
sequenceDiagram
    actor User
    participant CP as ControlPanel
    participant MC as MemoryController
    participant MM as MemoryManager
    participant Canvas as MemoryMapCanvas
    participant RP as RightPanel
    participant SB as StatusBar

    User->>CP: Enter total memory in TextField
    User->>CP: Fill inline hole rows (H1, H2, H3: start + size)
    User->>CP: Click "Initialize Setup"
    CP->>CP: onInitializeSetup() — parse & validate inputs
    CP->>MC: onMemoryInitialize(totalMemory, holes)

    MC->>MM: initialize(totalMemory, holes)
    MM->>MM: validate holes against OS block & total memory
    MM->>MM: populate freeHoles list
    MM->>MM: save originalHoles (deep copy)

    MM-->>MC: done
    MC->>SB: showSuccess("✓ Memory initialized (N units) — M hole(s) ready")
    MC->>MC: refreshUI()
    MC->>Canvas: draw(manager.getMemoryLayout(), totalMemory)
    MC->>RP: updateHolesTable(freeHoles, originalHoles)
    MC->>RP: updateProcessCombo(allocatedPIDs)
    MC->>CP: updatePidCombo(allocatedPIDs)
    Canvas-->>User: Initial memory map shown (holes + unavailable regions)
```

---

## Diagram 3 — Sequence Diagram: Process Allocation (GUI Flow)

```mermaid
sequenceDiagram
    actor User
    participant CP as ControlPanel
    participant PFD as ProcessFormDialog
    participant MC as MemoryController
    participant MM as MemoryManager
    participant ST as AllocationStrategy
    participant Canvas as MemoryMapCanvas
    participant RP as RightPanel
    participant SB as StatusBar

    User->>CP: Select strategy (RadioButton: First-Fit / Best-Fit)
    CP->>MC: onStrategyChange(FirstFitStrategy | BestFitStrategy)
    MC->>MM: setStrategy(strategy)

    User->>CP: Click "Add Process"
    CP->>PFD: open ProcessFormDialog
    User->>PFD: Enter PID, segment names & sizes
    PFD->>PFD: createProcess() — validate inputs
    PFD-->>CP: return Process object

    CP->>MC: onAllocate(process)
    MC->>MC: validate process (not null, has segments)
    MC->>MM: allocate(process)

    loop For each Segment in Process
        MM->>ST: findHole(freeHoles, segment.size)
        alt Hole found
            ST-->>MM: return Hole
            MM->>MM: validate proposedEnd ≤ totalMemory
            MM->>MM: setBaseAddress, setLimit on Segment
            MM->>MM: shrink or remove Hole from freeHoles
        else No hole found
            ST-->>MM: return null
            MM->>MM: ROLLBACK — restore holes for all allocated segments
            MM->>MM: coalesce()
            MM-->>MC: return false
            MC->>SB: showError("❌ Process [PID] does not fit — no suitable hole found")
        end
    end

    MM->>MM: add PID → segments to allocated map
    MM-->>MC: return true
    MC->>SB: showSuccess("✓ Process [PID] allocated successfully (Strategy)")
    MC->>MC: refreshUI()
    MC->>Canvas: draw(manager.getMemoryLayout(), totalMemory)
    MC->>RP: updateHolesTable(freeHoles, originalHoles)
    MC->>RP: updateProcessCombo(allocatedPIDs)
    MC->>CP: updatePidCombo(allocatedPIDs)
    MC->>RP: updateSegmentTable(segmentTable) if process selected
    Canvas-->>User: Graphical memory map updated
    RP-->>User: Holes table & segment table updated
```

---

## Diagram 4 — Sequence Diagram: Process Deallocation (GUI Flow)

```mermaid
sequenceDiagram
    actor User
    participant CP as ControlPanel
    participant MC as MemoryController
    participant MM as MemoryManager
    participant Canvas as MemoryMapCanvas
    participant RP as RightPanel
    participant SB as StatusBar

    User->>CP: Select PID from deallocation ComboBox
    User->>CP: Click "Deallocate"
    CP->>MC: onDeallocate(pid)
    MC->>MC: validate PID (not null/empty)

    MC->>MM: deallocate(pid)
    alt PID exists in allocated table
        MM->>MM: remove PID from allocated map, get segments
        loop For each Segment
            MM->>MM: create Hole(segment.baseAddress, segment.size)
            MM->>MM: add Hole to freeHoles
        end
        MM->>MM: record beforeCount = freeHoles.size()
        MM->>MM: coalesce()
        MM->>MM: record afterCount = freeHoles.size()
        note over MM: Sort holes by address, merge adjacent holes
        MM-->>MC: return mergedCount (beforeCount - afterCount)
        MC->>SB: showSuccess("✓ Process [PID] deallocated — N hole(s) merged")
    else PID not found
        MM-->>MC: return -1
        MC->>SB: showError("❌ PID not found")
    end

    MC->>MC: refreshUI()
    MC->>Canvas: draw(manager.getMemoryLayout(), totalMemory)
    MC->>RP: updateHolesTable(freeHoles, originalHoles)
    MC->>RP: updateProcessCombo(allocatedPIDs)
    MC->>CP: updatePidCombo(allocatedPIDs)
    Canvas-->>User: Updated memory map displayed
```

---

## Diagram 5 — Flowchart: Allocation Algorithm (GUI-Triggered)

```mermaid
flowchart TD
    A([User clicks 'Add Process' in ControlPanel]) --> B[ProcessFormDialog opens]
    B --> C[User enters PID + segment names & sizes]
    C --> D{Form valid?}
    D -- No --> D2[showAlert — return null]
    D -- Yes --> E[Process object returned to ControlPanel]
    E --> F[ControlPanel calls controller.onAllocate]
    F --> G{Process null or empty?}
    G -- Yes --> G2[StatusBar: ❌ Invalid process]
    G -- No --> H[MemoryManager.allocate called]

    H --> I[Get next unallocated Segment]
    I --> J{Strategy?}
    J -- First-Fit --> K[Scan holes from lowest address — return first fit]
    J -- Best-Fit --> L[Scan ALL holes — return smallest fit]

    K --> M{Hole found?}
    L --> M

    M -- No --> FAIL
    M -- Yes --> N{proposedEnd ≤ totalMemory?}
    N -- No --> FAIL
    N -- Yes --> O[Set segment.baseAddress & segment.limit]
    O --> P[Shrink or remove Hole from freeHoles]
    P --> Q{More Segments?}

    Q -- Yes --> I
    Q -- No --> SUCCESS

    SUCCESS([Add PID to allocated map]) --> R[StatusBar: ✓ Success]
    R --> S[refreshUI — Canvas + RightPanel + ControlPanel]

    FAIL([Rollback: restore holes for all segments + coalesce]) --> T[StatusBar: ❌ Does Not Fit]
    T --> U[refreshUI — Canvas unchanged]
```

---

## Diagram 6 — Flowchart: Deallocation & Coalescing (GUI-Triggered)

```mermaid
flowchart TD
    A([User selects PID + clicks Deallocate]) --> B{PID null or empty?}
    B -- Yes --> ERR1([StatusBar: ❌ Invalid PID])
    B -- No --> C[controller.onDeallocate called]

    C --> D[MemoryManager.deallocate called]
    D --> E{PID in allocated table?}
    E -- No --> ERR2([deallocate returns -1])
    ERR2 --> ERR3([StatusBar: ❌ PID not found])
    E -- Yes --> F[Remove PID from allocated, retrieve segments]

    F --> G[For each Segment: create Hole at baseAddress with size]
    G --> H[Add all new Holes to freeHoles]
    H --> I[Record beforeCount = freeHoles.size]

    I --> J[coalesce: Sort freeHoles by start address]
    J --> K[i = 0]

    K --> L{i < holes.size - 1?}
    L -- No --> DONE
    L -- Yes --> M{current.end == next.start?}
    M -- Yes --> N[Merge: current.size += next.size — remove next]
    N --> O[i = i - 1 — recheck position]
    O --> L
    M -- No --> P[i = i + 1]
    P --> L

    DONE([Return mergedCount]) --> Q[StatusBar: ✓ Deallocated — N holes merged]
    Q --> R[refreshUI]
    R --> S[Canvas redraws + RightPanel + ControlPanel PID lists updated]

    ERR3 --> R2[refreshUI]
```

---

## Diagram 7 — State Diagram: Memory Block Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Unavailable : MemoryManager initialized\n(gap regions not covered by holes)

    [*] --> Free : initialize() called\n(holes entered via ControlPanel inline fields)

    Free --> Allocated : Process added via ProcessFormDialog\nstrategy finds suitable hole

    Allocated --> Free : User deallocates process\n(segment converted back to hole)

    Free --> Merged : coalesce() called after dealloc\n(adjacent holes merged)
    Merged --> Free : Treated as a single larger hole\n(canvas shows one light-gray block)

    Allocated --> RollbackPending : Strategy returns null\nfor a segment (no hole fits)
    RollbackPending --> Free : All partial allocations reversed\ncoalesce() called on rollback

    Unavailable --> Unavailable : Regions outside defined holes\nremain unavailable (dark gray)
```

---

## Diagram 8 — Component / Package Diagram (JavaFX GUI)

```mermaid
graph TB
    subgraph ui["UI Layer (JavaFX)"]
        MW["MainWindow\n(Application + BorderPane)"]
        MC2["MemoryMapCanvas\n(Canvas + GraphicsContext)"]
        CP["ControlPanel\n(VBox + inline holes + buttons)"]
        RP["RightPanel\n(VBox: HolesTable + SegmentTable)"]
        STP["SegmentTablePanel\n(TableView — standalone)"]
        PFD["ProcessFormDialog\n(Dialog<Process>)"]
        HFD["HoleFormDialog\n(Dialog<List<Hole>>)"]
        SB["StatusBar\n(extends Label)"]
    end

    subgraph ctrl["Controller Layer"]
        MC["MemoryController"]
    end

    subgraph strategy["Strategy Layer"]
        AS["«interface»\nAllocationStrategy"]
        FF["FirstFitStrategy"]
        BF["BestFitStrategy"]
    end

    subgraph manager["Manager Layer"]
        MM["MemoryManager\n(Singleton)"]
    end

    subgraph model["Model Layer"]
        P["Process"]
        S["Segment"]
        H["Hole"]
        ST["SegmentTable\n+ SegmentEntry"]
        MB["MemoryBlock\n+ BlockType enum"]
    end

    MW --> MC2
    MW --> CP
    MW --> RP
    MW --> SB
    MW --> MC

    CP --> PFD
    CP --> MC

    MC --> MM
    MC --> MC2
    MC --> RP
    MC --> SB
    MC --> CP

    MM --> AS
    AS --> FF
    AS --> BF
    MM --> H
    MM --> S
    MM --> MB
    MM --> ST

    P --> S
```

---

## Diagram 9 — Use Case Diagram (GUI Operations)

```mermaid
graph LR
    User(["👤 User"])

    subgraph Memory Allocation System - JavaFX GUI
        UC1["Initialize Memory\n(TextField + inline hole rows\n+ Initialize Setup button)"]
        UC2["Add & Allocate Process\n(ProcessFormDialog → auto-allocate)"]
        UC3["Select Allocation Strategy\n(RadioButton: First-Fit / Best-Fit)"]
        UC5["View Memory Map\n(MemoryMapCanvas live update)"]
        UC6["View Segment Table\n(RightPanel: ComboBox + TableView)"]
        UC7["Deallocate Process\n(ControlPanel: ComboBox + Deallocate)"]
        UC8["Coalesce Holes\n(auto-triggered on dealloc & rollback)"]
        UC9["View Holes Table\n(RightPanel: aggregated by original holes)"]
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC6
    User --> UC7

    UC1 -..->|includes| UC5
    UC1 -..->|includes| UC9
    UC2 -..->|includes| UC5
    UC2 -..->|includes| UC9
    UC7 -..->|includes| UC8
    UC8 -..->|includes| UC5
    UC8 -..->|includes| UC9
    UC3 -..->|precedes| UC2
```
