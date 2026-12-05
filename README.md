# SortLab Pro

A Java Swing visualizer for **12 sorting algorithms**, **3 graph algorithms** (Dijkstra, Prim, Kruskal) and **3 data structures** (Stack, Queue, Linked List) with animations, sound, a benchmark mode and PNG export.

## Run it

Needs Java 11 or newer (JDK).

```bash
javac -d out src/sortlab/*.java
java -cp out sortlab.SortingVisualizer
```

## The 6 modules and their files

| # | Module | Files (`src/sortlab/`) | Owner |
|---|---|---|---|
| 1 | **Sorting Engine** - Bubble, Selection, Insertion, Shell, Merge, Quick, Heap, Cocktail Shaker, Comb, Counting, Radix, BST sort | `SortingBasic`, `SortingAdvanced`, `SortingLinear`, `TreeNode` | Member 1 |
| 2 | **Graph Algorithm Engine** - Dijkstra, Prim, Kruskal | `GraphGeometry`, `GraphModel`, `GraphAlgorithms` | Member 1 |
| 3 | **Data Structures Module** - Stack (plates), Queue (people), Linked List (train) | `StructuresModel`, `StructuresCanvas`, `StructuresPanel` | Member 2 |
| 4 | **Visualization & Rendering Layer** - Bars, Spectrum, Dots, Line, Penguins, animation drawing | `AnimationEngine`, `RenderingCanvas`, `RenderingInsight`, `Chip` | Member 2 |
| 5 | **Insight & Analytics Panels** - pseudocode, complexity cards, run history, benchmark | `Algorithm`, `AnalyticsPanels`, `BenchmarkEngine`, `RunRecord`, `BenchRow`, `BenchmarkPanel` | Member 2 |
| 6 | **User Interface & Control Layer** - mode selector, controls, custom data, sound, PNG export, shortcuts | `SortingVisualizer`, `VisualizerCore`, `Theme`, `UiKit`, `RoundedButton`, `PillLabel`, `SlimProgressBar`, `SlimScrollBarUI`, `SidebarContent`, `Sonifier` | Member 1 |

## How the files fit together

The original program was one 9,000-line class. To split it into files **without changing behaviour**, the shared state and the modules are stacked as a chain of abstract classes, each extending the one below it:

```
JFrame
 └ VisualizerCore        (6)  shared state
    └ AnimationEngine    (4)  swap / pause / step primitives
       └ SortingBasic    (1)
          └ SortingAdvanced (1)
             └ SortingLinear (1)
                └ GraphModel (2)
                   └ GraphAlgorithms (2)
                      └ AnalyticsPanels (5)
                         └ BenchmarkEngine (5)
                            └ RenderingCanvas (4)
                               └ RenderingInsight (4)
                                  └ SortingVisualizer (6)  window + main()
```

`StructuresPanel` (module 3) is independent: it only needs `Theme`, `UiKit` and `RoundedButton`, and talks to the window through one callback. Because each class needs the ones below it, files must be added to the repo in the order given in [GIT_WORKFLOW.md](GIT_WORKFLOW.md).

## Controls

Start / Pause / Step / Stop / Reset / New array, Custom data, Benchmark, Export PNG, Sound on/off. Mode selector switches between Sorting, Graphs and Data Structures. Space starts, B runs the benchmark.
