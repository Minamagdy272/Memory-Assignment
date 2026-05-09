# Memory Allocation System — UML & Interaction Diagrams (Mermaid)
## JavaFX GUI Edition

---

## Diagram 1 — Class Diagram (UML)

```mermaid
classDiagram
    direction TB

    class Segment {
        +String name
        +int size
        +int baseAddress
        +int limit
        +validateOffset(int offset) boolean
    }

    class Hole {
        +int start
        +int size
        +Hole(int start, int size)
    }

    class MemoryBlock {
        +int start
        +int end
        +String label
        +BlockType type
        +String pid
    }

    class Process {
        +String pid
        +List~Segment~ segments
        +addSegment(Segment s)
        +getSegments() List~Segment~
    }

    class SegmentTable {
        +String pid
        +Map~String,Segment~ table
        +addEntry(Segment s)
    }

    class AllocationStrategy {
        <<interface>>
        +findHole(List~Hole~ holes, int size) Hole
    }

    class FirstFitStrategy {
        +findHole(List~Hole~ holes, int size) Hole
    }

    class BestFitStrategy {
        +findHole(List~Hole~ holes, int size) Hole
    }

    class MemoryManager {
        -static MemoryManager instance
        -List~Hole~ freeHoles
        -Map~String,List~Segment~~ allocated
        -AllocationStrategy strategy
        -int totalMemory
        +getInstance() MemoryManager
        +setStrategy(AllocationStrategy s)
        +allocate(Process p) boolean
        +deallocate(String pid)
        +coalesce()
        +getMemoryLayout() List~MemoryBlock~
        +getSegmentTable(String pid) SegmentTable
        +getAllocatedPIDs() List~String~
    }

    class MemoryController {
        -MemoryManager manager
        -MemoryMapCanvas canvas
        -SegmentTablePanel tablePanel
        -StatusBar statusBar
        -ComboBox pidSelector
        +onAllocate(Process p)
        +onDeallocate(String pid)
        +onStrategyChange(AllocationStrategy s)
        -refreshUI()
    }

    class MainWindow {
        +start(Stage stage)
        +initLayout()
    }

    class MemoryMapCanvas {
        -GraphicsContext gc
        -int totalMemory
        +draw(List~MemoryBlock~ layout)
        -drawBlock(MemoryBlock block, double y, double h)
    }

    class ProcessFormDialog {
        +showAndWait() Optional~Process~
        -addSegmentRow()
        -validateInputs() boolean
    }

    class HoleFormDialog {
        +showAndWait() Optional~List~Hole~~
        -addHoleRow()
    }

    class SegmentTablePanel {
        -TableView table
        +update(SegmentTable st)
        +clear()
    }

    class ControlPanel {
        -RadioButton firstFitBtn
        -RadioButton bestFitBtn
        -Button allocateBtn
        -Button deallocateBtn
        -ComboBox~String~ pidCombo
        +setController(MemoryController c)
    }

    class StatusBar {
        -Label label
        +showSuccess(String msg)
        +showError(String msg)
    }

    %% Model relationships
    Process "1" *-- "1..*" Segment : contains
    Process "1" --> "1" SegmentTable : generates
    SegmentTable "1" o-- "1..*" Segment : references

    %% Strategy pattern
    AllocationStrategy <|.. FirstFitStrategy : implements
    AllocationStrategy <|.. BestFitStrategy : implements
    MemoryManager --> AllocationStrategy : uses
    MemoryManager "1" o-- "0..*" Hole : freeHoles
    MemoryManager "1" o-- "0..*" Segment : allocated
    MemoryManager ..> MemoryBlock : produces

    %% MVC wiring
    MemoryController --> MemoryManager : delegates to
    MemoryController --> MemoryMapCanvas : triggers draw
    MemoryController --> SegmentTablePanel : triggers update
    MemoryController --> StatusBar : shows result
    MemoryController --> ControlPanel : receives events from

    %% UI composition
    MainWindow *-- MemoryMapCanvas : contains
    MainWindow *-- ControlPanel : contains
    MainWindow *-- SegmentTablePanel : contains
    MainWindow *-- StatusBar : contains
    MainWindow --> MemoryController : creates
    ControlPanel --> ProcessFormDialog : opens
    ControlPanel --> HoleFormDialog : opens
```

---

## Diagram 2 — Sequence Diagram: Process Allocation (GUI Flow)

