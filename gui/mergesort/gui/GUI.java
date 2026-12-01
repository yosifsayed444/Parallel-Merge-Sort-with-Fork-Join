package mergesort.gui;

import javax.swing.*;

import mergesort.ParallelMergeSorter;
import mergesort.SequentialMergeSorter;
import mergesort.Sorter;
import mergesort.BenchmarkRunner;
import mergesort.BenchmarkResult;

import java.util.List;
import java.util.ArrayList;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Main Swing user interface for Parallel Merge Sort.
 */
public class GUI extends JFrame {

    private JTextField inputField;
    private JTextArea resultArea;
    private JComboBox<String> algorithmSelector;
    private JSpinner thresholdSpinner;
    private Visualizer visualizer;
    private JButton previousButton;
    private JButton nextButton;
    private JButton benchmarkButton;
    private JButton exportButton;
    private List<BenchmarkResult> benchmarkResults;

    public GUI() {
        setTitle("Merge Sort Visualizer");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initializeComponents();
    }

    private void initializeComponents() {
        JPanel controlPanel = new JPanel(new FlowLayout());

        JLabel inputLabel = new JLabel("Enter your array:");
        inputField = new JTextField(20);

        controlPanel.add(inputLabel);
        controlPanel.add(inputField);

        String[] algorithms = {
                "Sequential Merge Sort",
                "Parallel Merge Sort"
        };

        algorithmSelector = new JComboBox<>(algorithms);

        thresholdSpinner = new JSpinner(
                new SpinnerNumberModel(1024, 1, 1000000, 1));

        controlPanel.add(algorithmSelector);
        controlPanel.add(new JLabel("Threshold:"));
        controlPanel.add(thresholdSpinner);

        add(controlPanel, BorderLayout.NORTH);

        JButton sortButton = new JButton("Sort");
        benchmarkButton = new JButton("Benchmark");
        JButton visualizeButton = new JButton("Visualize");

        sortButton.addActionListener(e -> handleSortAction());
        benchmarkButton.addActionListener(e -> handleBenchmarkAction());
        visualizeButton.addActionListener(e -> handleVisualizeAction());

        controlPanel.add(sortButton);
        controlPanel.add(benchmarkButton);
        controlPanel.add(visualizeButton);
        exportButton = new JButton("Export CSV");
        exportButton.setEnabled(false);
        controlPanel.add(exportButton);
        exportButton.addActionListener(e -> handleExportAction());

        resultArea = new JTextArea(5, 30);
        resultArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(resultArea);

        add(scrollPane, BorderLayout.SOUTH);

        visualizer = new Visualizer();

        JPanel visualizationPanel = new JPanel(new BorderLayout());

        visualizationPanel.add(visualizer, BorderLayout.CENTER);

        JPanel navigationPanel = new JPanel(new FlowLayout());

        previousButton = new JButton("Previous Step");
        nextButton = new JButton("Next Step");

        previousButton.setEnabled(false);
        nextButton.setEnabled(false);

        previousButton.addActionListener(e -> {
            visualizer.previousStep();
            updateNavigationButtons();
        });

        nextButton.addActionListener(e -> {
            visualizer.nextStep();
            updateNavigationButtons();
        });

        navigationPanel.add(previousButton);
        navigationPanel.add(nextButton);

        visualizationPanel.add(navigationPanel, BorderLayout.SOUTH);

        add(visualizationPanel, BorderLayout.CENTER);

    }

    private void updateNavigationButtons() {
        previousButton.setEnabled(visualizer.canGoPrevious());
        nextButton.setEnabled(visualizer.canGoNext());
    }

