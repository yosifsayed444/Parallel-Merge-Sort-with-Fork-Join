package mergesort.gui;

import mergesort.ParallelMergeSorter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ParallelVisualizationTest {

    @Test
    void testParallelSortRecording() {

        int[] numbers = {8, 3, 5, 1};

        SortEventRecorder recorder = new SortEventRecorder();

        try (ParallelMergeSorter sorter =
                     new ParallelMergeSorter(1, recorder)) {

            sorter.sort(numbers);
        }

        assertArrayEquals(new int[]{1, 3, 5, 8}, numbers);

        List<SortEvent> events = recorder.getEvents();

        assertEquals(6, events.size());

        long splitCount = events.stream()
                .filter(event -> event.getType().equals("SPLIT"))
                .count();

        long mergeCount = events.stream()
                .filter(event -> event.getType().equals("MERGE"))
                .count();

        assertEquals(3, splitCount);
        assertEquals(3, mergeCount);

        assertArrayEquals(
                new int[]{8, 3, 5, 1},
                events.get(0).getArrayState());

        assertArrayEquals(
                new int[]{1, 3, 5, 8},
                events.get(events.size() - 1).getArrayState());
    }
}
