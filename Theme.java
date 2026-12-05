package sortlab;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.Random;

/**
 * Module 6 - User Interface & Control Layer
 * Colours, size constants and small drawing helpers shared by every module.
 */

final class Theme {
    private Theme() {}

    static final int MIN_ELEMENTS = 8;
    static final int MAX_ELEMENTS = 70;

    static final int MIN_VALUE = 15;
    static final int MAX_VALUE = 400;

    static final Color BACKGROUND = new Color(8, 12, 18);
    static final Color PANEL = new Color(17, 23, 32);
    static final Color PANEL_LIGHT = new Color(27, 35, 48);
    static final Color BORDER = new Color(42, 54, 71);
    static final Color BLUE = new Color(59, 130, 246);
    static final Color BLUE_LIGHT = new Color(96, 165, 250);
    static final Color GREEN = new Color(34, 197, 94);
    static final Color RED = new Color(239, 68, 68);
    static final Color ORANGE = new Color(245, 158, 11);
    static final Color PURPLE = new Color(168, 85, 247);
    static final Color TEAL = new Color(20, 184, 166);
    static final Color GOLD = new Color(250, 204, 21);
    static final Color WHITE = new Color(241, 245, 249);
    static final Color GRAY = new Color(148, 163, 184);
    static final Color DISABLED_TEXT = new Color(100, 116, 139);

    static final String[] PATTERNS = {
            "Random", "Nearly Sorted", "Reversed", "Few Unique", "Already Sorted", "Mountain"
    };

    static final String[] VIEWS = {"Bars", "Spectrum", "Dots", "Line", "Penguins"};

    static Color withAlpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    static Color mix(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static Color hueColor(int value, boolean bright) {
        float h = (float) (0.62 - 0.62 * Math.min(1.0, value / (double) MAX_VALUE));
        return bright ? Color.getHSBColor(h, 0.85f, 1.0f) : Color.getHSBColor(h, 0.55f, 0.78f);
    }

    static final int INF = 1_000_000;
    static final String[] GRAPH_PATTERNS = {"Random", "Sparse", "Dense", "Grid"};
    static final Color[] COMPONENT_COLORS = {
            BLUE, ORANGE, TEAL, PURPLE, GOLD, RED, GREEN,
            new Color(236, 72, 153), BLUE_LIGHT, new Color(132, 204, 22)};

    static Color lighten(Color c, double amount) {
        int r = (int) (c.getRed() + (255 - c.getRed()) * amount);
        int g = (int) (c.getGreen() + (255 - c.getGreen()) * amount);
        int b = (int) (c.getBlue() + (255 - c.getBlue()) * amount);
        return new Color(r, g, b);
    }

    static String clipText(Graphics2D g, String text, int maxWidth) {

        FontMetrics metrics = g.getFontMetrics();

        if (metrics.stringWidth(text) <= maxWidth) {
            return text;
        }

        String clipped = text;
        while (clipped.length() > 4 && metrics.stringWidth(clipped + "…") > maxWidth) {
            clipped = clipped.substring(0, clipped.length() - 1);
        }

        return clipped + "…";
    }
}
