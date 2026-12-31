package model;

// Only information available at prediction time. No outcome or second-semester fields.
public record Semester1Input(
        int applicationOrder, int course, int daytimeAttendance,
        double previousGrade, double admissionGrade,
        int debtor, int feesUpToDate, int scholarship, int age,
        int credited, int enrolled, int evaluations, int approved,
        double semesterGrade, int withoutEvaluations) {

    public Semester1Input {
        range("Application order", applicationOrder, 0, 9);
        range("Course", course, 1, Integer.MAX_VALUE);
        range("Daytime attendance", daytimeAttendance, 0, 1);
        range("Previous grade", previousGrade, 0, 200);
        range("Admission grade", admissionGrade, 0, 200);
        range("Debtor", debtor, 0, 1);
        range("Fees up to date", feesUpToDate, 0, 1);
        range("Scholarship", scholarship, 0, 1);
        range("Age", age, 1, 120);
        range("Enrolled units", enrolled, 0, Integer.MAX_VALUE);
        range("Credited units", credited, 0, enrolled);
        range("Evaluations", evaluations, 0, Integer.MAX_VALUE);
        range("Approved units", approved, 0, enrolled);
        range("Semester grade", semesterGrade, 0, 20);
        range("Units without evaluations", withoutEvaluations, 0, enrolled);
    }

    private static void range(String name, double value, int min, int max) {
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max);
        }
    }

    public static Semester1Input fromStudent(Student student) {
        return new Semester1Input(
                student.getApplicationOrder(), student.getCourse(),
                student.getDaytimeEveningAttendance(), student.getPreviousQualificationGrade(),
                student.getAdmissionGrade(), student.getDebtor(), student.getTuitionFeesUpToDate(),
                student.getScholarshipHolder(), student.getAgeAtEnrollment(),
                student.getCurricularUnits1stSemCredited(), student.getCurricularUnits1stSemEnrolled(),
                student.getCurricularUnits1stSemEvaluations(), student.getCurricularUnits1stSemApproved(),
                student.getCurricularUnits1stSemGrade(), student.getCurricularUnits1stSemWithoutEvaluations());
    }

    public double[] features() {
        // Keep this order aligned with FeatureSelector.getFeatureNames().
        return new double[] {
                applicationOrder, course, daytimeAttendance, previousGrade, admissionGrade,
                debtor, feesUpToDate, scholarship, age,
                credited, enrolled, evaluations, approved, semesterGrade, withoutEvaluations
        };
    }
}
