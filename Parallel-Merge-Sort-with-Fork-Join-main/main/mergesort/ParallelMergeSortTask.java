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
        if (left >= right) {
            return;
        }

        int length = right - left + 1;
        if (length <= threshold) {
            sequentialMergeSort(data, left, right);
            return;
        }

        int middle = left + (right - left) / 2;
        ParallelMergeSortTask leftTask = new ParallelMergeSortTask(data, left, middle, threshold);
        ParallelMergeSortTask rightTask = new ParallelMergeSortTask(data, middle + 1, right, threshold);

        invokeAll(leftTask, rightTask);
        merge(data, left, middle, right);
    }

    private void sequentialMergeSort(int[] values, int start, int end) {
        if (start >= end) {
            return;
        }
        int mid = start + (end - start) / 2;
        sequentialMergeSort(values, start, mid);
        sequentialMergeSort(values, mid + 1, end);
        merge(values, start, mid, end);
    }

    private void merge(int[] values, int start, int middle, int end) {
        int[] temp = new int[end - start + 1];

        int i = start;
        int j = middle + 1;
        int k = 0;

        while (i <= middle && j <= end) {
            if (values[i] <= values[j]) {
                temp[k++] = values[i++];
            } else {
                temp[k++] = values[j++];
            }
        }

        while (i <= middle) {
            temp[k++] = values[i++];
        }

        while (j <= end) {
            temp[k++] = values[j++];
        }

        System.arraycopy(temp, 0, values, start, temp.length);
    }
}