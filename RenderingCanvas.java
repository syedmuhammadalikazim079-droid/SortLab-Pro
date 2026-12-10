package sortlab;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.geom.QuadCurve2D;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static sortlab.Theme.*;
import static sortlab.GraphGeometry.*;

/**
 * Module 4 - Visualization & Rendering Layer (part 2)
 * Main canvas: five render styles with eased motion, overlays per algorithm, graph drawing, hover inspector.
 */

abstract class RenderingCanvas extends BenchmarkEngine {

    // =========================================================
    // CANVAS PANEL (bars / spectrum / dots / line / penguins)
    // =========================================================

    VisualizationPanel visualizationPanel;

    class VisualizationPanel extends JPanel {

        double[] shown = new double[0];
        volatile boolean needsFrames = false;

        int hoverNode = -1;
        int dragNode = -1;
        int pressX;
        int pressY;
        boolean dragMoved = false;

        int hoverIndex = -1;
        int gLeft = 35;
        int gTop = 100;
        int gWidth = 1;
        int gHeight = 1;
        double gSpace = 0;

        VisualizationPanel() {
            setBackground(BACKGROUND);
            setBorder(new EmptyBorder(15, 15, 15, 15));

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent event) {
                    double[] xs = gx;
                    double[] ys = gy;
                    if (!graphMode || dragNode < 0 || xs == null || ys == null
                            || dragNode >= xs.length || ys.length != xs.length) {
                        return;
                    }
                    if (Math.abs(event.getX() - pressX) + Math.abs(event.getY() - pressY) > 4) {
                        dragMoved = true;
                    }
                    if (!dragMoved) {
                        return;
                    }
                    double nx = (event.getX() - gLeft - 50) / (double) Math.max(1, gWidth - 100);
                    double ny = (event.getY() - gTop - 36) / (double) Math.max(1, gHeight - 90);
                    xs[dragNode] = Math.max(0, Math.min(1, nx));
                    ys[dragNode] = Math.max(0, Math.min(1, ny));
                    hoverNode = dragNode;
                    repaint();
                }

