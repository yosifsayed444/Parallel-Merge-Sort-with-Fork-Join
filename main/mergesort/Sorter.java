package mergesort;

import java.util.Comparator;

public interface Sorter {
    void sort(int[] data);

    <T> void sort(T[] data, Comparator<? super T> comparator);
}
