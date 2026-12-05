package sortlab;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.util.List;

import static sortlab.Theme.*;

/**
 * Module 3 - Data Structures Module (part 2)
 * Painting: plates dispenser, queue counter with people, train wagons, effects.
 */

abstract class StructuresCanvas extends StructuresModel {

    class DsCanvas extends JPanel {

        DsCanvas() {
            setBackground(BACKGROUND);
            setPreferredSize(new Dimension(700, 420));
        }

        @Override
        protected void paintComponent(Graphics gr) {
            super.paintComponent(gr);
            Graphics2D g = (Graphics2D) gr.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            int w = getWidth(), h = getHeight();
            if (kind == DS_STACK) {
                paintStack(g, w, h);
            } else if (kind == DS_QUEUE) {
                paintQueue(g, w, h);
            } else {
                paintList(g, w, h);
            }
            paintParts(g, parts);

            if (flashRed > 0) {
                g.setColor(a(RED, (int) (60 * Math.min(1, flashRed))));
                g.fillRect(0, 0, w, h);
            }
            if (bannerT > 0) {
                g.setFont(new Font("SansSerif", Font.BOLD, 26));
                FontMetrics fm = g.getFontMetrics();
                int bw = fm.stringWidth(banner) + 56;
                float al = (float) Math.min(1, bannerT * 1.5);
                g.setColor(a(new Color(10, 14, 20), (int) (225 * al)));
                g.fillRoundRect((w - bw) / 2, 18, bw, 48, 24, 24);
                g.setColor(a(bannerColor, (int) (255 * al)));
                g.setStroke(new BasicStroke(2f));
                g.drawRoundRect((w - bw) / 2, 18, bw, 48, 24, 24);
                centerText(g, banner, w / 2.0, 42);
            }
            g.dispose();
        }
    }

    // ---------------------------------------------------------
    // STACK : a cafeteria plate dispenser
    // ---------------------------------------------------------

