package mergesort;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class ComparatorSortTest {

    private static final int THRESHOLD = 4096;

    @Test
    void sortsCustomObjectsUsingComparator() {
        Student[] students = {
                new Student("Youssef", 85.0),
                new Student("Ahmed", 70.0),
                new Student("Mariam", 95.0),
                new Student("Omar", 80.0),
                new Student("Sara", 85.0),
                new Student("Menna", 99.0)
        };

        Comparator<Student> byGpaAsc = Comparator.comparingDouble(Student::gpa);
        Student[] expectedAsc = students.clone();
        Student[] actualAsc = students.clone();

        Arrays.sort(expectedAsc, byGpaAsc);
        try (ParallelMergeSorter sorter = new ParallelMergeSorter(THRESHOLD)) {
            sorter.sort(actualAsc, byGpaAsc);
        }
        assertArrayEquals(expectedAsc, actualAsc);

        System.out.println("Sorted by GPA (Ascending):");
        for (Student s : actualAsc) {
            System.out.println(s.name() + " - " + s.gpa());
        }

        Comparator<Student> byGpaDescThenName = Comparator
                .comparingDouble(Student::gpa).reversed()
                .thenComparing(Student::name);

        Student[] expectedDesc = students.clone();
        Student[] actualDesc = students.clone();

        Arrays.sort(expectedDesc, byGpaDescThenName);
        try (ParallelMergeSorter sorter = new ParallelMergeSorter(THRESHOLD)) {
            sorter.sort(actualDesc, byGpaDescThenName);
        }
        assertArrayEquals(expectedDesc, actualDesc);

        System.out.println("\nSorted by GPA (Descending), then Name:");
        for (Student s : actualDesc) {
            System.out.println(s.name() + " - " + s.gpa());
        }
        
        int largeCount = 20_000;
        Random random = new Random(123);
        Student[] largeStudents = new Student[largeCount];
        for (int i = 0; i < largeCount; i++) {
            double gpa = Math.round((50.0 + random.nextDouble() * 50.0) * 10.0) / 10.0;
            largeStudents[i] = new Student("Student_" + i, gpa);
        }

        Student[] expectedLarge = largeStudents.clone();
        Student[] actualLarge = largeStudents.clone();

        Arrays.sort(expectedLarge, byGpaAsc);
        try (ParallelMergeSorter sorter = new ParallelMergeSorter(THRESHOLD)) {
            sorter.sort(actualLarge, byGpaAsc);
        }
        assertArrayEquals(expectedLarge, actualLarge);
    }

    private record Student(String name, double gpa) {}

    @Test
    void preservesStabilityForEqualKeys() {

        Student[] students = {
                new Student("First", 85.0),
                new Student("Second", 70.0),
                new Student("Third", 85.0),
                new Student("Fourth", 90.0),
                new Student("Fifth", 85.0)
        };

        Comparator<Student> byGpa =
                Comparator.comparingDouble(Student::gpa);

        try (ParallelMergeSorter sorter =
                    new ParallelMergeSorter(THRESHOLD)) {
            sorter.sort(students, byGpa);
        }

        assertEquals("First", students[1].name());
        assertEquals("Third", students[2].name());
        assertEquals("Fifth", students[3].name());
    }
}