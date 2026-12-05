package sortlab;

import java.util.ArrayList;
import java.util.List;

import static sortlab.Theme.*;

/**
 * Module 5 - Insight & Analytics Panels
 * Algorithm catalogue: names, complexity table, descriptions and pseudocode shown in the side panel.
 */

enum Algorithm {

    BUBBLE("Bubble Sort", "Bubble", "O(n)", "O(n²)", "O(n²)", "O(1)", true,
            "Repeatedly swaps adjacent out-of-order pairs; the largest value bubbles to the end each pass."),

    SELECTION("Selection Sort", "Selection", "O(n²)", "O(n²)", "O(n²)", "O(1)", false,
            "Finds the minimum of the unsorted part and places it at the front."),

    INSERTION("Insertion Sort", "Insertion", "O(n)", "O(n²)", "O(n²)", "O(1)", true,
            "Grows a sorted prefix by inserting each element into its correct position."),

    SHELL("Shell Sort", "Shell", "O(n log n)", "O(n log² n)", "O(n²)", "O(1)", false,
            "Insertion sort over shrinking gaps, so far-away elements move quickly."),

    MERGE("Merge Sort", "Merge", "O(n log n)", "O(n log n)", "O(n log n)", "O(n)", true,
            "Divide and conquer: split in halves, sort each half, then merge them."),

    QUICK("Quick Sort", "Quick", "O(n log n)", "O(n log n)", "O(n²)", "O(log n)", false,
            "Partitions around a pivot so smaller values go left and larger values go right."),

    HEAP("Heap Sort", "Heap", "O(n log n)", "O(n log n)", "O(n log n)", "O(1)", false,
            "Builds a max-heap, then repeatedly moves the maximum to the end of the array."),

    COCKTAIL("Cocktail Shaker Sort", "Cocktail", "O(n)", "O(n²)", "O(n²)", "O(1)", true,
            "Bidirectional bubble sort: alternates forward and backward passes."),

    COMB("Comb Sort", "Comb", "O(n log n)", "O(n²/2ᵖ)", "O(n²)", "O(1)", false,
            "Bubble sort improved with a gap that shrinks by a factor of 1.3."),

    COUNTING("Counting Sort", "Counting", "O(n + k)", "O(n + k)", "O(n + k)", "O(k)", true,
            "Non-comparison sort: counts occurrences of each value, then rebuilds the array."),

    RADIX("Radix Sort (LSD)", "Radix", "O(d·(n + b))", "O(d·(n + b))", "O(d·(n + b))", "O(n + b)", true,
            "Non-comparison sort: orders numbers digit by digit, from least significant digit."),

    BST("BST Sort (Tree Sort)", "BST", "O(n log n)", "O(n log n)", "O(n²)", "O(n)", true,
            "Inserts every element into a binary search tree, then reads it back in-order."),

    DIJKSTRA("Dijkstra's Algorithm", "Dijkstra", "O(E log V)", "O(E log V)", "O(E log V)", "O(V)", true,
            "Greedy shortest paths: repeatedly settles the closest unsettled node and relaxes its edges."),

    PRIM("Prim's Algorithm", "Prim", "O(E log V)", "O(E log V)", "O(E log V)", "O(V + E)", true,
            "Grows one minimum spanning tree from a start node, always adding the cheapest edge that leaves it."),

    KRUSKAL("Kruskal's Algorithm", "Kruskal", "O(E log E)", "O(E log E)", "O(E log E)", "O(V + E)", true,
            "Sorts all edges by weight and keeps every edge that joins two different components (union-find).");

    final String displayName;
    final String shortName;
    final String best;
    final String average;
    final String worst;
    final String space;
    final boolean stable;
    final String description;

    Algorithm(String displayName, String shortName, String best, String average,
              String worst, String space, boolean stable, String description) {
        this.displayName = displayName;
        this.shortName = shortName;
        this.best = best;
        this.average = average;
        this.worst = worst;
        this.space = space;
        this.stable = stable;
        this.description = description;
    }

    boolean isGraph() {
        return this == DIJKSTRA || this == PRIM || this == KRUSKAL;
    }

    static Algorithm[] sortingValues() {
        List<Algorithm> list = new ArrayList<>();
        for (Algorithm a : values()) {
            if (!a.isGraph()) {
                list.add(a);
            }
        }
        return list.toArray(new Algorithm[0]);
    }

    static Algorithm[] graphValues() {
        List<Algorithm> list = new ArrayList<>();
        for (Algorithm a : values()) {
            if (a.isGraph()) {
                list.add(a);
            }
        }
        return list.toArray(new Algorithm[0]);
    }

