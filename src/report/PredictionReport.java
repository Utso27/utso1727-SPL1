package report;

import ml.LogisticRegression;
import model.Outcome;

public class PredictionReport {
    public static void printSamples(LogisticRegression model, double[][] features, int[] labels) {
        System.out.println("\nSAMPLE TESTING STUDENT PREDICTIONS");
        for (int i = 0; i < Math.min(5, features.length); i++) {
            double[] probabilities = model.predictProba(features[i]);
            int predicted = model.predict(features[i]);
            System.out.printf("%nStudent %d | Actual: %s | Predicted: %s | %s%n",
                    i + 1, Outcome.fromCode(labels[i]).label, Outcome.fromCode(predicted).label,
                    predicted == labels[i] ? "Correct" : "Incorrect");
            for (Outcome outcome : Outcome.values()) {
                System.out.printf("%s: %.2f%%%n", outcome.label, 100 * probabilities[outcome.code]);
            }
        }
    }
}
