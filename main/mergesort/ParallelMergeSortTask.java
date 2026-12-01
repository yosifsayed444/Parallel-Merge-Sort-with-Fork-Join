package mergesort;

import java.util.concurrent.RecursiveAction;
import mergesort.gui.SortEventRecorder;
import mergesort.gui.SortEvent;

public class ParallelMergeSortTask extends RecursiveAction {
    private final int[] data;
    private final int left;
    private final int right;
    private final int threshold;
    private final SortEventRecorder recorder;

    public ParallelMergeSortTask(int[] data, int left, int right, int threshold) {
        this(data, left, right, threshold, null);
    }

    public ParallelMergeSortTask(
            int[] data, int left, int right, int threshold,
            SortEventRecorder recorder) {

        this.data = data;
        this.left = left;
        this.right = right;
        this.threshold = threshold;
        this.recorder = recorder;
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

        if (recorder != null) {
            recorder.record(
                    new SortEvent("SPLIT", left, middle, right, data));
        }

        ParallelMergeSortTask leftTask = new ParallelMergeSortTask(
                data, left, middle, threshold, recorder);

        ParallelMergeSortTask rightTask = new ParallelMergeSortTask(
                data, middle + 1, right, threshold, recorder);

        invokeAll(leftTask, rightTask);

        merge(data, left, middle, right);

        if (recorder != null) {
            recorder.record(
                    new SortEvent("MERGE", left, middle, right, data));
        }
    }


    private void sequentialMergeSort(int[] values, int start, int end) {

        if (start >= end) {
            return;
        }

        int mid = start + (end - start) / 2;

        if (recorder != null) {
            recorder.record(
                    new SortEvent("SPLIT", start, mid, end, values));
        }

        sequentialMergeSort(values, start, mid);

        sequentialMergeSort(values, mid + 1, end);

        merge(values, start, mid, end);

        if (recorder != null) {
            recorder.record(
                    new SortEvent("MERGE", start, mid, end, values));
        }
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