package mergesort.gui;

import javax.swing.*;
import java.awt.*;

/**
 * Main Swing user interface for Parallel Merge Sort.
 */
public class GUI extends JFrame {

    private JTextField inputField;
    private JTextArea resultArea;
    private JComboBox<String> algorithmSelector;
    private JSpinner thresholdSpinner;
    private Visualizer visualizer;

    public GUI() {
        // TODO: Configure the main application window.
    }

    private void initializeComponents() {
        // TODO: Create input controls, algorithm selector, threshold control,
        //       sort/benchmark/visualize buttons, result area, and visualizer.
    }

    private void handleSortAction() {
        // TODO: Read input, invoke the selected sorter, and display result and timing.
    }

    private void handleBenchmarkAction() {
        // TODO: Run benchmark and display sequential/parallel comparison and speedup.
    }

    private void handleVisualizeAction() {
        // TODO: Start visualization of split and merge stages.
    }

    private int[] parseInput(String input) {
        // TODO: Convert the user input into an integer array.
        return null;
    }

    private void displayResult(int[] sortedData, long elapsedNanos) {
        // TODO: Display sorted data and elapsed time.
    }

    public static void main(String[] args) {
        // TODO: Launch GUI on Swing's event-dispatch thread.
    }
}
