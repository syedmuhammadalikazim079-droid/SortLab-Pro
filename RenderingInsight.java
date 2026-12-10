package sortlab;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import static sortlab.Theme.*;
import static sortlab.GraphGeometry.*;

/**
 * Module 4 - Visualization & Rendering Layer (part 3)
 * Live structure view under the canvas: heap tree, BST, merge buffers, count array, radix buckets, graph tables.
 */

abstract class RenderingInsight extends RenderingCanvas {

    // =========================================================
    // STRUCTURE VIEW (tree / heap / buffers / counts / buckets / graph state)
    // =========================================================

    InsightPanel insightPanel;

    class InsightPanel extends JPanel implements Scrollable {

        InsightPanel() {
            setBackground(BACKGROUND);
            setPreferredSize(new Dimension(100, 250));
            setVisible(false);
        }

        @Override
        public void setVisible(boolean visible) {
            super.setVisible(visible);
            if (insightScroll != null) {
                insightScroll.setVisible(visible);
            }
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return 80;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Algorithm algorithm = selectedAlgorithm();
            String title = algorithm.insightTitle();

            if (title == null) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            g.setColor(PANEL);
            g.fillRoundRect(12, 0, width - 24, height - 12, 20, 20);
            g.setColor(BORDER);
            g.drawRoundRect(12, 0, width - 24, height - 12, 20, 20);

            g.setColor(WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString(title, 35, 28);

            g.clipRect(14, 2, width - 28, height - 16);

            int left = 35;
            int top = 42;
            int w = width - 70;
            int h = height - 12 - top - 14;

            if (w > 20 && h > 20) {
                switch (algorithm) {
                    case BST:
                        paintTree(g, left, top, w, h);
                        break;
                    case HEAP:
                        paintHeap(g, left, top, w, h);
                        break;
                    case MERGE:
                        paintMerge(g, left, top, w, h);
                        break;
                    case COUNTING:
                        paintCounts(g, left, top, w, h);
                        break;
                    case RADIX:
                        paintRadix(g, left, top, w, h);
                        break;
                    case DIJKSTRA:
                        paintDijkstraTable(g, left, top, w, h);
                        break;
                    case PRIM:
                        paintPrimTable(g, left, top, w, h);
                        break;
                    case KRUSKAL:
                        paintKruskalTable(g, left, top, w, h);
                        break;
                    default:
                        break;
                }
            }

            g.dispose();
        }

        void centerText(Graphics2D g, String text, int left, int top, int w, int h) {
            g.setColor(DISABLED_TEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(text, left + (w - fm.stringWidth(text)) / 2, top + h / 2);
        }

        void rightText(Graphics2D g, String text, Color color, int right, int y) {
            g.setColor(color);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.drawString(text, right - g.getFontMetrics().stringWidth(text), y);
        }

        // ---------------- GRAPH VIEWS ----------------

        Color nodeStateColor(int state) {
            switch (state) {
                case 1:
                    return ORANGE;
                case 2:
                    return RED;
                case 3:
                    return GREEN;
                default:
                    return BLUE;
            }
        }

        int drawChipRow(Graphics2D g, List<Chip> chips, int x, int y, int w, int maxRows) {

            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();

            int cx = x;
            int cy = y;
            int row = 0;

            for (int i = 0; i < chips.size(); i++) {

                Chip chip = chips.get(i);
                int cw = fm.stringWidth(chip.text) + 18;
                boolean lastRow = row == maxRows - 1;
                int limit = lastRow ? x + w - 70 : x + w;

                if (cx + cw > limit) {
                    if (lastRow) {
                        g.setColor(GRAY);
                        g.drawString("+" + (chips.size() - i) + " more", cx + 4, cy + 16);
                        return cy + 30;
                    }
                    row++;
                    cx = x;
                    cy += 30;
                }

                g.setColor(chip.fill);
                g.fillRoundRect(cx, cy, cw, 24, 10, 10);
                g.setColor(chip.border);
                g.drawRoundRect(cx, cy, cw, 24, 10, 10);
                g.setColor(WHITE);
                g.drawString(chip.text, cx + 9, cy + 16);

                cx += cw + 6;
            }

            return cy + 30;
        }

        List<Chip> queueChips(boolean edgeMode) {

            List<Chip> chips = new ArrayList<>();
            int[][] snapshot = pqSnapshot;

            if (snapshot == null) {
                return chips;
            }

            for (int i = 0; i < snapshot.length; i++) {
                int[] item = snapshot[i];
                String text = edgeMode
                        ? nodeName(item[1]) + "→" + nodeName(item[2]) + " : " + item[0]
                        : nodeName(item[1]) + " : " + item[0];
                chips.add(new Chip(text, i == 0 ? GOLD : BORDER, i == 0 ? withAlpha(GOLD, 35) : PANEL_LIGHT));
            }

            return chips;
        }

        void label(Graphics2D g, String text, int x, int y) {
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(GRAY);
            g.drawString(text, x, y);
        }

        void paintDijkstraTable(Graphics2D g, int left, int top, int w, int h) {

            double[] xs = gx;
            int[] dist = distArr;
            int[] prev = prevNode;
            int[] ns = nodeState;

            if (xs == null || dist == null || prev == null || ns == null
                    || dist.length != xs.length || prev.length != xs.length || ns.length != xs.length) {
                return;
            }

            int n = xs.length;
            int gap = 6;
            int cellW = (int) Math.min(88, (w - (n - 1) * gap) / (double) n);
            int cellH = 66;

            for (int i = 0; i < n; i++) {

                int x = left + i * (cellW + gap);
                int y = top + 8;
                Color c = nodeStateColor(ns[i]);

                g.setColor(PANEL_LIGHT);
                g.fillRoundRect(x, y, cellW, cellH, 10, 10);
                g.setColor(c);
                g.setStroke(new BasicStroke(ns[i] == 2 ? 2.4f : 1.2f));
                g.drawRoundRect(x, y, cellW, cellH, 10, 10);
                g.setStroke(new BasicStroke(1f));

                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                g.setColor(c);
                g.drawString(nodeName(i), x + 8, y + 18);

                String d = dist[i] >= INF ? "∞" : String.valueOf(dist[i]);
                g.setFont(new Font("SansSerif", Font.BOLD, 17));
                g.setColor(WHITE);
                g.drawString(d, x + (cellW - g.getFontMetrics().stringWidth(d)) / 2, y + 42);

                String via = prev[i] < 0 ? (i == graphSource ? "source" : "—") : "via " + nodeName(prev[i]);
                g.setFont(new Font("SansSerif", Font.PLAIN, 9));
                g.setColor(GRAY);
                g.drawString(via, x + 8, y + 60);
            }

            int queueY = top + 8 + cellH + 26;
            label(g, "PRIORITY QUEUE  ·  smallest distance first  ·  stale entries are skipped when popped",
                    left, queueY);

            List<Chip> chips = queueChips(false);
            if (chips.isEmpty()) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g.setColor(DISABLED_TEXT);
                g.drawString("queue is empty", left, queueY + 24);
            } else {
                drawChipRow(g, chips, left, queueY + 8, w, 2);
            }

            rightText(g, "relaxations: " + comparisons + "    distance updates: " + writes, GRAY, left + w, top + 2);
        }

        void paintPrimTable(Graphics2D g, int left, int top, int w, int h) {

            int[] eu = edgeU;
            int[] ev = edgeV;
            int[] ew = edgeW;
            int[] es = edgeState;
            double[] xs = gx;

            if (xs == null || eu == null || ev == null || ew == null || es == null || es.length != eu.length) {
                return;
            }

            int n = xs.length;
            int count = 0;
            List<Chip> tree = new ArrayList<>();
            for (int e = 0; e < es.length; e++) {
                if (es[e] == 2) {
                    count++;
                    tree.add(new Chip(nodeName(eu[e]) + "–" + nodeName(ev[e]) + "  (" + ew[e] + ")",
                            GREEN, withAlpha(GREEN, 35)));
                }
            }

            label(g, "TREE EDGES  ·  " + count + " of " + (n - 1), left, top + 14);

            int y;
            if (tree.isEmpty()) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g.setColor(DISABLED_TEXT);
                g.drawString("no edges added yet", left, top + 38);
                y = top + 38;
            } else {
                y = drawChipRow(g, tree, left, top + 22, w, 2);
            }

            int queueY = Math.max(y + 14, top + 98);
            label(g, "PRIORITY QUEUE  ·  cheapest candidate edge first", left, queueY);

            List<Chip> chips = queueChips(true);
            if (chips.isEmpty()) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g.setColor(DISABLED_TEXT);
                g.drawString("queue is empty", left, queueY + 24);
            } else {
                drawChipRow(g, chips, left, queueY + 8, w, 2);
            }

