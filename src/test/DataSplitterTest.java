package test;

import data.CSVReader;
import model.Student;
import preprocessing.DataSplitter;
import java.util.ArrayList;

public class DataSplitterTest {
    private static void reject(ArrayList<Student> students, double ratio, String reason) {
        try {
            new DataSplitter(students, ratio, 42);
            throw new AssertionError("Invalid split accepted");
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().contains(reason)) throw new AssertionError(e);
        }
    }

    public static void main(String[] args) {
        var students = CSVReader.readStudents("data/students.csv");
        reject(students, Double.NaN, "between");
        reject(students, 1.0, "between");
        var oneStudent = new ArrayList<>(students.subList(0, 1));
        reject(oneStudent, 0.8, "both sets");
        reject(oneStudent, 0.2, "both sets");
        System.out.println("Invalid split checks passed");
    }
}
