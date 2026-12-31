package test;

import data.CSVReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CSVReaderTest {
    private static void expectFailure(Path path, String reason) {
        try {
            CSVReader.readStudents(path.toString());
            throw new AssertionError("Accepted invalid dataset: " + reason);
        } catch (UncheckedIOException e) {
            if (!e.getMessage().contains(path.toString()) || !e.getMessage().contains(reason)) {
                throw new AssertionError(e);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("students", ".csv");
        try {
            expectFailure(file, "header");
            String header = "field;".repeat(36) + "Target\n";
            String row = "1;".repeat(36) + "Graduate\n";
            Files.writeString(file, header);
            expectFailure(file, "No student");
            Files.writeString(file, header + row + "1;2\n");
            expectFailure(file, "Line 3");
            Files.writeString(file, header + "1;".repeat(6) + "NaN;" + "1;".repeat(29) + "Graduate");
            expectFailure(file, "finite");
            Files.writeString(file, header + row.replace("Graduate", "Other"));
            expectFailure(file, "Unknown target");
            Files.writeString(file, header + "\n" + row);
            if (CSVReader.readStudents(file.toString()).size() != 1) {
                throw new AssertionError("Valid row lost");
            }
        } finally {
            Files.deleteIfExists(file);
        }
        expectFailure(file, "Cannot load");
        System.out.println("CSV validation passed");
    }
}
