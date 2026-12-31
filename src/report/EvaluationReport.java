package report;

import ml.ModelEvaluator;
import model.Outcome;

public class EvaluationReport {
    public static void print(int[][] matrix) {
        ModelEvaluator evaluator = new ModelEvaluator();
        int classes = Outcome.values().length;
        double[] precision = new double[classes];
        double[] recall = new double[classes];
        double[] f1 = new double[classes];
        int total = 0;
        int correct = 0;

        System.out.println("\nCONFUSION MATRIX (rows = actual, columns = predicted)");
        System.out.printf("%-12s", "");
        for (Outcome outcome : Outcome.values()) {
            System.out.printf("%10s", outcome.label);
        }
        System.out.println();
        for (Outcome actual : Outcome.values()) {
            int row = actual.code;
            System.out.printf("%-12s", actual.label);
            for (Outcome predicted : Outcome.values()) {
                int count = matrix[row][predicted.code];
                System.out.printf("%10d", count);
                total += count;
            }
            System.out.println();
            correct += matrix[row][row];
            precision[row] = evaluator.calculatePrecision(matrix, row);
            recall[row] = evaluator.calculateRecall(matrix, row);
            f1[row] = evaluator.calculateF1Score(precision[row], recall[row]);
        }

        if (total == 0) throw new IllegalArgumentException("No predictions to evaluate.");
        System.out.printf("%nTesting Accuracy: %.2f%%%n", 100.0 * correct / total);
        for (Outcome outcome : Outcome.values()) {
            int i = outcome.code;
            System.out.printf("%s Precision: %.2f%%%n", outcome.label, 100 * precision[i]);
            System.out.printf("%s Recall: %.2f%%%n", outcome.label, 100 * recall[i]);
            System.out.printf("%s F1-Score: %.2f%%%n", outcome.label, 100 * f1[i]);
        }
        System.out.printf("Macro Precision: %.2f%%%n", 100 * evaluator.calculateMacroAverage(precision));
        System.out.printf("Macro Recall: %.2f%%%n", 100 * evaluator.calculateMacroAverage(recall));
        System.out.printf("Macro F1-Score : %.2f%%%n", 100 * evaluator.calculateMacroAverage(f1));
    }
}
