package test;

import console.PredictionConsole;
import data.CSVReader;
import model.Semester1Input;
import preprocessing.DataSplitter;
import report.PredictionReport;
import service.FittedPipeline;
import service.TrainingPipeline;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

public class PredictionConsoleTest {
    private static String session(FittedPipeline pipeline, String responses) {
        var bytes = new ByteArrayOutputStream();
        try (var input = new Scanner(responses); var out = new PrintStream(bytes)) {
            new PredictionConsole(input, out).run(pipeline);
        }
        return bytes.toString();
    }

    public static void main(String[] args) {
        var split = new DataSplitter(CSVReader.readStudents("data/students.csv"), 0.8, 42);
        var pipeline = TrainingPipeline.train(split.getTrainingData());
        String valid = "1\n9119\n1\n142.5\n151\n0\n1\n0\n20\n6\n2\n8\n5\n13.5\n1\n";
        String corrected = "\n1\n999999\n9119\n2\n1\nNaN\n142.5\n151\n0\n1\n0\n20\n6\n2\n8\n7\n5\n13.5\n1\n";
        String result = session(pipeline, corrected + "y\n" + valid + "n\n");
        var expected = new ByteArrayOutputStream();
        var student = new Semester1Input(1, 9119, 1, 142.5, 151, 0, 1, 0, 20, 2, 6, 8, 5, 13.5, 1);
        PredictionReport.printNew(pipeline.predict(student), new PrintStream(expected));
        String report = expected.toString();
        if (!result.contains("Unknown course") || !result.contains("Enter a grade") ||
                result.indexOf(report) < 0 || result.indexOf(report) == result.lastIndexOf(report) ||
                result.contains("Actual:") || result.contains("Correct")) {
            throw new AssertionError(result);
        }
        for (String partial : new String[]{"", "1\n9119\n", "1\nq\n"}) {
            String stopped = session(pipeline, partial);
            if (!stopped.contains("session ended") || stopped.contains("Predicted outcome")) {
                throw new AssertionError(stopped);
            }
        }
    }
}
