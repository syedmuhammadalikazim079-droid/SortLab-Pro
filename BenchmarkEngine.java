package sortlab;

import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static sortlab.Theme.*;
import static sortlab.GraphGeometry.*;

/**
 * Module 5 - Insight & Analytics Panels (part 3)
 * Benchmark of all 12 algorithms on the same data, plus the verification sweep.
 */

abstract class BenchmarkEngine extends AnalyticsPanels {

    // =========================================================
    // BENCHMARK AND VERIFICATION
    // =========================================================

    void startBenchmark() {

        if (sorting) {
            return;
        }

        sorting = true;
        benchmarking = true;
        headless = true;
        paused = false;
        stopRequested = false;
        verifying = false;

        resetStatistics();
        animationMessage = "BENCHMARK";
        animationMessageColor = GOLD;
        phase = "Benchmarking all algorithms on the current data...";
        setStatus("BENCHMARK", GOLD);
        updateButtonStates();
        refreshLive();

        workerThread = new Thread(this::runBenchmark, "benchmark-worker");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    void runBenchmark() {

        List<BenchRow> rows = new ArrayList<>();
        int[] backup = original.clone();
        Algorithm[] all = graphMode ? Algorithm.graphValues() : Algorithm.sortingValues();

        try {
            for (int a = 0; a < all.length; a++) {

                Algorithm algorithm = all[a];

                array = backup.clone();
                sortedFlags = new boolean[backup.length];
                comparisons = 0;
                writes = 0;
                sortedCount = 0;
                customProgress = -1;
                activeIndex1 = -1;
                activeIndex2 = -1;
                markerIndex = -1;
                clearOverlays();
                clearStructures();

                long start = System.nanoTime();
                dispatch(algorithm);
                long elapsed = System.nanoTime() - start;

                boolean correct = algorithm.isGraph() ? verifyGraph(algorithm, false) : isSorted(array);
                rows.add(new BenchRow(algorithm, comparisons, writes, elapsed, correct));

                customProgress = (a + 1) / (double) all.length;
                SwingUtilities.invokeLater(this::refreshLive);
            }
        } catch (InterruptedException ignored) {
            // Not expected; benchmark cannot be stopped.
        } finally {
            headless = false;
            array = backup.clone();
            sortedFlags = new boolean[backup.length];
            final List<BenchRow> result = rows;
            SwingUtilities.invokeLater(() -> finishBenchmark(result));
        }
    }

    boolean isSorted(int[] data) {
        for (int i = 1; i < data.length; i++) {
            if (data[i - 1] > data[i]) {
                return false;
            }
        }
        return true;
    }

    void finishBenchmark(List<BenchRow> rows) {

        sorting = false;
        benchmarking = false;
        headless = false;
        workerThread = null;

        array = original.clone();
        arrayIsSorted = false;
        resetStatistics();
        setStatus("READY", GREEN);
        phase = "Benchmark finished — see the results window";
        updateButtonStates();
        refreshLive();

        if (rows.isEmpty()) {
            return;
        }

        rows.sort((x, y) -> Long.compare(x.comparisons + x.writes, y.comparisons + y.writes));

        String pattern = String.valueOf(patternSelector.getSelectedItem());
        String subtitle = graphMode
                ? graphNodeCount + " nodes  ·  " + (edgeU == null ? 0 : edgeU.length) + " edges  ·  source "
                + nodeName(graphSource) + "  ·  layout: " + pattern
                : numberOfElements + " elements  ·  pattern: " + pattern;
        JDialog dialog = new JDialog(this, "Benchmark results", false);
        dialog.setContentPane(new BenchmarkPanel(rows, subtitle, graphMode));
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    boolean verifySorted() {

        verifying = true;

        SwingUtilities.invokeLater(this::updateButtonStates);

        int[] data = array;
        int n = data.length;

        Arrays.fill(sortedFlags, false);
        sortedCount = 0;
        customProgress = -1;
        markerIndex = -1;
        activeIndex2 = -1;
        clearOverlays();

        animationMessage = "VERIFYING";
        animationMessageColor = GREEN;
        phase = "Verifying that every element is in order";

        boolean ok = true;
        long pause = Math.max(4, Math.min(40, 900 / Math.max(1, n)));

        for (int i = 0; i < n; i++) {

            activeIndex1 = i;

            if (i > 0 && data[i - 1] > data[i]) {
                ok = false;
            }

            sortedFlags[i] = true;
            sortedCount = i + 1;

            SwingUtilities.invokeLater(this::refreshLive);

            try {
                Thread.sleep(pause);
            } catch (InterruptedException interrupted) {
                // Finish quickly if interrupted during verification.
            }
        }

        activeIndex1 = -1;
        return ok;
    }

}
