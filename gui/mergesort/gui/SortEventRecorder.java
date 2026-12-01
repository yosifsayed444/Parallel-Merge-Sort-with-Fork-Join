
package mergesort.gui;

import java.util.ArrayList;
import java.util.List;

public class SortEventRecorder {

    private final List<SortEvent> events = new ArrayList<>();

    public synchronized void record(SortEvent event) {
        events.add(event);
    }

    public synchronized List<SortEvent> getEvents() {
        return new ArrayList<>(events);
    }

    public synchronized void clear() {
        events.clear();
    }
}
