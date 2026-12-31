package report;

import ml.LogisticRegression;
import model.Outcome;
import model.Student;
import service.FittedPipeline;
import java.util.List;

public class PredictionReport {
    public static void printSamples(FittedPipeline pipeline, List<Student> students) {
        System.out.println("\nSAMPLE TESTING STUDENT PREDICTIONS");
        for (int i = 0; i < Math.min(5, students.size()); i++) {
            Student student = students.get(i);
            int actual = Outcome.fromLabel(student.getTarget()).code;
            double[] probabilities = pipeline.probabilities(student);
            int predicted = LogisticRegression.mostLikelyClass(probabilities);
            System.out.printf("%nStudent %d | Actual: %s | Predicted: %s | %s%n",
                    i + 1, Outcome.fromCode(actual).label, Outcome.fromCode(predicted).label,
                    predicted == actual ? "Correct" : "Incorrect");
            for (Outcome outcome : Outcome.values()) {
                System.out.printf("%s: %.2f%%%n", outcome.label, 100 * probabilities[outcome.code]);
            }
        }
    }
}