            int total = graphTotal;
            rightText(g, "tree weight: " + (total < 0 ? 0 : total) + "    edges examined: " + comparisons,
                    GRAY, left + w, top + 2);
        }

        void paintKruskalTable(Graphics2D g, int left, int top, int w, int h) {

            int[] order = kruskalOrder;
            int[] eu = edgeU;
            int[] ev = edgeV;
            int[] ew = edgeW;
            int[] es = edgeState;
            int[] dsu = dsuView;
            double[] xs = gx;

            if (xs == null || eu == null || ev == null || ew == null || es == null || es.length != eu.length) {
                return;
            }

            if (order == null || order.length != eu.length) {
                centerText(g, "The edges are sorted by weight when the algorithm starts.", left, top, w, h);
                return;
            }

            int pointer = kruskalPointer;

            label(g, "EDGES SORTED BY WEIGHT  ·  green = kept, red = skipped (cycle), gold = being checked",
                    left, top + 14);

            List<Chip> chips = new ArrayList<>();
            for (int k = 0; k < order.length; k++) {
                int e = order[k];
                Color border = BORDER;
                Color fill = PANEL_LIGHT;
                if (k == pointer) {
                    border = GOLD;
                    fill = withAlpha(GOLD, 40);
                } else if (es[e] == 2) {
                    border = GREEN;
                    fill = withAlpha(GREEN, 35);
                } else if (es[e] == 3) {
                    border = withAlpha(RED, 200);
                    fill = withAlpha(RED, 28);
                }
                chips.add(new Chip(nodeName(eu[e]) + "–" + nodeName(ev[e]) + "  " + ew[e], border, fill));
            }

            int y = drawChipRow(g, chips, left, top + 22, w, 3);

            int n = xs.length;
            int compY = Math.max(y + 10, top + 122);
            label(g, "UNION-FIND COMPONENTS", left, compY);

            if (dsu == null || dsu.length != n) {
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                g.setColor(DISABLED_TEXT);
                g.drawString("not initialised yet", left, compY + 24);
            } else {
                List<StringBuilder> groups = new ArrayList<>();
                List<Integer> roots = new ArrayList<>();
                for (int i = 0; i < n; i++) {
                    int root = findRoot(dsu, i);
                    int index = roots.indexOf(root);
                    if (index < 0) {
                        roots.add(root);
                        groups.add(new StringBuilder(nodeName(i)));
                    } else {
                        groups.get(index).append(", ").append(nodeName(i));
                    }
                }
                List<Chip> componentChips = new ArrayList<>();
                for (int i = 0; i < groups.size(); i++) {
                    Color c = COMPONENT_COLORS[roots.get(i) % COMPONENT_COLORS.length];
                    componentChips.add(new Chip("{ " + groups.get(i) + " }", c, withAlpha(c, 35)));
                }
                drawChipRow(g, componentChips, left, compY + 8, w, 1);
            }

            int total = graphTotal;
            rightText(g, "tree weight: " + (total < 0 ? 0 : total) + "    edges checked: " + comparisons,
                    GRAY, left + w, top + 2);
        }

