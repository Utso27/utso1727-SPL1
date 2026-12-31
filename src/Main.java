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
        String filePath = args.length == 0 ? "data/students.csv" : args[0];
        try {
            run(CSVReader.readStudents(filePath));
        } catch (UncheckedIOException | IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void run(ArrayList<Student> students) {
        DataSplitter splitter = new DataSplitter(students, TRAINING_RATIO, SEED);
        ArrayList<Student> training = splitter.getTrainingData();
        ArrayList<Student> testing = splitter.getTestingData();
        StatisticsReport.print(students, training, testing);

        FittedPipeline pipeline = TrainingPipeline.train(training);
        System.out.printf("Selected features: %d | Encoded features: %d%n",
                FeatureSelector.FEATURE_COUNT, pipeline.featureCount());
        EvaluationReport.print(pipeline.evaluate(testing));
        PredictionReport.printSamples(pipeline, testing);
    }
}
