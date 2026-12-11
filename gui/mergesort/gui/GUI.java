package mergesort.gui;

import javax.swing.*;

import mergesort.ParallelMergeSorter;
import mergesort.SequentialMergeSorter;
import mergesort.Sorter;
import mergesort.BenchmarkRunner;
import mergesort.BenchmarkResult;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import java.util.concurrent.ExecutionException;

public class GUI extends JFrame {

    private JTextField inputField;
    private JTextArea resultArea;

    private JComboBox<String> algorithmSelector;
    private JSpinner thresholdSpinner;

    private Visualizer visualizer;

    private JPanel workerContainer;
    private JScrollPane workerScrollPane;

    private JButton sortButton;
    private JButton visualizeButton;
    private JButton benchmarkButton;
    private JButton exportButton;
    private JButton pauseButton;

    private JSlider speedSlider;

    private List<BenchmarkResult> benchmarkResults;

    private final Map<String, WorkerPanel> workerPanels = new LinkedHashMap<>();

    private SortEventQueue activeSortEventQueue;
    private WorkerEventQueue activeWorkerEventQueue;
    private VisualizationEventQueue activeVisualizationEventQueue;

    private Timer visualizationTimer;

    private boolean visualizationPaused;
    private boolean visualizationFinished;

    private long visualizationStartTime;
    private long visualizationElapsedNanos;

    private String visualizationError;

