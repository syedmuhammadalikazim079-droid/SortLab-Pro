package sortlab;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static sortlab.Theme.*;
import static sortlab.UiKit.*;

/**
 * SortLab Pro - professional sorting algorithm visualizer.
 *
 * Highlights
 *  - 12 algorithms, each with its own dedicated visualization:
 *      Bubble / Cocktail  : shrinking scan window, direction badge
 *      Selection          : running-minimum reference line
 *      Insertion          : floating key line + sorted prefix
 *      Shell / Comb       : gap arcs linking the compared elements
 *      Merge              : split / merge bands + live left/right buffers
 *      Quick              : partition window, pivot line, "i" pointer
 *      Heap               : live binary-tree view of the heap
 *      BST (Tree) Sort    : the real tree is built, then traversed in-order
 *      Counting           : live count-array histogram
 *      Radix (LSD)        : ten digit buckets filled per pass
 *  - Five render styles (Bars, Spectrum, Dots, Line, Penguins) with eased motion
 *    (Penguins: every element is a numbered penguin that hops past its neighbours)
 *  - Pseudocode panel with the active line highlighted
 *  - Step-by-step mode, pause/resume, stop, reset, new array
 *  - Data patterns incl. Already Sorted and Mountain, plus custom array input
 *  - Benchmark: runs all 12 algorithms on the same data and ranks them
 *  - Sound (each step plays a tone matching the element's value)
 *  - Run history, PNG export, hover inspector, verification sweep
 *  - "Data Structures" mode: Stack (a pile of plates), Queue (people in a line) and Linked List
 *    (a train of wagons) with real-life animations for every operation
 *  - Shortcuts: SPACE start/pause, S step, ESC stop, R reset, N new, B benchmark, M sound
 */
public class SortingVisualizer extends RenderingInsight {

    // =========================================================
    // CONSTANTS
    // =========================================================

    // =========================================================
    // COLOR HELPERS
    // =========================================================

    // =========================================================
    // ALGORITHM CATALOGUE
    // =========================================================

    // =========================================================
    // DATA (shared between UI thread and sorting thread)
    // =========================================================

