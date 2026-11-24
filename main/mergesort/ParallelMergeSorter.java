package mergesort;

import java.util.Comparator;
import java.util.concurrent.ForkJoinPool;

public class ParallelMergeSorter implements Sorter, AutoCloseable {
    private final int threshold;
    private final ForkJoinPool pool;

    public ParallelMergeSorter(int threshold) {
        this.threshold = threshold;
        this.pool = new ForkJoinPool();
    }

    @Override
    public void sort(int[] data) {
        // TODO: Submit the parallel sorting task to the ForkJoinPool.
    }

    @Override
    public <T> void sort(T[] data, Comparator<? super T> comparator) {
        // TODO: Submit comparator-based parallel sorting work.
    }

    public int getThreshold() {
        return threshold;
    }

    public int getParallelism() {
        return pool.getParallelism();
    }

    @Override
    public void close() {
        // TODO: Shut down the pool when appropriate.
    }
}
