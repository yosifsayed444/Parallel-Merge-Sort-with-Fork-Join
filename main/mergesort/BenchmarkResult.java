package mergesort;

public class BenchmarkResult {
    private final int inputSize;
    private final long sequentialNanos;
    private final long parallelNanos;
    private final long arraysSortNanos;
    private final long arraysParallelSortNanos;
    private final String distribution;
    private final int threshold;

    public BenchmarkResult(int inputSize, String distribution, int threshold,
            long sequentialNanos, long parallelNanos,
            long arraysSortNanos, long arraysParallelSortNanos) {

        this.inputSize = inputSize;
        this.distribution = distribution;
        this.threshold = threshold;
        this.sequentialNanos = sequentialNanos;
        this.parallelNanos = parallelNanos;
        this.arraysSortNanos = arraysSortNanos;
        this.arraysParallelSortNanos = arraysParallelSortNanos;
    }

    public int getInputSize() {
        return inputSize;
    }

    public long getSequentialNanos() {
        return sequentialNanos;
    }

    public long getParallelNanos() {
        return parallelNanos;
    }

    public long getArraysSortNanos() {
        return arraysSortNanos;
    }

    public long getArraysParallelSortNanos() {
        return arraysParallelSortNanos;
    }

    public String getDistribution() {
        return distribution;
    }

    public int getThreshold() {
        return threshold;
    }

    public double getSpeedup() {
        if (parallelNanos == 0) {
            return 0.0;
        }

        return (double) sequentialNanos / parallelNanos;
    }
}
