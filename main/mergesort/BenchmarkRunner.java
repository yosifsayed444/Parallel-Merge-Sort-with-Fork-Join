package mergesort;

import java.util.List;
import java.util.Random;
import java.util.Arrays;
import java.util.function.ToLongFunction;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;

public class BenchmarkRunner {
    private static final int WARMUP_RUNS = 2;
    private static final int MEASUREMENT_RUNS = 5;

    public List<BenchmarkResult> run(int[] inputSizes, int threshold) {

        List<BenchmarkResult> results = new ArrayList<>();

        for (int size : inputSizes) {

            results.add(benchmarkInput(
                    generateRandomInput(size), "Random", threshold));

            results.add(benchmarkInput(
                    generateSortedInput(size), "Sorted", threshold));

            results.add(benchmarkInput(
                    generateReverseInput(size), "Reverse", threshold));

            results.add(benchmarkInput(
                    generateDuplicateHeavyInput(size), "Duplicate-heavy", threshold));
        }

        return results;
    }

    private int[] generateRandomInput(int size) {
        Random random = new Random(42L + size);

        int[] input = new int[size];

        for (int i = 0; i < size; i++) {
            input[i] = random.nextInt();
        }

        return input;
    }

    private int[] generateSortedInput(int size) {
        int[] input = new int[size];

        for (int i = 0; i < size; i++) {
            input[i] = i + 1;
        }

        return input;
    }

    private int[] generateReverseInput(int size) {
        int[] input = new int[size];

        for (int i = 0; i < size; i++) {
            input[i] = size - i;

        }

        return input;
    }

    private int[] generateDuplicateHeavyInput(int size) {
        Random random = new Random(42L + size);

        int[] input = new int[size];

        for (int i = 0; i < size; i++) {
            input[i] = random.nextInt(10);
        }

        return input;
    }

    private long measureSequential(int[] original) {
        int[] copy = original.clone();

        SequentialMergeSorter sorter = new SequentialMergeSorter();

        long start = System.nanoTime();

        sorter.sort(copy);

        long end = System.nanoTime();

        return end - start;
    }

    private long measureParallel(int[] original, int threshold) {
        int[] copy = original.clone();

        long start = System.nanoTime();

        try (ParallelMergeSorter sorter = new ParallelMergeSorter(threshold)) {
            sorter.sort(copy);
        }

        long end = System.nanoTime();

        return end - start;
    }

    private long measureArraysSort(int[] original) {
        int[] copy = original.clone();

        long start = System.nanoTime();

        Arrays.sort(copy);

        long end = System.nanoTime();

        return end - start;
    }

    private long measureArraysParallelSort(int[] original) {
        int[] copy = original.clone();

        long start = System.nanoTime();

        Arrays.parallelSort(copy);

        long end = System.nanoTime();

        return end - start;
    }

    private void warmUp(int[] original, int threshold) {

        for (int i = 0; i < WARMUP_RUNS; i++) {
            measureSequential(original);
            measureParallel(original, threshold);
            measureArraysSort(original);
            measureArraysParallelSort(original);
        }
    }

    private long measureMedian(int[] original, ToLongFunction<int[]> measurement) {
        long[] times = new long[MEASUREMENT_RUNS];

        for (int i = 0; i < MEASUREMENT_RUNS; i++) {
            times[i] = measurement.applyAsLong(original);
        }

        Arrays.sort(times);

        return times[MEASUREMENT_RUNS / 2];
    }

    public BenchmarkResult benchmarkInput(int[] input, String distribution, int threshold) {
        verifyCorrectness(input, threshold);

        warmUp(input, threshold);

        long sequentialTime = measureMedian(input, this::measureSequential);

        long parallelTime = measureMedian(input,
                array -> measureParallel(array, threshold));

        long arraysSortTime = measureMedian(input, this::measureArraysSort);

        long arraysParallelSortTime = measureMedian(input, this::measureArraysParallelSort);

        return new BenchmarkResult(
                input.length,
                distribution,
                threshold,
                sequentialTime,
                parallelTime,
                arraysSortTime,
                arraysParallelSortTime);
    }

    public void exportCsv(List<BenchmarkResult> results, String filePath)
            throws IOException {

        try (FileWriter writer = new FileWriter(filePath)) {

            writer.write("Input Size,Distribution,Threshold,"
                    + "Sequential (ns),Parallel (ns),"
                    + "Arrays.sort (ns),Arrays.parallelSort (ns),Speedup\n");

            for (BenchmarkResult result : results) {
                writer.write(
                        result.getInputSize() + ","
                                + result.getDistribution() + ","
                                + result.getThreshold() + ","
                                + result.getSequentialNanos() + ","
                                + result.getParallelNanos() + ","
                                + result.getArraysSortNanos() + ","
                                + result.getArraysParallelSortNanos() + ","
                                + result.getSpeedup() + "\n");
            }
        }
    }

    private void verifyCorrectness(int[] original, int threshold) {

        int[] expected = original.clone();
        Arrays.sort(expected);

        int[] sequential = original.clone();
        new SequentialMergeSorter().sort(sequential);

        int[] parallel = original.clone();
        try (ParallelMergeSorter sorter = new ParallelMergeSorter(threshold)) {
            sorter.sort(parallel);
        }

        int[] parallelSort = original.clone();
        Arrays.parallelSort(parallelSort);

        if (!Arrays.equals(expected, sequential)
                || !Arrays.equals(expected, parallel)
                || !Arrays.equals(expected, parallelSort)) {

            throw new IllegalStateException(
                    "A sorting algorithm produced an incorrect result.");
        }
    }
}