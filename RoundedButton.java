package sortlab;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static sortlab.Theme.*;

/**
 * Module 6 - User Interface & Control Layer
 * Custom animated rounded button used by all controls.
 */

class RoundedButton extends JButton {

    final Color base;
    final boolean ghost;
    boolean active = false;

    RoundedButton(String text, Color base, boolean ghost) {
        super(text);
        this.base = base;
        this.ghost = ghost;

        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 12));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(ghost ? new Dimension(108, 32) : new Dimension(98, 32));
    }

    void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Color textColor;

        if (ghost) {
            Color fill = PANEL_LIGHT;
            Color line = BORDER;
            textColor = isEnabled() ? WHITE : DISABLED_TEXT;

            if (isEnabled()) {
                if (active) {
                    fill = withAlpha(base, 60);
                    line = base;
                } else if (getModel().isPressed()) {
                    fill = withAlpha(base, 70);
                    line = base;
                } else if (getModel().isRollover()) {
                    fill = withAlpha(base, 38);
                    line = withAlpha(base, 180);
                }
            }

            g.setColor(fill);
            g.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g.setColor(line);
            g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            if (isEnabled()) {
                g.setColor(base);
                g.fillRoundRect(10, h - 5, w - 20, 2, 2, 2);
            }
        } else {
            Color fill;
            if (!isEnabled()) {
                fill = PANEL_LIGHT;
            } else if (getModel().isPressed()) {
                fill = base.darker();
            } else if (getModel().isRollover()) {
                fill = mix(base, Color.WHITE, 0.12);
            } else {
                fill = base;
            }

            if (isEnabled()) {
                g.setPaint(new GradientPaint(0, 0, mix(fill, Color.WHITE, 0.12), 0, h, fill.darker()));
            } else {
                g.setColor(fill);
            }
            g.fillRoundRect(0, 0, w, h, 12, 12);
            textColor = isEnabled() ? Color.WHITE : DISABLED_TEXT;
        }

        g.setFont(getFont());
        FontMetrics metrics = g.getFontMetrics();
        int x = (w - metrics.stringWidth(getText())) / 2;
        int y = (h - metrics.getHeight()) / 2 + metrics.getAscent();

        g.setColor(textColor);
        g.drawString(getText(), x, y);
        g.dispose();
    }
}
