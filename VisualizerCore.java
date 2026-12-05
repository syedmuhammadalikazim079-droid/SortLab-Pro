package sortlab;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.Timer;
import java.awt.CardLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import static sortlab.Theme.*;

/**
 * Module 6 - User Interface & Control Layer (shared foundation)
 * Shared state of the whole app. Every other layer extends this class.
 */

abstract class VisualizerCore extends JFrame {

    // =========================================================
    // DATA (shared between UI thread and worker thread)
    // =========================================================

    volatile int[] array;
    int[] original;
    volatile boolean[] sortedFlags;

    int numberOfElements = 32;

    volatile int comparisons = 0;
    volatile int writes = 0;
    volatile int sortedCount = 0;
    volatile int stepsCount = 0;
    volatile double customProgress = -1;

    volatile int activeIndex1 = -1;
    volatile int activeIndex2 = -1;
    volatile int markerIndex = -1;

    // canvas overlays (algorithm specific)
    volatile int rangeLo = -1;
    /** The value that fills the whole chart height (bigger than MAX_VALUE only for a program's own numbers). */
    volatile int valueCeiling = MAX_VALUE + 30;
    volatile int rangeHi = -1;
    volatile int rangeMid = -1;
    volatile String rangeLabel = "";
    volatile int refValue = -1;
    volatile String refLabel = "";
    volatile int gapValue = 0;
    volatile int pointerIndex = -1;
    volatile String pointerLabel = "";
    volatile int codeLine = -1;

    // structure views (algorithm specific)
    volatile TreeNode bstRoot;
    volatile int heapLimit = -1;
    volatile int[] mergeLeftBuf;
    volatile int[] mergeRightBuf;
    volatile int mergeI = 0;
    volatile int mergeJ = 0;
    volatile int mergeL = 0;
    volatile int mergeM = 0;
    volatile int mergeR = 0;
    volatile int mergeDepth = 0;
    volatile int mergeOps = 0;
    volatile int[] countsRef;
    volatile int countCurrent = -1;
    volatile List<List<Integer>> radixBuckets;
    volatile int radixDigit = -1;
    volatile String radixPlace = "";

    volatile String animationMessage = "READY";
    volatile Color animationMessageColor = GREEN;
    volatile String phase = "Choose an algorithm and press START";

    volatile float pulse = 0.0f;
    boolean pulseIncreasing = true;

    // Run state
    volatile boolean sorting = false;
    volatile boolean paused = false;
    volatile boolean stopRequested = false;
    volatile boolean verifying = false;
    volatile boolean benchmarking = false;
    volatile boolean headless = false;
    volatile boolean stepToken = false;
    volatile boolean soundOn = false;
    boolean arrayIsSorted = false;
    Thread workerThread;
    volatile Algorithm runAlgorithm = Algorithm.BUBBLE;

    // Elapsed time (excludes paused time)
    long elapsedMillis = 0;
    long lastTick = 0;
    Timer clockTimer;
    Timer frameTimer;

    // Slider 1..50 maps to an exponential delay (800 ms .. ~6 ms)
    volatile int animationDelay = 200;

    final Sonifier sonifier = new Sonifier();
    final List<RunRecord> history = new ArrayList<>();

    // graph mode
    volatile boolean graphMode = false;
    volatile boolean switchingMode = false;
    int graphNodeCount = 9;
    /** How many nodes / edges are shown while the graph is being built (-1 = everything). */
    volatile int visNodes = -1;
    volatile int visEdges = -1;
    volatile double[] gx;
    volatile double[] gy;
    volatile int[] edgeU;
    volatile int[] edgeV;
    volatile int[] edgeW;
    /** 0 normal, 1 being examined, 2 in the result, 3 rejected, 5 candidate / tentative. */
    volatile int[] edgeState;
    /** 0 unseen, 1 frontier / queued, 2 current, 3 settled / in tree. */
    volatile int[] nodeState;
    volatile int[] distArr;
    volatile int[] prevNode;
    volatile int graphSource = 0;
    volatile int graphTotal = -1;
    volatile int[][] pqSnapshot = new int[0][];
    volatile int[] dsuView;
    volatile int[] kruskalOrder;
    volatile int kruskalPointer = -1;
    volatile String graphResult = "";
    volatile double soundRatio = 0.5;

    final List<JLabel> cardTitleLabels = new ArrayList<>();
    JComboBox<String> modeSelector;
    JScrollPane insightScroll;
    JPanel centerColumn;
    JComboBox<Algorithm> algorithmSelector;

    JPanel southHolder;
    CardLayout rootCards;
    JPanel rootHolder;
    StructuresPanel structuresPanel;
    boolean dsMode = false;
    JComboBox<String> patternSelector;
    JComboBox<String> viewSelector;
    JSlider speedSlider;
    JSlider sizeSlider;
    RoundedButton startButton;
    RoundedButton pauseButton;
    RoundedButton stepButton;
    RoundedButton stopButton;
    RoundedButton resetButton;
    RoundedButton newArrayButton;
    RoundedButton customButton;
    RoundedButton benchmarkButton;
    RoundedButton exportButton;
    RoundedButton soundButton;

    JLabel comparisonLabel;
    JLabel writesLabel;
    JLabel timeLabel;
    JLabel stepsLabel;
    JLabel statusLabel;
    JLabel animationLabel;
    JLabel progressTextLabel;
    SlimProgressBar progressBar;

    JLabel sideTitleLabel;
    JLabel sideDescLabel;

    boolean nodeShown(int i) {
        int v = visNodes;
        return v < 0 || i < v;
    }

    boolean edgeShown(int e) {
        int v = visEdges;
        return v < 0 || e < v;
    }

    // ---- hooks implemented by the top-level window (SortingVisualizer) ----
    abstract void refreshLive();
    abstract void updateButtonStates();
    abstract void clearOverlays();
    abstract void clearStructures();
    abstract Algorithm selectedAlgorithm();
    abstract void resetStatistics();
    abstract void setStatus(String text, Color color);
    abstract void dispatch(Algorithm algorithm) throws InterruptedException ;

}
