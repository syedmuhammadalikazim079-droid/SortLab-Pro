package sortlab;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import static sortlab.Theme.*;

/**
 * Module 5 - Insight & Analytics Panels
 * Panel that draws the benchmark ranking of all algorithms.
 */

class BenchmarkPanel extends JPanel {

    final List<BenchRow> rows;
    final String subtitle;
    final boolean graph;

    BenchmarkPanel(List<BenchRow> rows, String subtitle, boolean graph) {
        this.rows = rows;
        this.subtitle = subtitle;
        this.graph = graph;
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(900, 130 + rows.size() * 38 + 60));
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.drawString("ALGORITHM BENCHMARK", 30, 44);

        g.setColor(GRAY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(subtitle + "  ·  ranked by comparisons + writes (fewest first)", 30, 66);

        int rankX = 34;
        int nameX = 70;
        int cmpX = 250;
        int writesX = 490;
        int timeX = 730;
        int barMax = 150;
        int headerY = 105;

        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        g.setColor(DISABLED_TEXT);
        g.drawString("#", rankX, headerY);
        g.drawString("ALGORITHM", nameX, headerY);
        g.drawString(graph ? "EDGE CHECKS" : "COMPARISONS", cmpX, headerY);
        g.drawString(graph ? "UPDATES / EDGES ADDED" : "SWAPS / WRITES", writesX, headerY);
        g.drawString("TIME", timeX, headerY);
        g.drawString("OK", timeX + 90, headerY);

        long maxCmp = 1;
        long maxWrites = 1;
        for (BenchRow row : rows) {
            maxCmp = Math.max(maxCmp, row.comparisons);
            maxWrites = Math.max(maxWrites, row.writes);
        }

        for (int i = 0; i < rows.size(); i++) {

            BenchRow row = rows.get(i);
            int y = 118 + i * 38;

            g.setColor(i % 2 == 0 ? PANEL : new Color(13, 18, 26));
            g.fillRoundRect(20, y, getWidth() - 40, 32, 10, 10);

            if (i == 0) {
                g.setColor(GOLD);
                g.setStroke(new BasicStroke(1.5f));
                g.drawRoundRect(20, y, getWidth() - 40, 32, 10, 10);
            }

            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(i == 0 ? GOLD : GRAY);
            g.drawString(String.valueOf(i + 1), rankX, y + 21);

            g.setColor(WHITE);
            g.drawString(row.algorithm.displayName, nameX, y + 21);

            int cmpWidth = (int) (barMax * row.comparisons / (double) maxCmp);
            g.setColor(PANEL_LIGHT);
            g.fillRoundRect(cmpX, y + 11, barMax, 10, 10, 10);
            g.setColor(BLUE);
            g.fillRoundRect(cmpX, y + 11, Math.max(cmpWidth, row.comparisons > 0 ? 4 : 0), 10, 10, 10);
            g.setColor(GRAY);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString(String.format("%,d", row.comparisons), cmpX + barMax + 8, y + 21);

            int writeWidth = (int) (barMax * row.writes / (double) maxWrites);
            g.setColor(PANEL_LIGHT);
            g.fillRoundRect(writesX, y + 11, barMax, 10, 10, 10);
            g.setColor(ORANGE);
            g.fillRoundRect(writesX, y + 11, Math.max(writeWidth, row.writes > 0 ? 4 : 0), 10, 10, 10);
            g.setColor(GRAY);
            g.drawString(String.format("%,d", row.writes), writesX + barMax + 8, y + 21);

            g.setColor(WHITE);
            String time = row.nanos < 1_000_000
                    ? String.format("%.0f µs", row.nanos / 1000.0)
                    : String.format("%.2f ms", row.nanos / 1_000_000.0);
            g.drawString(time, timeX, y + 21);

            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(row.correct ? GREEN : RED);
            g.drawString(row.correct ? "✓" : "✗", timeX + 90, y + 21);
        }

        int footerY = 118 + rows.size() * 38 + 22;
        g.setColor(DISABLED_TEXT);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString((graph ? "Every algorithm ran on the same graph. " : "Every algorithm sorted an identical copy of your data. ") + "Times include visualization "
                + "bookkeeping, so treat them as relative.", 30, footerY);
        g.drawString(graph
                        ? "Dijkstra solves shortest paths while Prim and Kruskal build spanning trees, "
                        + "so only Prim and Kruskal are directly comparable."
                        : "Non-comparison sorts (Counting, Radix) report 0 comparisons by design.",
                30, footerY + 18);

        g.dispose();
    }
}
