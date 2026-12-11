package mergesort;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ParallelMergeSorterTest {

    private static final int THRESHOLD = 4096;

    @Test
    void matchesSequentialAndArraysSort() {
        SequentialMergeSorter sequential = new SequentialMergeSorter();

        try (ParallelMergeSorter parallel = new ParallelMergeSorter(THRESHOLD)) {
            int[][] samples = {
                    { 8, 3, 5, 2, 9, 1 },
                    { 1, 2, 3, 4, 5 },
                    { 5, 4, 3, 2, 1 },
                    { -10, 0, 25, -3, 7, 7, 1 }
            };

            for (int[] original : samples) {
                int[] expected = original.clone();
                int[] seqActual = original.clone();
                int[] parActual = original.clone();

                Arrays.sort(expected);
                sequential.sort(seqActual);
                parallel.sort(parActual);

                assertArrayEquals(expected, seqActual);
                assertArrayEquals(expected, parActual);
            }
        }
    }

    @Test
    void handlesEmptyAndSingleElementArrays() {
        try (ParallelMergeSorter parallel = new ParallelMergeSorter(THRESHOLD)) {
            int[] empty = {};
            parallel.sort(empty);
            assertArrayEquals(new int[]{}, empty);

            int[] single = { 42 };
            parallel.sort(single);
            assertArrayEquals(new int[]{ 42 }, single);

            assertDoesNotThrow(() -> parallel.sort((int[]) null));

            String[] emptyStrings = {};
            parallel.sort(emptyStrings, Comparator.naturalOrder());
            assertArrayEquals(new String[]{}, emptyStrings);

            String[] singleString = { "only" };
            parallel.sort(singleString, Comparator.naturalOrder());
            assertArrayEquals(new String[]{ "only" }, singleString);
        }
    }

    @Test
    void handlesLargeArraysAndDuplicates() {
        SequentialMergeSorter sequential = new SequentialMergeSorter();

        try (ParallelMergeSorter parallel = new ParallelMergeSorter(THRESHOLD)) {
            int[] duplicates = new int[50_000];
            Random random = new Random(42);
            for (int i = 0; i < duplicates.length; i++) {
                duplicates[i] = random.nextInt(10);
            }

            int[] expectedDup = duplicates.clone();
            int[] seqDup = duplicates.clone();
            int[] parDup = duplicates.clone();

            Arrays.sort(expectedDup);
            sequential.sort(seqDup);
            parallel.sort(parDup);

            assertArrayEquals(expectedDup, seqDup);
            assertArrayEquals(expectedDup, parDup);

            int[] large = new int[200_000];
            for (int i = 0; i < large.length; i++) {
                large[i] = random.nextInt(1_000_000);
            }

            int[] expectedLarge = large.clone();
            int[] parLarge = large.clone();

            Arrays.sort(expectedLarge);
            parallel.sort(parLarge);

            assertArrayEquals(expectedLarge, parLarge);

            Student[] students = {
                    new Student("Youssef", 85.0),
                    new Student("Ahmed", 70.0),
                    new Student("Mariam", 95.0),
                    new Student("Omar", 80.0),
                    new Student("Sara", 85.0)
            };

            Student[] expectedStudents = students.clone();
            Arrays.sort(expectedStudents, Comparator.comparingDouble(s -> s.gpa));
            parallel.sort(students, Comparator.comparingDouble(s -> s.gpa));

            assertArrayEquals(expectedStudents, students);

            System.out.println("\nStudents Sorted by GPA (Parallel):");
            for (Student student : students) {
                System.out.println(student.name() + " - " + student.gpa());
            }
        }
    }

    private record Student(String name, double gpa) {}
    
    @Test
    void rejectsInvalidThreshold() {
         assertThrows(
                IllegalArgumentException.class,
                () -> new ParallelMergeSorter(0)
    );

    assertThrows(
            IllegalArgumentException.class,
            () -> new ParallelMergeSorter(-1)
     );
    }
    @Test
    void worksWithDifferentThresholds() {
        int[] original = new Random(42)
                .ints(20000, -10000, 10001)
                .toArray();
        int[] expected = original.clone();
        Arrays.sort(expected);
        int[] thresholds = {1, 100, 4096};

        for (int threshold : thresholds) {
            int[] actual = original.clone();

            try (ParallelMergeSorter sorter =
                        new ParallelMergeSorter(threshold)) {
                sorter.sort(actual);
            }
            assertArrayEquals(expected, actual);
        }
    }
}
