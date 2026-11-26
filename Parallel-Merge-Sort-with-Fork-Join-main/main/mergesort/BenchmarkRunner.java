package mergesort;

import java.util.List;

public class BenchmarkRunner {

    public List<BenchmarkResult> run(int[] inputSizes, int threshold) {
        // TODO: Benchmark sequential, parallel, Arrays.sort, and Arrays.parallelSort.
        return null;
    }

    private int[] generateRandomInput(int size) {
        // TODO: Generate random input.
        return null;
    }

    private int[] generateSortedInput(int size) {
        // TODO: Generate sorted input.
        return null;
    }

    private int[] generateReverseInput(int size) {
        // TODO: Generate reverse-sorted input.
        return null;
    }

    private int[] generateDuplicateHeavyInput(int size) {
        // TODO: Generate input containing duplicates.
        return null;
    }

    public void exportCsv(List<BenchmarkResult> results, String filePath) {
        // TODO: Export benchmark results to CSV.
    }
}

// Result model used by BenchmarkRunner. Kept in the same file to simplify the project.

class BenchmarkResult {
    private final int inputSize;
    private final long sequentialNanos;
    private final long parallelNanos;
    private final long arraysSortNanos;
    private final long arraysParallelSortNanos;

    public BenchmarkResult(int inputSize, long sequentialNanos, long parallelNanos,
                           long arraysSortNanos, long arraysParallelSortNanos) {
        this.inputSize = inputSize;
        this.sequentialNanos = sequentialNanos;
        this.parallelNanos = parallelNanos;
        this.arraysSortNanos = arraysSortNanos;
        this.arraysParallelSortNanos = arraysParallelSortNanos;
    }

    public int getInputSize() { return inputSize; }
    public long getSequentialNanos() { return sequentialNanos; }
    public long getParallelNanos() { return parallelNanos; }
    public long getArraysSortNanos() { return arraysSortNanos; }
    public long getArraysParallelSortNanos() { return arraysParallelSortNanos; }

    public double getSpeedup() {
        // TODO: Calculate sequential-to-parallel speedup.
        return 0.0;
    }
}
