
package mergesort;

import java.util.Comparator;
import java.util.concurrent.ForkJoinPool;

import mergesort.gui.SortEventRecorder;

public class ParallelMergeSorter implements Sorter, AutoCloseable {

    private final int threshold;
    private final ForkJoinPool pool;
    private final SortEventRecorder recorder;

    public ParallelMergeSorter(int threshold) {
        this(threshold, null);
    }

    public ParallelMergeSorter(int threshold, SortEventRecorder recorder) {
        this.threshold = threshold;
        this.recorder = recorder;
        this.pool = new ForkJoinPool();
    }

    @Override
    public void sort(int[] data) {

        if (data == null || data.length <= 1) {
            return;
        }

        pool.invoke(
                new ParallelMergeSortTask(
                        data, 0, data.length - 1, threshold, recorder));
    }

    @Override
    public <T> void sort(T[] data, Comparator<? super T> comparator) {

        if (data == null || data.length <= 1) {
            return;
        }

        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }

        pool.invoke(
                new ComparatorMergeSortTask<>(
                        data, 0, data.length - 1, threshold, comparator));
    }

    public int getThreshold() {
        return threshold;
    }

    public int getParallelism() {
        return pool.getParallelism();
    }

    @Override
    public void close() {
        pool.shutdown();
    }
}