        // ---------------- BST ----------------

        void layoutTree(TreeNode node, int depth, int[] counter, int[] maxDepth) {
            if (node == null) {
                return;
            }
            layoutTree(node.left, depth + 1, counter, maxDepth);
            node.xi = counter[0]++;
            node.depth = depth;
            maxDepth[0] = Math.max(maxDepth[0], depth);
            layoutTree(node.right, depth + 1, counter, maxDepth);
        }

        void paintTree(Graphics2D g, int left, int top, int w, int h) {

            TreeNode root = bstRoot;

            if (root == null) {
                centerText(g, "The tree is empty — nodes appear here as they are inserted.", left, top, w, h);
                return;
            }

            int[] counter = {0};
            int[] maxDepth = {0};
            layoutTree(root, 0, counter, maxDepth);

            int nodes = Math.max(1, counter[0]);
            double dx = w / (double) nodes;
            double usableH = h - 26;
            double dy = maxDepth[0] == 0 ? 0 : Math.min(34, usableH / maxDepth[0]);

            double radiusLimit = maxDepth[0] == 0 ? 13 : dy / 2.2;
            int radius = (int) Math.max(3, Math.min(13, Math.min(dx / 2.1, radiusLimit)));

            assignPositions(root, left, top + 13, dx, dy);

            g.setStroke(new BasicStroke(1.3f));
            drawTreeEdges(g, root);
            drawTreeNodes(g, root, radius);
            g.setStroke(new BasicStroke(1f));

            rightText(g, "nodes: " + nodes + "    height: " + (maxDepth[0] + 1), GRAY, left + w, top + 2);
        }