    void paintStack(Graphics2D g, int w, int h) {
        double cx = stackX(), wb = wellBottom(), wt = wellTop(), ph = plateH();
        double wellW = 232;

        g.setPaint(new GradientPaint(0, 0, new Color(25, 38, 51), 0, h, new Color(13, 19, 27)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(255, 255, 255, 9));
        for (int x = 0; x < w; x += 64) {
            g.drawLine(x, 0, x, (int) wb);
        }
        for (int y = 0; y < wb; y += 64) {
            g.drawLine(0, y, w, y);
        }

        // sign
        tag(g, "CAFETERIA  ·  PLATE DISPENSER", 190, 30, a(ORANGE, 40), ORANGE, 12);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(GRAY);
        g.drawString("Only the top plate can be taken", 52, 56);

        // counter
        int cy0 = (int) wb + 6;
        g.setPaint(new GradientPaint(0, cy0, new Color(156, 101, 58), 0, h, new Color(84, 53, 30)));
        g.fillRect(0, cy0, w, h - cy0);
        g.setColor(new Color(222, 168, 108));
        g.fillRect(0, cy0, w, 5);
        g.setColor(new Color(0, 0, 0, 40));
        for (int x = 30; x < w; x += 140) {
            g.drawLine(x, cy0 + 12, x + 90, cy0 + 12);
        }

        // incoming rack (right) and customer table (left)
        double rx = trayX(), ry = trayY() + ph * 0.5 + 6;
        g.setColor(new Color(120, 134, 150));
        g.fillRoundRect((int) rx - 95, (int) ry, 190, 9, 6, 6);
        g.setStroke(new BasicStroke(3f));
        g.drawLine((int) rx - 80, (int) ry + 9, (int) rx - 80, (int) ry + 50);
        g.drawLine((int) rx + 80, (int) ry + 9, (int) rx + 80, (int) ry + 50);
        g.setStroke(new BasicStroke(1f));
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.setColor(GRAY);
        centerText(g, "CLEAN PLATES  (incoming)", rx, ry + 64);

        double sx = servedX(), sy = servedY() + ph * 0.5 + 8;
        g.setColor(new Color(170, 120, 78));
        g.fill(new Ellipse2D.Double(sx - 70, sy, 140, 18));
        g.setColor(new Color(120, 82, 52));
        g.fillRect((int) sx - 5, (int) sy + 10, 10, 70);
        g.fill(new Ellipse2D.Double(sx - 34, sy + 74, 68, 10));
        g.setColor(GRAY);
        centerText(g, "CUSTOMER", sx, sy + 100);

        // dispenser
        double shake = Math.sin(clock * 70) * 7 * wellShake;
        java.awt.geom.AffineTransform saved = g.getTransform();
        g.translate(shake, 0);

        g.setColor(new Color(9, 13, 19));
        g.fillRoundRect((int) (cx - wellW / 2), (int) wt, (int) wellW, (int) (wb - wt), 8, 8);

        List<Item> m = model();
        for (int i = 0; i < m.size(); i++) {
            paintPlate(g, m.get(i), shake);
        }

        // steel walls drawn over the plates
        Color steelA = new Color(150, 163, 180), steelB = new Color(86, 98, 114);
        boolean full = m.size() >= DS_STACK_CAP;
        for (int side = -1; side <= 1; side += 2) {
            double wx = side < 0 ? cx - wellW / 2 - 12 : cx + wellW / 2;
            g.setPaint(new GradientPaint((float) wx, 0, side < 0 ? steelB : steelA, (float) wx + 12, 0, side < 0 ? steelA : steelB));
            g.fillRoundRect((int) wx, (int) wt - 6, 12, (int) (wb - wt) + 24, 6, 6);
        }
        g.setPaint(new GradientPaint(0, (float) wb, steelA, 0, (float) wb + 18, steelB));
        g.fillRoundRect((int) (cx - wellW / 2 - 12), (int) wb, (int) wellW + 24, 18, 8, 8);
        g.setColor(new Color(70, 80, 94));
        g.fillRect((int) (cx - wellW / 2), (int) wb - 8, (int) wellW, 8);
        // spring
        g.setColor(new Color(60, 68, 80));
        g.setStroke(new BasicStroke(2f));
        for (int i = 0; i < 6; i++) {
            double x0 = cx - 70 + i * 28;
            g.drawLine((int) x0, (int) wb - 8, (int) x0 + 14, (int) wb);
            g.drawLine((int) x0 + 14, (int) wb, (int) x0 + 28, (int) wb - 8);
        }
        g.setStroke(new BasicStroke(1f));
        if (full || flashRed > 0.3) {
            g.setColor(a(RED, 150));
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect((int) (cx - wellW / 2 - 12), (int) wt - 6, (int) wellW + 24, (int) (wb - wt) + 24, 10, 10);
            g.setStroke(new BasicStroke(1f));
        }
        g.setTransform(saved);

        // index ruler
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        for (int i = 0; i < DS_STACK_CAP; i++) {
            g.setColor(i < m.size() ? ORANGE : DISABLED_TEXT);
            g.drawString("[" + i + "]", (float) (cx + wellW / 2 + 22), (float) (slotY(i) + 4));
        }
        g.setColor(a(RED, 160));
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        g.drawString("MAX", (float) (cx + wellW / 2 + 22), (float) (wt - 4));

        // TOP pointer
        double py = topPtr;
        double lx = cx - wellW / 2 - 26;
        arrow(g, lx - 52, py, lx, py, GOLD, 3f);
        tag(g, "TOP", lx - 80, py, a(GOLD, 230), new Color(30, 22, 0), 13);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.setColor(GOLD);
        centerText(g, m.isEmpty() ? "top = -1  (empty)" : "top = " + (m.size() - 1), lx - 80, py + 22);

        // size readout
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(full ? RED : GREEN);
        centerText(g, "SIZE " + m.size() + " / " + DS_STACK_CAP + (full ? "   FULL" : (m.isEmpty() ? "   EMPTY" : "")), cx, wt - 24);

        for (Item it : ghosts) {
            paintPlate(g, it, 0);
        }
    }

    void paintPlate(Graphics2D g0, Item it, double offset) {
        Graphics2D g = (Graphics2D) g0.create();
        double ph = plateH() - 3, pw = 196;
        double x = it.x + Math.sin(clock * 60) * 6 * it.shake;
        g.translate(x - 0, it.y);
        g.scale(1 + 0.08 * it.bump, 1 - 0.22 * it.bump);
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, (float) Math.max(0, Math.min(1, it.alpha))));

