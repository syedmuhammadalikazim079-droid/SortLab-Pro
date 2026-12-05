package sortlab;

/**
 * Module 5 - Insight & Analytics Panels
 * One row of the benchmark ranking.
 */

class BenchRow {

    final Algorithm algorithm;
    final long comparisons;
    final long writes;
    final long nanos;
    final boolean correct;

    BenchRow(Algorithm algorithm, long comparisons, long writes, long nanos, boolean correct) {
        this.algorithm = algorithm;
        this.comparisons = comparisons;
        this.writes = writes;
        this.nanos = nanos;
        this.correct = correct;
    }
}
