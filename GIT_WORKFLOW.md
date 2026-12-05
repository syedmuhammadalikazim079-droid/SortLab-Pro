# Git workflow - 2 members, 3 modules each, 9 parts each

## 1. Who owns what

| | Member 1 (engines + app shell) | Member 2 (views + panels) |
|---|---|---|
| Modules | 1 Sorting Engine, 2 Graph Algorithm Engine, 6 User Interface & Control Layer | 3 Data Structures, 4 Visualization & Rendering, 5 Insight & Analytics Panels |
| Parts (commits) | 9 | 9 |
| Lines of code | about 4339 | about 5386 |

## 2. One-time setup

**Member 1** (creates the repo)
```bash
cd SortLabPro
git init -b main
git add README.md .gitignore GIT_WORKFLOW.md tools
git commit -m "chore: add README, .gitignore and git workflow"
git remote add origin https://github.com/<member1-username>/SortLabPro.git
git push -u origin main
```
Then on GitHub: *Settings -> Collaborators -> Add people* -> Member 2.

**Member 2**
```bash
git clone https://github.com/<member1-username>/SortLabPro.git
cd SortLabPro
```
Copy the same `src/` folder into the clone **but do not commit it all at once** - commit it step by step (section 3).

Set your own name once on each machine:
```bash
git config user.name "Your Name"
git config user.email "you@example.com"
```

## 3. How to commit your part (9 parts each)

All 30 files are already written. Each "part" is one commit that adds the next file(s). The helper script stages the right files and writes the commit heading for you:

```bash
bash tools/commit_step.sh A1      # Member 1 uses A1..A9
bash tools/commit_step.sh B1      # Member 2 uses B1..B9
git pull --rebase origin main   # get your partner's latest commits first
git push origin main
```

**Why there is a fixed order:** the code is built as a chain (each class extends the one before it), so a commit only compiles when the files below it are already in the repo. The order below was checked: **the project compiles after every single step.** Wait for your turn (pull first, then push).

| # | Step | Module | Files | Commit heading |
|---|---|---|---|---|
| 1 | A1 | Module 6 - UI & Control | Theme.java, UiKit.java, RoundedButton.java, PillLabel.java, SlimProgressBar.java, SlimScrollBarUI.java, SidebarContent.java, Sonifier.java | feat(ui): add theme, styled controls and sound toolkit |
| 2 | B1 | Module 5 - Insight & Analytics | Algorithm.java, RunRecord.java, BenchRow.java, BenchmarkPanel.java | feat(analytics): add algorithm catalogue, run records and benchmark ranking panel |
| 3 | B2 | Module 3 - Data Structures | StructuresModel.java | feat(ds): add data-structure model and stack/queue/list operations |
| 4 | B3 | Module 3 - Data Structures | StructuresCanvas.java | feat(ds): add animated canvas for plates, queue counter and train |
| 5 | B4 | Module 3 - Data Structures | StructuresPanel.java | feat(ds): assemble Data Structures panel with controls and info view |
| 6 | A2 | Module 6 - UI & Control | VisualizerCore.java, TreeNode.java | feat(core): add shared application state and BST node type |
| 7 | B5 | Module 4 - Visualization & Rendering | AnimationEngine.java | feat(render): add animation primitives |
| 8 | A3 | Module 1 - Sorting Engine | SortingBasic.java | feat(sorting): add Bubble, Selection, Insertion, Cocktail Shaker and Comb sort |
| 9 | A4 | Module 1 - Sorting Engine | SortingAdvanced.java | feat(sorting): add Shell, Merge, Quick and Heap sort |
| 10 | A5 | Module 1 - Sorting Engine | SortingLinear.java | feat(sorting): add Counting, Radix and BST sort |
| 11 | A6 | Module 2 - Graph Engine | GraphGeometry.java | feat(graph): add graph geometry helpers |
| 12 | A7 | Module 2 - Graph Engine | GraphModel.java | feat(graph): add graph generation, custom graph input and adjacency |
| 13 | A8 | Module 2 - Graph Engine | GraphAlgorithms.java | feat(graph): add Dijkstra, Prim and Kruskal with verification |
| 14 | B6 | Module 5 - Insight & Analytics | AnalyticsPanels.java | feat(analytics): add complexity cards, pseudocode panel and run history |
| 15 | B7 | Module 5 - Insight & Analytics | BenchmarkEngine.java | feat(analytics): add benchmark runner and verification sweep |
| 16 | B8 | Module 4 - Visualization & Rendering | RenderingCanvas.java, Chip.java | feat(render): add main canvas with Bars, Spectrum, Dots, Line and Penguin views |
| 17 | B9 | Module 4 - Visualization & Rendering | RenderingInsight.java | feat(render): add live structure view for heap, BST, buffers, counts and buckets |
| 18 | A9 | Module 6 - UI & Control | SortingVisualizer.java | feat(ui): add main window with mode selector, controls, custom data, PNG export and shortcuts |

