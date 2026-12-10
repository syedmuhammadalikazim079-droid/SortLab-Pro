package sortlab;

import java.awt.Color;

/**
 * Module 4 - Visualization & Rendering Layer
 * Small label chip (text + colours) drawn by the canvas and the structure view.
 */

class Chip {

    final String text;
    final Color border;
    final Color fill;

    Chip(String text, Color border, Color fill) {
        this.text = text;
        this.border = border;
        this.fill = fill;
    }
}
