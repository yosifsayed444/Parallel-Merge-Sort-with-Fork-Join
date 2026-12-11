package mergesort;

import java.util.Comparator;
import java.util.concurrent.ForkJoinPool;

import mergesort.gui.SortEventQueue;
import mergesort.gui.WorkerEventQueue;

public class ParallelMergeSorter implements Sorter, AutoCloseable {

    private final int threshold;
    private final ForkJoinPool pool;

    private final SortEventQueue sortEventQueue;
    private final WorkerEventQueue workerEventQueue;

    public ParallelMergeSorter(int threshold) {
        this(threshold, null, null);
    }

    public ParallelMergeSorter(int threshold,
           SortEventQueue sortEventQueue,
           WorkerEventQueue workerEventQueue) {

        if (threshold <= 0) {
           throw new IllegalArgumentException("Threshold must be greater than zero");
      }

      this.threshold = threshold;
      this.sortEventQueue = sortEventQueue;
      this.workerEventQueue = workerEventQueue;
      this.pool = new ForkJoinPool();
}

    @Override
    public void sort(int[] data) {

        if (data == null || data.length <= 1) {
            return;
        }

       int[] buffer = new int[data.length];

pool.invoke(
        new ParallelMergeSortTask(
                data,
                buffer,
                0,
                data.length - 1,
                threshold,
                sortEventQueue,
                workerEventQueue));
    }

    @Override
    public <T> void sort(
            T[] data, Comparator<? super T> comparator) {

        if (data == null || data.length <= 1) {
            return;
        }

        if (comparator == null) {
            throw new IllegalArgumentException(
                    "Comparator cannot be null");
        }

        Object[] buffer = new Object[data.length];

pool.invoke(
        new ComparatorMergeSortTask<>(
                data, buffer, 0, data.length - 1, threshold, comparator));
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
