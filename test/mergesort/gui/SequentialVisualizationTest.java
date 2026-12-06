package mergesort.gui;

import mergesort.SequentialMergeSorter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SequentialVisualizationTest {

        @Test
        void testSequentialSortPublishesEvents() {

                int[] numbers = { 8, 3, 5, 1 };

                VisualizationEventQueue visualizationEventQueue = new VisualizationEventQueue();

                SortEventQueue eventQueue = new SortEventQueue(visualizationEventQueue);

                SequentialMergeSorter sorter = new SequentialMergeSorter(eventQueue);

                sorter.sort(numbers);

                assertArrayEquals(
                                new int[] { 1, 3, 5, 8 },
                                numbers);

                List<SortEvent> events = new ArrayList<>();

                VisualizationEvent visualizationEvent;

                while ((visualizationEvent = visualizationEventQueue.poll()) != null) {

                        assertTrue(visualizationEvent.isSortEvent());

                        events.add(visualizationEvent.getSortEvent());
                }

                assertEquals(6, events.size());

                long splitCount = events.stream()
                                .filter(e -> e.getType().equals(SortEvent.SPLIT))
                                .count();

                long mergeCount = events.stream()
                                .filter(e -> e.getType().equals(SortEvent.MERGE))
                                .count();

                assertEquals(3, splitCount);
                assertEquals(3, mergeCount);

                assertNull(events.get(0).getMergedValues());

                assertArrayEquals(
                                new int[] { 3, 8 },
                                events.get(2).getMergedValues());

                assertArrayEquals(
                                new int[] { 1, 5 },
                                events.get(4).getMergedValues());

                assertArrayEquals(
                                new int[] { 1, 3, 5, 8 },
                                events.get(5).getMergedValues());

                assertTrue(visualizationEventQueue.isEmpty());
        }
}
