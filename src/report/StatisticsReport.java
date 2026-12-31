package report;

import model.Student;
import statistics.Statistics;
import java.util.ArrayList;

public class StatisticsReport {
    public static void print(ArrayList<Student> students, ArrayList<Student> training,
                             ArrayList<Student> testing) {
        Statistics stats = new Statistics();
        System.out.println("===============================================================");
        System.out.println(" UNIVERSITY STUDENT DROPOUT PREDICTION AND EARLY WARNING SYSTEM");
        System.out.println("===============================================================");
        System.out.println("Total Students: " + students.size());
        distribution("All students", students, stats);
        distribution("Training", training, stats);
        distribution("Testing", testing, stats);

        // Semester 2 is shown for historical analysis only.
        System.out.printf("Mean age: %.2f%n", stats.calculateMeanAge(students));
        System.out.printf("Mean admission grade: %.2f%n", stats.calculateMeanAdmissionGrade(students));
        System.out.println("Semester | Mean grade | Standard deviation | Mean units approved");
        System.out.printf("First    | %10.2f | %18.2f | %19.2f%n",
                stats.calculateMeanFirstSemesterGrade(students),
                stats.standardDeviationFirstSemesterGrade(students),
                stats.calculateMeanFirstSemesterApproved(students));
        System.out.printf("Second   | %10.2f | %18.2f | %19.2f%n",
                stats.calculateMeanSecondSemesterGrade(students),
                stats.standardDeviationSecondSemesterGrade(students),
                stats.calculateMeanSecondSemesterApproved(students));
        System.out.printf("First semester mean grade by outcome: dropout %.2f, others %.2f%n",
                stats.dropoutAverageFirstSemesterGrade(students),
                stats.nonDropoutAverageFirstSemesterGrade(students));
    }

    private static void distribution(String name, ArrayList<Student> students, Statistics stats) {
        System.out.printf("%s (%d): Dropout %d, Enrolled %d, Graduate %d%n",
                name, students.size(), stats.countDropoutStudents(students),
                stats.countEnrolledStudents(students), stats.countGraduateStudents(students));
    }
}
