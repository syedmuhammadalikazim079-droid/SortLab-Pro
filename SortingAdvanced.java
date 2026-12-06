package sortlab;

import static sortlab.Theme.*;

/**
 * Module 1 - Sorting Engine (part 2)
 * Shell, Merge, Quick and Heap sort.
 */

abstract class SortingAdvanced extends SortingBasic {

    // =========================================================
    // DIVIDE-AND-CONQUER / HEAP SORTS
    // =========================================================

    void shellSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        int totalPasses = 0;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            totalPasses++;
        }

        int pass = 0;
        codeLine = 0;

        for (int gap = n / 2; gap > 0; gap /= 2, pass++) {

            phase = "Gap " + gap + " — gapped insertion sort (pass " + (pass + 1)
                    + " of " + totalPasses + ")";
            gapValue = gap;
            codeLine = 1;

            for (int i = gap; i < n; i++) {

                int temp = data[i];
                int j = i;
                codeLine = 3;

                while (j >= gap) {

                    activeIndex1 = j - gap;
                    activeIndex2 = j;
                    comparisons++;

                    codeLine = 4;
                    showAnimation("COMPARE", RED);

                    if (data[j - gap] > temp) {
                        data[j] = data[j - gap];
                        writes++;
                        codeLine = 5;
                        showAnimation("SHIFT", ORANGE);
                        j -= gap;
                    } else {
                        break;
                    }
                }

                data[j] = temp;
                writes++;

                activeIndex1 = j;
                activeIndex2 = -1;
                codeLine = 6;
                showAnimation("INSERT", GREEN);

                customProgress = (pass + (i - gap + 1) / (double) Math.max(1, n - gap))
                        / totalPasses;
            }

            codeLine = 7;
        }

        clearActive();
        clearOverlays();
    }

    void mergeSort(int left, int right, int depth) throws InterruptedException {

        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeDepth = depth;
        rangeLo = left;
        rangeHi = right;
        rangeMid = middle;
        rangeLabel = "SPLIT [" + left + " .. " + right + "]";
        phase = "Splitting [" + left + " .. " + right + "] at index " + middle;
        activeIndex1 = -1;
        activeIndex2 = -1;
        codeLine = 2;
        showAnimation("SPLIT", PURPLE);

        codeLine = 3;
        mergeSort(left, middle, depth + 1);
        mergeSort(middle + 1, right, depth + 1);

        mergeDepth = depth;
        merge(left, middle, right);
    }

    void merge(int left, int middle, int right) throws InterruptedException {

        int[] data = array;
        int n = data.length;

        int leftSize = middle - left + 1;
        int rightSize = right - middle;

        int[] leftArray = new int[leftSize];
        int[] rightArray = new int[rightSize];

        System.arraycopy(data, left, leftArray, 0, leftSize);
        System.arraycopy(data, middle + 1, rightArray, 0, rightSize);

        boolean finalMerge = left == 0 && right == n - 1;
        double totalWrites = n * Math.max(1, Math.ceil(Math.log(n) / Math.log(2)));

        phase = "Merging [" + left + " .. " + middle + "] and [" + (middle + 1) + " .. " + right + "]";

        rangeLo = left;
        rangeHi = right;
        rangeMid = middle;
        rangeLabel = "MERGE [" + left + " .. " + right + "]";

        mergeL = left;
        mergeM = middle;
        mergeR = right;
        mergeLeftBuf = leftArray;
        mergeRightBuf = rightArray;
        mergeI = 0;
        mergeJ = 0;

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {

            activeIndex1 = left + i;
            activeIndex2 = middle + 1 + j;
            comparisons++;

            codeLine = 4;
            showAnimation("COMPARE", RED);

            if (leftArray[i] <= rightArray[j]) {
                data[k] = leftArray[i];
                i++;
            } else {
                data[k] = rightArray[j];
                j++;
            }

            mergeI = i;
            mergeJ = j;

            writes++;
            if (finalMerge) {
                markSorted(k);
            }
            customProgress = Math.min(0.99, writes / totalWrites);
            codeLine = 5;
            showAnimation("WRITE", TEAL);
            k++;
        }

        while (i < leftSize) {

            activeIndex1 = left + i;
            activeIndex2 = -1;
            data[k] = leftArray[i];
            i++;
            mergeI = i;

            writes++;
            if (finalMerge) {
                markSorted(k);
            }
            customProgress = Math.min(0.99, writes / totalWrites);
            codeLine = 6;
            showAnimation("WRITE", TEAL);
            k++;
        }

        while (j < rightSize) {

            activeIndex1 = middle + 1 + j;
            activeIndex2 = -1;
            data[k] = rightArray[j];
            j++;
            mergeJ = j;

            writes++;
            if (finalMerge) {
                markSorted(k);
            }
            customProgress = Math.min(0.99, writes / totalWrites);
            codeLine = 6;
            showAnimation("WRITE", TEAL);
            k++;
        }

        mergeOps++;
        clearActive();

        if (finalMerge) {
            clearOverlays();
        }
    }

    void quickSort(int low, int high) throws InterruptedException {

        if (low > high) {
            return;
        }

        if (low == high) {
            markSorted(low);
            return;
        }

        int pivot = partition(low, high);

        codeLine = 5;
        markSorted(pivot);

        quickSort(low, pivot - 1);
        quickSort(pivot + 1, high);

        if (low == 0 && high == array.length - 1) {
            clearOverlays();
        }
    }

    int partition(int low, int high) throws InterruptedException {

        int[] data = array;

        int pivot = data[high];
        int smaller = low - 1;

        markerIndex = high;
        refValue = pivot;
        refLabel = "PIVOT";
        rangeLo = low;
        rangeHi = high;
        rangeLabel = "PARTITION [" + low + " .. " + high + "]";
        pointerLabel = "i";
        phase = "Partitioning [" + low + " .. " + high + "] around pivot " + pivot;
        codeLine = 1;

        for (int index = low; index < high; index++) {

            activeIndex1 = index;
            activeIndex2 = -1;
            pointerIndex = smaller;
            comparisons++;

            codeLine = 3;
            showAnimation("COMPARE PIVOT", RED);

            if (data[index] < pivot) {

                smaller++;
                pointerIndex = smaller;

                if (smaller != index) {
                    activeIndex1 = smaller;
                    activeIndex2 = index;
                    swap(smaller, index);
                    showAnimation("SWAP", ORANGE);
                }
            }
        }

        activeIndex1 = smaller + 1;
        activeIndex2 = high;
        codeLine = 4;

        if (smaller + 1 != high) {
            markerIndex = -1;
            swap(smaller + 1, high);
            showAnimation("PLACE PIVOT", GREEN);
        } else {
            showAnimation("PLACE PIVOT", GREEN);
        }

        markerIndex = -1;
        pointerIndex = -1;
        refValue = -1;
        clearActive();

        return smaller + 1;
    }

    void heapSort() throws InterruptedException {

        int[] data = array;
        int n = data.length;

        heapLimit = n;
        rangeLo = 0;
        rangeHi = n - 1;
        rangeLabel = "HEAP REGION";

        phase = "Building a max-heap";
        codeLine = 0;

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(n, i);
            customProgress = 0.25 * (n / 2 - i) / (double) Math.max(1, n / 2);
        }

        phase = "Extracting the maximum into the sorted tail";

        for (int end = n - 1; end > 0; end--) {

            activeIndex1 = 0;
            activeIndex2 = end;
            codeLine = 2;
            swap(0, end);
            showAnimation("EXTRACT MAX", ORANGE);

            markSorted(end);
            heapLimit = end;
            rangeHi = end - 1;
            customProgress = 0.25 + 0.75 * (n - end) / (double) n;

            codeLine = 3;
            heapify(end, 0);
        }

        markSorted(0);
        heapLimit = 0;
        clearActive();
        clearOverlays();
    }

    void heapify(int heapSize, int root) throws InterruptedException {

        int[] data = array;

        int current = root;

        while (true) {

            int largest = current;
            int left = 2 * current + 1;
            int right = 2 * current + 2;

            markerIndex = current;

            if (left < heapSize) {
                activeIndex1 = largest;
                activeIndex2 = left;
                comparisons++;
                codeLine = 4;
                showAnimation("COMPARE", RED);

                if (data[left] > data[largest]) {
                    largest = left;
                }
            }

            if (right < heapSize) {
                activeIndex1 = largest;
                activeIndex2 = right;
                comparisons++;
                codeLine = 4;
                showAnimation("COMPARE", RED);

                if (data[right] > data[largest]) {
                    largest = right;
                }
            }

            if (largest == current) {
                break;
            }

            activeIndex1 = current;
            activeIndex2 = largest;
            markerIndex = -1;
            swap(current, largest);
            codeLine = 5;
            showAnimation("SWAP", ORANGE);

            current = largest;
        }

        markerIndex = -1;
        clearActive();
    }

}
