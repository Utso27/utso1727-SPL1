package preprocessing;

import model.Student;
import model.Semester1Input;

import java.util.ArrayList;

public class FeatureSelector {

    // Total number of selected original features
    public static final int FEATURE_COUNT = 15;


    // ---------------------------------------------------------
    // Extract Selected Features From One Student
    // ---------------------------------------------------------

    public double[] selectFeatures(Student student) {

        return Semester1Input.fromStudent(student).features();
    }


    // ---------------------------------------------------------
    // Extract Features From All Students
    // ---------------------------------------------------------

    public double[][] selectAllFeatures(
            ArrayList<Student> students) {

        double[][] allFeatures =
                new double[students.size()][FEATURE_COUNT];

        for (int i = 0; i < students.size(); i++) {

            allFeatures[i] =
                    selectFeatures(students.get(i));
        }

        return allFeatures;
    }


    // ---------------------------------------------------------
    // Return Selected Feature Names
    // ---------------------------------------------------------

    public String[] getFeatureNames() {

        return new String[]{

                "Application Order",
                "Course",
                "Daytime/Evening Attendance",
                "Previous Qualification Grade",
                "Admission Grade",
                "Debtor",
                "Tuition Fees Up to Date",
                "Scholarship Holder",
                "Age at Enrollment",
                "1st Semester Credited Units",
                "1st Semester Enrolled Units",
                "1st Semester Evaluations",
                "1st Semester Approved Units",
                "1st Semester Grade",
                "1st Semester Without Evaluations"
        };
    }
}