    private void handleSortAction() {

        try {
            int[] numbers = parseInput(inputField.getText());

            String selectedAlgorithm = (String) algorithmSelector.getSelectedItem();

            long startTime = System.nanoTime();

            if (selectedAlgorithm.equals("Sequential Merge Sort")) {

                Sorter sorter = new SequentialMergeSorter();
                sorter.sort(numbers);

            } else {

                int threshold = (int) thresholdSpinner.getValue();

                try (ParallelMergeSorter sorter = new ParallelMergeSorter(threshold)) {

                    sorter.sort(numbers);
                }
            }

            long endTime = System.nanoTime();

            long elapsedNanos = endTime - startTime;

            displayResult(numbers, elapsedNanos);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleBenchmarkAction() {

        try {
            int[] customInput = null;

            if (!inputField.getText().trim().isEmpty()) {
                customInput = parseInput(inputField.getText());
            }

            final int[] userInput = customInput;

            int[] inputSizes = {
                    100, 1000, 10000, 100000, 1000000
            };

            int threshold = (int) thresholdSpinner.getValue();

            benchmarkButton.setEnabled(false);
            benchmarkResults = null;
            exportButton.setEnabled(false);
            resultArea.setText("Benchmark is running...\nPlease wait.\n");

            SwingWorker<List<BenchmarkResult>, Void> worker = new SwingWorker<>() {

                @Override
                protected List<BenchmarkResult> doInBackground() {

                    BenchmarkRunner runner = new BenchmarkRunner();

                    List<BenchmarkResult> results = new ArrayList<>(runner.run(inputSizes, threshold));

                    if (userInput != null) {
                        results.add(runner.benchmarkInput(
                                userInput, "User Input", threshold));
                    }

                    return results;
                }

                @Override
                protected void done() {

                    benchmarkButton.setEnabled(true);

                    try {
                        benchmarkResults = get();
                        exportButton.setEnabled(true);

                        resultArea.setText("Benchmark completed!\n\n");

                        for (BenchmarkResult result : benchmarkResults) {

                            resultArea.append(
                                    "Input Size: " + result.getInputSize() + "\n"
                                            + "Distribution: " + result.getDistribution() + "\n"
                                            + "Threshold: " + result.getThreshold() + "\n"
                                            + "Sequential: " + result.getSequentialNanos() + " ns\n"
                                            + "Parallel: " + result.getParallelNanos() + " ns\n"
                                            + "Arrays.sort(): " + result.getArraysSortNanos() + " ns\n"
                                            + "Arrays.parallelSort(): " + result.getArraysParallelSortNanos() + " ns\n"
                                            + "Speedup: " + String.format("%.2fx", result.getSpeedup())
                                            + "\n----------------------------------------\n");
                        }

                    } catch (Exception e) {

                        resultArea.setText("Benchmark failed: " + e.getMessage());

                        JOptionPane.showMessageDialog(
                                GUI.this,
                                "An error occurred while running the benchmark.",
                                "Benchmark Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            };

            worker.execute();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleExportAction() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Benchmark Results");
        fileChooser.setSelectedFile(new java.io.File("benchmark-results.csv"));

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File selectedFile = fileChooser.getSelectedFile();

        BenchmarkRunner runner = new BenchmarkRunner();

        try {
            runner.exportCsv(benchmarkResults, selectedFile.getAbsolutePath());

            JOptionPane.showMessageDialog(
                    this,
                    "Benchmark results exported successfully!",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error exporting CSV: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleVisualizeAction() {

        try {

            int[] numbers = parseInput(inputField.getText());

            SortEventRecorder recorder = new SortEventRecorder();

            String selectedAlgorithm = (String) algorithmSelector.getSelectedItem();

            if (selectedAlgorithm.equals("Sequential Merge Sort")) {

                SequentialMergeSorter sorter = new SequentialMergeSorter(recorder);

                sorter.sort(numbers);

            } else {

                int threshold = (int) thresholdSpinner.getValue();

                try (ParallelMergeSorter sorter = new ParallelMergeSorter(threshold, recorder)) {

                    sorter.sort(numbers);
                }
            }

            visualizer.setEvents(recorder.getEvents());

            boolean hasEvents = !recorder.getEvents().isEmpty();

            previousButton.setEnabled(false);
            nextButton.setEnabled(hasEvents);

            resultArea.setText(
                    "Sorted Array: " + java.util.Arrays.toString(numbers));

            if (!hasEvents) {
                resultArea.append("\nNo split or merge operations were needed.");
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int[] parseInput(String input) {

        if (input.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter some numbers.");
        }

        String[] parts = input.split(",");

        int[] numbers = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {

            if (parts[i].trim().isEmpty()) {
                throw new IllegalArgumentException("Empty values are not allowed.");
            }

            try {
                numbers[i] = Integer.parseInt(parts[i].trim());

            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Invalid input. Please enter integers separated by commas.");
            }
        }

        return numbers;
    }

    private void displayResult(int[] sortedData, long elapsedNanos) {

        resultArea.setText("");

        resultArea.append("Sorted Array: "
                + java.util.Arrays.toString(sortedData));

        resultArea.append("\nExecution Time: "
                + elapsedNanos + " ns");
    }

}
