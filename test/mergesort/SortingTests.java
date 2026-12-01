package mergesort;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import java.util.Arrays;
import java.util.Random;

public class SortingTests {

    private void checkAllSorters(int[] original) {

        int[] sequentialCopy = original.clone();
        int[] parallelCopy = original.clone();
        int[] arraySortCopy = original.clone();

        int[] expected = original.clone();
        Arrays.sort(expected);

        SequentialMergeSorter sequential = new SequentialMergeSorter();
        sequential.sort(sequentialCopy);

        assertArrayEquals(expected, sequentialCopy);

        try (ParallelMergeSorter parallel = new ParallelMergeSorter(4096)) {
            parallel.sort(parallelCopy);
        }

        assertArrayEquals(expected, parallelCopy);

        Arrays.parallelSort(arraySortCopy);

        assertArrayEquals(expected, arraySortCopy);
    }

    @Test
    public void testSorting() {

        checkAllSorters(new int[] { 8, 3, 5, 2, 9, 1 });

        checkAllSorters(new int[] {});

        checkAllSorters(new int[] { 42 });

        checkAllSorters(new int[] { 1, 2, 3, 4, 5 });

        checkAllSorters(new int[] { 5, 4, 3, 2, 1 });

        checkAllSorters(new int[] { 4, 2, 4, 1, 2, 4, 1 });
        // Random array
        Random random = new Random(42);

        int[] randomArray = random.ints(1000, -10000, 10001).toArray();
        checkAllSorters(randomArray);

        // Large random array
        int[] largeArray = random.ints(100000, -100000, 100001).toArray();
        checkAllSorters(largeArray);

    }
}