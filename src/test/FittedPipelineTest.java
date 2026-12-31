package test;

import data.CSVReader;
import ml.LogisticRegression;
import model.Outcome;
import model.Semester1Input;
import preprocessing.DataSplitter;
import service.TrainingPipeline;
import java.util.Arrays;

public class FittedPipelineTest {
    public static void main(String[] args) {
        var split = new DataSplitter(CSVReader.readStudents("data/students.csv"), 0.8, 42);
        var pipeline = TrainingPipeline.train(split.getTrainingData());
        var testing = split.getTestingData();
        int[][] expected = {{208, 12, 64}, {41, 35, 83}, {23, 14, 405}};
        if (pipeline.featureCount() != 31 || !Arrays.deepEquals(expected, pipeline.evaluate(testing))) {
            throw new AssertionError("Batch predictions changed");
        }

        int[][] individual = new int[3][3];
        for (var student : testing) {
            double[] probabilities = pipeline.probabilities(student);
            int actual = Outcome.fromLabel(student.getTarget()).code;
            int predicted = LogisticRegression.mostLikelyClass(probabilities);
            var result = pipeline.predict(Semester1Input.fromStudent(student));
            if (result.outcome().code != predicted) throw new AssertionError("Outcome mismatch");
            for (Outcome category : Outcome.values()) {
                if (result.probability(category) != probabilities[category.code]) {
                    throw new AssertionError("Probability mismatch for " + category);
                }
            }
            individual[actual][predicted]++;
        }
        if (!Arrays.deepEquals(expected, individual)) {
            throw new AssertionError("Single-student confusion matrix changed");
        }
        try {
            pipeline.predict(new Semester1Input(1, 999999, 1, 140, 145, 0, 1, 0, 19, 0, 6, 7, 5, 13, 0));
            throw new AssertionError("Unseen course accepted");
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().contains("Unknown course")) throw new AssertionError(e);
        }
        System.out.println("Batch and individual confusion matrices match");
    }
}
