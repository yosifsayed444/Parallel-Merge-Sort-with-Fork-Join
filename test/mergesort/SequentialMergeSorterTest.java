package mergesort;

import java.util.Arrays;
import java.util.Random;

public class SequentialMergeSorterTest {

    public static void main(String[] args) {

        SequentialMergeSorter sorter = new SequentialMergeSorter();

        test(sorter, "Random", new int[] { 8, 3, 5, 2, 9, 1 });

        test(sorter, "Sorted", new int[] { 1, 2, 3, 4, 5 });

        test(sorter, "Reverse", new int[] { 5, 4, 3, 2, 1 });

        test(sorter, "Duplicates", new int[] { 4, 2, 4, 1, 2, 1 });

        test(sorter, "Empty", new int[] {});

        test(sorter, "Single Element", new int[] { 10 });

        sorter.sort((int[]) null);
        System.out.println("[PASS] Null Array");

        int[] largeArray = new int[100000];
        Random random = new Random();

        for (int i = 0; i < largeArray.length; i++) {
            largeArray[i] = random.nextInt(100000);
        }

        test(sorter, "Large Array", largeArray);

        Student[] students = {
                new Student("Youssef", 85),
                new Student("Ahmed", 70),
                new Student("Mariam", 95),
                new Student("Omar", 80)
        };

        sorter.sort(students,
                (s1, s2) -> Double.compare(s1.gpa, s2.gpa));

        System.out.println("\nStudents Sorted by GPA:");

        for (Student student : students) {
            System.out.println(student);
        }
    }

    // Compare our result with Arrays.sort()
    private static void test(SequentialMergeSorter sorter, String name, int[] data) {
        int[] expected = data.clone();

        Arrays.sort(expected);
        sorter.sort(data);

        if (Arrays.equals(data, expected)) {
            System.out.println("[PASS] " + name);
        } else {
            System.out.println("[FAIL] " + name);
        }
    }

    static class Student {

        String name;
        double gpa;

        Student(String name, double gpa) {
            this.name = name;
            this.gpa = gpa;
        }

        @Override
        public String toString() {
            return name + " - " + gpa;
        }
    }
}
