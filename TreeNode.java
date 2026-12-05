package sortlab;

/**
 * Module 1 - Sorting Engine
 * Binary-search-tree node used by BST (Tree) Sort.
 */

class TreeNode {

    final int value;
    final int index;
    volatile TreeNode left;
    volatile TreeNode right;

    /** 0 normal, 1 compared, 2 just inserted, 3 visited, 4 being written. */
    volatile int mark = 0;

    // layout data, touched by the UI thread only
    int xi = -1;
    int depth;
    double px;
    double py;

    TreeNode(int value, int index) {
        this.value = value;
        this.index = index;
    }
}