    /** Title of the dedicated structure view below the canvas, or null if none. */
    String insightTitle() {
        switch (this) {
            case BST:
                return "BINARY SEARCH TREE";
            case HEAP:
                return "MAX-HEAP  ·  BINARY TREE VIEW";
            case MERGE:
                return "MERGE BUFFERS";
            case COUNTING:
                return "COUNT ARRAY  ·  HISTOGRAM OF count[v]";
            case RADIX:
                return "RADIX BUCKETS  ·  DIGITS 0 – 9";
            case DIJKSTRA:
                return "DISTANCE TABLE  ·  PRIORITY QUEUE";
            case PRIM:
                return "MINIMUM SPANNING TREE  ·  PRIORITY QUEUE OF CANDIDATE EDGES";
            case KRUSKAL:
                return "SORTED EDGE LIST  ·  UNION-FIND COMPONENTS";
            default:
                return null;
        }
    }

    String[] code() {
        switch (this) {
            case BUBBLE:
                return new String[]{
                        "repeat until a pass makes no swaps",
                        "  for i = 0 .. n-pass-2",
                        "    if a[i] > a[i+1]",
                        "      swap(a[i], a[i+1])",
                        "  a[n-pass-1] is now in place"};
            case SELECTION:
                return new String[]{
                        "for i = 0 .. n-2",
                        "  min = i",
                        "  for j = i+1 .. n-1",
                        "    if a[j] < a[min]: min = j",
                        "  swap(a[i], a[min])"};
            case INSERTION:
                return new String[]{
                        "for i = 1 .. n-1",
                        "  key = a[i];  j = i - 1",
                        "  while j >= 0 and a[j] > key",
                        "    a[j+1] = a[j];  j = j - 1",
                        "  a[j+1] = key"};
            case SHELL:
                return new String[]{
                        "gap = n / 2",
                        "while gap > 0",
                        "  for i = gap .. n-1",
                        "    temp = a[i];  j = i",
                        "    while j >= gap and a[j-gap] > temp",
                        "      a[j] = a[j-gap];  j -= gap",
                        "    a[j] = temp",
                        "  gap = gap / 2"};
            case MERGE:
                return new String[]{
                        "mergeSort(lo, hi)",
                        "  if lo >= hi: return",
                        "  mid = (lo + hi) / 2",
                        "  sort left half, sort right half",
                        "  while both halves have items",
                        "    take the smaller head -> output",
                        "  copy whatever is left over"};
            case QUICK:
                return new String[]{
                        "quickSort(lo, hi)",
                        "  pivot = a[hi];  i = lo - 1",
                        "  for j = lo .. hi-1",
                        "    if a[j] < pivot: swap(a[++i], a[j])",
                        "  swap(a[i+1], a[hi])  // pivot placed",
                        "  quickSort(lo, p-1); quickSort(p+1, hi)"};
            case HEAP:
                return new String[]{
                        "build max-heap: heapify n/2-1 .. 0",
                        "for end = n-1 .. 1",
                        "  swap(a[0], a[end])",
                        "  heapify(0, size = end)",
                        "    largest = max(node, left, right)",
                        "    if largest != node: swap, sift down"};
            case COCKTAIL:
                return new String[]{
                        "while a pass still swaps",
                        "  forward: push the max to the right",
                        "    if a[i] > a[i+1]: swap",
                        "  backward: pull the min to the left",
                        "    if a[i-1] > a[i]: swap",
                        "  shrink the range from both ends"};
            case COMB:
                return new String[]{
                        "gap = n;  swapped = true",
                        "while gap > 1 or swapped",
                        "  gap = max(1, gap / 1.3)",
                        "  for i = 0 .. n-gap-1",
                        "    if a[i] > a[i+gap]: swap",
                        "  gap == 1 behaves like bubble sort"};
            case COUNTING:
                return new String[]{
                        "count[v]++ for every element",
                        "for v = 0 .. maxValue",
                        "  while count[v] > 0",
                        "    a[pos++] = v;  count[v]--"};
            case RADIX:
                return new String[]{
                        "for each digit place (1, 10, 100)",
                        "  count digits into 10 buckets",
                        "  prefix sums -> bucket end positions",
                        "  place items into output, stably",
                        "  copy output back into the array"};
            case DIJKSTRA:
                return new String[]{
                        "dist[all] = INF;  dist[src] = 0",
                        "push (0, src) into the min-queue",
                        "while the queue is not empty",
                        "  u = pop the nearest node",
                        "  for each edge (u, v, w)",
                        "    if dist[u] + w < dist[v]",
                        "      dist[v] = dist[u] + w; push v"};
            case PRIM:
                return new String[]{
                        "put the start node in the tree",
                        "push every edge that leaves it",
                        "while the tree has < V-1 edges",
                        "  pop the cheapest edge (u, v, w)",
                        "  if v is already in the tree: skip",
                        "  else add edge and v to the tree",
                        "  push every edge that leaves v"};
            case KRUSKAL:
                return new String[]{
                        "sort all edges by weight (ascending)",
                        "make-set(v) for every node",
                        "for each edge (u, v, w) in order",
                        "  if find(u) != find(v)",
                        "    keep the edge;  union(u, v)",
                        "  else skip it (cycle)"};
            default:
                return new String[]{
                        "for each element x",
                        "  walk from root: x < node ? left : right",
                        "  attach x as a new leaf",
                        "in-order traversal: left, node, right",
                        "  write each visited value back"};
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