                @Override
                public void mouseMoved(MouseEvent event) {
                    if (graphMode) {
                        int node = nodeAt(event.getX(), event.getY());
                        if (node != hoverNode) {
                            hoverNode = node;
                            setCursor(node >= 0 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                                    : Cursor.getDefaultCursor());
                            repaint();
                        }
                        return;
                    }

                    int index = -1;
                    int count = array.length;
                    if (gSpace > 0 && event.getX() >= gLeft && event.getX() < gLeft + gWidth
                            && event.getY() >= gTop - 20 && event.getY() <= gTop + gHeight) {
                        index = (int) ((event.getX() - gLeft) / gSpace);
                        if (index >= count) {
                            index = -1;
                        }
                    }
                    if (index != hoverIndex) {
                        hoverIndex = index;
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent event) {
                    hoverIndex = -1;
                    hoverNode = -1;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent event) {
                    dragMoved = false;
                    pressX = event.getX();
                    pressY = event.getY();
                    dragNode = graphMode && gx != null ? nodeAt(event.getX(), event.getY()) : -1;
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    dragNode = -1;
                }

                @Override
                public void mouseClicked(MouseEvent event) {
                    if (dragMoved) {
                        return;
                    }
                    double[] xs = gx;
                    if (!graphMode || sorting || xs == null || edgeState == null
                            || selectedAlgorithm() == Algorithm.KRUSKAL) {
                        return;
                    }
                    for (int i = 0; i < xs.length; i++) {
                        if (Math.hypot(event.getX() - nodeX(i), event.getY() - nodeY(i)) <= 26) {
                            graphSource = i;
                            resetStatistics();
                            setStatus("READY", GREEN);
                            refreshLive();
                            return;
                        }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int[] data = array;
            boolean[] flags = sortedFlags;
            int count = data.length;

            int width = getWidth();
            int height = getHeight();

            // snapshot of volatile overlay state
            String message = animationMessage;
            Color messageColor = animationMessageColor;
            int a1 = activeIndex1;
            int a2 = activeIndex2;
            int mk = markerIndex;
            int lo = rangeLo;
            int hi = rangeHi;
            int mid = rangeMid;
            String rLabel = rangeLabel;
            int ref = refValue;
            String refText = refLabel;
            int gap = gapValue;
            int pointer = pointerIndex;
            String pointerText = pointerLabel;
            float pulseNow = pulse;
            int mode = Math.max(0, viewSelector == null ? 0 : viewSelector.getSelectedIndex());

            // Main card
            g.setColor(PANEL);
            g.fillRoundRect(12, 12, width - 24, height - 24, 20, 20);
            g.setColor(BORDER);
            g.drawRoundRect(12, 12, width - 24, height - 24, 20, 20);

            // Title and phase description
            g.setColor(WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            String sizeText = graphMode && gx != null && edgeU != null
                    ? gx.length + " NODES  ·  " + edgeU.length + " EDGES" : count + " ELEMENTS";
            g.drawString(selectedAlgorithm().displayName.toUpperCase() + "  ·  " + sizeText, 35, 42);

            g.setColor(GRAY);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.drawString(clipText(g, phase, width - 260), 35, 63);

            // Current action badge
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            FontMetrics badgeMetrics = g.getFontMetrics();

            int badgeWidth = Math.max(135, badgeMetrics.stringWidth(message) + 30);
            int badgeHeight = 30;
            int badgeX = width - badgeWidth - 35;
            int badgeY = 27;

            g.setColor(withAlpha(messageColor, 35));
            g.fillRoundRect(badgeX, badgeY, badgeWidth, badgeHeight, 15, 15);
            g.setColor(withAlpha(messageColor, 140));
            g.drawRoundRect(badgeX, badgeY, badgeWidth, badgeHeight, 15, 15);

            g.setColor(messageColor);
            g.drawString(message,
                    badgeX + (badgeWidth - badgeMetrics.stringWidth(message)) / 2, badgeY + 19);

            if (graphMode) {
                paintGraph(g, width, height, messageColor);
                g.dispose();
                return;
            }

            // Chart area
            int chartLeft = 35;
            int chartTop = 100;
            int chartWidth = width - 70;
            int chartHeight = height - 165;

            if (chartWidth <= 0 || chartHeight <= 0 || count == 0) {
                g.dispose();
                return;
            }

            gLeft = chartLeft;
            gTop = chartTop;
            gWidth = chartWidth;
            gHeight = chartHeight;

            double barSpace = chartWidth / (double) count;
            gSpace = barSpace;
            double barWidth = Math.max(4, barSpace * 0.68);
            int maximumValue = valueCeiling;
            int baseline = chartTop + chartHeight;

            // Penguin scene replaces the chart entirely
            if (mode == 4) {
                paintPenguins(g, data, flags, a1, a2, mk, lo, hi, chartLeft, chartTop, chartWidth,
                        chartHeight, messageColor, message, pulseNow, rLabel, ref, refText, pointer,
                        pointerText);

                int legendYp = height - 28;
                int lxp = 38;
                lxp = drawLegend(g, lxp, legendYp, BLUE, "UNSORTED");
                lxp = drawLegend(g, lxp, legendYp, RED, "COMPARE");
                lxp = drawLegend(g, lxp, legendYp, ORANGE, "SWAP / SHIFT");
                lxp = drawLegend(g, lxp, legendYp, TEAL, "WRITE");
                lxp = drawLegend(g, lxp, legendYp, PURPLE, "REFERENCE");
                drawLegend(g, lxp, legendYp, GREEN, "SORTED");
                g.dispose();
                return;
            }

            // Eased display values
            if (shown.length != count) {
                shown = new double[count];
                for (int i = 0; i < count; i++) {
                    shown[i] = data[i];
                }
            }

            double ease = animationDelay < 30 ? 1.0 : (animationDelay > 120 ? 0.3 : 0.5);
            boolean settled = true;

            for (int i = 0; i < count; i++) {
                double target = data[i];
                double delta = target - shown[i];
                if (Math.abs(delta) < 0.6) {
                    shown[i] = target;
                } else {
                    shown[i] += delta * ease;
                    settled = false;
                }
            }
            needsFrames = !settled;

            // Grid lines
            g.setStroke(new BasicStroke(1f));
            for (int line = 0; line <= 4; line++) {
                int y = baseline - (int) (chartHeight * line / 4.0);
                g.setColor(new Color(255, 255, 255, line == 0 ? 40 : 14));
                g.drawLine(chartLeft, y, chartLeft + chartWidth, y);
            }

            // Range band (scan window / partition / merge range)
            boolean rangeActive = lo >= 0 && hi >= lo;

            if (rangeActive) {
                int x1 = (int) (chartLeft + lo * barSpace);
                int x2 = (int) (chartLeft + (hi + 1) * barSpace);

                g.setColor(withAlpha(BLUE, 24));
                g.fillRoundRect(x1, chartTop - 14, x2 - x1, chartHeight + 14, 10, 10);

                g.setColor(withAlpha(BLUE_LIGHT, 120));
                g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{5f, 4f}, 0f));
                g.drawRoundRect(x1, chartTop - 14, x2 - x1, chartHeight + 14, 10, 10);

                if (mid >= lo && mid < hi) {
                    int mx = (int) (chartLeft + (mid + 1) * barSpace);
                    g.setColor(withAlpha(PURPLE, 170));
                    g.drawLine(mx, chartTop - 14, mx, baseline);
                }

                if (rLabel != null && !rLabel.isEmpty()) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g.setColor(withAlpha(BLUE_LIGHT, 220));
                    g.drawString(rLabel, x1 + 6, chartTop - 18);
                }

                g.setStroke(new BasicStroke(1f));
            }

            // Bars / dots / line
            if (mode == 3) {
                drawLineView(g, data, flags, a1, a2, mk, lo, hi, chartLeft, chartTop, chartHeight,
                        barSpace, maximumValue, messageColor, pulseNow);
            } else {
                for (int index = 0; index < count; index++) {

                    double v = shown[index];
                    int barHeight = Math.max(1, (int) (v / maximumValue * chartHeight));

                    int x = (int) (chartLeft + index * barSpace + (barSpace - barWidth) / 2);
                    int y = baseline - barHeight;

                    boolean active = index == a1 || index == a2;
                    Color barColor = barColor(index, flags, a1, a2, mk, lo, hi, mode, data[index], messageColor);

                    if (mode == 2) {
                        double radius = Math.max(3, Math.min(9, barSpace * 0.34));
                        int cx = (int) (chartLeft + (index + 0.5) * barSpace);

                        g.setColor(withAlpha(barColor, 55));
                        g.setStroke(new BasicStroke(1.3f));
                        g.drawLine(cx, baseline, cx, y);

                        if (active) {
                            double glow = radius + 4 + pulseNow * 6;
                            g.setColor(withAlpha(barColor, 70));
                            g.fillOval((int) (cx - glow), (int) (y - glow), (int) (glow * 2), (int) (glow * 2));
                        }

                        g.setColor(barColor);
                        g.fillOval((int) (cx - radius), (int) (y - radius), (int) (radius * 2), (int) (radius * 2));
                        g.setStroke(new BasicStroke(1f));
                        continue;
                    }

                    // Glow
                    if (active) {
                        int glowAlpha = 35 + (int) (pulseNow * 80);
                        g.setColor(withAlpha(barColor, Math.min(130, glowAlpha)));

                        int glowSize = 7 + (int) (pulseNow * 8);
                        g.fillRoundRect(x - glowSize, y - glowSize, (int) barWidth + glowSize * 2,
                                barHeight + glowSize * 2, 12, 12);
                    }

                    // Bar
                    g.setPaint(new GradientPaint(x, y, mix(barColor, Color.WHITE, 0.22),
                            x, y + barHeight, barColor));
                    g.fillRoundRect(x, y, (int) barWidth, barHeight, 8, 8);

                    // Highlight
                    g.setColor(new Color(255, 255, 255, 22));
                    g.fillRoundRect(x + 2, y + 2, Math.max(1, (int) barWidth - 4),
                            Math.min(6, barHeight), 5, 5);

                    // Value label
                    if (count <= 35) {
                        drawValue(g, data[index], x, y, (int) barWidth);
                    }
                }
            }

            // Reference line (pivot / key / running minimum)
            if (ref >= 0) {
                int ry = baseline - (int) (ref / (double) maximumValue * chartHeight);

                g.setColor(withAlpha(GOLD, 200));
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{7f, 5f}, 0f));
                g.drawLine(chartLeft, ry, chartLeft + chartWidth, ry);
                g.setStroke(new BasicStroke(1f));