        Path2D body = new Path2D.Double();
        body.moveTo(-pw / 2, -ph / 2);
        body.lineTo(pw / 2, -ph / 2);
        body.lineTo(pw * 0.37, ph / 2);
        body.lineTo(-pw * 0.37, ph / 2);
        body.closePath();
        g.setPaint(new GradientPaint(0, (float) (-ph / 2), new Color(250, 250, 252), 0, (float) (ph / 2), new Color(204, 212, 224)));
        g.fill(body);
        g.setColor(it.color);
        g.fillRoundRect((int) (-pw / 2 - 4), (int) (-ph / 2 - 3), (int) pw + 8, 7, 7, 7);
        g.setColor(a(it.color, 120));
        g.fillRect((int) (-pw * 0.33), (int) (ph / 2 - 5), (int) (pw * 0.66), 3);
        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, (int) Math.max(11, ph * 0.5)));
        centerText(g, String.valueOf(it.value), 0, 1);
        if (it.glow > 0) {
            g.setColor(a(GOLD, (int) (230 * Math.min(1, it.glow))));
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect((int) (-pw / 2 - 6), (int) (-ph / 2 - 5), (int) pw + 12, (int) ph + 9, 10, 10);
        }
        g.dispose();
    }

    // ---------------------------------------------------------
    // QUEUE : people waiting at a service window
    // ---------------------------------------------------------

    void paintQueue(Graphics2D g, int w, int h) {
        double fy = floorY();
        g.setPaint(new GradientPaint(0, 0, new Color(30, 40, 56), 0, (float) fy, new Color(21, 29, 41)));
        g.fillRect(0, 0, w, (int) fy + 8);
        g.setColor(new Color(255, 255, 255, 10));
        g.fillRect(0, (int) fy - 120, w, 4);
        // floor
        g.setPaint(new GradientPaint(0, (float) fy + 8, new Color(52, 58, 70), 0, h, new Color(28, 32, 40)));
        g.fillRect(0, (int) fy + 8, w, h - (int) fy - 8);
        g.setColor(new Color(255, 255, 255, 14));
        for (int x = 0; x < w; x += 90) {
            g.drawLine(x, (int) fy + 8, x - 40, h);
        }

        // slots + stanchions
        List<Item> m = model();
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        double sp = queueSpacing();
        for (int i = 0; i < DS_CAP; i++) {
            double sx = queueX(i);
            g.setColor(i < m.size() ? a(TEAL, 70) : new Color(255, 255, 255, 22));
            g.fill(new Ellipse2D.Double(sx - 30, fy - 6, 60, 16));
            g.setColor(i < m.size() ? TEAL : DISABLED_TEXT);
            centerText(g, "[" + i + "]", sx, fy + 34);
        }
        for (int i = 0; i <= DS_CAP; i++) {
            double px = queueX(0) - sp / 2 + i * sp;
            g.setColor(new Color(160, 170, 185));
            g.fillRoundRect((int) px - 3, (int) fy - 48, 6, 58, 3, 3);
            g.setColor(new Color(220, 200, 120));
            g.fill(new Ellipse2D.Double(px - 6, fy - 54, 12, 12));
            if (i < DS_CAP) {
                g.setColor(a(RED, 200));
                g.setStroke(new BasicStroke(2f));
                g.draw(new QuadCurve2D.Double(px, fy - 46, px + sp / 2, fy - 28, px + sp, fy - 46));
                g.setStroke(new BasicStroke(1f));
            }
        }

        paintCounter(g, fy);
        paintDoor(g, w, fy);

        // people: back of the line first so the front one overlaps
        for (int i = m.size() - 1; i >= 0; i--) {
            paintPerson(g, m.get(i));
        }
        for (Item it : ghosts) {
            paintPerson(g, it);
        }

        // FRONT / REAR markers
        if (!m.isEmpty()) {
            if (m.size() == 1) {
                tag(g, "FRONT = REAR", frontPtr, fy - 172, a(GOLD, 230), new Color(30, 22, 0), 12);
                arrow(g, frontPtr, fy - 162, frontPtr, fy - 146, GOLD, 2.5f);
            } else {
                tag(g, "FRONT", frontPtr, fy - 172, a(TEAL, 235), Color.WHITE, 12);
                arrow(g, frontPtr, fy - 162, frontPtr, fy - 146, TEAL, 2.5f);
                tag(g, "REAR", rearPtr, fy - 172, a(ORANGE, 235), new Color(40, 24, 0), 12);
                arrow(g, rearPtr, fy - 162, rearPtr, fy - 146, ORANGE, 2.5f);
            }
        } else {
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.setColor(ORANGE);
            centerText(g, "The line is empty   (front > rear)", (w + 300) / 2.0, fy - 100);
        }
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(m.size() >= DS_CAP ? RED : GREEN);
        centerText(g, "WAITING " + m.size() + " / " + DS_CAP + (m.size() >= DS_CAP ? "   FULL" : ""), (w + 300) / 2.0, fy + 70);
    }

    void paintCounter(Graphics2D g, double fy) {
        // window with the clerk behind glass
        g.setColor(new Color(15, 21, 30));
        g.fillRoundRect(40, (int) fy - 190, 170, 130, 10, 10);
        g.setPaint(new GradientPaint(40, (int) fy - 190, new Color(60, 78, 100), 40, (int) fy - 60, new Color(34, 46, 62)));
        g.fillRoundRect(46, (int) fy - 184, 158, 118, 8, 8);
        // clerk
        double cx = 125, cyy = fy - 66;
        g.setColor(new Color(236, 190, 150));
        g.fill(new Ellipse2D.Double(cx - 15, cyy - 78, 30, 30));
        g.setColor(new Color(60, 40, 30));
        g.fillArc((int) cx - 16, (int) cyy - 80, 32, 24, 0, 180);
        g.setColor(new Color(34, 110, 150));
        g.fillRoundRect((int) cx - 25, (int) cyy - 48, 50, 52, 18, 18);
        g.setColor(Color.WHITE);
        g.fillRect((int) cx - 4, (int) cyy - 48, 8, 18);
        g.setColor(new Color(40, 50, 70));
        g.fill(new Ellipse2D.Double(cx - 6, cyy - 66, 4, 4));
        g.fill(new Ellipse2D.Double(cx + 3, cyy - 66, 4, 4));
        // glass shine
        g.setColor(new Color(255, 255, 255, 22));
        g.fillPolygon(new int[]{46, 110, 80, 46}, new int[]{(int) fy - 184, (int) fy - 184, (int) fy - 66, (int) fy - 66}, 4);
        // counter desk
        g.setPaint(new GradientPaint(0, (float) fy - 62, new Color(176, 120, 72), 0, (float) fy + 12, new Color(106, 68, 40)));
        g.fillRoundRect(28, (int) fy - 62, 194, 76, 8, 8);
        g.setColor(new Color(232, 182, 120));
        g.fillRoundRect(24, (int) fy - 68, 202, 10, 6, 6);
        // sign + LED board
        tag(g, "WINDOW 1  ·  FRONT", 125, fy - 208, a(TEAL, 60), TEAL, 11);
        g.setColor(Color.BLACK);
        g.fillRoundRect(55, (int) fy - 262, 140, 40, 8, 8);
        g.setFont(new Font("SansSerif", Font.BOLD, 9));
        g.setColor(new Color(34, 197, 94, 190));
        centerText(g, "NOW SERVING", 125, fy - 252);
        g.setFont(new Font("Monospaced", Font.BOLD, 22));
        g.setColor(new Color(74, 222, 128));
        centerText(g, String.format("%03d", nowServing), 125, fy - 232);
        if (clerkBubble != null) {
            bubble(g, clerkBubble, 215, fy - 150);
        }
    }

    void paintDoor(Graphics2D g, int w, double fy) {
        g.setColor(new Color(15, 21, 30));
        g.fillRoundRect(w - 40, (int) fy - 160, 46, 172, 8, 8);
        g.setPaint(new GradientPaint(w - 34, 0, new Color(86, 118, 150, 120), w, 0, new Color(40, 60, 84, 120)));
        g.fillRect(w - 34, (int) fy - 152, 34, 160);
        tag(g, "ENTRANCE", w - 66, fy - 176, a(ORANGE, 60), ORANGE, 10);
    }

    void bubble(Graphics2D g, String text, double x, double y) {
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        FontMetrics fm = g.getFontMetrics();
        int bw = fm.stringWidth(text) + 20;
        int bx = (int) Math.max(4, Math.min(cw() - bw - 4, x - bw / 2.0));
        g.setColor(new Color(248, 250, 252));
        g.fillRoundRect(bx, (int) y - 26, bw, 26, 12, 12);
        g.fillPolygon(new int[]{(int) x - 6, (int) x + 6, (int) x}, new int[]{(int) y - 2, (int) y - 2, (int) y + 8}, 3);
        g.setColor(new Color(30, 41, 59));
        centerText(g, text, bx + bw / 2.0, y - 13);
    }

    void paintPerson(Graphics2D g0, Item it) {
        Graphics2D g = (Graphics2D) g0.create();
        double x = it.x, y = it.y;
        boolean moving = Math.abs(it.tx - it.x) > 3 || Math.abs(it.ty - it.y) > 3;
        double sw = moving ? Math.sin(it.walk * 11) * 9 : 0;
        double bob = moving ? Math.abs(Math.sin(it.walk * 11)) * 3 : 0;
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, (float) Math.max(0, Math.min(1, it.alpha))));
        Color shirt = it.color;
        Color skin = new Color[]{new Color(240, 196, 160), new Color(214, 158, 116), new Color(160, 108, 76), new Color(236, 184, 140)}[it.value % 4];

        g.setColor(new Color(0, 0, 0, 70));
        g.fill(new Ellipse2D.Double(x - 22, y - 5, 44, 12));

        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(36, 44, 62));
        g.draw(new java.awt.geom.Line2D.Double(x - 7, y - 30 - bob, x - 7 + sw, y - 2));
        g.draw(new java.awt.geom.Line2D.Double(x + 7, y - 30 - bob, x + 7 - sw, y - 2));
        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(skin);
        g.draw(new java.awt.geom.Line2D.Double(x - 17, y - 64 - bob, x - 21 - sw * 0.5, y - 40));
        g.draw(new java.awt.geom.Line2D.Double(x + 17, y - 64 - bob, x + 21 + sw * 0.5, y - 40));
        g.setStroke(new BasicStroke(1f));

        g.setPaint(new GradientPaint((float) x, (float) (y - 72), shirt.brighter(), (float) x, (float) (y - 26), shirt.darker()));
        g.fillRoundRect((int) (x - 18), (int) (y - 72 - bob), 36, 46, 16, 16);
        g.setColor(skin);
        g.fill(new Ellipse2D.Double(x - 15, y - 104 - bob, 30, 30));
        g.setColor(new Color(50, 36, 30));
        g.fillArc((int) (x - 16), (int) (y - 107 - bob), 32, 26, 0, 180);
        g.setColor(new Color(30, 41, 59));
        g.fill(new Ellipse2D.Double(x - 9, y - 92 - bob, 4, 5));
        g.fill(new Ellipse2D.Double(x - 1, y - 92 - bob, 4, 5));
        g.setStroke(new BasicStroke(1.5f));
        g.drawArc((int) (x - 8), (int) (y - 88 - bob), 10, 6, 200, 140);
        g.setStroke(new BasicStroke(1f));

        // ticket above the head
        g.setColor(new Color(250, 245, 225));
        g.fillRoundRect((int) (x - 24), (int) (y - 138 - bob), 48, 22, 6, 6);
        g.setColor(a(shirt, 255));
        g.fillRect((int) (x - 24), (int) (y - 138 - bob), 7, 22);
        g.setColor(new Color(40, 40, 50));
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        centerText(g, "#" + it.value, x + 4, y - 127 - bob);

        if (it.glow > 0) {
            g.setColor(a(GOLD, (int) (230 * Math.min(1, it.glow))));
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect((int) (x - 30), (int) (y - 144 - bob), 60, 146, 22, 22);
        }
        g.dispose();
        if (it.bubble != null) {
            bubble(g0, it.bubble, x + 10, y - 152);
        }
    }

    // ---------------------------------------------------------
    // LINKED LIST : a train of wagons coupled one after another
    // ---------------------------------------------------------

    void paintList(Graphics2D g, int w, int h) {
        double ry = railY();
        List<Item> m = model();
        g.setPaint(new GradientPaint(0, 0, new Color(12, 18, 36), 0, (float) ry, new Color(36, 46, 74)));
        g.fillRect(0, 0, w, (int) ry + 10);
        g.setColor(new Color(255, 255, 255, 60));
        for (int i = 0; i < 40; i++) {
            int sx = (i * 197) % Math.max(1, w), sy = (i * 83) % Math.max(1, (int) (ry * 0.6));
            g.fillRect(sx, sy, 2, 2);
        }
        g.setColor(new Color(250, 240, 200, 190));
        g.fill(new Ellipse2D.Double(w - 120, 70, 44, 44));
        g.setColor(new Color(12, 18, 36));
        g.fill(new Ellipse2D.Double(w - 108, 66, 44, 44));
        // hills
        Path2D hills = new Path2D.Double();
        hills.moveTo(0, ry);
        for (int x = 0; x <= w; x += 40) {
            hills.lineTo(x, ry - 60 - 36 * Math.sin(x / 130.0) - 18 * Math.sin(x / 47.0));
        }
        hills.lineTo(w, ry);
        hills.closePath();
        g.setColor(new Color(22, 32, 54));
        g.fill(hills);
        // ground and track
        g.setPaint(new GradientPaint(0, (float) ry, new Color(58, 52, 48), 0, h, new Color(26, 24, 24)));
        g.fillRect(0, (int) ry, w, h - (int) ry);
        g.setColor(new Color(90, 66, 44));
        for (int x = 6; x < w; x += 30) {
            g.fillRect(x, (int) ry + 6, 18, 8);
        }
        g.setColor(new Color(170, 178, 190));
        g.fillRect(0, (int) ry, w, 4);
        g.setColor(new Color(110, 118, 130));
        g.fillRect(0, (int) ry + 4, w, 2);

        // crane gantry
        g.setColor(new Color(240, 180, 40));
        g.fillRect(0, 10, w, 8);
        g.setColor(new Color(40, 30, 10));
        for (int x = 0; x < w; x += 24) {
            g.fillRect(x, 10, 12, 8);
        }
        g.setColor(new Color(240, 180, 40));
        g.fillRect(14, 10, 8, (int) ry - 10);
        g.fillRect(w - 24, 10, 8, (int) ry - 10);
        tag(g, "CRANE", 70, 40, a(GOLD, 40), GOLD, 10);

        paintEngine(g, ry, m);

        // wagons: first the couplers, then the bodies
        double ww = wagonW();
        int n = m.size();
        for (int i = 0; i < n; i++) {
            Item it = m.get(i);
            double cy = it.y - 38;
            double alpha = Math.max(0, Math.min(1, it.alpha));
            Color link = it.rev ? ORANGE : mix(new Color(200, 210, 224), BLUE_LIGHT, 0.4);
            if (it.rev) {
                if (i == 0) {
                    arrow(g, it.x - ww / 2, cy, it.x - ww / 2 - 46, cy, link, 3f);
                    g.setFont(new Font("SansSerif", Font.BOLD, 10));
                    g.setColor(ORANGE);
                    centerText(g, "NULL", it.x - ww / 2 - 26, cy - 14);
                } else {
                    Item p = m.get(i - 1);
                    arrow(g, it.x - ww / 2, cy, p.x + ww / 2, cy, link, 3f);
                }
            } else {
                if (i < n - 1) {
                    Item nx = m.get(i + 1);
                    if (!nx.hold && nx.alpha > 0.05) {
                        arrow(g, it.x + ww / 2, cy, nx.x - ww / 2, cy, link, 3f);
                    } else {
                        arrow(g, it.x + ww / 2, cy, it.x + ww / 2 + 26, cy, a(link, 150), 3f);
                    }
                }
            }
        }
        // NULL buffer stop
        double nullX = n == 0 ? wagonX(0) : m.get(n - 1).x + wagonSpacing();
        boolean lastRev = n > 0 && m.get(n - 1).rev;
        if (n > 0 && !lastRev && !m.get(n - 1).hold) {
            arrow(g, m.get(n - 1).x + ww / 2, railY() - 38, nullX - 18, railY() - 38, mix(new Color(200, 210, 224), BLUE_LIGHT, 0.4), 3f);
        }
        paintBuffer(g, nullX - 6, ry);

        for (Item it : ghosts) {
            paintWagon(g, it, -1);
        }
        for (int i = 0; i < n; i++) {
            paintWagon(g, m.get(i), i);
        }

        // pointer flags
        if (currIdx >= 0) {
            listFlag(g, currX, ry - 150, "cur", GOLD, new Color(30, 22, 0));
        }
        if (prevIdx >= 0) {
            listFlag(g, prevX, ry - 150 - 34, "prev", PURPLE, Color.WHITE);
        }
        paintParts(g, smoke);

        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.setColor(n >= DS_CAP ? RED : GREEN);
        centerText(g, "LENGTH " + n + " / " + DS_CAP + (n >= DS_CAP ? "   FULL" : (n == 0 ? "   EMPTY  (head = null)" : "")), w / 2.0 + 100, ry + 60);
    }

    void listFlag(Graphics2D g, double x, double y, String label, Color fill, Color fg) {
        g.setColor(fill);
        g.setStroke(new BasicStroke(2f));
        g.drawLine((int) x, (int) y + 12, (int) x, (int) y + 34);
        g.setStroke(new BasicStroke(1f));
        tag(g, label, x, y, fill, fg, 13);
        g.fillPolygon(new int[]{(int) x - 7, (int) x + 7, (int) x}, new int[]{(int) y + 30, (int) y + 30, (int) y + 42}, 3);
    }

    void paintBuffer(Graphics2D g, double x, double ry) {
        g.setColor(new Color(40, 40, 46));
        g.fillRect((int) x - 4, (int) ry - 74, 8, 74);
        for (int i = 0; i < 4; i++) {
            g.setColor(i % 2 == 0 ? RED : Color.WHITE);
            g.fillRect((int) x - 4, (int) ry - 74 + i * 8, 8, 8);
        }
        tag(g, "NULL", x, ry - 88, new Color(60, 20, 24), new Color(252, 165, 165), 11);
    }

    void paintEngine(Graphics2D g, double ry, List<Item> m) {
        double x = 118;
        // body
        g.setPaint(new GradientPaint(0, (float) ry - 90, new Color(220, 60, 60), 0, (float) ry - 20, new Color(120, 24, 30)));
        g.fillRoundRect((int) x - 66, (int) ry - 74, 132, 54, 14, 14);
        g.setColor(new Color(40, 44, 54));
        g.fillRoundRect((int) x + 6, (int) ry - 100, 56, 40, 8, 8);
        g.setColor(new Color(150, 200, 235));
        g.fillRoundRect((int) x + 14, (int) ry - 92, 22, 20, 5, 5);
        g.setColor(new Color(40, 44, 54));
        g.fillRect((int) x - 52, (int) ry - 100, 18, 30);
        g.fillRoundRect((int) x - 58, (int) ry - 108, 30, 10, 5, 5);
        g.setColor(new Color(255, 214, 90));
        g.fill(new Ellipse2D.Double(x - 74, ry - 56, 12, 12));
        // wheels
        for (int i = 0; i < 3; i++) {
            double wx = x - 40 + i * 40;
            g.setColor(new Color(24, 26, 34));
            g.fill(new Ellipse2D.Double(wx - 13, ry - 26, 26, 26));
            g.setColor(new Color(190, 198, 210));
            g.fill(new Ellipse2D.Double(wx - 4, ry - 17, 8, 8));
        }
        tag(g, "HEAD", x, ry - 52, new Color(0, 0, 0, 120), Color.WHITE, 13);
        // head pointer arrow to the first wagon (or to NULL when empty)
        double target = m.isEmpty() ? wagonX(0) - 6 : m.get(0).x - wagonW() / 2;
        if (m.isEmpty() || !m.get(0).hold) {
            arrow(g, x + 66, ry - 38, Math.max(x + 90, target), ry - 38, GOLD, 3f);
        }
    }

    void paintWagon(Graphics2D g0, Item it, int index) {
        Graphics2D g = (Graphics2D) g0.create();
        double ww = wagonW();
        double x = it.x + Math.sin(clock * 60) * 5 * it.shake;
        double y = it.y;
        float al = (float) Math.max(0, Math.min(1, it.alpha));
        g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, al));

        // crane cable
        if (it.carried && y < railY() - 80) {
            g.setColor(new Color(220, 220, 230));
            g.setStroke(new BasicStroke(2f));
            g.drawLine((int) x, 18, (int) x, (int) (y - 78));
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(240, 180, 40));
            g.fillRoundRect((int) x - 9, (int) (y - 82), 18, 10, 4, 4);
        }
        double sy = 1 - 0.14 * it.bump;
        g.translate(x, y);
        g.scale(1 + 0.06 * it.bump, sy);

        Color body = it.bad ? mix(it.color, RED, 0.55) : it.color;
        g.setPaint(new GradientPaint(0, -72, body.brighter(), 0, -18, body.darker()));
        g.fillRoundRect((int) (-ww / 2), -70, (int) ww, 52, 10, 10);
        g.setColor(body.darker().darker());
        g.fillRoundRect((int) (-ww / 2 - 3), -76, (int) ww + 6, 9, 6, 6);
        g.setColor(a(Color.BLACK, 40));
        for (int i = 1; i < 4; i++) {
            g.drawLine((int) (-ww / 2 + i * ww / 4), -66, (int) (-ww / 2 + i * ww / 4), -22);
        }
        // value plaque
        g.setColor(new Color(250, 248, 240));
        g.fillRoundRect((int) (-ww * 0.3), -58, (int) (ww * 0.6), 28, 8, 8);
        g.setColor(new Color(30, 41, 59));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        centerText(g, String.valueOf(it.value), 0, -44);
        // wheels
        for (int s = -1; s <= 1; s += 2) {
            g.setColor(new Color(24, 26, 34));
            g.fill(new Ellipse2D.Double(s * ww * 0.27 - 9, -18, 18, 18));
            g.setColor(new Color(190, 198, 210));
            g.fill(new Ellipse2D.Double(s * ww * 0.27 - 3, -12, 6, 6));
        }
        // outlines
        if (it.found) {
            g.setColor(a(GREEN, 255));
            g.setStroke(new BasicStroke(4f));
            g.drawRoundRect((int) (-ww / 2 - 5), -82, (int) ww + 10, 66, 14, 14);
        } else if (it.glow > 0) {
            g.setColor(a(it.bad ? RED : GOLD, (int) (230 * Math.min(1, it.glow))));
            g.setStroke(new BasicStroke(3f));
            g.drawRoundRect((int) (-ww / 2 - 5), -82, (int) ww + 10, 66, 14, 14);
        }
        g.dispose();

        if (index >= 0 && !it.hold) {
            g0.setFont(new Font("Monospaced", Font.BOLD, 11));
            g0.setColor(DISABLED_TEXT);
            centerText(g0, "[" + index + "]", it.x, railY() + 30);
        }
    }

    // =====================================================
    // INFORMATION PANEL
    // =====================================================

}
