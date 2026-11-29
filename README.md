# Linked List Visualizer

An interactive Java desktop app that shows, step by step, how singly, doubly and circularly linked lists work. Every operation runs on a real linked list written from scratch; the app records a snapshot after each pointer change and plays those snapshots back as an animation, with the matching pseudocode line highlighted.

The three list classes follow the CS121 lecture implementations (Linked Lists, sections 3.2 to 3.6 of the textbook): generic classes with a nested `Node<E>`, the same fields, method names and special cases. The only additions are `rec.*` calls that record a step for the animation, plus a few extra operations for the visualizer.

## Requirements

- **JDK 17 or newer** (tested on JDK 21). Check with `java -version` and `javac -version`.
- No other libraries. The UI is Swing, which ships with the JDK.

## Running the app

**Easiest: the prebuilt JAR**

```
java -jar LinkedListVisualizer.jar
```

On most systems you can also double-click `LinkedListVisualizer.jar`.

**From source with the scripts** (compiles, then starts the app)

- Windows: double-click `run.bat`, or run it from a terminal
- macOS / Linux: `./run.sh` (run `chmod +x run.sh` once if needed)

**From source by hand** (from the project folder)

```
javac --release 17 -d out -sourcepath src src/linkedlistviz/App.java
java -cp out linkedlistviz.App
```

On Windows, use `src\linkedlistviz\App.java` in the first command.

## Running the tests

```
./test.sh          (macOS / Linux)
test.bat           (Windows)
```

The tests run 5,000 random operations on each list type next to a `java.util.ArrayList` and check, after every operation, that the contents, sizes and return values match, that the internal pointers are consistent (tail, prev links, circular closure), and that the last animation frame shows exactly the real list. They also check that the same generic classes work with `String` values. Pass a number to use a different random seed, for example `./test.sh 7`.

## How to use it

1. Pick a **list type** (Singly, Doubly or Circular). Switching keeps the current values, so you can run the same method on each type and compare.
2. Every method has its own input boxes, and only asks for what it needs:
   - `addFirst( value )`, `addLast( value )`, `search( value )`, `removeValue( value )` take a value (up to 4 characters, usually a number).
   - `add( i, value )` takes a position and a value; `remove( i )` takes a position. Positions start at 0 (the `[0]`, `[1]`, ... labels above the nodes).
   - `first()`, `last()`, `removeFirst()`, `removeLast()`, `traverse()`, `reverse()` and `rotate()` need nothing.
3. Type into the boxes and click the method name (or press Enter). The animation starts playing (turn off **Auto-play** to step manually).
4. Move through the steps:

| Control | What it does |
| --- | --- |
| \|< / Back / Next / >\| | First step, previous step, next step, final state |
| Play / Pause | Plays the steps at the chosen speed |
| Step slider | Drag to jump to any step |
| Speed slider | Time between steps while playing |
| Instant mode | Skip the animation and show the result straight away |

Keyboard: Left and Right arrows step, Space plays or pauses, Home and End jump to the first or last step.

The right panel shows the method that just ran with its complexity (green for O(1), amber for O(n)), one line on why it costs that, how the three list types compare for that method, the pseudocode with the current line highlighted, and a short note about the selected list type.

**Reading the drawing**

- Each box is a node: `[ value | next ]`, or `[ prev | value | next ]` for the doubly linked list. A slash in a pointer cell means `null`.
- Blue labels are the list's own fields (`head`, `tail`, `header`, `trailer`). Orange labels are local variables in the running code (`walk`, `newest`, `curr`, ...).
- A new node floats above the place it is being linked into. A node being removed drops below the list and turns red.
- `[0]`, `[1]`, ... are the current indexes.

The list holds at most 16 values so every node stays readable. Long lists are zoomed out to fit, and scroll sideways when needed. For a presentation, 5 to 8 values works best.

## Operations

| Operation | Singly | Doubly | Circular |
| --- | --- | --- | --- |
| first() | O(1) | O(1) | O(1) |
| last() | O(1) | O(1) | O(1) |
| addFirst(v) | O(1) | O(1) | O(1) |
| addLast(v) | O(1) | O(1) | O(1) |
| add(i, v) | O(n) | O(n) | O(n) |
| removeFirst() | O(1) | O(1) | O(1) |
| removeLast() | O(n) | O(1) | O(n) |
| remove(i) | O(n) | O(n) | O(n) |
| removeValue(v) | O(n) | O(n) | O(n) |
| search(v) | O(n) | O(n) | O(n) |
| traverse() | O(n) | O(n) | O(n) |
| reverse() | O(n) | O(n) | O(n) |
| rotate() | - | - | O(1) |

`first()`, `last()`, `addFirst`, `addLast`, `removeFirst`, `removeLast` and `rotate` are the lecture's interface. The singly linked list keeps `head`, `tail` and `size`; the doubly linked list uses `header` and `trailer` sentinels with the private helpers `addBetween` and `remove(node)`; the circularly linked list stores only `tail` (the head is `tail.next`) and implements `addLast` as `addFirst(e)` followed by `tail = tail.next`. `add(i)`, `remove(i)`, `removeValue`, `search`, `traverse` and `reverse` are extras for the visualizer.

## Project structure

```
src/linkedlistviz/
  App.java                     entry point
  model/                       the real linked lists (generic, each with its own nested Node<E>)
    VisualLinkedList.java      base class: the operations every list supports
    SinglyLinkedList.java      head, tail, size
    DoublyLinkedList.java      header and trailer sentinels, addBetween, remove(node)
    CircularlyLinkedList.java  tail only, rotate
    ListKind.java
  step/                        recording what happened
    Recorder.java              takes a snapshot after each pointer change, computes a stable layout
    Step.java, Snapshot.java, NodeView.java, Slot.java, OperationRun.java
    Linkable.java, StructureView.java   interfaces so this package does not depend on the model
  ui/                          Swing interface
    MainWindow.java            wires everything together
    ListCanvas.java            draws and animates the diagram
    StepPlayer.java            next / back / play / jump
    ControlBar.java            list type and one chip per method, each with its own inputs
    PlaybackBar.java           caption and playback controls
    CodePanel.java             complexity of the running method, pseudocode, concept note
    FlatButton.java, HintField.java   flat buttons and input boxes
    Theme.java                 colours and fonts
test/linkedlistviz/model/
  ListTests.java               randomized correctness tests (no JUnit needed)
```

**How it fits together:** a button calls an operation on the real list (`model`). The list changes its pointers and, after each change, calls the `Recorder` (`step`), which saves a full snapshot of every reachable node and every pointer variable. The finished list of steps goes to the `StepPlayer` (`ui`), which drives the canvas and the code panel. Because the drawing is built from the real nodes, it can never disagree with what the code did.