    public GUI() {

        setTitle("Merge Sort Visualizer");
        setSize(1200, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initializeComponents();
    }

    private void initializeComponents() {

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        inputField = new JTextField(20);

        controlPanel.add(new JLabel("Enter your array:"));
        controlPanel.add(inputField);

        String[] algorithms = {
                "Sequential Merge Sort",
                "Parallel Merge Sort"
        };

        algorithmSelector = new JComboBox<>(algorithms);

        thresholdSpinner = new JSpinner(
                new SpinnerNumberModel(1024, null, 1000000, 1));

        controlPanel.add(algorithmSelector);
        controlPanel.add(new JLabel("Threshold:"));
        controlPanel.add(thresholdSpinner);

        sortButton = new JButton("Sort");
        visualizeButton = new JButton("Visualize");
        benchmarkButton = new JButton("Benchmark");
        exportButton = new JButton("Export CSV");

        exportButton.setEnabled(false);

        sortButton.addActionListener(e -> handleSortAction());
        visualizeButton.addActionListener(e -> handleVisualizeAction());
        benchmarkButton.addActionListener(e -> handleBenchmarkAction());
        exportButton.addActionListener(e -> handleExportAction());

        controlPanel.add(sortButton);
        controlPanel.add(visualizeButton);
        controlPanel.add(benchmarkButton);
        controlPanel.add(exportButton);

        JPanel playbackPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        speedSlider = new JSlider(1, 100, 50);

        speedSlider.setPreferredSize(new Dimension(180, 40));
        speedSlider.setToolTipText("Controls visualization playback speed");

        pauseButton = new JButton("Pause");
        pauseButton.setEnabled(false);

        pauseButton.addActionListener(e -> toggleVisualizationPause());

        speedSlider.addChangeListener(e -> updateTimerDelay());

        playbackPanel.add(new JLabel("Display speed:"));
        playbackPanel.add(speedSlider);
        playbackPanel.add(pauseButton);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(controlPanel, BorderLayout.NORTH);
        topPanel.add(playbackPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        visualizer = new Visualizer();

        workerContainer = new JPanel();

        workerContainer.setLayout(
                new BoxLayout(workerContainer, BoxLayout.Y_AXIS));

        workerContainer.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        workerScrollPane = new JScrollPane(workerContainer);

        workerScrollPane.setPreferredSize(
                new Dimension(300, 400));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                visualizer,
                workerScrollPane);

        splitPane.setResizeWeight(0.75);

        add(splitPane, BorderLayout.CENTER);

        resultArea = new JTextArea(5, 30);
        resultArea.setEditable(false);

        JScrollPane resultScrollPane = new JScrollPane(resultArea);

        add(resultScrollPane, BorderLayout.SOUTH);
    }

    private void handleSortAction() {

        try {

            int[] numbers = parseInput(inputField.getText());

            String selectedAlgorithm = (String) algorithmSelector.getSelectedItem();

            int threshold = getValidatedThreshold();

            setBusy(true);

            resultArea.setText("Sorting...\n");

            SwingWorker<Void, Void> worker = new SwingWorker<>() {

                private long elapsedNanos;

                @Override
                protected Void doInBackground() {

                    long startTime = System.nanoTime();

                    if ("Sequential Merge Sort".equals(
                            selectedAlgorithm)) {

                        Sorter sorter = new SequentialMergeSorter();
                        sorter.sort(numbers);

                    } else {

                        try (ParallelMergeSorter sorter = new ParallelMergeSorter(threshold)) {

                            sorter.sort(numbers);
                        }
                    }

                    elapsedNanos = System.nanoTime() - startTime;

                    return null;
                }

                @Override
                protected void done() {

                    try {

                        get();

                        displayResult(numbers, elapsedNanos);

                    } catch (Exception e) {

                        resultArea.setText(
                                "Sorting failed: " + e.getMessage());
                    }

                    setBusy(false);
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

    private void handleVisualizeAction() {

        try {

            int[] numbers = parseInput(inputField.getText());

            String selectedAlgorithm = (String) algorithmSelector.getSelectedItem();

            int threshold = getValidatedThreshold();

            activeVisualizationEventQueue = new VisualizationEventQueue();

            activeSortEventQueue = new SortEventQueue(activeVisualizationEventQueue);

            activeWorkerEventQueue = new WorkerEventQueue(activeVisualizationEventQueue);
            visualizer.setInitialArray(numbers);

            workerPanels.clear();
            workerContainer.removeAll();

            if ("Sequential Merge Sort".equals(selectedAlgorithm)) {

                workerContainer.add(new JLabel(
                        "Worker panels are used by Parallel Merge Sort."));

            } else {

                workerContainer.add(new JLabel(
                        "Waiting for ForkJoin workers..."));
            }

            workerContainer.revalidate();
            workerContainer.repaint();

            visualizationPaused = false;
            visualizationFinished = false;
            visualizationError = null;

            visualizationElapsedNanos = 0;

            pauseButton.setText("Pause");
            pauseButton.setEnabled(true);

            setBusy(true);

            resultArea.setText(
                    "Visualization is running...\n");

            visualizationStartTime = System.nanoTime();

            if (visualizationTimer != null) {
                visualizationTimer.stop();
            }

            visualizationTimer = new Timer(
                    16,
                    e -> processVisualizationEvents(numbers));

            updateTimerDelay();
            visualizationTimer.start();

            SwingWorker<Void, Void> worker = new SwingWorker<>() {

                @Override
                protected Void doInBackground() {

                    if ("Sequential Merge Sort".equals(
                            selectedAlgorithm)) {

                        SequentialMergeSorter sorter = new SequentialMergeSorter(
                                activeSortEventQueue);

                        sorter.sort(numbers);

                    } else {

                        try (ParallelMergeSorter sorter = new ParallelMergeSorter(
                                threshold,
                                activeSortEventQueue,
                                activeWorkerEventQueue)) {

                            sorter.sort(numbers);
                        }
                    }

                    return null;
                }

                @Override
                protected void done() {

                    try {

                        get();

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        visualizationError = "Visualization was interrupted.";

                    } catch (ExecutionException e) {

                        visualizationError = "Sorting failed: "
                                + e.getCause().getMessage();

                    } catch (Exception e) {

                        visualizationError = "Visualization failed: "
                                + e.getMessage();
                    }

                    visualizationElapsedNanos = System.nanoTime() - visualizationStartTime;

                    visualizationFinished = true;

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

    private void processVisualizationEvents(int[] numbers) {

        if (!visualizationPaused && !visualizer.isAnimating()) {

            VisualizationEvent event = activeVisualizationEventQueue.poll();

            if (event != null) {

                if (event.isSortEvent()) {

                    visualizer.showEvent(event.getSortEvent());

                } else {

                    updateWorkerPanel(event.getWorkerEvent());
                }
            }
        }

        if (visualizationFinished
                && activeVisualizationEventQueue.isEmpty()
                && !visualizer.isAnimating()) {

            completeVisualization(numbers);
        }
    }

    private void updateWorkerPanel(WorkerEvent event) {

        String threadName = event.getThreadName();

        WorkerPanel panel = workerPanels.get(threadName);

        if (panel == null) {

            panel = new WorkerPanel(threadName);

            workerPanels.put(threadName, panel);

            if (workerPanels.size() == 1) {
                workerContainer.removeAll();
            }

            workerContainer.add(panel);

            workerContainer.revalidate();
            workerContainer.repaint();
        }

        panel.updateActivity(event);
    }

    private void completeVisualization(int[] numbers) {

        for (WorkerPanel panel : workerPanels.values()) {
            panel.finishVisualization();
        }
        visualizationTimer.stop();

        pauseButton.setEnabled(false);
        pauseButton.setText("Pause");

        setBusy(false);

        if (visualizationError != null) {

            resultArea.setText(visualizationError);

        } else {

            displayResult(numbers, visualizationElapsedNanos);
        }
    }

    private void toggleVisualizationPause() {

        visualizationPaused = !visualizationPaused;

        visualizer.setAnimationPaused(visualizationPaused);

        pauseButton.setText(
                visualizationPaused ? "Resume" : "Pause");
    }

    private void updateTimerDelay() {

        if (visualizer == null) {
            return;
        }

        int duration = 800
                - (speedSlider.getValue() - 1) * 740 / 99;

        visualizer.setAnimationDuration(duration);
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

            int threshold = getValidatedThreshold();

            setBusy(true);

            benchmarkResults = null;
            exportButton.setEnabled(false);

            resultArea.setText(
                    "Benchmark is running...\nPlease wait.\n");

            SwingWorker<List<BenchmarkResult>, Void> worker = new SwingWorker<>() {

                @Override
                protected List<BenchmarkResult> doInBackground() {

                    BenchmarkRunner runner = new BenchmarkRunner();

                    List<BenchmarkResult> results = new ArrayList<>(
                            runner.run(inputSizes, threshold));

                    if (userInput != null) {

                        results.add(
                                runner.benchmarkInput(
                                        userInput,
                                        "User Input",
                                        threshold));
                    }

                    return results;
                }

                @Override
                protected void done() {

                    try {

                        benchmarkResults = get();

                        resultArea.setText(
                                "Benchmark completed!\n\n");

                        for (BenchmarkResult result : benchmarkResults) {

                            resultArea.append(
                                    "Input Size: "
                                            + result.getInputSize() + "\n"
                                            + "Distribution: "
                                            + result.getDistribution() + "\n"
                                            + "Threshold: "
                                            + result.getThreshold() + "\n"
                                            + "Sequential: "
                                            + result.getSequentialNanos()
                                            + " ns\n"
                                            + "Parallel: "
                                            + result.getParallelNanos()
                                            + " ns\n"
                                            + "Arrays.sort(): "
                                            + result.getArraysSortNanos()
                                            + " ns\n"
                                            + "Arrays.parallelSort(): "
                                            + result.getArraysParallelSortNanos()
                                            + " ns\n"
                                            + "Speedup: "
                                            + String.format(
                                                    "%.2fx",
                                                    result.getSpeedup())
                                            + "\n"
                                            + "----------------------------------------\n");
                        }

                        exportButton.setEnabled(true);

                    } catch (Exception e) {

                        resultArea.setText(
                                "Benchmark failed: " + e.getMessage());

                        JOptionPane.showMessageDialog(
                                GUI.this,
                                "An error occurred while running the benchmark.",
                                "Benchmark Error",
                                JOptionPane.ERROR_MESSAGE);
                    }

                    setBusy(false);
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

        if (benchmarkResults == null) {
            return;
        }

        JFileChooser fileChooser = new JFileChooser();

        fileChooser.setDialogTitle(
                "Save Benchmark Results");

        fileChooser.setSelectedFile(
                new java.io.File("benchmark-results.csv"));

        int result = fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        java.io.File selectedFile = fileChooser.getSelectedFile();

        BenchmarkRunner runner = new BenchmarkRunner();

        try {

            runner.exportCsv(
                    benchmarkResults,
                    selectedFile.getAbsolutePath());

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

    private void setBusy(boolean busy) {

        sortButton.setEnabled(!busy);
        visualizeButton.setEnabled(!busy);
        benchmarkButton.setEnabled(!busy);

        exportButton.setEnabled(
                !busy && benchmarkResults != null);
    }

    private int[] parseInput(String input) {

        if (input.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please enter some numbers.");
        }

        String[] parts = input.split(",");

        int[] numbers = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {

            if (parts[i].trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Empty values are not allowed.");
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

    private void displayResult(
            int[] sortedData,
            long elapsedNanos) {

        resultArea.setText("");

        resultArea.append(
                "Sorted Array: " + formatArray(sortedData));

        resultArea.append(
                "\nExecution Time: " + elapsedNanos + " ns");
    }

    private String formatArray(int[] array) {

        if (array.length <= 200) {
            return Arrays.toString(array);
        }

        int previewSize = 100;

        int[] firstElements = Arrays.copyOfRange(array, 0, previewSize);

        int[] lastElements = Arrays.copyOfRange(
                array,
                array.length - previewSize,
                array.length);

        return "Array contains " + array.length + " elements.\n"
                + "First 100: " + Arrays.toString(firstElements)
                + "\n...\n"
                + "Last 100: " + Arrays.toString(lastElements);
    }

    private int getValidatedThreshold() {
        try {
            thresholdSpinner.commitEdit();
        } catch (java.text.ParseException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid integer threshold.");
        }

        int threshold = (int) thresholdSpinner.getValue();

        if (threshold <= 0) {
            throw new IllegalArgumentException(
                    "Threshold must be greater than zero.");
        }

        return threshold;
    }
}
