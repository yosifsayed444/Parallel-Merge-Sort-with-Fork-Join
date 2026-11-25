package mergesort;

import java.util.Arrays;

public class SequentialMergeSorterTest {

    public static void main(String[] args) {

        SequentialMergeSorter sorter = new SequentialMergeSorter();

        System.out.println("===== Integer Test =====");

        int[] numbers = { 8, 3, 5, 2, 9, 1 };

        System.out.println("Before: " + Arrays.toString(numbers));

        sorter.sort(numbers);

        System.out.println("After:  " + Arrays.toString(numbers));

        System.out.println("\n===== Student Test =====");

        Student[] students = {
                new Student("Youssef", 85),
                new Student("Ahmed", 70),
                new Student("Mariam", 95),
                new Student("Omar", 80)
        };

        System.out.println("Before:");

        for (Student student : students) {
            System.out.println(student);
        }

        sorter.sort(students, (s1, s2) -> Double.compare(s1.gpa, s2.gpa));

        System.out.println("\nAfter:");

        for (Student student : students) {
            System.out.println(student);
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
            return name + " - GPA: " + gpa;
        }
    }
}