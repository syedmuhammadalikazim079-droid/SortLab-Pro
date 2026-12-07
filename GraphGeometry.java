package sortlab;

import java.util.List;
import java.util.Random;

import static sortlab.GraphGeometry.*;

/**
 * Module 2 - Graph Algorithm Engine
 * Static geometry / union-find helpers used while building and drawing graphs.
 */

final class GraphGeometry {
    private GraphGeometry() {}

    static String nodeName(int i) {
        return String.valueOf(i);
    }

    static double orient(double[] xs, double[] ys, int p, int q, int r) {
        return (xs[q] - xs[p]) * (ys[r] - ys[p]) - (ys[q] - ys[p]) * (xs[r] - xs[p]);
    }

    static boolean touchesNode(double[] xs, double[] ys, int a, int b) {
        final double sx = 900;
        final double sy = 130;
        double ax = xs[a] * sx;
        double ay = ys[a] * sy;
        double dx = xs[b] * sx - ax;
        double dy = ys[b] * sy - ay;
        double len2 = dx * dx + dy * dy;
        for (int k = 0; k < xs.length; k++) {
            if (k == a || k == b || len2 == 0) {
                continue;
            }
            double px = xs[k] * sx - ax;
            double py = ys[k] * sy - ay;
            double t = Math.max(0, Math.min(1, (px * dx + py * dy) / len2));
            if (Math.hypot(px - t * dx, py - t * dy) < 34) {
                return true;
            }
        }
        return false;
    }

    static boolean crossesAny(double[] xs, double[] ys, List<int[]> edges, int a, int b) {
        if (touchesNode(xs, ys, a, b)) {
            return true;
        }
        for (int[] edge : edges) {
            int c = edge[0];
            int d = edge[1];
            if (a == c || a == d || b == c || b == d) {
                continue;
            }
            double o1 = orient(xs, ys, a, b, c);
            double o2 = orient(xs, ys, a, b, d);
            double o3 = orient(xs, ys, c, d, a);
            double o4 = orient(xs, ys, c, d, b);
            if (o1 * o2 < 0 && o3 * o4 < 0) {
                return true;
            }
        }
        return false;
    }

    static int findRoot(int[] dsu, int x) {
        int steps = 0;
        while (dsu[x] != x && steps++ < dsu.length) {
            x = dsu[x];
        }
        return x;
    }

    static double nodeDistance(double[] xs, double[] ys, int a, int b) {
        return Math.hypot((xs[a] - xs[b]) * 1.6, ys[a] - ys[b]);
    }

    static void addEdge(List<int[]> edges, boolean[][] has, int u, int v, Random random) {
        has[u][v] = true;
        has[v][u] = true;
        edges.add(new int[]{u, v, 1 + random.nextInt(30)});
    }

}
