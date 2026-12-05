package sortlab;

import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

import static sortlab.Theme.*;
import static sortlab.UiKit.*;

/**
 * Module 3 - Data Structures Module (part 3)
 * Assembled panel: control rows, operation buttons, pseudocode/complexity side panel (DsInfo).
 */

class StructuresPanel extends StructuresCanvas {

    final java.util.function.IntConsumer onModeChange;

    StructuresPanel(java.util.function.IntConsumer onModeChange) {
        super();
        setLayout(new BorderLayout());
        this.onModeChange = onModeChange;
        setBackground(BACKGROUND);
        for (int i = 0; i < 3; i++) {
            models.add(new ArrayList<>());
        }
        canvas = new DsCanvas();
        info = new DsInfo();
        add(buildTop(), BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(info, BorderLayout.EAST);
        add(buildBottom(), BorderLayout.SOUTH);
        timer = new Timer(16, ignored -> tick());
        selectKind(DS_STACK);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        lastNs = System.nanoTime();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    // ---------- top bar and controls ----------

    JPanel buildTop() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        row.setBackground(PANEL);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        modeBox = new JComboBox<>(new String[]{"Sorting", "Graphs", "Data Structures"});
        modeBox.setPreferredSize(new Dimension(150, 28));
        styleComboBox(modeBox);
        modeBox.setSelectedIndex(2);
        modeBox.addActionListener(ignored -> {
            if (updatingMode) {
                return;
            }
            int index = modeBox.getSelectedIndex();
            if (index == 2) {
                return;
            }
            if (busy()) {
                syncMode();
                return;
            }
            onModeChange.accept(index);
        });
        row.add(createControl("MODE", modeBox));

        JPanel kinds = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        kinds.setOpaque(false);
        String[] labels = {"STACK  ·  PLATES", "QUEUE  ·  PEOPLE", "LINKED LIST  ·  TRAIN"};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            RoundedButton b = new RoundedButton(labels[i], new Color[]{ORANGE, TEAL, PURPLE}[i], true);
            b.setPreferredSize(new Dimension(i == 2 ? 190 : 150, 32));
            b.addActionListener(ignored -> {
                if (!busy()) {
                    selectKind(k);
                }
            });
            kindButtons.add(b);
            kinds.add(b);
        }
        row.add(createControl("STRUCTURE", kinds));

        speed = new JSlider(1, 10, 4);
        speed.setPreferredSize(new Dimension(165, 22));
        speed.setToolTipText("Left = slow, right = fast");
        styleSlider(speed);
        row.add(createSliderControl("ANIMATION SPEED", speed, v -> (40 + (v - 1) * 20) + "%"));
        return row;
    }