                String text = refText + " = " + ref;
                g.setFont(new Font("SansSerif", Font.BOLD, 10));
                FontMetrics fm = g.getFontMetrics();
                int tw = fm.stringWidth(text) + 16;
                int tx = chartLeft + chartWidth - tw - 2;
                g.setColor(new Color(40, 34, 8, 235));
                g.fillRoundRect(tx, ry - 21, tw, 18, 9, 9);
                g.setColor(GOLD);
                g.drawString(text, tx + 8, ry - 8);
            }

            // Gap arcs (Shell / Comb)
            if (gap > 0) {
                drawGapChip(g, gap, chartLeft, chartTop);

                if (gap > 1 && a1 >= 0 && a2 >= 0 && a1 != a2) {
                    double x1 = chartLeft + (a1 + 0.5) * barSpace;
                    double x2 = chartLeft + (a2 + 0.5) * barSpace;
                    double y1 = baseline - shown[a1] / maximumValue * chartHeight - 12;
                    double y2 = baseline - shown[a2] / maximumValue * chartHeight - 12;
                    double lift = 30 + Math.abs(x2 - x1) * 0.18;

                    g.setColor(withAlpha(messageColor, 210));
                    g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.draw(new QuadCurve2D.Double(x1, y1, (x1 + x2) / 2, Math.min(y1, y2) - lift, x2, y2));
                    g.fillOval((int) x1 - 4, (int) y1 - 4, 8, 8);
                    g.fillOval((int) x2 - 4, (int) y2 - 4, 8, 8);
                    g.setStroke(new BasicStroke(1f));
                }
            } else {
                drawComparisonLine(g, a1, a2, mk, chartLeft, chartTop, chartHeight, barSpace, messageColor);
            }

            // Pointer marker (e.g. quick sort "i")
            if (pointer >= 0 && pointer < count) {
                int px = (int) (chartLeft + (pointer + 0.5) * barSpace);
                g.setColor(GOLD);
                g.fillPolygon(new int[]{px - 6, px + 6, px}, new int[]{baseline + 12, baseline + 12, baseline + 3}, 3);
                g.setFont(new Font("SansSerif", Font.BOLD, 10));
                g.drawString(pointerText, px - 3, baseline + 24);
            }

            // Hover inspector
            if (hoverIndex >= 0 && hoverIndex < count) {
                drawHover(g, data, hoverIndex, chartLeft, baseline, barSpace, maximumValue, chartHeight);
            }

            // Legend
            int legendY = height - 28;
            int lx = 38;
            lx = drawLegend(g, lx, legendY, BLUE, "UNSORTED");
            lx = drawLegend(g, lx, legendY, RED, "COMPARE");
            lx = drawLegend(g, lx, legendY, ORANGE, "SWAP / SHIFT");
            lx = drawLegend(g, lx, legendY, TEAL, "WRITE");
            lx = drawLegend(g, lx, legendY, PURPLE, "REFERENCE");
            drawLegend(g, lx, legendY, GREEN, "SORTED");

            // Shortcut hint
            String hint = "SPACE start/pause   S step   ESC stop   R reset   N new   B benchmark   M sound";
            g.setColor(DISABLED_TEXT);
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            int hintWidth = g.getFontMetrics().stringWidth(hint);
            if (lx + 90 + hintWidth < width - 30) {
                g.drawString(hint, width - 35 - hintWidth, legendY);
            }

