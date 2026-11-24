package mergesort.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Separate Swing component for visualizing Merge Sort split and merge stages.
 */
public class Visualizer extends JPanel {

    public Visualizer() {
        // TODO: Initialize the split/merge visualization area.
    }

    public void showSplit(int left, int middle, int right, int[] values) {
        // TODO: Display a split stage.
    }

    public void showMerge(int left, int middle, int right, int[] values) {
        // TODO: Display a merge stage.
    }

    public void clearVisualization() {
        // TODO: Clear the current visualization.
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        // TODO: Draw the current array state and highlighted range.
    }
}