    JPanel buildBottom() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(PANEL);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER));

        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        inputs.setOpaque(false);
        valueField = styledField("Value 0-999. Leave empty for a random number.");
        indexField = styledField("Position in the list (0 = first wagon).");
        valueField.addActionListener(ignored -> {
            if (!busy()) {
                primaryOp();
            }
        });
        inputs.add(createControl("VALUE", valueField));
        indexControl = createControl("INDEX", indexField);
        inputs.add(indexControl);
        bottom.add(inputs);

        opsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        opsRow.setOpaque(false);
        opsRow.setBorder(new EmptyBorder(0, 0, 8, 0));
        bottom.add(opsRow);
        return bottom;
    }

    class DsInfo extends JPanel {

        DsInfo() {
            setPreferredSize(new Dimension(330, 400));
            setBackground(PANEL);
        }

        int section(Graphics2D g, String title, int y) {
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.setColor(DISABLED_TEXT);
            g.drawString(title, 18, y);
            return y + 16;
        }

        int paragraph(Graphics2D g, String text, int y, int width, Font font, Color c) {
            g.setFont(font);
            g.setColor(c);
            FontMetrics fm = g.getFontMetrics();
            for (String line : wrap(text, fm, width)) {
                g.drawString(line, 18, y);
                y += fm.getHeight() + 1;
            }
            return y;
        }

        @Override
        protected void paintComponent(Graphics gr) {
            super.paintComponent(gr);
            Graphics2D g = (Graphics2D) gr.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int tw = w - 36;
            g.setColor(BORDER);
            g.drawLine(0, 0, 0, h);

            Color accent = kindColor();
            String[] tagline = {"LIFO  -  Last In, First Out", "FIFO  -  First In, First Out", "Nodes linked by pointers"};
            String[] real = {
                    "A cafeteria plate dispenser. Clean plates are placed on top and the only plate a customer can reach is the top one, so the last plate put on is the first plate taken.",
                    "People waiting at a service window. New customers join at the rear (door side), the customer at the front is served first, then everybody steps forward.",
                    "A train. The engine only knows the first wagon (HEAD) and every wagon is coupled to the next one. To reach wagon 5 you must walk along the train, but adding or removing a wagon only changes couplings."};

            int y = 30;
            g.setFont(new Font("SansSerif", Font.BOLD, 19));
            g.setColor(accent);
            g.drawString(DS_NAMES[kind], 18, y);
            y += 20;
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g.setColor(GRAY);
            g.drawString(tagline[kind], 18, y);
            y += 24;

            y = section(g, "REAL-LIFE MODEL", y);
            y = paragraph(g, real[kind], y, tw, new Font("SansSerif", Font.PLAIN, 12), new Color(203, 213, 225));
            y += 12;

            y = section(g, "OPERATION", y);
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.setColor(accent);
            g.drawString(opTitle, 18, y);
            y += 8;
            if (opLines.length > 0) {
                int boxH = opLines.length * 17 + 12;
                g.setColor(PANEL_LIGHT);
                g.fillRoundRect(14, y, w - 28, boxH, 10, 10);
                g.setFont(new Font("Monospaced", Font.PLAIN, 11));
                for (int i = 0; i < opLines.length; i++) {
                    int ly = y + 6 + i * 17;
                    if (i == curLine) {
                        g.setColor(a(accent, 70));
                        g.fillRoundRect(18, ly, w - 36, 17, 6, 6);
                        g.setColor(accent);
                        g.fillRoundRect(18, ly + 2, 3, 13, 3, 3);
                    }
                    g.setColor(i == curLine ? Color.WHITE : GRAY);
                    g.drawString(opLines[i], 26, ly + 13);
                }
                y += boxH;
            }
            y += 22;

            y = section(g, "WHAT IS HAPPENING", y);
            y = paragraph(g, status, y, tw, new Font("SansSerif", Font.BOLD, 12), statusColor);
            y += 14;

            y = section(g, "TIME COMPLEXITY", y);
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            for (String[] row : complexity()) {
                g.setColor(GRAY);
                g.drawString(row[0], 18, y);
                g.setColor(row[1].equals("O(1)") ? GREEN : ORANGE);
                g.setFont(new Font("Monospaced", Font.BOLD, 12));
                g.drawString(row[1], w - 62, y);
                g.setFont(new Font("SansSerif", Font.PLAIN, 12));
                y += 17;
            }
            y += 12;

            if (y + 40 < h) {
                y = section(g, "EVENT LOG", y);
                g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                FontMetrics fm = g.getFontMetrics();
                int room = (h - y - 8) / 14;
                int from = Math.max(0, log.size() - room);
                for (int i = log.size() - 1; i >= from && y < h - 8; i--) {
                    String line = log.get(i);
                    while (fm.stringWidth(line) > tw && line.length() > 4) {
                        line = line.substring(0, line.length() - 2);
                    }
                    g.setColor(i == log.size() - 1 ? WHITE : DISABLED_TEXT);
                    g.drawString(line, 18, y);
                    y += 14;
                }
            }
            g.dispose();
        }
    }
}
