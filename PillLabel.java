package sortlab;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import static sortlab.Theme.*;

/**
 * Module 6 - User Interface & Control Layer
 * Rounded label used in the header.
 */

class PillLabel extends JLabel {

    PillLabel(String text) {
        super(text);
        setOpaque(false);
        setBorder(new EmptyBorder(5, 14, 5, 14));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(withAlpha(getForeground(), 34));
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g.setColor(withAlpha(getForeground(), 110));
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
        g.dispose();
        super.paintComponent(graphics);
    }
}
