package test;

import data.CSVReader;
import model.Semester1Input;
import java.util.Arrays;

public class Semester1InputTest {
    public static void main(String[] args) {
        var input = new Semester1Input(1, 9119, 1, 142.5, 151, 0, 1, 0, 20, 2, 6, 8, 5, 13.5, 1);
        double[] expected = {1, 9119, 1, 142.5, 151, 0, 1, 0, 20, 2, 6, 8, 5, 13.5, 1};
        if (!Arrays.equals(expected, input.features())) throw new AssertionError("Feature order");
        for (var s : CSVReader.readStudents("data/students.csv")) {
            double[] original = {
                    s.getApplicationOrder(), s.getCourse(), s.getDaytimeEveningAttendance(),
                    s.getPreviousQualificationGrade(), s.getAdmissionGrade(), s.getDebtor(),
                    s.getTuitionFeesUpToDate(), s.getScholarshipHolder(), s.getAgeAtEnrollment(),
                    s.getCurricularUnits1stSemCredited(), s.getCurricularUnits1stSemEnrolled(),
                    s.getCurricularUnits1stSemEvaluations(), s.getCurricularUnits1stSemApproved(),
                    s.getCurricularUnits1stSemGrade(), s.getCurricularUnits1stSemWithoutEvaluations()
            };
            if (!Arrays.equals(original, Semester1Input.fromStudent(s).features())) {
                throw new AssertionError("Historical feature order changed");
            }
        }
    }
}
