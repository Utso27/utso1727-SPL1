import console.PredictionConsole;
import java.util.Scanner;
import data.CSVReader;
import model.Student;
import preprocessing.DataSplitter;
import preprocessing.FeatureSelector;
import report.EvaluationReport;
import report.PredictionReport;
import report.StatisticsReport;
import service.FittedPipeline;
import service.TrainingPipeline;

import java.io.UncheckedIOException;
import java.util.ArrayList;

public class Main {
    private static final double TRAINING_RATIO = 0.80;
    private static final long SEED = 42;

    public static void main(String[] args) {
        boolean predict = args.length > 0 && args[0].equals("--predict");
        int pathIndex = predict ? 1 : 0;
        if (args.length > pathIndex + 1) {
            System.err.println("Usage: Main [--predict] [csv-path]");
            System.exit(1);
        }
        String filePath = args.length > pathIndex ? args[pathIndex] : "data/students.csv";
        try {
            run(CSVReader.readStudents(filePath), predict);
        } catch (UncheckedIOException | IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void run(ArrayList<Student> students, boolean predict) {
        DataSplitter splitter = new DataSplitter(students, TRAINING_RATIO, SEED);
        ArrayList<Student> training = splitter.getTrainingData();
        if (predict) {
            FittedPipeline fitted = TrainingPipeline.train(training);
            new PredictionConsole(new Scanner(System.in), System.out).run(fitted);
            return;
        }

        ArrayList<Student> testing = splitter.getTestingData();
        StatisticsReport.print(students, training, testing);

        FittedPipeline pipeline = TrainingPipeline.train(training);
        System.out.printf("Selected features: %d | Encoded features: %d%n",
                FeatureSelector.FEATURE_COUNT, pipeline.featureCount());
        EvaluationReport.print(pipeline.evaluate(testing));
        PredictionReport.printSamples(pipeline, testing);
    }
}
