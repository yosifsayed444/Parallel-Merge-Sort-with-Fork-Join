package mergesort.gui;

import java.util.Arrays;

public class SortEvent {

    public static final String SPLIT = "SPLIT";
    public static final String MERGE = "MERGE";

    private final String type;
    private final int left;
    private final int middle;
    private final int right;
    private final int[] mergedValues;

    private SortEvent(
            String type, int left, int middle, int right,
            int[] mergedValues) {

        this.type = type;
        this.left = left;
        this.middle = middle;
        this.right = right;
        this.mergedValues = mergedValues;
    }

    public static SortEvent split(int left, int middle, int right) {

        return new SortEvent(SPLIT, left, middle, right, null);
    }

    public static SortEvent merge(
            int left, int middle, int right, int[] sourceArray) {

        int[] mergedValues = Arrays.copyOfRange(sourceArray, left, right + 1);

        return new SortEvent(
                MERGE, left, middle, right, mergedValues);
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

    public int[] getMergedValues() {
        return mergedValues == null ? null : mergedValues.clone();
    }
}
