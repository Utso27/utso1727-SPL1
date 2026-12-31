package report;

import model.Outcome;
import model.Prediction;
import model.Semester1Input;
import model.Student;
import service.FittedPipeline;
import java.io.PrintStream;
import java.util.List;

public class PredictionReport {
    public static void printNew(Prediction prediction, PrintStream out) {
        out.println("\nPredicted outcome: " + prediction.outcome().label);
        printProbabilities(prediction, out);
        out.println("These are model estimates. Review them with an advisor.");
    }

    private static void printProbabilities(Prediction prediction, PrintStream out) {
        for (Outcome outcome : Outcome.values()) {
            out.printf("%s: %.2f%%%n", outcome.label, 100 * prediction.probability(outcome));
        }
    }

    public static void printSamples(FittedPipeline pipeline, List<Student> students) {
        System.out.println("\nSAMPLE TESTING STUDENT PREDICTIONS");
        for (int i = 0; i < Math.min(5, students.size()); i++) {
            Student student = students.get(i);
            Prediction prediction = pipeline.predict(Semester1Input.fromStudent(student));
            Outcome actual = Outcome.fromLabel(student.getTarget());
            System.out.printf("%nStudent %d | Actual: %s | Predicted: %s | %s%n",
                    i + 1, actual.label, prediction.outcome().label,
                    prediction.outcome() == actual ? "Correct" : "Incorrect");
            printProbabilities(prediction, System.out);
        }
    }
}
