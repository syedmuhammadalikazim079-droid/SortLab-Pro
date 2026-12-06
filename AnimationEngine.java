package sortlab;

import javax.swing.SwingUtilities;
import java.awt.Color;

/**
 * Module 4 - Visualization & Rendering Layer
 * Animation primitives: pause/step gate, frame timing, swap/mark helpers used by every algorithm.
 */

abstract class AnimationEngine extends VisualizerCore {

    // =========================================================
    // ANIMATION PRIMITIVES (worker thread)
    // =========================================================

    void waitForPermit() throws InterruptedException {

        while (true) {

            if (stopRequested) {
                throw new InterruptedException("Stopped");
            }

            if (!paused) {
                return;
            }

            if (stepToken) {
                stepToken = false;
                return;
            }

            Thread.sleep(30);
        }
    }

    void showAnimation(String message, Color color) throws InterruptedException {
        animationMessage = message;
        animationMessageColor = color;
        animate();
    }

    void animate() throws InterruptedException {
        animate(true, 1.0);
    }

    /**
     * @param gate  true: wait for the pause / step permit first (one "step" per call);
     *              false: just show the frame (used for the events that belong to a step)
     * @param scale how long the frame stays relative to the speed setting
     */
    void animate(boolean gate, double scale) throws InterruptedException {

        if (headless) {
            if (stopRequested) {
                throw new InterruptedException("Stopped");
            }
            return;
        }

        if (gate) {
            waitForPermit();
        } else if (stopRequested) {
            throw new InterruptedException("Stopped");
        }

        stepsCount++;

        if (soundOn) {
            boolean penguin = !graphMode && viewSelector != null && viewSelector.getSelectedIndex() == 4;
            int len = Math.max(12, Math.min(70, animationDelay));
            if (graphMode) {
                sonifier.play(soundRatio, len, false);
            } else {
                int index = activeIndex1;
                int[] data = array;
                if (index >= 0 && index < data.length) {
                    sonifier.play(data[index] / (double) valueCeiling, len, penguin);
                }
            }
        }

        long total = paused ? Math.min(animationDelay, 120) : Math.max(1, Math.round(animationDelay * scale));
        int steps = total > 120 ? 3 : 1;
        long sleep = Math.max(1, total / steps);

        for (int step = 0; step < steps; step++) {

            if (pulseIncreasing) {
                pulse += 0.12f;
                if (pulse >= 1.0f) {
                    pulse = 1.0f;
                    pulseIncreasing = false;
                }
            } else {
                pulse -= 0.12f;
                if (pulse <= 0.0f) {
                    pulse = 0.0f;
                    pulseIncreasing = true;
                }
            }

            SwingUtilities.invokeLater(this::refreshLive);

            Thread.sleep(sleep);

            if (stopRequested) {
                throw new InterruptedException("Stopped");
            }
        }
    }

    void swap(int first, int second) {
        int[] data = array;
        int temporary = data[first];
        data[first] = data[second];
        data[second] = temporary;
        writes++;
    }

    void markSorted(int index) {
        boolean[] flags = sortedFlags;
        if (index >= 0 && index < flags.length && !flags[index]) {
            flags[index] = true;
            sortedCount++;
        }
    }

    void clearActive() {
        activeIndex1 = -1;
        activeIndex2 = -1;
    }

}