```mermaid
sequenceDiagram
    actor User
    participant CP as ControlPanel
    participant PFD as ProcessFormDialog
    participant MC as MemoryController
    participant MM as MemoryManager
    participant ST as AllocationStrategy
    participant Canvas as MemoryMapCanvas
    participant Table as SegmentTablePanel
    participant SB as StatusBar

    User->>CP: Click "Add Process"
    CP->>PFD: open dialog
    User->>PFD: Enter PID, segment names & sizes
    PFD-->>MC: return Process object

    User->>CP: Select strategy (RadioButton)
    CP->>MC: onStrategyChange(FirstFit | BestFit)
    MC->>MM: setStrategy(strategy)

    User->>CP: Click "Allocate"
    CP->>MC: onAllocate(process)
    MC->>MM: allocate(process)

    loop For each Segment in Process
        MM->>ST: findHole(freeHoles, segment.size)
        alt Hole found
            ST-->>MM: return Hole
            MM->>MM: assign baseAddress, shrink/remove Hole
            MM->>MM: add Segment to allocated table
        else No hole found
            ST-->>MM: return null
            MM->>MM: ROLLBACK all segments for this process
            MM-->>MC: return false
            MC->>SB: showError("❌ Process [PID] does not fit")
        end
    end

    MM-->>MC: return true
    MC->>SB: showSuccess("✓ Process [PID] allocated")
    MC->>Canvas: draw(manager.getMemoryLayout())
    MC->>Table: update(manager.getSegmentTable(pid))
    Canvas-->>User: Graphical memory map updated
    Table-->>User: Segment table populated
```

---

## Diagram 3 — Sequence Diagram: Process Deallocation (GUI Flow)

```mermaid
sequenceDiagram
    actor User
    participant CP as ControlPanel
    participant MC as MemoryController
    participant MM as MemoryManager
    participant Canvas as MemoryMapCanvas
    participant Table as SegmentTablePanel
    participant SB as StatusBar

    User->>CP: Select PID from ComboBox
    User->>CP: Click "Deallocate"
    CP->>MC: onDeallocate(pid)

    MC->>MM: deallocate(pid)
    MM->>MM: retrieve all Segments for PID

    loop For each Segment
        MM->>MM: create Hole(segment.baseAddress, segment.size)
        MM->>MM: add Hole to freeHoles
    end

    MM->>MM: remove PID from allocated table
    MM->>MM: coalesce()
    note over MM: Sort holes by address\nMerge adjacent holes

    MM-->>MC: done (N holes merged)
    MC->>SB: showSuccess("✓ Process [PID] deallocated")
    MC->>Canvas: draw(manager.getMemoryLayout())
    note over Canvas: Merged holes shown as\none larger gray block
    MC->>Table: clear()
    MC->>CP: refresh pidCombo (remove PID)
    Canvas-->>User: Updated memory map displayed
```

---

## Diagram 4 — Sequence Diagram: Initialization (Set Memory + Holes via GUI)

```mermaid
sequenceDiagram
    actor User
    participant CP as ControlPanel
    participant HFD as HoleFormDialog
    participant MC as MemoryController
    participant MM as MemoryManager
    participant Canvas as MemoryMapCanvas
    participant SB as StatusBar

    User->>CP: Enter total memory size in TextField
    User->>CP: Click "Add Holes"
    CP->>HFD: open dialog
    User->>HFD: Enter start address + size for each hole
    HFD-->>MC: return List~Hole~

    MC->>MM: initialize(totalMemory, holes)
    MM->>MM: set totalMemory
    MM->>MM: populate freeHoles list
    MM->>MM: reserve OS block at address 0

    MM-->>MC: done
    MC->>Canvas: draw(manager.getMemoryLayout())
    MC->>SB: showSuccess("✓ Memory initialized — N holes ready")
    Canvas-->>User: Initial memory map shown (OS block + holes)
```

---

## Diagram 5 — Flowchart: Allocation Algorithm (GUI-Triggered)

```mermaid
flowchart TD
    A([User clicks Allocate in GUI]) --> B[ProcessFormDialog returns Process]
    B --> C[MemoryController.onAllocate]
    C --> D[MM.setStrategy from RadioButton selection]
    D --> E[Get next unallocated Segment]

    E --> F{Strategy?}
    F -- First-Fit --> G[Scan holes from lowest address]
    F -- Best-Fit  --> H[Scan ALL holes, track smallest fit]

    G --> I{Hole size ≥ Segment size?}
    H --> J{Smallest fitting hole found?}

    I -- Yes --> K[Assign baseAddress to Segment]
    I -- No  --> G2[Move to next hole]
    G2 --> I

    J -- Yes --> K
    J -- No  --> FAIL

    K --> L[Shrink or remove Hole from freeHoles]
    L --> M[Add Segment to Allocated Table]
    M --> N{More Segments?}

    N -- Yes --> E
    N -- No  --> SUCCESS

    SUCCESS([Allocation Complete]) --> O[StatusBar: ✓ Success]
    O --> P[MemoryMapCanvas.draw]
    P --> Q[SegmentTablePanel.update]

    FAIL([Rollback all segments]) --> R[StatusBar: ❌ Does Not Fit]
    R --> S[Canvas unchanged]
```