    // =========================================================
    // GUI
    // =========================================================

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public SortingVisualizer() {

        setTitle("SortLab Pro - Sorting Algorithm Visualizer");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(1420, screen.width - 30), Math.min(930, screen.height - 50));
        setMinimumSize(new Dimension(1200, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        UIManager.put("ToolTip.background", PANEL_LIGHT);
        UIManager.put("ToolTip.foreground", WHITE);
        UIManager.put("ToolTip.border", new LineBorder(BORDER));
        UIManager.put("ComboBox.disabledBackground", PANEL_LIGHT);
        UIManager.put("ComboBox.disabledForeground", DISABLED_TEXT);

        generateArray();

        visualizationPanel = new VisualizationPanel();
        insightPanel = new InsightPanel();
        insightScroll = new JScrollPane(insightPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        insightScroll.setBorder(null);
        insightScroll.setOpaque(false);
        insightScroll.getViewport().setBackground(BACKGROUND);
        insightScroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        insightScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        insightScroll.getVerticalScrollBar().setUnitIncrement(18);
        insightScroll.setVisible(insightPanel.isVisible());

        centerColumn = new JPanel(new BorderLayout());
        centerColumn.setBackground(BACKGROUND);
        centerColumn.add(visualizationPanel, BorderLayout.CENTER);
        southHolder = new JPanel(new BorderLayout());
        southHolder.setOpaque(false);
        southHolder.add(insightScroll, BorderLayout.CENTER);
        centerColumn.add(southHolder, BorderLayout.SOUTH);
        centerColumn.add(createStatisticsPanel(), BorderLayout.NORTH);
        centerColumn.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                adjustInsightHeight();
            }
        });

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BACKGROUND);
        main.add(centerColumn, BorderLayout.CENTER);
        main.add(createSidebar(), BorderLayout.EAST);

        JPanel sortingCard = new JPanel(new BorderLayout());
        sortingCard.setBackground(BACKGROUND);
        sortingCard.add(main, BorderLayout.CENTER);
        sortingCard.add(createBottomSection(), BorderLayout.SOUTH);

        structuresPanel = new StructuresPanel(index -> modeSelector.setSelectedIndex(index));
        rootCards = new CardLayout();
        rootHolder = new JPanel(rootCards);
        rootHolder.setBackground(BACKGROUND);
        rootHolder.add(sortingCard, "sort");
        rootHolder.add(structuresPanel, "ds");

        add(createHeader(), BorderLayout.NORTH);
        add(rootHolder, BorderLayout.CENTER);

        clockTimer = new Timer(50, ignored -> tickClock());

        frameTimer = new Timer(16, ignored -> {
            if (sorting || visualizationPanel.needsFrames) {
                visualizationPanel.repaint();
                if (insightPanel.isVisible()) {
                    insightPanel.repaint();
                }
                codePanel.repaint();
            }
        });
        frameTimer.start();

        setupKeyboardShortcuts();
        updateAlgorithmInformation();
        updateButtonStates();
        refreshLive();

        setVisible(true);
    }

    // =========================================================
    // HEADER
    // =========================================================

    JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // logo: four rising bars
                Color[] colors = {BLUE_LIGHT, TEAL, GREEN, ORANGE};
                int[] heights = {9, 15, 21, 27};
                int baseY = getHeight() / 2 + 14;
                for (int i = 0; i < 4; i++) {
                    g.setColor(colors[i]);
                    g.fillRoundRect(24 + i * 10, baseY - heights[i], 7, heights[i], 4, 4);
                }

                // accent line
                g.setPaint(new GradientPaint(0, 0, BLUE, getWidth() / 2f, 0, PURPLE));
                g.fillRect(0, getHeight() - 2, getWidth() / 2, 2);
                g.setPaint(new GradientPaint(getWidth() / 2f, 0, PURPLE, getWidth(), 0, TEAL));
                g.fillRect(getWidth() / 2, getHeight() - 2, getWidth() - getWidth() / 2, 2);
                g.dispose();
            }
        };
        header.setBackground(PANEL);
        header.setBorder(new EmptyBorder(8, 72, 10, 26));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("SORTLAB  PRO");
        title.setForeground(WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 21));

        JLabel subtitle = new JLabel("Sorting, Graph & Data Structure Visualizer");
        subtitle.setForeground(GRAY);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(1));
        titlePanel.add(subtitle);

        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        statusLabel = new PillLabel("● READY");
        statusLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        statusLabel.setForeground(GREEN);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        animationLabel = new JLabel("READY");
        animationLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        animationLabel.setForeground(GRAY);
        animationLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        rightPanel.add(statusLabel);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(animationLabel);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    // =========================================================
    // SIDEBAR
    // =========================================================

    JComponent createSidebar() {

        JPanel content = new SidebarContent();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(PANEL);
        content.setBorder(new EmptyBorder(14, 16, 14, 18));

        sideTitleLabel = new JLabel("Bubble Sort");
        sideTitleLabel.setForeground(WHITE);
        sideTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        sideTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sideDescLabel = new JLabel();
        sideDescLabel.setForeground(GRAY);
        sideDescLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sideDescLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideDescLabel.setBorder(new EmptyBorder(6, 0, 0, 0));

        complexityPanel = new ComplexityPanel();
        codePanel = new CodePanel();
        historyPanel = new HistoryPanel();

        for (JComponent component : new JComponent[]{complexityPanel, codePanel, historyPanel}) {
            component.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        content.add(sideTitleLabel);
        content.add(sideDescLabel);
        content.add(sectionHeader("COMPLEXITY"));
        content.add(complexityPanel);
        content.add(sectionHeader("PSEUDOCODE"));
        content.add(codePanel);
        content.add(sectionHeader("RUN HISTORY"));
        content.add(historyPanel);
        content.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, BORDER));
        scroll.getViewport().setBackground(PANEL);
        scroll.setPreferredSize(new Dimension(350, 100));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }

    JLabel sectionHeader(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(DISABLED_TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(16, 0, 7, 0));
        return label;
    }

    // =========================================================
    // BOTTOM SECTION
    // =========================================================

    JPanel createBottomSection() {

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BACKGROUND);

        bottom.add(createControlPanel(), BorderLayout.CENTER);

        return bottom;
    }

    // =========================================================
    // CONTROL PANEL
    // =========================================================

    JPanel createControlPanel() {

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBackground(PANEL);
        controls.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER));

        // ---------------- Row 1: selectors and sliders ----------------

        JPanel rowOne = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        rowOne.setOpaque(false);

        modeSelector = new JComboBox<>(new String[]{"Sorting", "Graphs", "Data Structures"});
        modeSelector.setPreferredSize(new Dimension(110, 28));
        styleComboBox(modeSelector);
        modeSelector.addActionListener(ignored -> onModeChanged());
        rowOne.add(createControl("MODE", modeSelector));

        algorithmSelector = new JComboBox<>(Algorithm.sortingValues());
        algorithmSelector.setPreferredSize(new Dimension(200, 28));
        styleComboBox(algorithmSelector);
        algorithmSelector.addActionListener(ignored -> {
            if (!sorting && !switchingMode) {
                if (arrayIsSorted) {
                    array = original.clone();
                    arrayIsSorted = false;
                }
                resetStatistics();
                setStatus("READY", GREEN);
                updateAlgorithmInformation();
                refreshLive();
            }
        });
        rowOne.add(createControl("ALGORITHM", algorithmSelector));

        patternSelector = new JComboBox<>(PATTERNS);
        patternSelector.setPreferredSize(new Dimension(145, 28));
        styleComboBox(patternSelector);
        patternSelector.addActionListener(ignored -> {
            if (!sorting && !switchingMode) {
                generateArray();
                refreshLive();
            }
        });
        rowOne.add(createControl("DATA PATTERN", patternSelector));

        viewSelector = new JComboBox<>(VIEWS);
        viewSelector.setPreferredSize(new Dimension(115, 28));
        styleComboBox(viewSelector);
        viewSelector.setSelectedIndex(4);
        viewSelector.addActionListener(ignored -> visualizationPanel.repaint());
        rowOne.add(createControl("VIEW STYLE", viewSelector));

        speedSlider = new JSlider(1, 50, 25);
        speedSlider.setPreferredSize(new Dimension(165, 22));
        speedSlider.setToolTipText("Left = slow, right = fast");
        styleSlider(speedSlider);
        updateDelayFromSlider();
        speedSlider.addChangeListener(ignored -> updateDelayFromSlider());
        rowOne.add(createSliderControl("ANIMATION SPEED", speedSlider, v -> (v * 2) + "%"));

        sizeSlider = new JSlider(MIN_ELEMENTS, MAX_ELEMENTS, numberOfElements);
        sizeSlider.setPreferredSize(new Dimension(165, 22));
        sizeSlider.setToolTipText("Number of array elements");
        styleSlider(sizeSlider);
        sizeSlider.addChangeListener(ignored -> {
            if (sorting || switchingMode) {
                return;
            }
            if (graphMode) {
                if (sizeSlider.getValue() != graphNodeCount) {
                    graphNodeCount = sizeSlider.getValue();
                    generateArray();
                    refreshLive();
                }
            } else if (sizeSlider.getValue() != numberOfElements) {
                numberOfElements = sizeSlider.getValue();
                generateArray();
                refreshLive();
            }
        });
        rowOne.add(createSliderControl("SIZE", sizeSlider, v -> v + (graphMode ? " nodes" : " items")));

        // ---------------- Row 2: buttons ----------------

        JPanel rowTwo = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        rowTwo.setOpaque(false);
        rowTwo.setBorder(new EmptyBorder(0, 0, 6, 0));

        startButton = new RoundedButton("START", GREEN, false);
        startButton.setToolTipText("Start sorting (Space)");
        startButton.addActionListener(ignored -> startSorting(false));

        pauseButton = new RoundedButton("PAUSE", ORANGE, false);
        pauseButton.setToolTipText("Pause / resume (Space)");
        pauseButton.addActionListener(ignored -> togglePause());

        stepButton = new RoundedButton("STEP", TEAL, false);
        stepButton.setToolTipText("Advance exactly one animation step (S or Right arrow)");
        stepButton.addActionListener(ignored -> stepSorting());

        stopButton = new RoundedButton("STOP", RED, false);
        stopButton.setToolTipText("Stop and restore the unsorted array (Esc)");
        stopButton.addActionListener(ignored -> stopSorting());

        resetButton = new RoundedButton("RESET", PURPLE, false);
        resetButton.setToolTipText("Restore the original unsorted data (R)");
        resetButton.addActionListener(ignored -> resetArray());

        newArrayButton = new RoundedButton("NEW ARRAY", BLUE, false);
        newArrayButton.setToolTipText("Generate new data (N)");
        newArrayButton.addActionListener(ignored -> newArray());

        customButton = new RoundedButton("CUSTOM DATA", BLUE_LIGHT, true);
        customButton.setToolTipText("Type your own array (Sorting) or edge list (Graphs)");
        customButton.addActionListener(ignored -> customArray());

        benchmarkButton = new RoundedButton("BENCHMARK", GOLD, true);
        benchmarkButton.setToolTipText("Run every algorithm of the current mode on the same data and rank them (B)");
        benchmarkButton.addActionListener(ignored -> startBenchmark());

        exportButton = new RoundedButton("EXPORT PNG", TEAL, true);
        exportButton.setToolTipText("Save the current canvas as an image");
        exportButton.addActionListener(ignored -> exportImage());

        soundButton = new RoundedButton("SOUND OFF", GREEN, true);
        soundButton.setToolTipText("Play a tone for every step (M)");
        soundButton.addActionListener(ignored -> toggleSound());

        rowTwo.add(startButton);
        rowTwo.add(pauseButton);
        rowTwo.add(stepButton);
        rowTwo.add(stopButton);
        rowTwo.add(resetButton);
        rowTwo.add(newArrayButton);
        rowTwo.add(Box.createHorizontalStrut(14));
        rowTwo.add(customButton);
        rowTwo.add(benchmarkButton);
        rowTwo.add(exportButton);
        rowTwo.add(soundButton);

        controls.add(rowOne);
        controls.add(rowTwo);

        return controls;
    }

    // =========================================================
    // STATISTICS PANEL
    // =========================================================

    JPanel createStatisticsPanel() {

        JPanel cards = new JPanel(new GridLayout(1, 5, 10, 0));
        cards.setBackground(BACKGROUND);
        cards.setBorder(new EmptyBorder(10, 12, 0, 12));

        comparisonLabel = createValueLabel("0");
        writesLabel = createValueLabel("0");
        timeLabel = createValueLabel("0.00 s");
        stepsLabel = createValueLabel("0");

        cards.add(createCard("COMPARISONS", comparisonLabel, BLUE));
        cards.add(createCard("SWAPS / WRITES", writesLabel, ORANGE));
        cards.add(createCard("ELAPSED TIME", timeLabel, GREEN));
        cards.add(createCard("ANIMATION STEPS", stepsLabel, PURPLE));

        progressTextLabel = createValueLabel("0%");
        progressBar = new SlimProgressBar();
        progressBar.setPreferredSize(new Dimension(100, 6));

        JPanel progressContent = new JPanel(new BorderLayout(0, 3));
        progressContent.setOpaque(false);
        progressContent.add(progressTextLabel, BorderLayout.CENTER);
        progressContent.add(progressBar, BorderLayout.SOUTH);

        cards.add(createCardWithContent("PROGRESS", progressContent, TEAL));

        return cards;
    }

    // =========================================================
    // COMPONENT FACTORIES
    // =========================================================

    JPanel createCard(String title, JLabel value, Color accent) {
        return createCardWithContent(title, value, accent);
    }

    JPanel createCardWithContent(String title, JComponent valueComponent, Color accent) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER), new EmptyBorder(5, 12, 5, 12)));

        JPanel accentPanel = new JPanel();
        accentPanel.setBackground(accent);
        accentPanel.setPreferredSize(new Dimension(4, 34));

        JPanel content = new JPanel(new BorderLayout(0, 1));
        content.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(GRAY);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 10));

        cardTitleLabels.add(titleLabel);
        content.add(titleLabel, BorderLayout.NORTH);
        content.add(valueComponent, BorderLayout.CENTER);

        JPanel inner = new JPanel(new BorderLayout(12, 0));
        inner.setOpaque(false);
        inner.add(accentPanel, BorderLayout.WEST);
        inner.add(content, BorderLayout.CENTER);

        card.add(inner, BorderLayout.CENTER);

        return card;
    }

    JLabel createValueLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(WHITE);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));

        return label;
    }

    // =========================================================
    // CUSTOM COMPONENTS
    // =========================================================

    // =========================================================
    // SIDEBAR COMPONENTS
    // =========================================================

    // =========================================================
    // KEYBOARD SHORTCUTS
    // =========================================================

    void setupKeyboardShortcuts() {

        bindKey(KeyEvent.VK_SPACE, "space", () -> {
            if (!sorting) {
                startSorting(false);
            } else {
                togglePause();
            }
        });

        bindKey(KeyEvent.VK_ESCAPE, "escape", this::stopSorting);
        bindKey(KeyEvent.VK_R, "reset", this::resetArray);
        bindKey(KeyEvent.VK_N, "new", this::newArray);
        bindKey(KeyEvent.VK_S, "step", this::stepSorting);
        bindKey(KeyEvent.VK_RIGHT, "stepRight", this::stepSorting);
        bindKey(KeyEvent.VK_B, "bench", this::startBenchmark);
        bindKey(KeyEvent.VK_M, "sound", this::toggleSound);
    }

    void bindKey(int keyCode, String name, Runnable action) {

        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, 0), name);

        root.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (dsMode) {
                    return;
                }
                Component focus = getFocusOwner();
                boolean typing = focus instanceof javax.swing.text.JTextComponent
                        && ((javax.swing.text.JTextComponent) focus).isEditable();
                if (typing && keyCode != KeyEvent.VK_ESCAPE) {
                    return;   // the keys belong to the code editor
                }
                action.run();
            }
        });
    }

    // =========================================================
    // HELPERS
    // =========================================================

    Algorithm selectedAlgorithm() {
        Algorithm selected = algorithmSelector == null
                ? null : (Algorithm) algorithmSelector.getSelectedItem();
        return selected == null ? Algorithm.BUBBLE : selected;
    }

    void updateDelayFromSlider() {
        // 1 -> 800 ms, 50 -> about 6 ms (exponential feel)
        double t = (speedSlider.getValue() - 1) / 49.0;
        animationDelay = (int) Math.max(5, Math.round(800 * Math.pow(0.0075, t)));
    }

    void updateAlgorithmInformation() {

        if (sideTitleLabel == null || centerColumn == null) {
            return;
        }

        Algorithm algorithm = selectedAlgorithm();

        sideTitleLabel.setText(algorithm.displayName);
        sideDescLabel.setText("<html><body style='width:225px'>" + algorithm.description + "</body></html>");
        codePanel.setAlgorithm(algorithm);

        boolean hasInsight = algorithm.insightTitle() != null;
        insightPanel.setVisible(hasInsight);

        if (southHolder != null) {
            Component wanted = insightScroll;
            if (southHolder.getComponentCount() == 0 || southHolder.getComponent(0) != wanted) {
                southHolder.removeAll();
                southHolder.add(wanted, BorderLayout.CENTER);
                southHolder.revalidate();
                southHolder.repaint();
            }
        }
        centerColumn.revalidate();

        complexityPanel.repaint();

        if (!sorting) {
            phase = idlePhase();
        }
    }

    String idlePhase() {
        Algorithm a = selectedAlgorithm();
        String text = "Press START to run " + a.displayName;
        if (graphMode && a != Algorithm.KRUSKAL) {
            text += " — click a node to choose the source";
        }
        return text;
    }

    double currentProgress() {
        if (customProgress >= 0) {
            return Math.min(1.0, customProgress);
        }
        return numberOfElements == 0 ? 0 : sortedCount / (double) numberOfElements;
    }

    String formatTime(long millis) {
        return String.format("%.2f s", millis / 1000.0);
    }

    void clearOverlays() {
        rangeLo = -1;
        rangeHi = -1;
        rangeMid = -1;
        rangeLabel = "";
        refValue = -1;
        refLabel = "";
        gapValue = 0;
        pointerIndex = -1;
        pointerLabel = "";
        codeLine = -1;
    }

    void clearStructures() {
        bstRoot = null;
        heapLimit = -1;
        mergeLeftBuf = null;
        mergeRightBuf = null;
        mergeI = 0;
        mergeJ = 0;
        mergeDepth = 0;
        mergeOps = 0;
        countsRef = null;
        countCurrent = -1;
        radixBuckets = null;
        radixDigit = -1;
        radixPlace = "";
        resetGraphRun();
    }

    // =========================================================
    // DATA GENERATION
    // =========================================================

    void generateArray() {

        if (graphMode) {
            generateGraph();
            return;
        }

        Random random = new Random();
        int[] data = new int[numberOfElements];
        int last = Math.max(1, data.length - 1);

        String pattern = patternSelector == null
                ? PATTERNS[0] : String.valueOf(patternSelector.getSelectedItem());

        switch (pattern) {

            case "Nearly Sorted":
                for (int i = 0; i < data.length; i++) {
                    data[i] = MIN_VALUE + (int) ((MAX_VALUE - MIN_VALUE) * (i / (double) last));
                }
                int swaps = Math.max(2, data.length / 10);
                for (int s = 0; s < swaps; s++) {
                    int a = random.nextInt(data.length);
                    int b = random.nextInt(data.length);
                    int temp = data[a];
                    data[a] = data[b];
                    data[b] = temp;
                }
                break;

            case "Already Sorted":
                for (int i = 0; i < data.length; i++) {
                    data[i] = MIN_VALUE + (int) ((MAX_VALUE - MIN_VALUE) * (i / (double) last));
                }
                break;

            case "Reversed":
                for (int i = 0; i < data.length; i++) {
                    data[i] = MAX_VALUE - (int) ((MAX_VALUE - MIN_VALUE) * (i / (double) last));
                }
                break;

            case "Mountain":
                for (int i = 0; i < data.length; i++) {
                    double t = 1.0 - Math.abs((i / (double) last) * 2.0 - 1.0);
                    data[i] = MIN_VALUE + (int) ((MAX_VALUE - MIN_VALUE) * t);
                }
                for (int i = data.length - 1; i > 0; i--) {
                    // light shuffle keeps the shape but avoids a perfectly symmetric dataset
                    if (random.nextInt(5) == 0) {
                        int j = random.nextInt(i + 1);
                        int temp = data[i];
                        data[i] = data[j];
                        data[j] = temp;
                    }
                }
                break;

            case "Few Unique":
                int[] levels = new int[5];
                for (int i = 0; i < levels.length; i++) {
                    levels[i] = MIN_VALUE + (MAX_VALUE - MIN_VALUE) * (i + 1) / 6;
                }
                for (int i = 0; i < data.length; i++) {
                    data[i] = levels[random.nextInt(levels.length)];
                }
                break;

            default:
                for (int i = 0; i < data.length; i++) {
                    data[i] = random.nextInt(MAX_VALUE - MIN_VALUE + 1) + MIN_VALUE;
                }
                break;
        }

        valueCeiling = MAX_VALUE + 30;
        array = data;
        original = data.clone();
        sortedFlags = new boolean[numberOfElements];
        arrayIsSorted = false;

        resetStatistics();
    }

    void resetStatistics() {

        comparisons = 0;
        writes = 0;
        sortedCount = 0;
        stepsCount = 0;
        customProgress = -1;
        activeIndex1 = -1;
        activeIndex2 = -1;
        markerIndex = -1;
        elapsedMillis = 0;

        clearOverlays();
        clearStructures();

        animationMessage = "READY";
        animationMessageColor = GREEN;

        if (sortedFlags != null) {
            Arrays.fill(sortedFlags, false);
        }

        if (algorithmSelector != null) {
            phase = idlePhase();
        }
    }

    // =========================================================
    // UI REFRESH
    // =========================================================

    void refreshLive() {

        if (comparisonLabel == null) {
            return;
        }

        comparisonLabel.setText(String.valueOf(comparisons));
        writesLabel.setText(String.valueOf(writes));
        timeLabel.setText(formatTime(elapsedMillis));
        stepsLabel.setText(String.valueOf(stepsCount));

        double progress = currentProgress();
        progressBar.setValue(progress, verifying || arrayIsSorted ? GREEN : BLUE_LIGHT);
        progressTextLabel.setText((int) Math.round(progress * 100) + "%");

        animationLabel.setText(animationMessage);
        animationLabel.setForeground(animationMessageColor);

        adjustInsightHeight();
        visualizationPanel.repaint();
        if (insightPanel.isVisible()) {
            insightPanel.repaint();
        }
        codePanel.repaint();
        historyPanel.repaint();
    }

    void setStatus(String text, Color color) {
        statusLabel.setText("● " + text);
        statusLabel.setForeground(color);
        statusLabel.repaint();
    }

    void updateButtonStates() {

        boolean idle = !sorting;
        boolean busy = sorting && !verifying && !benchmarking;

        startButton.setEnabled(idle);
        pauseButton.setEnabled(busy);
        stepButton.setEnabled(idle || (busy && paused));
        stopButton.setEnabled(busy);
        resetButton.setEnabled(idle);
        newArrayButton.setEnabled(idle);
        customButton.setEnabled(idle);
        benchmarkButton.setEnabled(idle);
        modeSelector.setEnabled(idle);
        viewSelector.setEnabled(!graphMode);

        algorithmSelector.setEnabled(idle);
        patternSelector.setEnabled(idle);
        sizeSlider.setEnabled(idle);

        pauseButton.setText(paused ? "RESUME" : "PAUSE");
    }

    void tickClock() {

        long now = System.currentTimeMillis();

        if (sorting && !paused && !benchmarking) {
            elapsedMillis += now - lastTick;
            timeLabel.setText(formatTime(elapsedMillis));
        }

        lastTick = now;
    }

    // =========================================================
    // USER ACTIONS
    // =========================================================

    void newArray() {

        if (sorting) {
            return;
        }

        generateArray();
        setStatus("READY", GREEN);
        refreshLive();
    }

    void resetArray() {

        if (sorting) {
            return;
        }

        array = original.clone();
        arrayIsSorted = false;
        resetStatistics();
        setStatus("READY", GREEN);
        refreshLive();
    }

    /** Keeps enough room for the graph canvas: the insight panel shrinks on small windows. */
    void adjustInsightHeight() {
        if (insightScroll == null) {
            return;
        }
        int content = insightContentHeight();
        if (insightPanel.getPreferredSize().height != content) {
            insightPanel.setPreferredSize(new Dimension(100, content));
            insightPanel.revalidate();
        }
        int reserve = selectedAlgorithm() == Algorithm.BST ? 250 : (graphMode ? 410 : 300);
        int wanted = Math.max(110, Math.min(content, centerColumn.getHeight() - reserve));
        if (insightScroll.getPreferredSize().height != wanted) {
            insightScroll.setPreferredSize(new Dimension(100, wanted));
            centerColumn.revalidate();
        }
    }

    static int treeDepth(TreeNode node) {
        if (node == null) {
            return -1;
        }
        return 1 + Math.max(treeDepth(node.left), treeDepth(node.right));
    }

    int insightContentHeight() {
        switch (selectedAlgorithm()) {
            case BST:
                int depth = Math.max(1, treeDepth(bstRoot));
                return Math.max(220, Math.min(560, 96 + depth * 30));
            case DIJKSTRA:
            case PRIM:
                return 190;
            case KRUSKAL:
                return 245;
            default:
                return 250;
        }
    }

    void onModeChanged() {
        if (modeSelector.getSelectedIndex() == 2) {
            dsMode = true;
            structuresPanel.syncMode();
            rootCards.show(rootHolder, "ds");
            return;
        }
        if (dsMode) {
            dsMode = false;
            rootCards.show(rootHolder, "sort");
        }
        applyMode();
    }

    void applyMode() {

        if (sorting) {
            return;
        }

        switchingMode = true;
        try {
            graphMode = modeSelector.getSelectedIndex() == 1;

            adjustInsightHeight();

            algorithmSelector.setModel(new DefaultComboBoxModel<>(
                    graphMode ? Algorithm.graphValues() : Algorithm.sortingValues()));
            patternSelector.setModel(new DefaultComboBoxModel<>(graphMode ? GRAPH_PATTERNS : PATTERNS));

            if (graphMode) {
                sizeSlider.setMinimum(3);
                sizeSlider.setMaximum(14);
                sizeSlider.setValue(graphNodeCount);
            } else {
                sizeSlider.setMinimum(MIN_ELEMENTS);
                sizeSlider.setMaximum(MAX_ELEMENTS);
                sizeSlider.setValue(numberOfElements);
            }

            if (cardTitleLabels.size() >= 2) {
                cardTitleLabels.get(0).setText(graphMode ? "EDGE CHECKS" : "COMPARISONS");
                cardTitleLabels.get(1).setText(graphMode ? "UPDATES / EDGES ADDED" : "SWAPS / WRITES");
            }
        } finally {
            switchingMode = false;
        }

        generateArray();
        setStatus("READY", GREEN);
        updateAlgorithmInformation();
        updateButtonStates();
        refreshLive();
    }

    void toggleSound() {
        soundOn = !soundOn;
        soundButton.setText(soundOn ? "SOUND ON" : "SOUND OFF");
        soundButton.setActive(soundOn);
    }

    void customArray() {

        if (sorting) {
            return;
        }

        if (graphMode) {
            customGraph();
            return;
        }

        StringBuilder current = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            if (i > 0) {
                current.append(", ");
            }
            current.append(array[i]);
        }

        Object input = JOptionPane.showInputDialog(this,
                "Enter " + MIN_ELEMENTS + " to " + MAX_ELEMENTS + " numbers between 1 and " + MAX_VALUE
                        + ",\nseparated by commas or spaces:",
                "Custom array", JOptionPane.PLAIN_MESSAGE, null, null, current.toString());

        if (input == null) {
            return;
        }

        String[] parts = input.toString().trim().split("[,;\\s]+");
        int[] values = new int[parts.length];

        try {
            for (int i = 0; i < parts.length; i++) {
                values[i] = Integer.parseInt(parts[i]);
                if (values[i] < 1 || values[i] > MAX_VALUE) {
                    throw new NumberFormatException("range");
                }
            }
        } catch (NumberFormatException invalid) {
            JOptionPane.showMessageDialog(this,
                    "Please enter whole numbers between 1 and " + MAX_VALUE + ".",
                    "Invalid input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (values.length < MIN_ELEMENTS || values.length > MAX_ELEMENTS) {
            JOptionPane.showMessageDialog(this,
                    "The array needs between " + MIN_ELEMENTS + " and " + MAX_ELEMENTS + " numbers.",
                    "Invalid size", JOptionPane.WARNING_MESSAGE);
            return;
        }

        valueCeiling = MAX_VALUE + 30;
        numberOfElements = values.length;
        array = values;
        original = values.clone();
        sortedFlags = new boolean[numberOfElements];
        arrayIsSorted = false;
        resetStatistics();
        sizeSlider.setValue(numberOfElements);
        setStatus("READY", GREEN);
        phase = "Custom array loaded (" + numberOfElements + " items)";
        refreshLive();
    }

    void exportImage() {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("sortlab-" + selectedAlgorithm().shortName.toLowerCase() + ".png"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getPath() + ".png");
        }

        BufferedImage image = new BufferedImage(
                Math.max(1, centerColumn.getWidth()), Math.max(1, centerColumn.getHeight()),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        centerColumn.paint(g);
        g.dispose();

        try {
            ImageIO.write(image, "png", file);
            phase = "Saved canvas to " + file.getName();
            refreshLive();
        } catch (IOException failure) {
            JOptionPane.showMessageDialog(this, "Could not save the image:\n" + failure.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    void startSorting(boolean startPaused) {

        if (sorting) {
            return;
        }

        // Always start from the original unsorted data so runs are comparable.
        if (arrayIsSorted) {
            array = original.clone();
            arrayIsSorted = false;
        }

        Algorithm algorithm = selectedAlgorithm();
        runAlgorithm = algorithm;

        resetStatistics();

        sorting = true;
        paused = startPaused;
        stopRequested = false;
        verifying = false;
        benchmarking = false;
        headless = false;
        stepToken = false;

        setStatus(startPaused ? "STEPPING" : "SORTING", startPaused ? BLUE_LIGHT : ORANGE);
        updateButtonStates();

        lastTick = System.currentTimeMillis();
        clockTimer.start();

        // A big stack: recursive user code is interpreted with real Java recursion.
        workerThread = new Thread(null, () -> runSort(algorithm), "sort-worker", 64L * 1024 * 1024);
        workerThread.setDaemon(true);
        workerThread.start();

        refreshLive();
    }

    void stepSorting() {

        if (benchmarking || verifying) {
            return;
        }

        if (!sorting) {
            startSorting(true);
            stepToken = true;
            return;
        }

        if (paused) {
            stepToken = true;
        }
    }

    void togglePause() {

        if (!sorting || verifying || benchmarking) {
            return;
        }

        paused = !paused;

        if (paused) {
            setStatus("PAUSED", BLUE_LIGHT);
            animationLabel.setText("PAUSED");
            animationLabel.setForeground(BLUE_LIGHT);
        } else {
            stepToken = false;
            setStatus("SORTING", ORANGE);
            lastTick = System.currentTimeMillis();
        }

        updateButtonStates();
    }

    void stopSorting() {

        if (!sorting || verifying || benchmarking) {
            return;
        }

        stopRequested = true;
        paused = false;

        Thread worker = workerThread;
        if (worker != null) {
            worker.interrupt();
        }
    }

    // =========================================================
    // SORT RUNNER (worker thread)
    // =========================================================

    void dispatch(Algorithm algorithm) throws InterruptedException {

        int n = array.length;

        switch (algorithm) {
            case BUBBLE:
                bubbleSort();
                break;
            case SELECTION:
                selectionSort();
                break;
            case INSERTION:
                insertionSort();
                break;
            case SHELL:
                shellSort();
                break;
            case MERGE:
                mergeSort(0, n - 1, 0);
                break;
            case QUICK:
                quickSort(0, n - 1);
                break;
            case HEAP:
                heapSort();
                break;
            case COCKTAIL:
                cocktailSort();
                break;
            case COMB:
                combSort();
                break;
            case COUNTING:
                countingSort();
                break;
            case RADIX:
                radixSort();
                break;
            case BST:
                bstSort();
                break;
            case DIJKSTRA:
                dijkstra();
                break;
            case PRIM:
                prim();
                break;
            case KRUSKAL:
                kruskal();
                break;
            default:
                break;
        }
    }

    void runSort(Algorithm algorithm) {

        boolean completed = false;
        boolean valid = true;

        try {
            dispatch(algorithm);
            valid = algorithm.isGraph() ? verifyGraph(algorithm) : verifySorted();
            completed = true;

        } catch (InterruptedException stopped) {
            // User pressed STOP.
        } finally {
            final boolean finished = completed;
            final boolean correct = valid;
            SwingUtilities.invokeLater(() -> finishRun(finished, correct));
        }
    }

    void finishRun(boolean completed, boolean correct) {

        clockTimer.stop();

        sorting = false;
        paused = false;
        verifying = false;
        stopRequested = false;
        stepToken = false;
        workerThread = null;

        activeIndex1 = -1;
        activeIndex2 = -1;
        markerIndex = -1;
        clearOverlays();

        if (completed) {
            boolean keepGreen = true;
            Arrays.fill(sortedFlags, keepGreen);
            sortedCount = keepGreen ? numberOfElements : 0;
            customProgress = keepGreen ? 1.0 : -1;
            arrayIsSorted = true;

            if (correct) {
                animationMessage = "COMPLETE";
                animationMessageColor = GREEN;
                phase = runAlgorithm.isGraph() ? graphResult
                        : "Sorted and verified in " + comparisons + " comparisons and " + writes + " writes";
                setStatus("COMPLETE", GREEN);

                history.add(0, new RunRecord(runAlgorithm.shortName,
                        runAlgorithm.isGraph() ? graphNodeCount : numberOfElements,
                        comparisons, writes, elapsedMillis));
                while (history.size() > 6) {
                    history.remove(history.size() - 1);
                }
            } else {
                animationMessage = runAlgorithm.isGraph() ? "RESULT INVALID" : "ORDER INVALID";
                animationMessageColor = RED;
                phase = "Verification failed";
                setStatus("ERROR", RED);
            }
        } else {
            // Restore the original data so no element is ever lost or duplicated.
            array = original.clone();
            Arrays.fill(sortedFlags, false);
            sortedCount = 0;
            customProgress = 0;
            arrayIsSorted = false;
            clearStructures();

            animationMessage = "STOPPED";
            animationMessageColor = RED;
            phase = "Stopped by user — original array restored. Press START to run again.";
            setStatus("STOPPED", RED);
        }

        updateButtonStates();
        refreshLive();
    }

    // =========================================================
    // BENCHMARK (worker thread)
    // =========================================================

    // =========================================================
    // VERIFICATION SWEEP
    // =========================================================

    // =========================================================
    // ANIMATION PRIMITIVES (worker thread)
    // =========================================================

    // =========================================================
    // BUBBLE SORT
    // =========================================================

    // =========================================================
    // SELECTION SORT
    // =========================================================

    // =========================================================
    // INSERTION SORT
    // =========================================================

    // =========================================================
    // SHELL SORT
    // =========================================================

    // =========================================================
    // MERGE SORT
    // =========================================================

    // =========================================================
    // QUICK SORT
    // =========================================================

    // =========================================================
    // HEAP SORT
    // =========================================================

    // =========================================================
    // COCKTAIL SHAKER SORT
    // =========================================================

    // =========================================================
    // COMB SORT
    // =========================================================

    // =========================================================
    // COUNTING SORT
    // =========================================================

    // =========================================================
    // RADIX SORT (LSD, base 10)
    // =========================================================

    // =========================================================
    // BST SORT (TREE SORT)
    // =========================================================

    // =========================================================
    // GRAPH DATA
    // =========================================================

    // =========================================================
    // DIJKSTRA
    // =========================================================

    // =========================================================
    // GRAPH CONSTRUCTION ANIMATION
    // =========================================================

    // =========================================================
    // PRIM
    // =========================================================

    // =========================================================
    // KRUSKAL
    // =========================================================

    // =========================================================
    // GRAPH VERIFICATION (worker thread)
    // =========================================================

    // =========================================================
    // DATA STRUCTURES MODE  (stack = plates, queue = people, linked list = train)
    // =========================================================

    // =========================================================
    // SONIFIER
    // =========================================================

    // =========================================================
    // RECORDS
    // =========================================================

    // =========================================================
    // BENCHMARK RESULT PANEL
    // =========================================================

    // =========================================================
    // CANVAS PANEL
    // =========================================================

    // =========================================================
    // STRUCTURE VIEW (tree / heap / buffers / counts / buckets)
    // =========================================================

    // =========================================================
    // MAIN
    // =========================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SortingVisualizer::new);
    }
}
