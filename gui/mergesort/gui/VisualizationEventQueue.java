package mergesort.gui;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class VisualizationEventQueue {

    private final BlockingQueue<VisualizationEvent> events = new LinkedBlockingQueue<>();

    public void record(VisualizationEvent event) {
        if (event != null) {
            events.offer(event);
        }
    }

    public VisualizationEvent poll() {
        return events.poll();
    }

    public boolean isEmpty() {
        return events.isEmpty();
    }

    public void clear() {
        events.clear();
    }
}