---

## Diagram 6 — Flowchart: Deallocation & Coalescing (GUI-Triggered)

```mermaid
flowchart TD
    A([User selects PID + clicks Deallocate]) --> B{PID in allocated table?}
    B -- No  --> ERR([StatusBar: ❌ PID not found])
    B -- Yes --> C[Retrieve all Segments for PID]

    C --> D[For each Segment: create Hole at baseAddress with size]
    D --> E[Add all new Holes to freeHoles]
    E --> F[Remove PID from allocated table]

    F --> G[Sort freeHoles by start address]
    G --> H[i = 0]

    H --> I{i < holes.size - 1?}
    I -- No --> DONE

    I -- Yes --> J{holes_i.end == holes_i+1.start?}
    J -- Yes --> K[Merge: holes_i.size += holes_i+1.size\nRemove holes_i+1]
    K --> I
    J -- No  --> L[i = i + 1]
    L --> I

    DONE([Coalescing Complete]) --> M[StatusBar: ✓ Deallocated]
    M --> N[MemoryMapCanvas.draw]
    N --> O[ComboBox PID list updated]
```

---

## Diagram 7 — State Diagram: Memory Block Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Free : MM initialized\n(holes entered via HoleFormDialog)

    Free --> Allocated : ProcessFormDialog submitted\nstrategy finds suitable hole
    Allocated --> Free : User deallocates process\n(segment converted to hole)

    Free --> Merged : coalesce() called after dealloc\n(adjacent holes merged)
    Merged --> Free : Treated as a single larger hole\n(canvas shows one gray block)

    Allocated --> RollbackPending : Strategy returns null\nfor a segment (no hole fits)
    RollbackPending --> Free : All partial allocations reversed\nCanvas stays unchanged
```

---

## Diagram 8 — Component / Package Diagram (JavaFX GUI)

```mermaid
graph TB
    subgraph ui["UI Layer (JavaFX)"]
        MW["MainWindow\n(BorderPane App)"]
        MC2["MemoryMapCanvas\n(Canvas + GC)"]
        CP["ControlPanel\n(VBox + Buttons)"]
        STP["SegmentTablePanel\n(TableView)"]
        PFD["ProcessFormDialog\n(Dialog)"]
        HFD["HoleFormDialog\n(Dialog)"]
        SB["StatusBar\n(Label)"]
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
        ST["SegmentTable"]
        MB["MemoryBlock\n(DTO)"]
    end

    MW --> MC2
    MW --> CP
    MW --> STP
    MW --> SB
    MW --> MC

    CP --> PFD
    CP --> HFD
    CP --> MC

    MC --> MM
    MC --> MC2
    MC --> STP
    MC --> SB

    MM --> AS
    AS --> FF
    AS --> BF
    MM --> H
    MM --> S
    MM --> MB

    P --> S
    P --> ST
    ST --> S
```

---

## Diagram 9 — Use Case Diagram (GUI Operations)

```mermaid
graph LR
    User(["👤 User"])

    subgraph Memory Allocation System - JavaFX GUI
        UC1["Initialize Memory\n(TextField + HoleFormDialog)"]
        UC2["Add Process\n(ProcessFormDialog)"]
        UC3["Select Allocation Strategy\n(RadioButton: First-Fit / Best-Fit)"]
        UC4["Allocate Process\n(Allocate Button)"]
        UC5["View Memory Map\n(MemoryMapCanvas live update)"]
        UC6["View Segment Table\n(SegmentTablePanel + ComboBox)"]
        UC7["Deallocate Process\n(ComboBox + Deallocate Button)"]
        UC8["Coalesce Holes\n(auto-triggered on dealloc)"]
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC6
    User --> UC7

    UC4 -.->|includes| UC5
    UC7 -.->|includes| UC8
    UC8 -.->|includes| UC5
    UC2 -.->|precedes| UC4
    UC3 -.->|precedes| UC4
```