        void assignPositions(TreeNode node, int left, double top, double dx, double dy) {
            if (node == null || node.xi < 0) {
                return;
            }
            node.px = left + (node.xi + 0.5) * dx;
            node.py = top + node.depth * dy;
            assignPositions(node.left, left, top, dx, dy);
            assignPositions(node.right, left, top, dx, dy);
        }

        void drawTreeEdges(Graphics2D g, TreeNode node) {
            if (node == null || node.xi < 0) {
                return;
            }
            TreeNode l = node.left;
            TreeNode r = node.right;
            g.setColor(withAlpha(GRAY, 110));
            if (l != null && l.xi >= 0) {
                g.drawLine((int) node.px, (int) node.py, (int) l.px, (int) l.py);
            }
            if (r != null && r.xi >= 0) {
                g.drawLine((int) node.px, (int) node.py, (int) r.px, (int) r.py);
            }
            drawTreeEdges(g, l);
            drawTreeEdges(g, r);
        }

        void drawTreeNodes(Graphics2D g, TreeNode node, int radius) {
            if (node == null || node.xi < 0) {
                return;
            }

            Color color;
            switch (node.mark) {
                case 1:
                    color = RED;
                    break;
                case 2:
                    color = GREEN;
                    break;
                case 3:
                    color = mix(GREEN, PANEL, 0.35);
                    break;
                case 4:
                    color = TEAL;
                    break;
                default:
                    color = BLUE;
                    break;
            }

            drawNode(g, node.px, node.py, radius, color, node.value, node.mark == 1 || node.mark == 4);

            drawTreeNodes(g, node.left, radius);
            drawTreeNodes(g, node.right, radius);
        }

        void drawNode(Graphics2D g, double x, double y, int radius, Color color, int value, boolean glow) {

            if (glow) {
                g.setColor(withAlpha(color, 70));
                int gr = radius + 4;
                g.fillOval((int) (x - gr), (int) (y - gr), gr * 2, gr * 2);
            }

            g.setColor(color);
            g.fillOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);
            g.setColor(withAlpha(Color.WHITE, 60));
            g.drawOval((int) (x - radius), (int) (y - radius), radius * 2, radius * 2);

