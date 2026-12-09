package sortlab;

import javax.swing.SwingUtilities;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

import static sortlab.Theme.*;
import static sortlab.GraphGeometry.*;

/**
 * Module 2 - Graph Algorithm Engine (part 2)
 * Animated graph build, Dijkstra, Prim, Kruskal and result verification.
 */

abstract class GraphAlgorithms extends GraphModel {

    // =========================================================
    // GRAPH ALGORITHMS
    // =========================================================

    /** Draws the graph on screen node by node, then edge by edge, before the algorithm starts. */
    void buildGraphAnimated() throws InterruptedException {

        if (headless || gx == null || edgeU == null) {
            return;
        }

        int n = gx.length;
        int m = edgeU.length;
        int[] eu = edgeU;
        int[] ev = edgeV;
        int[] ew = edgeW;
        int[] es = edgeState;
        int[] ns = nodeState;
        int savedSteps = stepsCount;

        try {
            visNodes = 0;
            visEdges = 0;
            phase = "Building the graph: starting with an empty canvas";
            codeLine = -1;
            showAnimation("NEW GRAPH", PURPLE);

            for (int i = 0; i < n; i++) {
                visNodes = i + 1;
                ns[i] = 2;
                soundRatio = (i + 1.0) / n;
                phase = "Building the graph: adding node " + nodeName(i) + " (" + (i + 1) + " of " + n + ")";
                showAnimation("ADD NODE " + nodeName(i), BLUE);
                ns[i] = 0;
            }

            for (int e = 0; e < m; e++) {
                visEdges = e + 1;
                es[e] = 1;
                soundRatio = Math.min(1.0, ew[e] / 30.0);
                phase = "Building the graph: connecting " + nodeName(eu[e]) + " and " + nodeName(ev[e])
                        + " with weight " + ew[e] + " (edge " + (e + 1) + " of " + m + ")";
                showAnimation("ADD EDGE " + nodeName(eu[e]) + "-" + nodeName(ev[e]), ORANGE);
                es[e] = 0;
            }

            phase = "Graph complete: " + n + " nodes and " + m + " edges";
            showAnimation("GRAPH READY", GREEN);
        } finally {
            visNodes = -1;
            visEdges = -1;
            for (int i = 0; i < n; i++) {
                if (ns[i] == 2) {
                    ns[i] = 0;
                }
            }
            for (int e = 0; e < m; e++) {
                if (es[e] == 1) {
                    es[e] = 0;
                }
            }
            stepsCount = savedSteps;
        }
    }

