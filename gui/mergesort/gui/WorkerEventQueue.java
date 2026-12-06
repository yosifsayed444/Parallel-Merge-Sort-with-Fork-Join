package mergesort.gui;

public class WorkerEventQueue {

    private final VisualizationEventQueue eventQueue;

    public WorkerEventQueue() {
        this(new VisualizationEventQueue());
    }

    public WorkerEventQueue(VisualizationEventQueue eventQueue) {
        this.eventQueue = eventQueue;
    }

    public void record(WorkerEvent event) {
        if (event != null) {
            eventQueue.record(VisualizationEvent.worker(event));
        }
    }

    public VisualizationEventQueue getEventQueue() {
        return eventQueue;
    }
}
