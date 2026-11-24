package mergesort;

import java.util.concurrent.RecursiveAction;

public class ParallelMergeSortTask extends RecursiveAction {
    private final int[] data;
    private final int left;
    private final int right;
    private final int threshold;

    public ParallelMergeSortTask(int[] data, int left, int right, int threshold) {
        this.data = data;
        this.left = left;
        this.right = right;
        this.threshold = threshold;
    }

    @Override
    protected void compute() {
        // TODO: Split tasks, fork/join children, and merge the sorted ranges.
    }

    private void merge(int[] values, int start, int middle, int end) {
        // TODO: Merge two sorted ranges.
    }
}