    void dijkstra() throws InterruptedException {

        int n = gx.length;
        int source = graphSource;
        int[] eu = edgeU;
        int[] ev = edgeV;
        int[] ew = edgeW;
        int[] es = edgeState;
        int[] ns = nodeState;
        int[] dist = distArr;
        int[] prev = prevNode;
        List<List<Integer>> adj = buildAdjacency();

        buildGraphAnimated();

        int[] parentEdge = new int[n];
        Arrays.fill(parentEdge, -1);
        boolean[] done = new boolean[n];
        int settled = 0;

        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));

        dist[source] = 0;
        ns[source] = 1;
        queue.add(new int[]{0, source});
        snapshotPQ(queue);

        phase = "Distance of " + nodeName(source) + " is 0; every other node starts at infinity";
        codeLine = 0;
        showAnimation("INITIALISE", PURPLE);

        while (!queue.isEmpty()) {

            int[] top = queue.poll();
            snapshotPQ(queue);

            int u = top[1];
            if (done[u]) {
                continue;
            }

            done[u] = true;
            settled++;
            ns[u] = 2;
            if (parentEdge[u] >= 0) {
                es[parentEdge[u]] = 2;
            }

            phase = "Settling " + nodeName(u) + " — its shortest distance is " + dist[u];
            codeLine = 3;
            customProgress = settled / (double) n;
            showAnimation("POP NEAREST", PURPLE);

            for (int e : adj.get(u)) {

                int v = eu[e] == u ? ev[e] : eu[e];
                if (done[v]) {
                    continue;
                }

                es[e] = 1;
                comparisons++;
                soundRatio = Math.min(1.0, ew[e] / 30.0);

                int candidate = dist[u] + ew[e];
                phase = "Relaxing " + nodeName(u) + "–" + nodeName(v) + ":  " + dist[u] + " + " + ew[e]
                        + " = " + candidate + "  vs  current " + (dist[v] >= INF ? "∞" : String.valueOf(dist[v]));
                codeLine = 5;
                showAnimation("RELAX EDGE", RED);

                if (candidate < dist[v]) {
                    if (parentEdge[v] >= 0 && parentEdge[v] != e) {
                        es[parentEdge[v]] = 0;
                    }
                    dist[v] = candidate;
                    prev[v] = u;
                    parentEdge[v] = e;
                    es[e] = 5;
                    ns[v] = 1;
                    writes++;

                    queue.add(new int[]{candidate, v});
                    snapshotPQ(queue);

                    codeLine = 6;
                    showAnimation("UPDATE DISTANCE", ORANGE);
                } else {
                    es[e] = 0;
                }
            }

            ns[u] = 3;
        }

        int farthest = source;
        for (int i = 0; i < n; i++) {
            if (dist[i] < INF && dist[i] > dist[farthest]) {
                farthest = i;
            }
        }

        customProgress = 1.0;
        codeLine = -1;
        graphResult = "Shortest paths from " + nodeName(source) + " found — the farthest node is "
                + nodeName(farthest) + " at distance " + dist[farthest];
    }

    void prim() throws InterruptedException {

        int n = gx.length;
        int source = graphSource;
        int[] eu = edgeU;
        int[] ev = edgeV;
        int[] ew = edgeW;
        int[] es = edgeState;
        int[] ns = nodeState;
        List<List<Integer>> adj = buildAdjacency();

        buildGraphAnimated();

        boolean[] inTree = new boolean[n];
        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) ->
                a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[3], b[3]));

        int added = 0;
        int total = 0;

        inTree[source] = true;
        ns[source] = 3;
        graphTotal = 0;

        phase = "Starting the tree at node " + nodeName(source);
        codeLine = 0;
        showAnimation("START NODE", PURPLE);

        for (int e : adj.get(source)) {
            int v = eu[e] == source ? ev[e] : eu[e];
            queue.add(new int[]{ew[e], source, v, e});
            es[e] = 5;
            if (ns[v] == 0) {
                ns[v] = 1;
            }
        }
        snapshotPQ(queue);

        phase = "Pushing every edge that leaves " + nodeName(source) + " into the queue";
        codeLine = 1;
        showAnimation("PUSH EDGES", TEAL);

        while (!queue.isEmpty() && added < n - 1) {

            int[] top = queue.poll();
            snapshotPQ(queue);

            int e = top[3];
            int from = top[1];
            int to = top[2];

            es[e] = 1;
            comparisons++;
            soundRatio = Math.min(1.0, top[0] / 30.0);

            phase = "Cheapest edge in the queue: " + nodeName(from) + "–" + nodeName(to)
                    + " (weight " + top[0] + ")";
            codeLine = 3;
            showAnimation("POP CHEAPEST", RED);

            if (inTree[to]) {
                es[e] = 3;
                phase = nodeName(to) + " is already in the tree — this edge would create a cycle";
                codeLine = 4;
                showAnimation("SKIP — CYCLE", ORANGE);
                continue;
            }

            inTree[to] = true;
            ns[to] = 3;
            es[e] = 2;
            added++;
            total += top[0];
            graphTotal = total;
            writes++;
            customProgress = added / (double) (n - 1);

            phase = "Added " + nodeName(from) + "–" + nodeName(to) + " to the tree — total weight " + total;
            codeLine = 5;
            showAnimation("ADD TO TREE", GREEN);

            for (int f : adj.get(to)) {
                int x = eu[f] == to ? ev[f] : eu[f];
                if (!inTree[x]) {
                    queue.add(new int[]{ew[f], to, x, f});
                    if (es[f] == 0) {
                        es[f] = 5;
                    }
                    if (ns[x] == 0) {
                        ns[x] = 1;
                    }
                }
            }
            snapshotPQ(queue);

            phase = "Pushing every edge that leaves " + nodeName(to) + " into the queue";
            codeLine = 6;
            showAnimation("PUSH EDGES", TEAL);
        }

        for (int e = 0; e < es.length; e++) {
            if (es[e] == 5) {
                es[e] = 3;
            }
        }

        customProgress = 1.0;
        codeLine = -1;
        graphResult = "Minimum spanning tree found with Prim — weight " + total + " using " + added + " edges";
    }

    void kruskal() throws InterruptedException {

        int n = gx.length;
        int m = edgeU.length;
        int[] eu = edgeU;
        int[] ev = edgeV;
        int[] ew = edgeW;
        int[] es = edgeState;

        buildGraphAnimated();

        Integer[] boxed = new Integer[m];
        for (int i = 0; i < m; i++) {
            boxed[i] = i;
        }
        Arrays.sort(boxed, (a, b) -> ew[a] != ew[b] ? Integer.compare(ew[a], ew[b]) : Integer.compare(a, b));

        int[] order = new int[m];
        for (int i = 0; i < m; i++) {
            order[i] = boxed[i];
        }

        phase = "Sorting all " + m + " edges by weight";
        codeLine = 0;
        kruskalOrder = order;
        graphTotal = 0;
        showAnimation("SORT EDGES", PURPLE);

        int[] dsu = new int[n];
        for (int i = 0; i < n; i++) {
            dsu[i] = i;
        }
        dsuView = dsu;

        phase = "Every node starts as its own component";
        codeLine = 1;
        showAnimation("MAKE SETS", PURPLE);

        int added = 0;
        int total = 0;

        for (int k = 0; k < m && added < n - 1; k++) {

            int e = order[k];
            kruskalPointer = k;
            es[e] = 1;
            comparisons++;
            soundRatio = Math.min(1.0, ew[e] / 30.0);

            int ru = findRoot(dsu, eu[e]);
            int rv = findRoot(dsu, ev[e]);

            phase = "Checking " + nodeName(eu[e]) + "–" + nodeName(ev[e]) + " (weight " + ew[e]
                    + "):  find(" + nodeName(eu[e]) + ") = " + nodeName(ru) + ",  find(" + nodeName(ev[e])
                    + ") = " + nodeName(rv);
            codeLine = 3;
            showAnimation("CHECK EDGE", RED);

            if (ru != rv) {
                dsu[ru] = rv;
                es[e] = 2;
                added++;
                total += ew[e];
                graphTotal = total;
                writes++;
                customProgress = added / (double) (n - 1);

                phase = "Different components — keep the edge and merge them (total weight " + total + ")";
                codeLine = 4;
                showAnimation("UNION", GREEN);
            } else {
                es[e] = 3;
                phase = "Same component — this edge would create a cycle, skip it";
                codeLine = 5;
                showAnimation("CYCLE — SKIP", ORANGE);
            }
        }

        kruskalPointer = -1;
        customProgress = 1.0;
        codeLine = -1;
        graphResult = "Minimum spanning tree found with Kruskal — weight " + total + " using " + added + " edges";
    }

    boolean verifyGraph(Algorithm algorithm) {
        return verifyGraph(algorithm, true);
    }

    boolean verifyGraph(Algorithm algorithm, boolean visible) {

        if (visible) {
            verifying = true;
            SwingUtilities.invokeLater(this::updateButtonStates);

            animationMessage = "VERIFYING";
            animationMessageColor = GREEN;
            phase = "Cross-checking the result with an independent algorithm";
            codeLine = -1;
            SwingUtilities.invokeLater(this::refreshLive);

            try {
                Thread.sleep(500);
            } catch (InterruptedException interrupted) {
                // carry on
            }
        }

        int n = gx.length;
        int m = edgeU.length;
        int[] eu = edgeU;
        int[] ev = edgeV;
        int[] ew = edgeW;
        boolean ok = true;

        if (algorithm == Algorithm.DIJKSTRA) {

            int[] ref = new int[n];
            Arrays.fill(ref, INF);
            ref[graphSource] = 0;

            for (int pass = 0; pass < n; pass++) {
                for (int e = 0; e < m; e++) {
                    if (ref[eu[e]] + ew[e] < ref[ev[e]]) {
                        ref[ev[e]] = ref[eu[e]] + ew[e];
                    }
                    if (ref[ev[e]] + ew[e] < ref[eu[e]]) {
                        ref[eu[e]] = ref[ev[e]] + ew[e];
                    }
                }
            }

            ok = Arrays.equals(ref, distArr);

        } else {

            int[][] w = new int[n][n];
            for (int e = 0; e < m; e++) {
                w[eu[e]][ev[e]] = ew[e];
                w[ev[e]][eu[e]] = ew[e];
            }

            boolean[] in = new boolean[n];
            int[] key = new int[n];
            Arrays.fill(key, INF);
            key[0] = 0;
            long total = 0;

            for (int iteration = 0; iteration < n; iteration++) {
                int u = -1;
                for (int i = 0; i < n; i++) {
                    if (!in[i] && (u < 0 || key[i] < key[u])) {
                        u = i;
                    }
                }
                if (u < 0 || key[u] >= INF) {
                    ok = false;
                    break;
                }
                in[u] = true;
                total += key[u];
                for (int v = 0; v < n; v++) {
                    if (w[u][v] > 0 && !in[v] && w[u][v] < key[v]) {
                        key[v] = w[u][v];
                    }
                }
            }

            int treeEdges = 0;
            int[] es = edgeState;
            for (int e = 0; e < m; e++) {
                if (es[e] == 2) {
                    treeEdges++;
                }
            }

            ok = ok && total == graphTotal && treeEdges == n - 1;
        }

        return ok;
    }

}
