package console;

import model.Semester1Input;
import report.PredictionReport;
import service.FittedPipeline;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public class PredictionConsole {
    private final Scanner keyboard;
    private final PrintStream out;

    public PredictionConsole(Scanner keyboard, PrintStream out) {
        this.keyboard = keyboard;
        this.out = out;
    }

    public void run(FittedPipeline pipeline) {
        out.println("\nNEW STUDENT | End of semester 1");
        out.println("Use a decimal point for grades. Enter q at any prompt to quit.");
        try {
            do {
                Semester1Input student = readStudent(pipeline.supportedCourses());
                PredictionReport.printNew(pipeline.predict(student), out);
            } while (anotherStudent());
        } catch (EndSession finished) {
            out.println("\nPrediction session ended.");
        }
    }

    private Semester1Input readStudent(List<Integer> courses) {
        out.println("\nAcademic background");
        int order = integer("Application order (0-9)", 0, 9);
        out.println("Supported courses: " + courses);
        int course = integer("Course code", 1, Integer.MAX_VALUE);
        while (!courses.contains(course)) {
            out.println("Unknown course. Choose a code from the list.");
            course = integer("Course code", 1, Integer.MAX_VALUE);
        }
        int attendance = integer("Attendance (1 daytime, 0 evening)", 0, 1);
        double previous = grade("Previous qualification grade", 200);
        double admission = grade("Admission grade", 200);

        out.println("\nFinancial and personal information");
        int debtor = integer("Debtor (1 yes, 0 no)", 0, 1);
        int fees = integer("Tuition fees up to date (1 yes, 0 no)", 0, 1);
        int scholarship = integer("Scholarship holder (1 yes, 0 no)", 0, 1);
        int age = integer("Age at enrollment (1-120)", 1, 120);

        out.println("\nSemester 1");
        // Ask for enrollment first so subsequent counts can be checked immediately.
        int enrolled = integer("Enrolled units", 0, Integer.MAX_VALUE);
        int credited = integer("Credited units", 0, enrolled);
        int evaluations = integer("Number of evaluations", 0, Integer.MAX_VALUE);
        int approved = integer("Approved units", 0, enrolled);
        double average = grade("Semester grade", 20);
        int missing = integer("Units without evaluations", 0, enrolled);

        return new Semester1Input(order, course, attendance, previous, admission, debtor,
                fees, scholarship, age, credited, enrolled, evaluations, approved, average, missing);
    }

    private int integer(String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(ask(prompt));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException invalid) {
                // Use the same prompt for a non-integer and an out-of-range integer.
            }
            out.println(max == Integer.MAX_VALUE ? "Enter a whole number of at least " + min
                    : "Enter a whole number from " + min + " to " + max);
        }
    }

    private double grade(String prompt, int max) {
        while (true) {
            try {
                double value = Double.parseDouble(ask(prompt + " (0-" + max + ")"));
                if (Double.isFinite(value) && value >= 0 && value <= max) return value;
            } catch (NumberFormatException invalid) {
                // Retry only this field.
            }
            out.println("Enter a grade from 0 to " + max);
        }
    }

    private boolean anotherStudent() {
        while (true) {
            String answer = ask("Predict another student? (y/n)");
            if (answer.equalsIgnoreCase("y")) return true;
            if (answer.equalsIgnoreCase("n")) return false;
        }
    }

    private String ask(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        if (!keyboard.hasNextLine()) throw new EndSession();
        String value = keyboard.nextLine().trim();
        if (value.equalsIgnoreCase("q")) throw new EndSession();
        return value;
    }

    // A quit request exits any nested prompt without predicting a partially entered row.
    private static final class EndSession extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
