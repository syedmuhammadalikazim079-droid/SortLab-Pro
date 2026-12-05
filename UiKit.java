package sortlab;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.function.IntFunction;

import static sortlab.Theme.*;
import static sortlab.UiKit.*;

/**
 * Module 6 - User Interface & Control Layer
 * Static factories that style combo boxes / sliders and build labelled controls.
 */

final class UiKit {
    private UiKit() {}

    static JPanel createControl(String title, JComponent component) {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(title);
        label.setForeground(GRAY);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(2));
        panel.add(component);

        return panel;
    }

    static JPanel createSliderControl(String title, JSlider slider, IntFunction<String> formatter) {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel label = new JLabel(title);
        label.setForeground(GRAY);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));

        JLabel value = new JLabel(formatter.apply(slider.getValue()));
        value.setForeground(BLUE_LIGHT);
        value.setFont(new Font("SansSerif", Font.BOLD, 10));

        top.add(label, BorderLayout.WEST);
        top.add(value, BorderLayout.EAST);

        slider.addChangeListener(ignored -> value.setText(formatter.apply(slider.getValue())));
        slider.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(top);
        panel.add(Box.createVerticalStrut(2));
        panel.add(slider);

        return panel;
    }

    static void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setBackground(PANEL_LIGHT);
        comboBox.setForeground(WHITE);
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        comboBox.setFocusable(false);
        comboBox.setMaximumRowCount(12);
        comboBox.setBorder(new LineBorder(BORDER));

        comboBox.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton button = new JButton() {
                    @Override
                    protected void paintComponent(Graphics graphics) {
                        Graphics2D g = (Graphics2D) graphics.create();
                        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        g.setColor(PANEL_LIGHT);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(comboBox.isEnabled() ? GRAY : DISABLED_TEXT);
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g.fillPolygon(new int[]{cx - 5, cx + 5, cx},
                                new int[]{cy - 2, cy - 2, cy + 3}, 3);
                        g.dispose();
                    }
                };

                button.setBorder(BorderFactory.createEmptyBorder());
                button.setContentAreaFilled(false);
                button.setFocusable(false);

                return button;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(PANEL_LIGHT);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = (BasicComboPopup) super.createPopup();
                popup.setBorder(new LineBorder(BORDER));
                popup.getList().setBackground(PANEL_LIGHT);
                return popup;
            }
        });

        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(5, 10, 5, 10));
                label.setBackground(isSelected ? BLUE : PANEL_LIGHT);
                label.setForeground(comboBox.isEnabled() ? WHITE : DISABLED_TEXT);
                return label;
            }
        });
    }

    static void styleSlider(JSlider slider) {

        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.setPaintTicks(false);
        slider.setPaintLabels(false);

        slider.setUI(new BasicSliderUI(slider) {

            @Override
            protected Dimension getThumbSize() {
                return new Dimension(16, 16);
            }

            @Override
            public void paintFocus(Graphics g) {
                // No focus rectangle.
            }

            @Override
            public void paintTrack(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int cy = trackRect.y + trackRect.height / 2;
                g.setColor(BORDER);
                g.fillRoundRect(trackRect.x, cy - 2, trackRect.width, 4, 4, 4);

                int fillWidth = thumbRect.x + thumbRect.width / 2 - trackRect.x;
                g.setColor(slider.isEnabled() ? BLUE : DISABLED_TEXT);
                g.fillRoundRect(trackRect.x, cy - 2, Math.max(0, fillWidth), 4, 4, 4);
                g.dispose();
            }

            @Override
            public void paintThumb(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g.setColor(slider.isEnabled() ? BLUE_LIGHT : DISABLED_TEXT);
                g.fillOval(thumbRect.x, thumbRect.y, thumbRect.width - 1, thumbRect.height - 1);
                g.setColor(PANEL);
                g.fillOval(thumbRect.x + 5, thumbRect.y + 5,
                        thumbRect.width - 11, thumbRect.height - 11);
                g.dispose();
            }
        });
    }

}
