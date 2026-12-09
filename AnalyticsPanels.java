package sortlab;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static sortlab.Theme.*;

/**
 * Module 5 - Insight & Analytics Panels (part 2)
 * Complexity cards, pseudocode panel with live line highlight, and run history.
 */

abstract class AnalyticsPanels extends GraphAlgorithms {

    // =========================================================
    // SIDE PANELS: complexity, pseudocode, history
    // =========================================================

    ComplexityPanel complexityPanel;
    CodePanel codePanel;
    HistoryPanel historyPanel;

    class ComplexityPanel extends JPanel {

        ComplexityPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 100));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Algorithm a = selectedAlgorithm();

            boolean graph = a.isGraph();
            String[] titles = {"BEST", "AVERAGE", "WORST", "SPACE", graph ? "STRATEGY" : "STABLE", "FAMILY"};
            String[] values = {a.best, a.average, a.worst, a.space,
                    graph ? "Greedy" : (a.stable ? "Yes" : "No"), comparisonFamily(a)};
            Color[] colors = {GREEN, ORANGE, RED, BLUE_LIGHT, a.stable ? GREEN : ORANGE, PURPLE};

            int gap = 8;
            int cellW = (getWidth() - gap * 2) / 3;
            int cellH = 44;

            for (int i = 0; i < 6; i++) {
                int x = (i % 3) * (cellW + gap);
                int y = (i / 3) * (cellH + gap);

                g.setColor(PANEL_LIGHT);
                g.fillRoundRect(x, y, cellW, cellH, 10, 10);
                g.setColor(colors[i]);
                g.fillRoundRect(x, y + 8, 3, cellH - 16, 3, 3);

                g.setColor(DISABLED_TEXT);
                g.setFont(new Font("SansSerif", Font.BOLD, 9));
                g.drawString(titles[i], x + 12, y + 16);

                g.setColor(WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                g.drawString(clipText(g, values[i], cellW - 18), x + 12, y + 34);
            }

            g.dispose();
        }

        String comparisonFamily(Algorithm a) {
            switch (a) {
                case COUNTING:
                case RADIX:
                    return "Non-compare";
                case MERGE:
                case QUICK:
                    return "Divide & conq.";
                case DIJKSTRA:
                    return "Shortest path";
                case PRIM:
                case KRUSKAL:
                    return "Spanning tree";
                case HEAP:
                case BST:
                    return "Tree based";
                case SHELL:
                case COMB:
                    return "Gap based";
                default:
                    return "Comparison";
            }
        }
    }

    class CodePanel extends JPanel {

        String[] lines = new String[0];

        CodePanel() {
            setOpaque(false);
        }

        void setAlgorithm(Algorithm algorithm) {
            lines = algorithm.code();
            int height = lines.length * 22 + 20;
            setPreferredSize(new Dimension(300, height));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(new Color(11, 16, 23));
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g.setColor(BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            int active = codeLine;
            g.setFont(new Font("Monospaced", Font.PLAIN, 11));

            for (int i = 0; i < lines.length; i++) {
                int y = 10 + i * 22;

                if (i == active && sorting) {
                    g.setColor(withAlpha(animationMessageColor, 45));
                    g.fillRoundRect(6, y, getWidth() - 13, 20, 8, 8);
                    g.setColor(animationMessageColor);
                    g.fillRoundRect(6, y + 3, 3, 14, 3, 3);
                }

                g.setColor(i == active && sorting ? WHITE : DISABLED_TEXT);
                g.drawString(String.valueOf(i + 1), 14, y + 14);

                g.setColor(i == active && sorting ? WHITE : GRAY);
                g.drawString(clipText(g, lines[i], getWidth() - 50), 34, y + 14);
            }

            g.dispose();
        }
    }

    class HistoryPanel extends JPanel {

        HistoryPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 24 + 6 * 22 + 8));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 24 + 6 * 22 + 8));
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(PANEL_LIGHT);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            int[] columns = {12, 98, 134, 204, 262};
            String[] heads = {"ALGORITHM", "N", "COMPARE", "WRITES", "TIME"};

            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(DISABLED_TEXT);
            for (int i = 0; i < heads.length; i++) {
                g.drawString(heads[i], columns[i], 17);
            }

            g.setColor(BORDER);
            g.drawLine(10, 24, getWidth() - 12, 24);

            if (history.isEmpty()) {
                g.setColor(DISABLED_TEXT);
                g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g.drawString("No completed runs yet.", 12, 52);
            }

            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            for (int row = 0; row < history.size() && row < 6; row++) {
                RunRecord r = history.get(row);
                int y = 24 + 17 + row * 22;
                g.setColor(row == 0 ? WHITE : GRAY);
                g.drawString(r.name, columns[0], y);
                g.drawString(String.valueOf(r.n), columns[1], y);
                g.drawString(String.valueOf(r.comparisons), columns[2], y);
                g.drawString(String.valueOf(r.writes), columns[3], y);
                g.drawString(String.format("%.2fs", r.millis / 1000.0), columns[4], y);
            }

            g.dispose();
        }
    }

}
