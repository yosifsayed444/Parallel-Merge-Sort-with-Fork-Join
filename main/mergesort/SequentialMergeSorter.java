package mergesort;

import java.util.Comparator;

public class SequentialMergeSorter implements Sorter {

    @Override
    public void sort(int[] data) {
        // TODO: Implement sequential merge sort.
    }

    @Override
    public <T> void sort(T[] data, Comparator<? super T> comparator) {
        // TODO: Implement comparator-based sequential merge sort.
    }

    private void mergeSort(int[] data, int left, int right) {
        // TODO: Implement recursive divide step.
    }

    private void merge(int[] data, int left, int middle, int right) {
        // TODO: Implement merge step.
    }

    private <T> void mergeSort(T[] data, int left, int right, Comparator<? super T> comparator) {
        // TODO: Implement generic recursive divide step.
    }

    private <T> void merge(T[] data, int left, int middle, int right, Comparator<? super T> comparator) {
        // TODO: Implement generic merge step.
    }
}