## 4. Each member's 9 parts

### Member 1 - Modules 1, 2 and 6

| Part | Module | Files | Commit heading |
|---|---|---|---|
| 1 (A1) | Module 6 - UI & Control | Theme.java, UiKit.java, RoundedButton.java, PillLabel.java, SlimProgressBar.java, SlimScrollBarUI.java, SidebarContent.java, Sonifier.java | `feat(ui): add theme, styled controls and sound toolkit` |
| 2 (A2) | Module 6 - UI & Control | VisualizerCore.java, TreeNode.java | `feat(core): add shared application state and BST node type` |
| 3 (A3) | Module 1 - Sorting Engine | SortingBasic.java | `feat(sorting): add Bubble, Selection, Insertion, Cocktail Shaker and Comb sort` |
| 4 (A4) | Module 1 - Sorting Engine | SortingAdvanced.java | `feat(sorting): add Shell, Merge, Quick and Heap sort` |
| 5 (A5) | Module 1 - Sorting Engine | SortingLinear.java | `feat(sorting): add Counting, Radix and BST sort` |
| 6 (A6) | Module 2 - Graph Engine | GraphGeometry.java | `feat(graph): add graph geometry helpers` |
| 7 (A7) | Module 2 - Graph Engine | GraphModel.java | `feat(graph): add graph generation, custom graph input and adjacency` |
| 8 (A8) | Module 2 - Graph Engine | GraphAlgorithms.java | `feat(graph): add Dijkstra, Prim and Kruskal with verification` |
| 9 (A9) | Module 6 - UI & Control | SortingVisualizer.java | `feat(ui): add main window with mode selector, controls, custom data, PNG export and shortcuts` |

### Member 2 - Modules 3, 4 and 5

| Part | Module | Files | Commit heading |
|---|---|---|---|
| 1 (B1) | Module 5 - Insight & Analytics | Algorithm.java, RunRecord.java, BenchRow.java, BenchmarkPanel.java | `feat(analytics): add algorithm catalogue, run records and benchmark ranking panel` |
| 2 (B2) | Module 3 - Data Structures | StructuresModel.java | `feat(ds): add data-structure model and stack/queue/list operations` |
| 3 (B3) | Module 3 - Data Structures | StructuresCanvas.java | `feat(ds): add animated canvas for plates, queue counter and train` |
| 4 (B4) | Module 3 - Data Structures | StructuresPanel.java | `feat(ds): assemble Data Structures panel with controls and info view` |
| 5 (B5) | Module 4 - Visualization & Rendering | AnimationEngine.java | `feat(render): add animation primitives` |
| 6 (B6) | Module 5 - Insight & Analytics | AnalyticsPanels.java | `feat(analytics): add complexity cards, pseudocode panel and run history` |
| 7 (B7) | Module 5 - Insight & Analytics | BenchmarkEngine.java | `feat(analytics): add benchmark runner and verification sweep` |
| 8 (B8) | Module 4 - Visualization & Rendering | RenderingCanvas.java, Chip.java | `feat(render): add main canvas with Bars, Spectrum, Dots, Line and Penguin views` |
| 9 (B9) | Module 4 - Visualization & Rendering | RenderingInsight.java | `feat(render): add live structure view for heap, BST, buffers, counts and buckets` |

## 5. Rules while committing

- `git pull --rebase origin main` **before** every push, so history stays in a straight line.
- One step = one commit = one push. Do not squash.
- After pulling, check that it still builds:
  ```bash
  javac -d out src/sortlab/*.java
  ```
  (only works once all files are in; before that, compile just the files already committed).
- If a push is rejected: `git pull --rebase origin main`, then push again.
- Commit headings follow *type(area): what improved* - `feat` for new functionality, `fix` for bug fixes, `docs` for documentation, `refactor` for restructuring.

## 6. After all 18 steps

```bash
javac -d out src/sortlab/*.java
java -cp out sortlab.SortingVisualizer
```
Tag the finished version:
```bash
git tag -a v1.0 -m "SortLab Pro first complete version"
git push origin v1.0
```
