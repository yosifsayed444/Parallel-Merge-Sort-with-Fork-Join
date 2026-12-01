package mergesort.gui;

import mergesort.SequentialMergeSorter;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

class SequentialVisualizationTest {

    @Test
    void testSequentialSortRecording() {

        int[] numbers = { 8, 3, 5, 1 };

        SortEventRecorder recorder = new SortEventRecorder();

        SequentialMergeSorter sorter = new SequentialMergeSorter(recorder);

        sorter.sort(numbers);

        // Check that sorting still works.
        assertArrayEquals(
                new int[] { 1, 3, 5, 8 },
                numbers);

        // Check the recorded events.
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

        // Check that snapshots preserve their original states.
        assertArrayEquals(
                new int[] { 8, 3, 5, 1 },
                events.get(0).getArrayState());

        assertArrayEquals(
                new int[] { 1, 3, 5, 8 },
                events.get(events.size() - 1).getArrayState());
    }
}