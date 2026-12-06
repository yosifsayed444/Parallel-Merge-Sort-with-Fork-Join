package mergesort.gui;

public class WorkerEvent {

    public static final String TASK_STARTED = "TASK_STARTED";
    public static final String SPLITTING = "SPLITTING";
    public static final String SEQUENTIAL_SORTING = "SEQUENTIAL_SORTING";
    public static final String MERGING = "MERGING";
    public static final String TASK_COMPLETED = "TASK_COMPLETED";

    private final String threadName;
    private final String type;
    private final int left;
    private final int middle;
    private final int right;

    private WorkerEvent(
            String type, int left, int middle, int right) {

        this.threadName = Thread.currentThread().getName();
        this.type = type;
        this.left = left;
        this.middle = middle;
        this.right = right;
    }

    public static WorkerEvent taskStarted(int left, int right) {
        return new WorkerEvent(TASK_STARTED, left, -1, right);
    }

    public static WorkerEvent splitting(
            int left, int middle, int right) {

        return new WorkerEvent(SPLITTING, left, middle, right);
    }

    public static WorkerEvent sequentialSorting(int left, int right) {
        return new WorkerEvent(SEQUENTIAL_SORTING, left, -1, right);
    }

    public static WorkerEvent merging(
            int left, int middle, int right) {

        return new WorkerEvent(MERGING, left, middle, right);
    }

    public static WorkerEvent taskCompleted(int left, int right) {
        return new WorkerEvent(TASK_COMPLETED, left, -1, right);
    }

    public String getThreadName() {
        return threadName;
    }

    public String getType() {
        return type;
    }

    public int getLeft() {
        return left;
    }

    public int getMiddle() {
        return middle;
    }

    public int getRight() {
        return right;
    }
}
