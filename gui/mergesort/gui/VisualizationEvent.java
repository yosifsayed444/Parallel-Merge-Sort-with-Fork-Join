package mergesort.gui;

public class VisualizationEvent {

    private final SortEvent sortEvent;
    private final WorkerEvent workerEvent;

    private VisualizationEvent(
            SortEvent sortEvent,
            WorkerEvent workerEvent) {

        this.sortEvent = sortEvent;
        this.workerEvent = workerEvent;
    }

    public static VisualizationEvent sort(SortEvent event) {
        return new VisualizationEvent(event, null);
    }

    public static VisualizationEvent worker(WorkerEvent event) {
        return new VisualizationEvent(null, event);
    }

    public boolean isSortEvent() {
        return sortEvent != null;
    }

    public SortEvent getSortEvent() {
        return sortEvent;
    }

    public WorkerEvent getWorkerEvent() {
        return workerEvent;
    }
}
