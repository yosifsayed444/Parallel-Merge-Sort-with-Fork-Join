package mergesort;

import java.util.Comparator;
import java.util.concurrent.RecursiveAction;

public class ComparatorMergeSortTask<T> extends RecursiveAction {
    private final T[] data;
    private final int left;
    private final int right;
    private final int threshold;
    private final Comparator<? super T> comparator;

    public ComparatorMergeSortTask(T[] data, int left, int right, int threshold,
                                   Comparator<? super T> comparator) {
        this.data = data;
        this.left = left;
        this.right = right;
        this.threshold = threshold;
        this.comparator = comparator;
    }

    @Override
    protected void compute() {
        // TODO: Implement comparator-based Fork/Join decomposition.
    }

    private void merge(int start, int middle, int end) {
        // TODO: Merge ranges using the supplied Comparator.
    }
}
