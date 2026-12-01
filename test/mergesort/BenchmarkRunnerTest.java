package mergesort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;

import org.junit.jupiter.api.Test;

public class BenchmarkRunnerTest {
    @Test
    public void testRunGeneratesExpectedResults() {

        BenchmarkRunner runner = new BenchmarkRunner();

        int[] inputSizes = { 20 };
        int threshold = 10;

        List<BenchmarkResult> results = runner.run(inputSizes, threshold);

        assertEquals(4, results.size());
        assertEquals("Random", results.get(0).getDistribution());
        assertEquals("Sorted", results.get(1).getDistribution());
        assertEquals("Reverse", results.get(2).getDistribution());
        assertEquals("Duplicate-heavy", results.get(3).getDistribution());

        for (BenchmarkResult result : results) {
            assertEquals(20, result.getInputSize());
            assertEquals(threshold, result.getThreshold());

            assertTrue(result.getSequentialNanos() >= 0);
            assertTrue(result.getParallelNanos() >= 0);
            assertTrue(result.getArraysSortNanos() >= 0);
            assertTrue(result.getArraysParallelSortNanos() >= 0);
        }
    }

    @Test
    public void testExportCsv() throws IOException {

        BenchmarkRunner runner = new BenchmarkRunner();

        List<BenchmarkResult> results = runner.run(
                new int[] { 20 }, 10);

        Path file = Files.createTempFile("benchmark-test", ".csv");

        runner.exportCsv(results, file.toString());

        List<String> lines = Files.readAllLines(file);

        assertEquals(5, lines.size());

        assertTrue(lines.get(0).contains("Input Size,Distribution,Threshold"));
        assertTrue(lines.get(1).startsWith("20,Random,10"));

        Files.deleteIfExists(file);
    }
}
