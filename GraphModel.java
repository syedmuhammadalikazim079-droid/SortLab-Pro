package sortlab;

import javax.swing.JOptionPane;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

import static sortlab.Theme.*;
import static sortlab.GraphGeometry.*;

/**
 * Module 2 - Graph Algorithm Engine (part 1)
 * Graph generation (Random/Sparse/Dense/Grid), custom graph input and adjacency.
 */

abstract class GraphModel extends SortingLinear {

    // =========================================================
    // GRAPH DATA
    // =========================================================

    void generateGraph() {

        Random random = new Random();
        int n = graphNodeCount;

        String pattern = patternSelector == null
                ? "Random" : String.valueOf(patternSelector.getSelectedItem());

        double[] xs = new double[n];
        double[] ys = new double[n];

        int cols = Math.max(2, (int) Math.ceil(Math.sqrt(n * 1.6)));
        int rows = (int) Math.ceil(n / (double) cols);

        if (pattern.equals("Grid")) {
            for (int i = 0; i < n; i++) {
                double x = (i % cols) / (double) (cols - 1) + (random.nextDouble() - 0.5) * 0.04;
                double y = rows == 1 ? 0.5 : (i / cols) / (double) (rows - 1) + (random.nextDouble() - 0.5) * 0.04;
                xs[i] = Math.max(0, Math.min(1, x));
                ys[i] = Math.max(0, Math.min(1, y));
            }
        } else {
            int sRows = n <= 10 ? 2 : 3;
            int sCols = (int) Math.ceil(n / (double) sRows) + 1;
            List<Integer> cells = new ArrayList<>();
            for (int c = 0; c < sRows * sCols; c++) {
                cells.add(c);
            }
            java.util.Collections.shuffle(cells, random);
            for (int i = 0; i < n; i++) {
                int cell = cells.get(i);
                double cx = (cell % sCols + 0.5 + (random.nextDouble() - 0.5) * 0.3) / sCols;
                double cy = (cell / sCols + 0.5 + (random.nextDouble() - 0.5) * 0.3) / sRows;
                xs[i] = Math.max(0, Math.min(1, cx));
                ys[i] = Math.max(0, Math.min(1, cy));
            }

            // push nodes apart so none of them (or their labels) are crowded
            for (int iteration = 0; iteration < 120; iteration++) {
                boolean moved = false;
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        double ddx = (xs[i] - xs[j]) * 1000;
                        double ddy = (ys[i] - ys[j]) * 130;
                        double d = Math.hypot(ddx, ddy);
                        double wanted = 96;
                        if (d >= wanted) {
                            continue;
                        }
                        if (d < 0.001) {
                            ddx = random.nextDouble() - 0.5;
                            ddy = random.nextDouble() - 0.5;
                            d = Math.hypot(ddx, ddy);
                        }
                        double push = (wanted - d) / 2 / d;
                        xs[i] = Math.max(0.02, Math.min(0.98, xs[i] + ddx * push / 1000));
                        xs[j] = Math.max(0.02, Math.min(0.98, xs[j] - ddx * push / 1000));
                        ys[i] = Math.max(0, Math.min(1, ys[i] + ddy * push / 130));
                        ys[j] = Math.max(0, Math.min(1, ys[j] - ddy * push / 130));
                        moved = true;
                    }
                }
                if (!moved) {
                    break;
                }
            }

