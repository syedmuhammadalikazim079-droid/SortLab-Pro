package sortlab;

/**
 * Module 5 - Insight & Analytics Panels
 * One finished run stored in the run history.
 */

class RunRecord {

    final String name;
    final int n;
    final int comparisons;
    final int writes;
    final long millis;

    RunRecord(String name, int n, int comparisons, int writes, long millis) {
        this.name = name;
        this.n = n;
        this.comparisons = comparisons;
        this.writes = writes;
        this.millis = millis;
    }
}