            g.dispose();
        }

        // =====================================================
        // PENGUIN VIEW  (every array element is a penguin)
        // =====================================================

        /** One penguin. Identity is tracked so a swap really makes the same penguin hop across. */
        class Peng {
            int value;
            double pos;     // current position, in slot units
            double from;    // position the current hop started from
            int slot;       // destination slot
            double t = 1;   // hop progress 0..1 (1 = standing still)
        }

        Peng[] pengSlots = new Peng[0];
        long lastPengNanos = 0;

        void syncPenguins(int[] data) {

            int n = data.length;
            boolean snap = pengSlots.length != n;

            if (!snap && !sorting) {
                // New / custom data (different values) snaps; reset / stop (same values) hops back.
                int[] a = new int[n];
                int[] b = new int[n];
                for (int i = 0; i < n; i++) {
                    a[i] = data[i];
                    b[i] = pengSlots[i].value;
                }
                Arrays.sort(a);
                Arrays.sort(b);
                snap = !Arrays.equals(a, b);
            }

            if (snap) {
                pengSlots = new Peng[n];
                for (int i = 0; i < n; i++) {
                    Peng p = new Peng();
                    p.value = data[i];
                    p.pos = i;
                    p.from = i;
                    p.slot = i;
                    pengSlots[i] = p;
                }
                return;
            }

            List<Integer> open = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (pengSlots[i].value != data[i]) {
                    open.add(i);
                }
            }
            if (open.isEmpty()) {
                return;
            }

            List<Peng> pool = new ArrayList<>();
            for (int i : open) {
                pool.add(pengSlots[i]);
            }

            Peng[] next = pengSlots.clone();
            for (int i : open) {
                Peng best = null;
                double bestDistance = Double.MAX_VALUE;
                for (Peng p : pool) {
                    if (p.value == data[i] && Math.abs(p.slot - i) < bestDistance) {
                        bestDistance = Math.abs(p.slot - i);
                        best = p;
                    }
                }
                if (best == null) {
                    // intermediate states (merge buffers, counting sort): nearest penguin takes the value
                    for (Peng p : pool) {
                        if (Math.abs(p.slot - i) < bestDistance) {
                            bestDistance = Math.abs(p.slot - i);
                            best = p;
                        }
                    }
                    best.value = data[i];
                }
                pool.remove(best);
                next[i] = best;
            }

            for (int i : open) {
                Peng p = next[i];
                if (p.slot != i) {
                    p.from = p.pos;
                    p.slot = i;
                    p.t = 0;
                }
            }
            pengSlots = next;
        }

        void paintPenguins(Graphics2D g, int[] data, boolean[] flags, int a1, int a2, int mk,
                                   int lo, int hi, int cl, int ct, int cw, int ch, Color mc,
                                   String message, float pulseNow, String rLabel, int ref, String refText,
                                   int pointer, String pointerText) {

            int count = data.length;
            syncPenguins(data);

            long now = System.nanoTime();
            double dt = lastPengNanos == 0 ? 16 : Math.min(50, (now - lastPengNanos) / 1_000_000.0);
            lastPengNanos = now;
            double dur = Math.max(70, Math.min(650, animationDelay * 0.85));
            double clock = now / 1_000_000_000.0;

            for (Peng p : pengSlots) {
                if (p.t < 1) {
                    p.t = Math.min(1, p.t + dt / dur);
                    double e = p.t * p.t * (3 - 2 * p.t);
                    p.pos = p.from + (p.slot - p.from) * e;
                } else {
                    p.pos = p.slot;
                }
            }
            needsFrames = true;

            // scene rectangle
            int sx = cl - 8;
            int sy = ct - 20;
            int sw = cw + 16;
            int sh = ch + 28;
            int bottom = sy + sh;

            Shape oldClip = g.getClip();
            g.clip(new RoundRectangle2D.Double(sx, sy, sw, sh, 18, 18));
            drawPenguinScene(g, sx, sy, sw, sh);

            // title in the sky: drawn BEHIND the penguins and sized to the free sky space
            {
                String skyTitle = selectedAlgorithm().shortName + " Sort";
                int fontSize = (int) Math.max(11, Math.min(Math.min(34, sw / 20), sh * 0.30));
                g.setFont(new Font("SansSerif", Font.BOLD, fontSize));
                FontMetrics tfm = g.getFontMetrics();
                int titleX = sx + (sw - tfm.stringWidth(skyTitle)) / 2;
                int titleY = sy + 6 + tfm.getAscent();
                g.setColor(new Color(40, 25, 90, 70));
                g.drawString(skyTitle, titleX + 2, titleY + 2);
                g.setColor(new Color(255, 214, 70, 200));
                g.drawString(skyTitle, titleX, titleY);
            }

            // ice floe
            double iceX = sx + sw * 0.02;
            double iceW = sw * 0.96;
            double iceTop = bottom - sh * 0.21;
            double iceH = sh * 0.115;
            g.setColor(new Color(120, 125, 165));
            g.fill(new RoundRectangle2D.Double(iceX, iceTop + 6, iceW, iceH + sh * 0.05, 18, 18));
            g.setPaint(new GradientPaint(0, (float) iceTop, new Color(226, 230, 246),
                    0, (float) (iceTop + iceH), new Color(184, 192, 222)));
            g.fill(new RoundRectangle2D.Double(iceX, iceTop, iceW, iceH, 18, 18));

            double slotW = cw / (double) Math.max(1, count);
            double footY = iceTop + iceH * 0.72;
            double hMax = Math.min(sh * 0.50, slotW * 1.7);

            // coloured rings on the ice: compare / swap / marker / sorted
            for (Peng p : pengSlots) {
                int s = p.slot;
                double cx = cl + (p.pos + 0.5) * slotW;
                Color ring = null;
                if (s == a1 || s == a2) {
                    ring = mc;
                } else if (s == mk) {
                    ring = PURPLE;
                } else if (flags != null && s < flags.length && flags[s]) {
                    ring = GREEN;
                }
                if (ring != null) {
                    double rw = Math.min(slotW * 0.95, hMax * 0.75);
                    boolean hot = s == a1 || s == a2;
                    g.setColor(withAlpha(ring, hot ? 60 + (int) (pulseNow * 70) : 45));
                    g.fill(new Ellipse2D.Double(cx - rw / 2, footY - rw * 0.13, rw, rw * 0.26));
                    g.setColor(withAlpha(ring, hot ? 230 : 130));
                    g.setStroke(new BasicStroke(hot ? 2f : 1.2f));
                    g.draw(new Ellipse2D.Double(cx - rw / 2, footY - rw * 0.13, rw, rw * 0.26));
                    g.setStroke(new BasicStroke(1f));
                }
            }

            // range bracket along the front of the ice
            if (lo >= 0 && hi >= lo) {
                double x1 = cl + lo * slotW + 2;
                double x2 = cl + (hi + 1) * slotW - 2;
                double by = bottom - sh * 0.035;
                g.setColor(withAlpha(BLUE_LIGHT, 220));
                g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(new Path2D.Double() {{
                    moveTo(x1, by - 6);
                    lineTo(x1, by);
                    lineTo(x2, by);
                    lineTo(x2, by - 6);
                }});
                g.setStroke(new BasicStroke(1f));
                if (rLabel != null && !rLabel.isEmpty()) {
                    g.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g.setColor(withAlpha(new Color(60, 70, 130), 255));
                    g.drawString(rLabel, (int) x1 + 6, (int) by - 8);
                }
            }

            // draw order: standing penguins first, hoppers on top
            List<Peng> order = new ArrayList<>(Arrays.asList(pengSlots));
            order.sort((p, q) -> Double.compare(p.t < 1 ? 1 : 0, q.t < 1 ? 1 : 0));

            boolean celebrate = !sorting && flags != null && flags.length == count && count > 0;
            if (celebrate) {
                for (boolean f : flags) {
                    if (!f) {
                        celebrate = false;
                        break;
                    }
                }
            }

            for (Peng p : order) {

                double height = hMax * (0.46 + 0.54 * Math.min(1.0, p.value / (double) MAX_VALUE));
                double cx = cl + (p.pos + 0.5) * slotW;
                double y = footY;
                double wave = 0;
                double tilt = 0;

                if (p.t < 1) {
                    double dir = p.slot - p.from;
                    double dist = Math.abs(dir);
                    double hop = (dir > 0 ? height * 0.62 : height * 0.16) + Math.min(dist, 8) * slotW * 0.28;
                    hop = Math.min(hop, Math.max(0, footY - (sy + sh * 0.2) - height));
                    double s = Math.sin(Math.PI * p.t);
                    y -= s * hop;
                    wave = s;
                    tilt = (dir > 0 ? 1 : -1) * 0.18 * Math.sin(2 * Math.PI * p.t);
                } else if (p.slot == a1 || p.slot == a2) {
                    tilt = 0.09 * Math.sin(clock * 14 + p.slot);
                    wave = 0.25 + 0.2 * pulseNow;
                } else if (celebrate) {
                    wave = 0.5 + 0.5 * Math.sin(clock * 7 + p.slot * 0.8);
                    y -= Math.abs(Math.sin(clock * 5 + p.slot * 0.8)) * height * 0.07;
                }

                boolean blink = ((clock * 1000 + p.slot * 377) % 3600) < 130;

                // soft shadow on the ice
                double lift = Math.max(0, footY - y);
                double sw2 = height * 0.5 * (1 - Math.min(0.5, lift / (height * 1.5)));
                g.setColor(new Color(60, 60, 110, 70));
                g.fill(new Ellipse2D.Double(cx - sw2 / 2, footY - height * 0.03, sw2, height * 0.08));

                drawPenguin(g, cx, y, height, p.value, wave, tilt, slotW * 0.9 > 22, blink);
            }

            // pointer marker (quick sort "i")
            if (pointer >= 0 && pointer < count) {
                int px = (int) (cl + (pointer + 0.5) * slotW);
                int py = bottom - 4;
                g.setColor(GOLD);
                g.fillPolygon(new int[]{px - 6, px + 6, px}, new int[]{py, py, py - 9}, 3);
                g.setFont(new Font("SansSerif", Font.BOLD, 10));
                g.setColor(new Color(70, 55, 10));
                g.drawString(pointerText, px + 8, py);
            }

            // reference chip (pivot / key / running minimum)
            if (ref >= 0) {
                String text = refText + " = " + ref;
                g.setFont(new Font("SansSerif", Font.BOLD, 11));
                int tw = g.getFontMetrics().stringWidth(text) + 18;
                int tx = sx + sw - tw - 12;
                int ty = sy + 10;
                g.setColor(new Color(40, 34, 8, 220));
                g.fillRoundRect(tx, ty, tw, 22, 11, 11);
                g.setColor(GOLD);
                g.drawString(text, tx + 9, ty + 15);
            }

            g.setClip(oldClip);
            g.setColor(withAlpha(BORDER, 255));
            g.draw(new RoundRectangle2D.Double(sx, sy, sw, sh, 18, 18));
        }

        void drawPenguinScene(Graphics2D g, int sx, int sy, int sw, int sh) {

            // dusk sky
            g.setPaint(new GradientPaint(0, sy, new Color(118, 100, 172), 0, sy + sh * 0.7f, new Color(206, 184, 222)));
            g.fillRect(sx, sy, sw, sh);

            // twinkling stars
            double clock = System.nanoTime() / 1_000_000_000.0;
            for (int i = 0; i < 26; i++) {
                double fx = ((i * 7919L) % 1000) / 1000.0;
                double fy = ((i * 104729L) % 1000) / 1000.0 * 0.35;
                int a = 60 + (int) (90 * (0.5 + 0.5 * Math.sin(clock * 1.6 + i)));
                g.setColor(new Color(255, 255, 255, a));
                g.fillOval((int) (sx + fx * sw), (int) (sy + 6 + fy * sh), 2, 2);
            }

            // rolling hills
            g.setColor(new Color(150, 136, 196));
            g.fill(new Ellipse2D.Double(sx - sw * 0.1, sy + sh * 0.50, sw * 0.75, sh * 0.8));
            g.setColor(new Color(132, 120, 184));
            g.fill(new Ellipse2D.Double(sx + sw * 0.35, sy + sh * 0.56, sw * 0.85, sh * 0.8));

            // pine trees
            double[] tx = {0.05, 0.27, 0.74, 0.93};
            double[] th = {0.40, 0.30, 0.34, 0.44};
            for (int i = 0; i < tx.length; i++) {
                int x = (int) (sx + tx[i] * sw);
                int base = (int) (sy + sh * 0.66);
                int h = (int) (sh * th[i]);
                int w = (int) (h * 0.46);
                g.setColor(new Color(82, 70, 140));
                for (int k = 0; k < 3; k++) {
                    int top = base - h + k * (h / 4);
                    int bw = (int) (w * (0.55 + 0.25 * k));
                    g.fillPolygon(new int[]{x - bw, x + bw, x}, new int[]{top + h / 2, top + h / 2, top}, 3);
                }
                g.fillRect(x - 3, base - h / 8, 6, h / 8);
            }

            // igloo with glowing doorway
            int ix = (int) (sx + sw * 0.075);
            int iy = (int) (sy + sh * 0.70);
            int ir = (int) Math.min(sw * 0.075, sh * 0.26);
            g.setPaint(new GradientPaint(ix, iy - ir, new Color(244, 244, 252), ix, iy, new Color(196, 200, 226)));
            g.fill(new java.awt.geom.Arc2D.Double(ix - ir, iy - ir, ir * 2, ir * 2, 0, 180, java.awt.geom.Arc2D.PIE));
            g.setColor(new Color(150, 156, 196, 160));
            g.setStroke(new BasicStroke(1f));
            for (int k = 1; k <= 3; k++) {
                int yy = iy - ir * k / 4;
                int half = (int) Math.sqrt(Math.max(0, ir * ir - (double) (ir * k / 4) * (ir * k / 4)));
                g.drawLine(ix - half, yy, ix + half, yy);
            }
            int dw = ir / 2;
            g.setPaint(new RadialGradientPaint(ix, iy - dw / 2f, dw * 1.6f, new float[]{0f, 1f},
                    new Color[]{new Color(255, 214, 120, 255), new Color(255, 160, 60, 0)}));
            g.fill(new Ellipse2D.Double(ix - dw * 1.6, iy - dw * 2.1, dw * 3.2, dw * 3.2));
            g.setColor(new Color(255, 196, 100));
            g.fill(new java.awt.geom.Arc2D.Double(ix - dw / 2.0, iy - dw, dw, dw * 1.1, 0, 180, java.awt.geom.Arc2D.PIE));

            // snowman
            int mx = (int) (sx + sw * 0.955);
            int my = (int) (sy + sh * 0.70);
            int mr = (int) Math.min(sw * 0.03, sh * 0.1);
            g.setColor(new Color(236, 236, 246));
            g.fillOval(mx - mr, my - mr * 2, mr * 2, mr * 2);
            g.fillOval(mx - (int) (mr * 0.72), my - (int) (mr * 3.3), (int) (mr * 1.44), (int) (mr * 1.44));
            g.setColor(new Color(220, 70, 80));
            g.fillRoundRect(mx - (int) (mr * 0.7), my - (int) (mr * 2.35), (int) (mr * 1.4), Math.max(3, mr / 3), 4, 4);
            g.setColor(new Color(40, 40, 60));
            g.fillOval(mx - mr / 3 - 1, my - (int) (mr * 3.0), 3, 3);
            g.fillOval(mx + mr / 3 - 1, my - (int) (mr * 3.0), 3, 3);

            // snowy ground
            g.setPaint(new GradientPaint(0, sy + sh * 0.72f, new Color(168, 160, 208), 0, sy + sh, new Color(132, 128, 178)));
            g.fillRect(sx, (int) (sy + sh * 0.72), sw, (int) (sh * 0.28) + 1);
        }

        void drawPenguin(Graphics2D g0, double cx, double footY, double H, int value,
                                 double wave, double tilt, boolean showNumber, boolean blink) {

            Graphics2D g = (Graphics2D) g0.create();
            g.translate(cx, footY);
            g.rotate(tilt);

            double W = H * 0.52;

            // feet
            g.setColor(new Color(245, 150, 30));
            g.fill(new Ellipse2D.Double(-W * 0.42, -H * 0.05, W * 0.4, H * 0.08));
            g.fill(new Ellipse2D.Double(W * 0.02, -H * 0.05, W * 0.4, H * 0.08));

            // flippers (raised while hopping)
            Color dark = new Color(22, 24, 36);
            for (int side = -1; side <= 1; side += 2) {
                Graphics2D gf = (Graphics2D) g.create();
                gf.translate(side * W * 0.47, -H * 0.56);
                gf.rotate(-side * (0.28 + wave * 1.9));
                gf.setColor(dark);
                gf.fill(new Ellipse2D.Double(-W * 0.09, -H * 0.02, W * 0.18, H * 0.34));
                gf.dispose();
            }

            // body + head
            g.setPaint(new GradientPaint(0, (float) -H, new Color(52, 56, 78), 0, 0, new Color(16, 18, 28)));
            g.fill(new Ellipse2D.Double(-W / 2, -H * 0.97, W, H * 0.95));

            // belly
            g.setColor(new Color(248, 248, 252));
            g.fill(new Ellipse2D.Double(-W * 0.31, -H * 0.66, W * 0.62, H * 0.62));

            // eyes
            double er = Math.max(1.2, W * 0.1);
            for (int side = -1; side <= 1; side += 2) {
                double ex = side * W * 0.17;
                double ey = -H * 0.79;
                if (blink) {
                    g.setColor(Color.WHITE);
                    g.setStroke(new BasicStroke(Math.max(1f, (float) (er * 0.4))));
                    g.draw(new java.awt.geom.Line2D.Double(ex - er, ey, ex + er, ey));
                    g.setStroke(new BasicStroke(1f));
                } else {
                    g.setColor(Color.WHITE);
                    g.fill(new Ellipse2D.Double(ex - er, ey - er, er * 2, er * 2));
                    g.setColor(Color.BLACK);
                    g.fill(new Ellipse2D.Double(ex - er * 0.5, ey - er * 0.4, er, er));
                }
            }

            // beak
            g.setColor(new Color(250, 160, 32));
            g.fillPolygon(new int[]{(int) (-W * 0.1), (int) (W * 0.1), 0},
                    new int[]{(int) (-H * 0.73), (int) (-H * 0.73), (int) (-H * 0.65)}, 3);

            // scarf coloured by value (small = cool, large = warm)
            Color scarf = hueColor(value, true);
            g.setColor(scarf);
            g.fill(new RoundRectangle2D.Double(-W * 0.45, -H * 0.64, W * 0.9, H * 0.06, H * 0.05, H * 0.05));
            g.fill(new RoundRectangle2D.Double(W * 0.14, -H * 0.59, W * 0.11, H * 0.12, H * 0.04, H * 0.04));

            // number on the belly
            if (showNumber) {
                String text = String.valueOf(value);
                int size = (int) Math.max(8, Math.min(H * 0.2, W * 0.55 / Math.max(1, text.length()) * 1.6));
                g.setFont(new Font("SansSerif", Font.BOLD, size));
                FontMetrics fm = g.getFontMetrics();
                g.setColor(new Color(40, 34, 70));
                g.drawString(text, (float) (-fm.stringWidth(text) / 2.0), (float) (-H * 0.30 + fm.getAscent() / 2.5));
            }

            g.dispose();
        }

        int nodeAt(int px, int py) {
            double[] xs = gx;
            double[] ys = gy;
            if (xs == null || ys == null || ys.length != xs.length) {
                return -1;
            }
            for (int i = xs.length - 1; i >= 0; i--) {
                if (!nodeShown(i)) {
                    continue;
                }
                if (Math.hypot(px - nodeX(i), py - nodeY(i)) <= 24) {
                    return i;
                }
            }
            return -1;
        }

        int nodeX(int i) {
            return (int) (gLeft + 50 + gx[i] * (gWidth - 100));
        }

        int nodeY(int i) {
            return (int) (gTop + 36 + gy[i] * Math.max(1, gHeight - 90));
        }

        Color paperEdge(int state, Color ink) {
            switch (state) {
                case 1:
                    return new Color(37, 99, 235);
                case 2:
                    return new Color(22, 163, 74);
                case 3:
                    return new Color(220, 38, 38, 170);
                case 5:
                    return new Color(234, 138, 0);
                default:
                    return ink;
            }
        }

        Color edgeColor(int state, Color messageColor) {
            switch (state) {
                case 1:
                    return messageColor;
                case 2:
                    return GREEN;
                case 3:
                    return withAlpha(RED, 150);
                case 5:
                    return ORANGE;
                default:
                    return withAlpha(GRAY, 90);
            }
        }

        void paintGraph(Graphics2D g, int width, int height, Color messageColor) {

            double[] xs = gx;
            double[] ys = gy;
            int[] eu = edgeU;
            int[] ev = edgeV;
            int[] ew = edgeW;
            int[] es = edgeState;
            int[] ns = nodeState;
            int[] dist = distArr;
            int[] dsu = dsuView;

            needsFrames = false;
            gSpace = 0;
            gLeft = 35;
            gTop = 72;
            gWidth = width - 70;
            gHeight = height - 125;

            if (xs == null || ys == null || eu == null || ev == null || ew == null
                    || es == null || ns == null || dist == null) {
                return;
            }

            int n = xs.length;
            int m = eu.length;

            if (ys.length != n || es.length != m || ns.length != n || dist.length != n
                    || ev.length != m || ew.length != m || gWidth < 200 || gHeight < 90) {
                return;
            }

            Algorithm algorithm = selectedAlgorithm();
            float pulseNow = pulse;
            int total = graphTotal;
            int source = graphSource;

            // light "paper" canvas, textbook style
            final Color paper = new Color(244, 245, 247);
            final Color ink = new Color(24, 30, 38);
            g.setColor(paper);
            g.fillRoundRect(gLeft - 8, gTop - 6, gWidth + 16, height - 52 - (gTop - 6), 18, 18);

            // edges
            for (int e = 0; e < m; e++) {

                if (!edgeShown(e) || !nodeShown(eu[e]) || !nodeShown(ev[e])) {
                    continue;
                }

                int x1 = nodeX(eu[e]);
                int y1 = nodeY(eu[e]);
                int x2 = nodeX(ev[e]);
                int y2 = nodeY(ev[e]);

                Color c = paperEdge(es[e], ink);
                float wd;
                boolean dashed = false;

                switch (es[e]) {
                    case 1:
                        wd = 4f;
                        break;
                    case 2:
                        wd = 4.5f;
                        break;
                    case 3:
                        wd = 2f;
                        dashed = true;
                        break;
                    case 5:
                        wd = 3.5f;
                        break;
                    default:
                        wd = 2f;
                        break;
                }

                if (es[e] == 1) {
                    g.setColor(withAlpha(c, 40 + (int) (pulseNow * 60)));
                    g.setStroke(new BasicStroke(wd + 8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(x1, y1, x2, y2);
                }

                g.setColor(c);
                g.setStroke(dashed
                        ? new BasicStroke(wd, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{6f, 5f}, 0f)
                        : new BasicStroke(wd, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x1, y1, x2, y2);
            }
            g.setStroke(new BasicStroke(1f));

            // weights: plain numbers sitting in a gap of the edge
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics fm = g.getFontMetrics();
            for (int e = 0; e < m; e++) {
                if (!edgeShown(e) || !nodeShown(eu[e]) || !nodeShown(ev[e])) {
                    continue;
                }
                int mx = (nodeX(eu[e]) + nodeX(ev[e])) / 2;
                int my = (nodeY(eu[e]) + nodeY(ev[e])) / 2;
                String text = String.valueOf(ew[e]);
                int tw = fm.stringWidth(text) + 8;

                g.setColor(paper);
                g.fillRect(mx - tw / 2, my - 10, tw, 20);
                g.setColor(es[e] == 0 ? ink : paperEdge(es[e], ink));
                g.drawString(text, mx - fm.stringWidth(text) / 2, my + 5);
            }

            // nodes
            int r = 22;
            for (int i = 0; i < n; i++) {

                if (!nodeShown(i)) {
                    continue;
                }

                int x = nodeX(i);
                int y = nodeY(i);
                int state = ns[i];

                Color fill;
                if (algorithm == Algorithm.KRUSKAL && dsu != null && dsu.length == n) {
                    fill = lighten(COMPONENT_COLORS[findRoot(dsu, i) % COMPONENT_COLORS.length], 0.55);
                } else if (state == 1) {
                    fill = new Color(253, 224, 150);
                } else if (state == 2) {
                    fill = new Color(252, 165, 165);
                } else if (state == 3) {
                    fill = new Color(150, 222, 160);
                } else {
                    fill = new Color(224, 226, 230);
                }

                if (state == 2) {
                    int glow = r + 5 + (int) (pulseNow * 7);
                    g.setColor(withAlpha(RED, 70));
                    g.fillOval(x - glow, y - glow, glow * 2, glow * 2);
                }

                g.setColor(fill);
                g.fillOval(x - r, y - r, r * 2, r * 2);
                g.setColor(ink);
                g.setStroke(new BasicStroke(1.8f));
                g.drawOval(x - r, y - r, r * 2, r * 2);
                g.setStroke(new BasicStroke(1f));

                if (i == source && algorithm != Algorithm.KRUSKAL) {
                    g.setColor(ink);
                    g.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    g.drawString("src", x - g.getFontMetrics().stringWidth("src") / 2, y - r - 7);
                }

                g.setFont(new Font("SansSerif", Font.BOLD, 16));
                g.setColor(ink);
                String letter = nodeName(i);
                g.drawString(letter, x - g.getFontMetrics().stringWidth(letter) / 2, y + 6);

                if (algorithm == Algorithm.DIJKSTRA) {
                    String text = dist[i] >= INF ? "∞" : String.valueOf(dist[i]);
                    g.setFont(new Font("SansSerif", Font.BOLD, 12));
                    FontMetrics dm = g.getFontMetrics();
                    int tw = dm.stringWidth(text) + 14;
                    g.setColor(Color.WHITE);
                    g.fillRoundRect(x - tw / 2, y + r + 3, tw, 18, 9, 9);
                    g.setColor(dist[i] >= INF ? new Color(150, 155, 162) : new Color(200, 120, 0));
                    g.drawRoundRect(x - tw / 2, y + r + 3, tw, 18, 9, 9);
                    g.setColor(dist[i] >= INF ? new Color(110, 115, 122) : ink);
                    g.drawString(text, x - dm.stringWidth(text) / 2, y + r + 16);
                }
            }

            // running total (spanning tree algorithms)
            if (algorithm != Algorithm.DIJKSTRA && total >= 0) {
                String text = "TREE WEIGHT = " + total;
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                int tw = g.getFontMetrics().stringWidth(text) + 22;
                g.setColor(withAlpha(GREEN, 40));
                int bx = gLeft + gWidth - tw - 4;
                g.fillRoundRect(bx, gTop + 2, tw, 24, 12, 12);
                g.setColor(withAlpha(GREEN, 190));
                g.drawRoundRect(bx, gTop + 2, tw, 24, 12, 12);
                g.setColor(new Color(24, 30, 38));
                g.drawString(text, bx + 11, gTop + 19);
            }

            // hover inspector
            int hn = hoverNode;
            if (hn >= 0 && hn < n) {
                int degree = 0;
                for (int e = 0; e < m; e++) {
                    if (eu[e] == hn || ev[e] == hn) {
                        degree++;
                    }
                }
                String info = "Node " + nodeName(hn) + "   degree " + degree;
                if (algorithm == Algorithm.DIJKSTRA) {
                    info += "   distance " + (dist[hn] >= INF ? "∞" : String.valueOf(dist[hn]));
                } else if (algorithm == Algorithm.KRUSKAL && dsu != null && dsu.length == n) {
                    info += "   component " + nodeName(findRoot(dsu, hn));
                } else if (ns[hn] == 3) {
                    info += "   in the tree";
                }
                g.setFont(new Font("SansSerif", Font.BOLD, 11));
                int tw = g.getFontMetrics().stringWidth(info) + 20;
                int tx = Math.max(gLeft, Math.min(nodeX(hn) - tw / 2, width - 35 - tw));
                int ty = Math.max(gTop - 20, nodeY(hn) - r - 40);
                g.setColor(new Color(10, 14, 20, 240));
                g.fillRoundRect(tx, ty, tw, 22, 10, 10);
                g.setColor(BLUE_LIGHT);
                g.drawRoundRect(tx, ty, tw, 22, 10, 10);
                g.setColor(WHITE);
                g.drawString(info, tx + 10, ty + 15);
            }

            // legend
            int legendY = height - 28;
            int lx = 38;
            lx = drawLegend(g, lx, legendY, new Color(190, 194, 200), "UNVISITED");
            lx = drawLegend(g, lx, legendY, ORANGE, algorithm == Algorithm.KRUSKAL ? "TENTATIVE" : "QUEUED");
            lx = drawLegend(g, lx, legendY, RED, "CURRENT / EXAMINED");
            lx = drawLegend(g, lx, legendY, GREEN, "SETTLED / IN TREE");
            drawLegend(g, lx, legendY, withAlpha(RED, 180), "REJECTED EDGE");

            {
                String hint = algorithm == Algorithm.KRUSKAL
                        ? "Drag nodes to rearrange the graph"
                        : "Click a node to set the source  ·  drag nodes to rearrange";
                g.setColor(DISABLED_TEXT);
                g.setFont(new Font("SansSerif", Font.PLAIN, 10));
                int hintWidth = g.getFontMetrics().stringWidth(hint);
                if (lx + 120 + hintWidth < width - 30) {
                    g.drawString(hint, width - 35 - hintWidth, legendY);
                }
            }
        }

        Color barColor(int index, boolean[] flags, int a1, int a2, int mk,
                               int lo, int hi, int mode, int value, Color messageColor) {

            if (index == a1 || index == a2) {
                return messageColor;
            }

            if (index == mk) {
                return PURPLE;
            }

            boolean sorted = index < flags.length && flags[index];

            if (sorted) {
                return mode == 1 ? hueColor(value, true) : GREEN;
            }

            Color base = mode == 1 ? hueColor(value, false) : BLUE;

            if (lo >= 0 && hi >= lo && (index < lo || index > hi)) {
                return withAlpha(base, 120);
            }

            return base;
        }

        void drawLineView(Graphics2D g, int[] data, boolean[] flags, int a1, int a2, int mk,
                                  int lo, int hi, int chartLeft, int chartTop, int chartHeight,
                                  double barSpace, int maximumValue, Color messageColor, float pulseNow) {

            int count = data.length;
            int baseline = chartTop + chartHeight;

            Path2D area = new Path2D.Double();
            Path2D line = new Path2D.Double();

            double firstX = chartLeft + 0.5 * barSpace;
            double lastX = chartLeft + (count - 0.5) * barSpace;

            area.moveTo(firstX, baseline);

            for (int i = 0; i < count; i++) {
                double x = chartLeft + (i + 0.5) * barSpace;
                double y = baseline - shown[i] / maximumValue * chartHeight;
                area.lineTo(x, y);
                if (i == 0) {
                    line.moveTo(x, y);
                } else {
                    line.lineTo(x, y);
                }
            }

            area.lineTo(lastX, baseline);
            area.closePath();

            g.setPaint(new GradientPaint(0, chartTop, withAlpha(BLUE, 110),
                    0, baseline, withAlpha(BLUE, 4)));
            g.fill(area);

            g.setColor(BLUE_LIGHT);
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(line);
            g.setStroke(new BasicStroke(1f));

            for (int i = 0; i < count; i++) {
                double x = chartLeft + (i + 0.5) * barSpace;
                double y = baseline - shown[i] / maximumValue * chartHeight;
                boolean active = i == a1 || i == a2;
                double r = active ? 6 + pulseNow * 2.5 : 3.2;

                g.setColor(barColor(i, flags, a1, a2, mk, lo, hi, 0, data[i], messageColor));
                g.fillOval((int) (x - r), (int) (y - r), (int) (r * 2), (int) (r * 2));
            }
        }

        void drawGapChip(Graphics2D g, int gap, int chartLeft, int chartTop) {
            String text = "GAP = " + gap;
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(text) + 20;
            g.setColor(withAlpha(PURPLE, 50));
            g.fillRoundRect(chartLeft + 4, chartTop - 22, tw, 22, 11, 11);
            g.setColor(withAlpha(PURPLE, 190));
            g.drawRoundRect(chartLeft + 4, chartTop - 22, tw, 22, 11, 11);
            g.setColor(WHITE);
            g.drawString(text, chartLeft + 14, chartTop - 7);
        }

        void drawHover(Graphics2D g, int[] data, int index, int chartLeft, int baseline,
                               double barSpace, int maximumValue, int chartHeight) {

            String text = "#" + index + "   value " + data[index];
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(text) + 18;

            int cx = (int) (chartLeft + (index + 0.5) * barSpace);
            int top = baseline - (int) (data[index] / (double) maximumValue * chartHeight);
            int x = Math.max(chartLeft, Math.min(cx - tw / 2, getWidth() - 35 - tw));
            int y = Math.max(gTop - 20, top - 34);

            g.setColor(new Color(10, 14, 20, 235));
            g.fillRoundRect(x, y, tw, 22, 10, 10);
            g.setColor(BLUE_LIGHT);
            g.drawRoundRect(x, y, tw, 22, 10, 10);
            g.setColor(WHITE);
            g.drawString(text, x + 9, y + 15);
        }

        void drawValue(Graphics2D g, int value, int x, int y, int width) {

            String text = String.valueOf(value);

            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.setColor(GRAY);

            int textWidth = g.getFontMetrics().stringWidth(text);
            g.drawString(text, x + (width - textWidth) / 2, y - 6);
        }

        void drawComparisonLine(Graphics2D g, int a1, int a2, int mk, int chartLeft, int chartTop,
                                        int chartHeight, double barSpace, Color color) {

            int first = a1;
            int second = a2 >= 0 ? a2 : mk;

            if (first < 0 || second < 0 || first == second) {
                return;
            }

            int x1 = (int) (chartLeft + first * barSpace + barSpace / 2);
            int x2 = (int) (chartLeft + second * barSpace + barSpace / 2);
            int y = chartTop + (int) (chartHeight * 0.1);

            g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(withAlpha(color, 120));

            g.drawLine(x1, y, x2, y);
            g.fillOval(x1 - 4, y - 4, 8, 8);
            g.fillOval(x2 - 4, y - 4, 8, 8);
            g.setStroke(new BasicStroke(1f));
        }

        int drawLegend(Graphics2D g, int x, int y, Color color, String text) {

            g.setColor(color);
            g.fillRoundRect(x, y - 9, 10, 10, 4, 4);

            g.setColor(GRAY);
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.drawString(text, x + 16, y);

            return x + 16 + g.getFontMetrics().stringWidth(text) + 18;
        }
    }

}
