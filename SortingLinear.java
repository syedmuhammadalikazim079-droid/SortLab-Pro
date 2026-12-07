package sortlab;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static sortlab.Theme.*;

/**
 * Module 1 - Sorting Engine (part 3)
 * Counting, Radix (LSD) and BST (Tree) sort.
 */

abstract class SortingLinear extends SortingAdvanced {

    // =========================================================
    // NON-COMPARISON AND TREE SORTS
    // =========================================================

    void countingSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        int[] counts = new int[MAX_VALUE + 1];
        countsRef = counts;

        phase = "Counting occurrences of every value";
        codeLine = 0;

        for (int i = 0; i < n; i++) {

            activeIndex1 = i;
            countCurrent = data[i];
            counts[data[i]]++;
            customProgress = 0.4 * (i + 1) / (double) n;

            showAnimation("COUNT", PURPLE);
        }

        phase = "Writing values back in order";

        int position = 0;

        for (int value = 0; value < counts.length; value++) {

            while (counts[value] > 0) {

                counts[value]--;
                data[position] = value;
                writes++;

                countCurrent = value;
                activeIndex1 = position;
                markSorted(position);
                customProgress = 0.4 + 0.6 * (position + 1) / (double) n;

                codeLine = 3;
                showAnimation("WRITE", TEAL);
                position++;
            }
        }

        countCurrent = -1;
        clearActive();
        clearOverlays();
    }

    void radixSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        int max = 0;
        for (int value : data) {
            max = Math.max(max, value);
        }

        int passes = 0;
        for (int temp = max; temp > 0; temp /= 10) {
            passes++;
        }

        int exponent = 1;

        for (int pass = 0; pass < passes; pass++, exponent *= 10) {

            boolean lastPass = pass == passes - 1;
            String place = exponent == 1 ? "ones" : exponent == 10 ? "tens" : exponent + "s";

            int[] output = new int[n];
            int[] count = new int[10];

            List<List<Integer>> buckets = new ArrayList<>();
            for (int d = 0; d < 10; d++) {
                buckets.add(new CopyOnWriteArrayList<Integer>());
            }
            radixBuckets = buckets;
            radixPlace = "PASS " + (pass + 1) + " OF " + passes + "  ·  " + place.toUpperCase() + " DIGIT";

            phase = "Pass " + (pass + 1) + " of " + passes + " — bucketing by the " + place + " digit";
            codeLine = 1;

            for (int i = 0; i < n; i++) {
                int digit = (data[i] / exponent) % 10;
                activeIndex1 = i;
                radixDigit = digit;
                count[digit]++;
                buckets.get(digit).add(data[i]);
                showAnimation("DIGIT " + digit, PURPLE);
            }

            codeLine = 2;
            for (int digit = 1; digit < 10; digit++) {
                count[digit] += count[digit - 1];
            }

            codeLine = 3;
            for (int i = n - 1; i >= 0; i--) {
                int digit = (data[i] / exponent) % 10;
                output[--count[digit]] = data[i];
            }

            phase = "Pass " + (pass + 1) + " of " + passes + " — writing back after the " + place + " digit";
            codeLine = 4;

            for (int i = 0; i < n; i++) {

                data[i] = output[i];
                writes++;

                activeIndex1 = i;
                radixDigit = (output[i] / exponent) % 10;

                if (lastPass) {
                    markSorted(i);
                }

                customProgress = (pass + (i + 1) / (double) n) / passes;
                showAnimation("WRITE", TEAL);
            }
        }

        radixDigit = -1;
        clearActive();
        clearOverlays();
    }

    void bstSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        TreeNode root = null;
        TreeNode lastInserted = null;

        // Phase 1: build the binary search tree.
        for (int i = 0; i < n; i++) {

            phase = "Inserting " + data[i] + " into the binary search tree";
            codeLine = 0;

            if (lastInserted != null) {
                lastInserted.mark = 0;
            }

            TreeNode node = new TreeNode(data[i], i);
            List<TreeNode> path = new ArrayList<>();

            if (root == null) {
                root = node;
                bstRoot = root;
                node.mark = 2;
                activeIndex1 = i;
                activeIndex2 = -1;
                codeLine = 2;
                showAnimation("ROOT", PURPLE);
            } else {

                TreeNode current = root;

                while (true) {

                    activeIndex1 = i;
                    activeIndex2 = current.index;
                    comparisons++;

                    current.mark = 1;
                    path.add(current);

                    codeLine = 1;
                    showAnimation("COMPARE", RED);

                    if (node.value < current.value) {

                        if (current.left == null) {
                            current.left = node;
                            break;
                        }

                        current = current.left;

                    } else {

                        if (current.right == null) {
                            current.right = node;
                            break;
                        }

                        current = current.right;
                    }
                }

                node.mark = 2;
                activeIndex2 = -1;
                codeLine = 2;
                showAnimation("INSERT", GREEN);

                for (TreeNode visited : path) {
                    visited.mark = 0;
                }
            }

            lastInserted = node;
            customProgress = 0.5 * (i + 1) / (double) n;
        }

        if (lastInserted != null) {
            lastInserted.mark = 0;
        }

        // Phase 2: in-order traversal writes the values back in sorted order.
        phase = "In-order traversal: writing the sorted values back";

        Deque<TreeNode> stack = new ArrayDeque<>();
        TreeNode current = root;
        int position = 0;

        while (current != null || !stack.isEmpty()) {

            while (current != null) {
                stack.push(current);
                current = current.left;
            }

            current = stack.pop();

            data[position] = current.value;
            writes++;

            current.mark = 4;
            activeIndex1 = position;
            activeIndex2 = -1;
            markSorted(position);
            customProgress = 0.5 + 0.5 * (position + 1) / (double) n;

            codeLine = 4;
            showAnimation("WRITE", TEAL);

            current.mark = 3;
            position++;
            current = current.right;
        }

        clearActive();
        clearOverlays();
    }

}
