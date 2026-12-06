package mergesort.gui;

public class SortEventQueue {

    private final VisualizationEventQueue eventQueue;

    public SortEventQueue() {
        this(new VisualizationEventQueue());
    }

    public SortEventQueue(VisualizationEventQueue eventQueue) {
        this.eventQueue = eventQueue;
    }

    public void record(SortEvent event) {
        if (event != null) {
            eventQueue.record(VisualizationEvent.sort(event));
        }
    }

    public VisualizationEventQueue getEventQueue() {
        return eventQueue;
    }
}
