package data;

import model.Student;
import model.Outcome;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class CSVReader {
    public static ArrayList<Student> readStudents(String filePath) {
        Path path = Path.of(filePath).toAbsolutePath().normalize();
        ArrayList<Student> students = new ArrayList<>();
        try (var reader = Files.newBufferedReader(path)) {
            String header = reader.readLine();
            if (header == null || header.split(";", -1).length != 37 ||
                    !header.endsWith(";Target")) {
                throw new IOException("Expected a 37-column header ending in Target.");
            }
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;
                try {
                    students.add(parseStudent(line));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
            if (students.isEmpty()) {
                throw new IOException("No student records found.");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + path + " (" + e.getMessage() + ")", e);
        }
        return students;
    }

    private static double finiteNumber(String text) {
        double value = Double.parseDouble(text);
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Expected a finite number.");
        }
        return value;
    }

    private static Student parseStudent(String line) {
        String[] data = line.split(";", -1);
        if (data.length != 37) {
            throw new IllegalArgumentException("Expected 37 columns, found " + data.length);
        }
        return new Student(
                Integer.parseInt(data[0].trim()),
                Integer.parseInt(data[1].trim()),
                Integer.parseInt(data[2].trim()),
                Integer.parseInt(data[3].trim()),
                Integer.parseInt(data[4].trim()),

                Integer.parseInt(data[5].trim()),
                finiteNumber(data[6].trim()),

                Integer.parseInt(data[7].trim()),
                Integer.parseInt(data[8].trim()),
                Integer.parseInt(data[9].trim()),
                Integer.parseInt(data[10].trim()),
                Integer.parseInt(data[11].trim()),

                finiteNumber(data[12].trim()),

                Integer.parseInt(data[13].trim()),
                Integer.parseInt(data[14].trim()),
                Integer.parseInt(data[15].trim()),
                Integer.parseInt(data[16].trim()),
                Integer.parseInt(data[17].trim()),
                Integer.parseInt(data[18].trim()),
                Integer.parseInt(data[19].trim()),

                Integer.parseInt(data[20].trim()),

                Integer.parseInt(data[21].trim()),
                Integer.parseInt(data[22].trim()),
                Integer.parseInt(data[23].trim()),
                Integer.parseInt(data[24].trim()),
                finiteNumber(data[25].trim()),
                Integer.parseInt(data[26].trim()),

                Integer.parseInt(data[27].trim()),
                Integer.parseInt(data[28].trim()),
                Integer.parseInt(data[29].trim()),
                Integer.parseInt(data[30].trim()),
                finiteNumber(data[31].trim()),
                Integer.parseInt(data[32].trim()),

                finiteNumber(data[33].trim()),
                finiteNumber(data[34].trim()),
                finiteNumber(data[35].trim()),

                Outcome.fromLabel(data[36].trim()).label);
    }
}