            // number the nodes from left to right, like a textbook figure
            Integer[] order = new Integer[n];
            for (int i = 0; i < n; i++) {
                order[i] = i;
            }
            final double[] ox = xs.clone();
            final double[] oy = ys.clone();
            Arrays.sort(order, (p, q) -> Double.compare(ox[p], ox[q]));
            for (int i = 0; i < n; i++) {
                xs[i] = ox[order[i]];
                ys[i] = oy[order[i]];
            }
        }

        List<int[]> edges = new ArrayList<>();
        boolean[][] has = new boolean[n][n];

        if (pattern.equals("Grid")) {
            for (int i = 0; i < n; i++) {
                if ((i % cols) < cols - 1 && i + 1 < n) {
                    addEdge(edges, has, i, i + 1, random);
                }
                if (i + cols < n) {
                    addEdge(edges, has, i, i + cols, random);
                }
            }
        } else {
            // spanning tree first, so the graph is always connected (edges avoid crossing where possible)
            for (int i = 1; i < n; i++) {
                final int fi = i;
                List<Integer> near = new ArrayList<>();
                for (int j = 0; j < i; j++) {
                    near.add(j);
                }
                near.sort((p, q) -> Double.compare(nodeDistance(xs, ys, fi, p), nodeDistance(xs, ys, fi, q)));
                List<Integer> free = new ArrayList<>();
                for (int j : near) {
                    if (!crossesAny(xs, ys, edges, i, j)) {
                        free.add(j);
                        if (free.size() == 2) {
                            break;
                        }
                    }
                }
                int target = near.get(0);
                if (!free.isEmpty()) {
                    target = (free.size() > 1 && random.nextInt(10) < 3) ? free.get(1) : free.get(0);
                }
                addEdge(edges, has, i, target, random);
            }
        }

        int extra;
        switch (pattern) {
            case "Sparse":
                extra = Math.max(1, n / 5);
                break;
            case "Dense":
                extra = n;
                break;
            case "Grid":
                extra = Math.max(1, n / 4);
                break;
            default:
                extra = Math.max(2, n / 2);
                break;
        }

        int cap = Math.min(n * (n - 1) / 2, 3 * n);

        for (int attempt = 0; attempt < 400 && extra > 0 && edges.size() < cap; attempt++) {
            int a = random.nextInt(n);
            List<Integer> candidates = new ArrayList<>();
            for (int b = 0; b < n; b++) {
                if (b != a && !has[a][b] && !crossesAny(xs, ys, edges, a, b)) {
                    candidates.add(b);
                }
            }
            if (candidates.isEmpty()) {
                continue;
            }
            candidates.sort((p, q) -> Double.compare(nodeDistance(xs, ys, a, p), nodeDistance(xs, ys, a, q)));
            int b = candidates.get(random.nextInt(Math.min(3, candidates.size())));
            addEdge(edges, has, a, b, random);
            extra--;
        }

        int m = edges.size();
        int[] eu = new int[m];
        int[] ev = new int[m];
        int[] ew = new int[m];
        for (int e = 0; e < m; e++) {
            eu[e] = edges.get(e)[0];
            ev[e] = edges.get(e)[1];
            ew[e] = edges.get(e)[2];
        }

        gx = xs;
        gy = ys;
        edgeU = eu;
        edgeV = ev;
        edgeW = ew;

        if (graphSource >= n) {
            graphSource = 0;
        }

        arrayIsSorted = false;
        resetStatistics();
    }

    void resetGraphRun() {

        double[] xs = gx;
        int[] eu = edgeU;

        if (xs == null || eu == null) {
            return;
        }

        int n = xs.length;
        int m = eu.length;

        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        int[] prev = new int[n];
        Arrays.fill(prev, -1);

        edgeState = new int[m];
        nodeState = new int[n];
        distArr = dist;
        prevNode = prev;
        pqSnapshot = new int[0][];
        graphTotal = -1;
        dsuView = null;
        kruskalOrder = null;
        kruskalPointer = -1;
        graphResult = "";
    }

    List<List<Integer>> buildAdjacency() {

        int n = gx.length;
        int[] eu = edgeU;
        int[] ev = edgeV;

        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        for (int e = 0; e < eu.length; e++) {
            adj.get(eu[e]).add(e);
            adj.get(ev[e]).add(e);
        }
        return adj;
    }

    void customGraph() {

        int[] eu = edgeU;
        int[] ev = edgeV;
        int[] ew = edgeW;

        StringBuilder current = new StringBuilder();
        if (eu != null && ev != null && ew != null) {
            for (int e = 0; e < eu.length; e++) {
                if (e > 0) {
                    current.append(", ");
                }
                current.append(nodeName(eu[e])).append('-').append(nodeName(ev[e])).append(':').append(ew[e]);
            }
        }

        Object input = JOptionPane.showInputDialog(this,
                "Edit the edge list. Format  0-1:weight  (nodes are numbers 0 to 13, weights 1 to 99).\n"
                        + "Example:  0-1:4, 0-2:2, 1-2:1, 2-3:7   —   the graph must be connected.",
                "Custom graph", JOptionPane.PLAIN_MESSAGE, null, null, current.toString());

        if (input == null) {
            return;
        }

        String error = applyCustomGraph(input.toString());
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Invalid graph", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Parses and installs an edge list. Returns null on success, otherwise a message for the user. */
    String applyCustomGraph(String text) {

        java.util.regex.Pattern format = java.util.regex.Pattern.compile(
                "^(\\d{1,2})\\s*-\\s*(\\d{1,2})\\s*:\\s*(\\d{1,2})$");

        List<int[]> edges = new ArrayList<>();
        boolean[][] has = new boolean[14][14];
        int maxNode = -1;

        for (String part : text.trim().split("[,;\\n]+")) {

            String token = part.trim();
            if (token.isEmpty()) {
                continue;
            }

            java.util.regex.Matcher matcher = format.matcher(token);
            if (!matcher.matches()) {
                return "Cannot read \"" + token + "\". Use the format 0-1:5";
            }

            int u = Integer.parseInt(matcher.group(1));
            int v = Integer.parseInt(matcher.group(2));
            int w = Integer.parseInt(matcher.group(3));

            if (u >= 14 || v >= 14) {
                return "Nodes must be numbers from 0 to 13 (found \"" + token + "\").";
            }
            if (u == v) {
                return "A node cannot connect to itself (\"" + token + "\").";
            }
            if (w < 1) {
                return "Weights must be between 1 and 99 (\"" + token + "\").";
            }
            if (has[u][v]) {
                continue;
            }

            has[u][v] = true;
            has[v][u] = true;
            edges.add(new int[]{u, v, w});
            maxNode = Math.max(maxNode, Math.max(u, v));
        }

        int n = maxNode + 1;
        int m = edges.size();

        if (n < 3 || m < 2) {
            return "Please enter at least 3 nodes and 2 edges.";
        }

        int[] dsu = new int[n];
        for (int i = 0; i < n; i++) {
            dsu[i] = i;
        }
        for (int[] edge : edges) {
            dsu[findRoot(dsu, edge[0])] = findRoot(dsu, edge[1]);
        }
        int root = findRoot(dsu, 0);
        for (int i = 1; i < n; i++) {
            if (findRoot(dsu, i) != root) {
                return "The graph must be connected: node " + nodeName(i) + " cannot be reached from 0.";
            }
        }

        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            xs[i] = 0.5 + 0.46 * Math.cos(angle);
            ys[i] = 0.5 + 0.46 * Math.sin(angle);
        }

        int[] eu = new int[m];
        int[] ev = new int[m];
        int[] ew = new int[m];
        for (int e = 0; e < m; e++) {
            eu[e] = edges.get(e)[0];
            ev[e] = edges.get(e)[1];
            ew[e] = edges.get(e)[2];
        }

        graphNodeCount = n;
        gx = xs;
        gy = ys;
        edgeU = eu;
        edgeV = ev;
        edgeW = ew;
        if (graphSource >= n) {
            graphSource = 0;
        }

        switchingMode = true;
        try {
            sizeSlider.setValue(n);
        } finally {
            switchingMode = false;
        }

        arrayIsSorted = false;
        resetStatistics();
        setStatus("READY", GREEN);
        phase = "Custom graph loaded (" + n + " nodes, " + m + " edges) — drag nodes to rearrange them";
        refreshLive();
        return null;
    }

    void snapshotPQ(PriorityQueue<int[]> queue) {
        int[][] items = queue.toArray(new int[0][]);
        Arrays.sort(items, (a, b) -> Integer.compare(a[0], b[0]));
        pqSnapshot = items;
    }

}
