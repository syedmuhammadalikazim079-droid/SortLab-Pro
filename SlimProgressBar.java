package sortlab;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static sortlab.Theme.*;

/**
 * Module 6 - User Interface & Control Layer
 * Thin progress bar shown under the canvas.
 */

class SlimProgressBar extends JComponent {

    double value = 0;
    Color color = GREEN;

    void setValue(double value, Color color) {
        this.value = Math.max(0, Math.min(1, value));
        this.color = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(PANEL_LIGHT);
        g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());

        int filled = (int) Math.round(getWidth() * value);
        if (filled > 0) {
            g.setPaint(new GradientPaint(0, 0, mix(color, Color.WHITE, 0.15), getWidth(), 0, color));
            g.fillRoundRect(0, 0, Math.max(filled, getHeight()), getHeight(),
                    getHeight(), getHeight());
        }
        g.dispose();
    }
}