            if (radius >= 9) {
                g.setFont(new Font("SansSerif", Font.BOLD, radius >= 12 ? 10 : 9));
                FontMetrics fm = g.getFontMetrics();
                String text = String.valueOf(value);
                g.setColor(Color.WHITE);
                g.drawString(text, (int) (x - fm.stringWidth(text) / 2.0), (int) (y + fm.getAscent() / 2.0 - 1));
            }
        }

        // ---------------- HEAP ----------------

        void paintHeap(Graphics2D g, int left, int top, int w, int h) {

            int[] data = array;
            int n = data.length;
            int limit = heapLimit < 0 ? n : Math.min(heapLimit, n);

            if (limit <= 0) {
                centerText(g, "The heap is fully consumed — every element is in its sorted position.",
                        left, top, w, h);
                return;
            }

            int levels = 32 - Integer.numberOfLeadingZeros(n);
            int leafSlots = 1 << (levels - 1);
            double levelGap = levels <= 1 ? 0 : (h - 28) / (double) (levels - 1);

            int radius = (int) Math.max(4, Math.min(14, Math.min(w / (double) leafSlots / 2.1,
                    levels <= 1 ? 14 : levelGap / 2.3)));

            int a1 = activeIndex1;
            int a2 = activeIndex2;
            int mk = markerIndex;
            Color messageColor = animationMessageColor;

            g.setStroke(new BasicStroke(1.3f));

            for (int i = 1; i < limit; i++) {
                int parent = (i - 1) / 2;
                g.setColor(withAlpha(GRAY, 110));
                g.drawLine(nodeX(parent, left, w), nodeY(parent, top, levelGap),
                        nodeX(i, left, w), nodeY(i, top, levelGap));
            }

            g.setStroke(new BasicStroke(1f));

            for (int i = 0; i < limit; i++) {
                Color color = BLUE;
                boolean active = i == a1 || i == a2;
                if (active) {
                    color = messageColor;
                } else if (i == mk) {
                    color = PURPLE;
                }
                drawNode(g, nodeX(i, left, w), nodeY(i, top, levelGap), radius, color, data[i], active);
            }

            rightText(g, "heap size: " + limit + "    sorted tail: " + (n - limit), GRAY, left + w, top + 2);
        }

        int nodeX(int index, int left, int w) {
            int level = 31 - Integer.numberOfLeadingZeros(index + 1);
            int posInLevel = index - ((1 << level) - 1);
            return (int) (left + (posInLevel + 0.5) / (double) (1 << level) * w);
        }

        int nodeY(int index, int top, double levelGap) {
            int level = 31 - Integer.numberOfLeadingZeros(index + 1);
            return (int) (top + 14 + level * levelGap);
        }

        // ---------------- MERGE ----------------

        void paintMerge(Graphics2D g, int left, int top, int w, int h) {

            int[] lb = mergeLeftBuf;
            int[] rb = mergeRightBuf;

            if (lb == null || rb == null) {
                centerText(g, "Splitting the array — the temporary merge buffers appear at the first merge.",
                        left, top, w, h);
                rightText(g, "recursion depth: " + mergeDepth, GRAY, left + w, top + 2);
                return;
            }

            int i = mergeI;
            int j = mergeJ;

            int half = (w - 40) / 2;

            drawBuffer(g, lb, i, left, top + 14, half, h - 14, BLUE,
                    "LEFT HALF  [" + mergeL + " .. " + mergeM + "]");
            drawBuffer(g, rb, j, left + half + 40, top + 14, half, h - 14, PURPLE,
                    "RIGHT HALF  [" + (mergeM + 1) + " .. " + mergeR + "]");

            g.setColor(withAlpha(GRAY, 160));
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.drawString("→", left + half + 12, top + h / 2 + 8);

            rightText(g, "depth " + mergeDepth + "    merges done: " + mergeOps, GRAY, left + w, top + 2);
        }

        void drawBuffer(Graphics2D g, int[] buffer, int consumed, int x, int y, int w, int h,
                                Color color, String label) {

            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(GRAY);
            g.drawString(label, x, y + 4);

            int n = buffer.length;
            double space = w / (double) Math.max(1, n);
            double barW = Math.max(3, Math.min(28, space * 0.72));
            int chartH = h - 30;
            int base = y + 14 + chartH;

            g.setColor(withAlpha(Color.WHITE, 30));
            g.drawLine(x, base, x + w, base);

            for (int k = 0; k < n; k++) {
                int bh = Math.max(2, (int) (buffer[k] / (double) (MAX_VALUE + 30) * chartH));
                int bx = (int) (x + k * space + (space - barW) / 2);
                int by = base - bh;

                Color c;
                if (k < consumed) {
                    c = withAlpha(GRAY, 55);
                } else if (k == consumed) {
                    c = animationMessageColor;
                } else {
                    c = color;
                }

                g.setColor(c);
                g.fillRoundRect(bx, by, (int) barW, bh, 6, 6);

                if (barW >= 18) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g.setColor(k < consumed ? DISABLED_TEXT : GRAY);
                    String text = String.valueOf(buffer[k]);
                    g.drawString(text, (int) (bx + (barW - g.getFontMetrics().stringWidth(text)) / 2), by - 4);
                }
            }
        }

        // ---------------- COUNTING ----------------

        void paintCounts(Graphics2D g, int left, int top, int w, int h) {

            int[] counts = countsRef;

            if (counts == null) {
                centerText(g, "The count array appears when counting starts.", left, top, w, h);
                return;
            }

            int values = MAX_VALUE + 1;
            int bins = Math.max(20, Math.min(values, w / 6));
            int binSize = (int) Math.ceil(values / (double) bins);
            bins = (int) Math.ceil(values / (double) binSize);

            int[] sums = new int[bins];
            int total = 0;
            for (int v = 0; v < values && v < counts.length; v++) {
                sums[v / binSize] += counts[v];
                total += counts[v];
            }

            int maxSum = 1;
            for (int s : sums) {
                maxSum = Math.max(maxSum, s);
            }

            int chartH = h - 34;
            int base = top + 14 + chartH;
            double space = w / (double) bins;
            double barW = Math.max(2, space * 0.78);

            int currentBin = countCurrent >= 0 ? countCurrent / binSize : -1;

            g.setColor(withAlpha(Color.WHITE, 30));
            g.drawLine(left, base, left + w, base);

            for (int b = 0; b < bins; b++) {
                if (sums[b] <= 0) {
                    continue;
                }
                int bh = Math.max(3, (int) (sums[b] / (double) maxSum * chartH));
                int bx = (int) (left + b * space + (space - barW) / 2);

                Color c = b == currentBin ? animationMessageColor : TEAL;
                g.setPaint(new GradientPaint(bx, base - bh, mix(c, Color.WHITE, 0.2), bx, base, c));
                g.fillRoundRect(bx, base - bh, (int) barW, bh, 4, 4);
            }

            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(DISABLED_TEXT);
            for (int tick = 0; tick <= 4; tick++) {
                int value = tick * 100;
                int tx = (int) (left + (value / (double) values) * w);
                String text = String.valueOf(value);
                g.drawString(text, Math.min(tx, left + w - 20), base + 14);
            }

            String info = "items counted: " + total;
            if (countCurrent >= 0 && countCurrent < counts.length) {
                info = "count[" + countCurrent + "] = " + counts[countCurrent] + "    " + info;
            }
            rightText(g, info, GRAY, left + w, top + 2);
        }

        // ---------------- RADIX ----------------

        void paintRadix(Graphics2D g, int left, int top, int w, int h) {

            List<List<Integer>> buckets = radixBuckets;

            if (buckets == null) {
                centerText(g, "The ten digit buckets appear when the first pass starts.", left, top, w, h);
                return;
            }

            int gap = 8;
            int colW = (w - gap * 9) / 10;
            int colTop = top + 12;
            int colH = h - 12;

            int maxStack = 1;
            for (List<Integer> bucket : buckets) {
                maxStack = Math.max(maxStack, bucket.size());
            }

            int cell = 18;
            while (cell > 5) {
                int perRow = Math.max(1, (colW - 8) / (cell + 2));
                int rows = Math.max(1, (colH - 34) / (cell + 2));
                if (perRow * rows >= maxStack) {
                    break;
                }
                cell--;
            }

            int perRow = Math.max(1, (colW - 8) / (cell + 2));
            int current = radixDigit;

            for (int d = 0; d < 10; d++) {

                int x = left + d * (colW + gap);

                g.setColor(d == current ? withAlpha(animationMessageColor, 40) : PANEL_LIGHT);
                g.fillRoundRect(x, colTop, colW, colH, 10, 10);

                g.setColor(d == current ? animationMessageColor : BORDER);
                g.setStroke(new BasicStroke(d == current ? 2f : 1f));
                g.drawRoundRect(x, colTop, colW, colH, 10, 10);
                g.setStroke(new BasicStroke(1f));

                List<Integer> bucket = buckets.get(d);

                int idx = 0;
                for (Integer value : bucket) {
                    int row = idx / perRow;
                    int col = idx % perRow;
                    int cx = x + 5 + col * (cell + 2);
                    int cy = colTop + colH - 26 - (row + 1) * (cell + 2) + 2;
                    if (cy < colTop + 4) {
                        break;
                    }

                    g.setColor(hueColor(value, true));
                    g.fillRoundRect(cx, cy, cell, cell, 5, 5);

                    if (cell >= 16) {
                        g.setFont(new Font("SansSerif", Font.BOLD, 8));
                        g.setColor(new Color(10, 14, 20));
                        String text = String.valueOf(value);
                        FontMetrics fm = g.getFontMetrics();
                        g.drawString(text, cx + (cell - fm.stringWidth(text)) / 2, cy + cell / 2 + 3);
                    }
                    idx++;
                }

                g.setFont(new Font("SansSerif", Font.BOLD, 15));
                g.setColor(d == current ? WHITE : GRAY);
                String label = String.valueOf(d);
                g.drawString(label, x + (colW - g.getFontMetrics().stringWidth(label)) / 2, colTop + colH - 7);
            }

            rightText(g, radixPlace, GRAY, left + w, top + 2);
        }
    }

}
