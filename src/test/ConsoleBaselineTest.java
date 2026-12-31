package test;

import java.nio.file.Path;
import java.util.List;

public class ConsoleBaselineTest {
    public static void main(String[] args) throws Exception {
        // Launch Main as a user would, including its real CSV and console output.
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "-Duser.language=en", "-Duser.country=US",
                "-cp", System.getProperty("java.class.path"), "Main")
                .redirectErrorStream(true).start();
        List<String> lines;
        try (var reader = process.inputReader()) {
            lines = reader.lines().map(line -> line.trim().replaceAll("\\s+", " ")).toList();
        }
        if (process.waitFor() != 0) {
            throw new AssertionError(String.join(System.lineSeparator(), lines));
        }
        for (String expected : List.of("Total Students: 4424", "Epoch 500 | Loss: 0.641805",
                "Testing Accuracy: 73.22%", "Dropout 208 12 64", "Enrolled 41 35 83",
                "Graduate 23 14 405", "Macro F1-Score : 62.71%")) {
            if (!lines.contains(expected)) {
                throw new AssertionError("Missing baseline output: " + expected);
            }
        }
        System.out.println("Console baseline passed");
    }
}
