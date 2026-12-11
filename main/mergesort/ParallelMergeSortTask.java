package mergesort;

import java.util.concurrent.RecursiveAction;

import mergesort.gui.SortEvent;
import mergesort.gui.SortEventQueue;
import mergesort.gui.WorkerEvent;
import mergesort.gui.WorkerEventQueue;

public class ParallelMergeSortTask extends RecursiveAction {

    private final int[] data;
    private final int[] buffer;
    private final int left;
    private final int right;
    private final int threshold;

    private final SortEventQueue sortEventQueue;
    private final WorkerEventQueue workerEventQueue;

    public ParallelMergeSortTask(
            int[] data, int left, int right, int threshold) {

        this(data, new int[data.length], left, right, threshold, null, null);
    }

    public ParallelMergeSortTask(
            int[] data,
            int[] buffer,
            int left,
            int right,
            int threshold,
            SortEventQueue sortEventQueue,
            WorkerEventQueue workerEventQueue) {

        this.data = data;
        this.buffer=buffer;
        this.left = left;
        this.right = right;
        this.threshold = threshold;
        this.sortEventQueue = sortEventQueue;
        this.workerEventQueue = workerEventQueue;
    }

    @Override
    protected void compute() {

        if (workerEventQueue != null) {
            workerEventQueue.record(
                    WorkerEvent.taskStarted(left, right));
        }

        if (left >= right) {
            taskCompleted();
            return;
        }

        int length = right - left + 1;

        if (length <= threshold) {

            if (workerEventQueue != null) {
                workerEventQueue.record(
                        WorkerEvent.sequentialSorting(left, right));
            }

            sequentialMergeSort(data, left, right);

            taskCompleted();
            return;
        }

        int middle = left + (right - left) / 2;

        if (workerEventQueue != null) {
            workerEventQueue.record(
                    WorkerEvent.splitting(left, middle, right));
        }

        if (sortEventQueue != null) {
            sortEventQueue.record(
                    SortEvent.split(left, middle, right));
        }

        ParallelMergeSortTask leftTask = new ParallelMergeSortTask(
                data,buffer, left, middle, threshold,
                sortEventQueue, workerEventQueue);

        ParallelMergeSortTask rightTask = new ParallelMergeSortTask(
                data,buffer, middle + 1, right, threshold,
                sortEventQueue, workerEventQueue);

        invokeAll(leftTask, rightTask);

        if (workerEventQueue != null) {
            workerEventQueue.record(
                    WorkerEvent.merging(left, middle, right));
        }

        merge(data, left, middle, right);

        if (sortEventQueue != null) {
            sortEventQueue.record(
                    SortEvent.merge(left, middle, right, data));
        }

        taskCompleted();
    }

    private void sequentialMergeSort(
            int[] values, int start, int end) {

        if (start >= end) {
            return;
        }

        int mid = start + (end - start) / 2;

        if (workerEventQueue != null) {
            workerEventQueue.record(
                    WorkerEvent.splitting(start, mid, end));
        }

        if (sortEventQueue != null) {
            sortEventQueue.record(
                    SortEvent.split(start, mid, end));
        }

        sequentialMergeSort(values, start, mid);

        sequentialMergeSort(values, mid + 1, end);

        if (workerEventQueue != null) {
            workerEventQueue.record(
                    WorkerEvent.merging(start, mid, end));
        }

        merge(values, start, mid, end);

        if (sortEventQueue != null) {
            sortEventQueue.record(
                    SortEvent.merge(start, mid, end, values));
        }
    }

    private void taskCompleted() {
        if (workerEventQueue != null) {
            workerEventQueue.record(
                    WorkerEvent.taskCompleted(left, right));
        }
    }

//    private void merge(
//            int[] values, int start, int middle, int end) {
//
//        int[] temp = new int[end - start + 1];
//
//        int i = start;
//        int j = middle + 1;
//        int k = 0;
//
//        while (i <= middle && j <= end) {
//            if (values[i] <= values[j]) {
//                temp[k++] = values[i++];
//            } else {
//                temp[k++] = values[j++];
//            }
//        }
//
//        while (i <= middle) {
//            temp[k++] = values[i++];
//        }
//
//        while (j <= end) {
//            temp[k++] = values[j++];
//        }
//
//        System.arraycopy(temp, 0, values, start, temp.length);
//    }
    private void merge(
        int[] values, int start, int middle, int end) {

    if (values[middle] <= values[middle + 1]) {
        return;
    }

    int i = start;
    int j = middle + 1;
    int k = start;

    while (i <= middle && j <= end) {
        if (values[i] <= values[j]) {
            buffer[k++] = values[i++];
        } else {
            buffer[k++] = values[j++];
        }
    }

    while (i <= middle) {
        buffer[k++] = values[i++];
    }

    while (j <= end) {
        buffer[k++] = values[j++];
    }

    System.arraycopy(buffer, start, values, start, end - start + 1);
}
}
