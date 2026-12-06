package sortlab;

import static sortlab.Theme.*;

/**
 * Module 1 - Sorting Engine (part 1)
 * Bubble, Selection, Insertion, Cocktail Shaker and Comb sort.
 */

abstract class SortingBasic extends AnimationEngine {

    // =========================================================
    // BASIC SORTS
    // =========================================================

    void bubbleSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        phase = "Comparing adjacent elements";

        for (int pass = 0; pass < n - 1; pass++) {

            boolean changed = false;

            rangeLo = 0;
            rangeHi = n - pass - 1;
            rangeLabel = "PASS " + (pass + 1) + " — SCAN WINDOW";

            for (int index = 0; index < n - pass - 1; index++) {

                activeIndex1 = index;
                activeIndex2 = index + 1;
                comparisons++;

                codeLine = 2;
                showAnimation("COMPARE", RED);

                if (data[index] > data[index + 1]) {
                    swap(index, index + 1);
                    changed = true;
                    codeLine = 3;
                    showAnimation("SWAP", ORANGE);
                }
            }

            codeLine = 4;
            markSorted(n - pass - 1);

            if (!changed) {
                for (int i = 0; i < n; i++) {
                    markSorted(i);
                }
                break;
            }
        }

        markSorted(0);
        clearActive();
        clearOverlays();
    }

    void selectionSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        for (int position = 0; position < n - 1; position++) {

            int minimum = position;
            phase = "Searching the minimum for position " + position;

            rangeLo = position;
            rangeHi = n - 1;
            rangeLabel = "SEARCH REGION";
            refValue = data[minimum];
            refLabel = "MIN";
            codeLine = 1;

            for (int index = position + 1; index < n; index++) {

                activeIndex1 = index;
                activeIndex2 = -1;
                markerIndex = minimum;
                comparisons++;

                codeLine = 3;
                showAnimation("SEARCH MINIMUM", PURPLE);

                if (data[index] < data[minimum]) {
                    minimum = index;
                    markerIndex = minimum;
                    refValue = data[minimum];
                }
            }

            if (minimum != position) {
                activeIndex1 = position;
                activeIndex2 = minimum;
                markerIndex = -1;
                swap(position, minimum);
                codeLine = 4;
                showAnimation("SWAP", ORANGE);
            }

            markerIndex = -1;
            markSorted(position);
        }

        markSorted(n - 1);
        clearActive();
        clearOverlays();
    }

    void insertionSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        markSorted(0);

        for (int index = 1; index < n; index++) {

            int key = data[index];
            int position = index - 1;

            phase = "Inserting " + key + " into the sorted prefix";

            rangeLo = 0;
            rangeHi = index;
            rangeLabel = "SORTED PREFIX + KEY";
            refValue = key;
            refLabel = "KEY";
            codeLine = 1;

            while (position >= 0) {

                activeIndex1 = position;
                activeIndex2 = position + 1;
                comparisons++;

                codeLine = 2;
                showAnimation("COMPARE", RED);

                if (data[position] > key) {
                    data[position + 1] = data[position];
                    writes++;
                    codeLine = 3;
                    showAnimation("SHIFT", ORANGE);
                    position--;
                } else {
                    break;
                }
            }

            data[position + 1] = key;
            writes++;

            activeIndex1 = position + 1;
            activeIndex2 = -1;
            codeLine = 4;
            showAnimation("INSERT", GREEN);

            markSorted(index);
        }

        clearActive();
        clearOverlays();
    }

    void cocktailSort() throws InterruptedException {

        int[] data = array;

        int start = 0;
        int end = data.length - 1;

        while (start < end) {

            boolean swapped = false;

            phase = "Forward pass: pushing the maximum to the right";
            rangeLo = start;
            rangeHi = end;
            rangeLabel = "FORWARD PASS  →";
            codeLine = 1;

            for (int i = start; i < end; i++) {

                activeIndex1 = i;
                activeIndex2 = i + 1;
                comparisons++;
                codeLine = 2;
                showAnimation("COMPARE", RED);

                if (data[i] > data[i + 1]) {
                    swap(i, i + 1);
                    swapped = true;
                    showAnimation("SWAP", ORANGE);
                }
            }

            markSorted(end);
            end--;

            if (!swapped) {
                break;
            }

            swapped = false;

            phase = "Backward pass: pulling the minimum to the left";
            rangeLo = start;
            rangeHi = end;
            rangeLabel = "←  BACKWARD PASS";
            codeLine = 3;

            for (int i = end; i > start; i--) {

                activeIndex1 = i - 1;
                activeIndex2 = i;
                comparisons++;
                codeLine = 4;
                showAnimation("COMPARE", RED);

                if (data[i - 1] > data[i]) {
                    swap(i - 1, i);
                    swapped = true;
                    showAnimation("SWAP", ORANGE);
                }
            }

            codeLine = 5;
            markSorted(start);
            start++;

            if (!swapped) {
                break;
            }
        }

        for (int i = 0; i < data.length; i++) {
            markSorted(i);
        }

        clearActive();
        clearOverlays();
    }

    void combSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        int gap = n;
        boolean swapped = true;
        int bubblePass = 0;

        codeLine = 0;

        while (gap > 1 || swapped) {

            gap = (int) (gap / 1.3);

            if (gap < 1) {
                gap = 1;
            }

            swapped = false;
            gapValue = gap;
            codeLine = 2;

            int limit = gap == 1 ? n - bubblePass : n;

            phase = gap > 1 ? "Comparing elements " + gap + " apart"
                    : "Gap 1 — final bubble passes";

            for (int i = 0; i + gap < limit; i++) {

                activeIndex1 = i;
                activeIndex2 = i + gap;
                comparisons++;
                codeLine = 4;
                showAnimation("COMPARE", RED);

                if (data[i] > data[i + gap]) {
                    swap(i, i + gap);
                    swapped = true;
                    showAnimation("SWAP", ORANGE);
                }
            }

            if (gap == 1) {
                codeLine = 5;
                markSorted(n - 1 - bubblePass);
                bubblePass++;
                customProgress = 0.6 + 0.4 * sortedCount / (double) n;
            } else {
                customProgress = 0.6 * Math.log((double) n / gap) / Math.log(n);
            }
        }

        for (int i = 0; i < n; i++) {
            markSorted(i);
        }

        clearActive();
        clearOverlays();
    }

}
