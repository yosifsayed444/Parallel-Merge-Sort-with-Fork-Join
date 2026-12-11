package mergesort;

import java.util.Comparator;
import java.util.concurrent.RecursiveAction;

public class ComparatorMergeSortTask<T> extends RecursiveAction {
    private final T[] data;
    private final Object[] buffer;
    private final int left;
    private final int right;
    private final int threshold;
    private final Comparator<? super T> comparator;

    public ComparatorMergeSortTask(T[] data,Object[] buffer, int left, int right, int threshold,
                                   Comparator<? super T> comparator) {
        this.data = data;
        this.buffer=buffer;
        this.left = left;
        this.right = right;
        this.threshold = threshold;
        this.comparator = comparator;
    }

    @Override
    protected void compute() {
        if (left >= right) {
            return;
        }

        int length = right - left + 1;
        if (length <= threshold) {
            sequentialSort(left, right);
            return;
        }

        int middle = left + (right - left) / 2;
        ComparatorMergeSortTask<T> leftTask =
                new ComparatorMergeSortTask<>(data,buffer, left, middle, threshold, comparator);
        ComparatorMergeSortTask<T> rightTask =
                new ComparatorMergeSortTask<>(data,buffer, middle + 1, right, threshold, comparator);

        invokeAll(leftTask, rightTask);
        merge(left, middle, right);
    }

    private void sequentialSort(int start, int end) {
        if (start >= end) {
            return;
        }
        int mid = start + (end - start) / 2;
        sequentialSort(start, mid);
        sequentialSort(mid + 1, end);
        merge(start, mid, end);
    }

//    @SuppressWarnings("unchecked")
//    private void merge(int start, int middle, int end) {
//        int size = end - start + 1;
//        Object[] temp = new Object[size];
//
//        int i = start;
//        int j = middle + 1;
//        int k = 0;
//
//        while (i <= middle && j <= end) {
//            if (comparator.compare(data[i], data[j]) <= 0) {
//                temp[k++] = data[i++];
//            } else {
//                temp[k++] = data[j++];
//            }
//        }
//
//        while (i <= middle) {
//            temp[k++] = data[i++];
//        }
//
//        while (j <= end) {
//            temp[k++] = data[j++];
//        }
//
//        for (int idx = 0; idx < size; idx++) {
//            data[start + idx] = (T) temp[idx];
//        }
//    }
    private void merge(int start, int middle, int end) {
    if (comparator.compare(data[middle], data[middle + 1]) <= 0) {
        return;
    }

    int i = start;
    int j = middle + 1;
    int k = start;

    while (i <= middle && j <= end) {
        if (comparator.compare(data[i], data[j]) <= 0) {
            buffer[k++] = data[i++];
        } else {
            buffer[k++] = data[j++];
        }
    }

    while (i <= middle) {
        buffer[k++] = data[i++];
    }

    while (j <= end) {
        buffer[k++] = data[j++];
    }

    System.arraycopy(buffer, start, data, start, end - start + 1);
}
}