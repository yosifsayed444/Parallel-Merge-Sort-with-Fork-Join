package mergesort.gui;

import mergesort.ParallelMergeSorter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParallelVisualizationTest {

        @Test
        void testParallelSortPublishesEvents() {

                int[] numbers = { 8, 3, 5, 1 };

                VisualizationEventQueue visualizationEventQueue = new VisualizationEventQueue();

                SortEventQueue sortEventQueue = new SortEventQueue(visualizationEventQueue);

                WorkerEventQueue workerEventQueue = new WorkerEventQueue(visualizationEventQueue);

                try (ParallelMergeSorter sorter = new ParallelMergeSorter(
                                2, sortEventQueue, workerEventQueue)) {

                        sorter.sort(numbers);
                }

                assertArrayEquals(
                                new int[] { 1, 3, 5, 8 },
                                numbers);

                List<SortEvent> sortEvents = new ArrayList<>();
                List<WorkerEvent> workerEvents = new ArrayList<>();

                VisualizationEvent event;

                while ((event = visualizationEventQueue.poll()) != null) {

                        if (event.isSortEvent()) {
                                sortEvents.add(event.getSortEvent());
                        } else {
                                workerEvents.add(event.getWorkerEvent());
                        }
                }

                assertEquals(6, sortEvents.size());

                long splitCount = sortEvents.stream()
                                .filter(e -> e.getType().equals(SortEvent.SPLIT))
                                .count();

                long mergeCount = sortEvents.stream()
                                .filter(e -> e.getType().equals(SortEvent.MERGE))
                                .count();

                assertEquals(3, splitCount);
                assertEquals(3, mergeCount);

                assertTrue(sortEvents.stream().anyMatch(e -> e.getType().equals(SortEvent.MERGE)
                                && e.getLeft() == 0
                                && e.getRight() == 1
                                && java.util.Arrays.equals(
                                                e.getMergedValues(),
                                                new int[] { 3, 8 })));

                assertTrue(sortEvents.stream().anyMatch(e -> e.getType().equals(SortEvent.MERGE)
                                && e.getLeft() == 2
                                && e.getRight() == 3
                                && java.util.Arrays.equals(
                                                e.getMergedValues(),
                                                new int[] { 1, 5 })));

                assertTrue(sortEvents.stream().anyMatch(e -> e.getType().equals(SortEvent.MERGE)
                                && e.getLeft() == 0
                                && e.getRight() == 3
                                && java.util.Arrays.equals(
                                                e.getMergedValues(),
                                                new int[] { 1, 3, 5, 8 })));

                assertFalse(workerEvents.isEmpty());

                assertTrue(workerEvents.stream().allMatch(e -> e.getThreadName().startsWith("ForkJoinPool-")
                                && e.getThreadName().contains("-worker-")));

                assertTrue(workerEvents.stream().anyMatch(e -> e.getType().equals(WorkerEvent.TASK_STARTED)));

                assertTrue(workerEvents.stream().anyMatch(e -> e.getType().equals(WorkerEvent.SPLITTING)));

                assertTrue(workerEvents.stream().anyMatch(e -> e.getType().equals(WorkerEvent.SEQUENTIAL_SORTING)));

                assertTrue(workerEvents.stream().anyMatch(e -> e.getType().equals(WorkerEvent.MERGING)));

                assertTrue(workerEvents.stream().anyMatch(e -> e.getType().equals(WorkerEvent.TASK_COMPLETED)));

                assertTrue(visualizationEventQueue.isEmpty());
        }
}
