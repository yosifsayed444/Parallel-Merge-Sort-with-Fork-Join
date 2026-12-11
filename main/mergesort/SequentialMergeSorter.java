package mergesort;

import java.util.Comparator;

import mergesort.gui.SortEvent;
import mergesort.gui.SortEventQueue;

public class SequentialMergeSorter implements Sorter {

    private final SortEventQueue sortEventQueue;

    public SequentialMergeSorter() {
        this(null);
    }

    public SequentialMergeSorter(SortEventQueue sortEventQueue) {
        this.sortEventQueue = sortEventQueue;
    }

@Override
    public void sort(int[] data) {

        if (data == null || data.length <= 1) {
            return;
        }

        int[] buffer = new int[data.length];
        mergeSort(data, buffer, 0, data.length - 1);
    }

    private void mergeSort(int[] data, int[] buffer, int left, int right) {

        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        if (sortEventQueue != null) {
            sortEventQueue.record(
                    SortEvent.split(left, middle, right));
        }

        mergeSort(data, buffer, left, middle);

        mergeSort(data, buffer, middle + 1, right);

        merge(data, buffer, left, middle, right);

        if (sortEventQueue != null) {
            sortEventQueue.record(SortEvent.merge(left, middle, right, data));
        }
    }

    private void merge(int[] data, int[] buffer, int left, int middle, int right) {

        if (data[middle] <= data[middle + 1]) {
            return;
        }

        int i = left;
        int j = middle + 1;
        int k = left;

        while (i <= middle && j <= right) {
            if (data[i] <= data[j]) {
                buffer[k++] = data[i++];
            } else {
                buffer[k++] = data[j++];
            }
        }

        while (i <= middle) {
            buffer[k++] = data[i++];
        }

        while (j <= right) {
            buffer[k++] = data[j++];
        }

        System.arraycopy(buffer, left, data, left, right - left + 1);
    }
    @Override
    public <T> void sort(T[] data, Comparator<? super T> comparator) {

        if (data == null || data.length <= 1) {
            return;
        }

        if (comparator == null) {
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        Object[] buffer = new Object[data.length];
        mergeSort(data, buffer, 0, data.length - 1, comparator);
    }

    private <T> void mergeSort(
            T[] data,
            Object[] buffer,
            int left,
            int right,
            Comparator<? super T> comparator) {

        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeSort(data, buffer, left, middle, comparator);

        mergeSort(data, buffer, middle + 1, right, comparator);

        merge(data, buffer, left, middle, right, comparator);
    }

    private <T> void merge(
            T[] data,
            Object[] buffer,
            int left,
            int middle,
            int right,
            Comparator<? super T> comparator) {

        if (comparator.compare(data[middle], data[middle + 1]) <= 0) {
            return;
        }

        int i = left;
        int j = middle + 1;
        int k = left;

        while (i <= middle && j <= right) {
            if (comparator.compare(data[i], data[j]) <= 0) {
                buffer[k++] = data[i++];
            } else {
                buffer[k++] = data[j++];
            }
        }

        while (i <= middle) {
            buffer[k++] = data[i++];
        }

        while (j <= right) {
            buffer[k++] = data[j++];
        }

        System.arraycopy(buffer, left, data, left, right - left + 1);
    }
}
