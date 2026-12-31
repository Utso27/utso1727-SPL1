package model;

// Only information available at prediction time. No outcome or second-semester fields.
public record Semester1Input(
        int applicationOrder, int course, int daytimeAttendance,
        double previousGrade, double admissionGrade,
        int debtor, int feesUpToDate, int scholarship, int age,
        int credited, int enrolled, int evaluations, int approved,
        double semesterGrade, int withoutEvaluations) {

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
