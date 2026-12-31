import data.CSVReader;
import model.Student;
import model.Outcome;
import report.StatisticsReport;

import java.text.DecimalFormat;
import java.util.ArrayList;
import preprocessing.FeatureSelector;
import preprocessing.DataSplitter;
import preprocessing.Encoder;
import preprocessing.StandardScaler;
import ml.LogisticRegression;
import ml.ModelEvaluator;
import report.EvaluationReport;
import report.PredictionReport;

public class Main {
    public static void main(String[] args) {

        String filePath = args.length == 0 ? "data/students.csv" : args[0];
        try {
            run(CSVReader.readStudents(filePath));
        } catch (java.io.UncheckedIOException | IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private static void run(ArrayList<Student> students) {



        DecimalFormat df = new DecimalFormat("0.00");

        DataSplitter splitter = new DataSplitter(students, 0.80, 42);
        ArrayList<Student> trainingData = splitter.getTrainingData();
        ArrayList<Student> testingData = splitter.getTestingData();
        StatisticsReport.print(students, trainingData, testingData);

        FeatureSelector featureSelector = new FeatureSelector();
        double[][] trainingFeatures =
                featureSelector.selectAllFeatures(trainingData);

// Extract features from testing data
        double[][] testingFeatures =
                featureSelector.selectAllFeatures(testingData);


// =====================================================
// CREATE AND FIT ENCODER
// =====================================================

        Encoder encoder = new Encoder();

// Fit only on training data
        encoder.fit(trainingFeatures);


// =====================================================
// TRANSFORM TRAINING AND TESTING FEATURES
// =====================================================

        double[][] encodedTraining =
                encoder.transform(trainingFeatures);

        double[][] encodedTesting =
                encoder.transform(testingFeatures);


// =====================================================
// PRINT ENCODING INFORMATION
// =====================================================

        System.out.println(
                "Original Features: "
                        + FeatureSelector.FEATURE_COUNT
        );

        System.out.println(
                "Course Categories: "
                        + encoder.getCourseCategoryCount()
        );

        System.out.println(
                "Encoded Features: "
                        + encoder.getEncodedFeatureCount()
        );

        System.out.println(
                "Training Rows: "
                        + encodedTraining.length
        );

        System.out.println(
                "Testing Rows: "
                        + encodedTesting.length
        );

        System.out.println(
                "Training Feature Columns: "
                        + encodedTraining[0].length
        );

        System.out.println(
                "Testing Feature Columns: "
                        + encodedTesting[0].length
        );


// =====================================================
// DISPLAY COURSE CATEGORIES
// =====================================================

        System.out.println();
        System.out.println("COURSE CATEGORIES");
        System.out.println("-----------------");

        System.out.println(
                encoder.getCourseCategories()
        );


// =====================================================
// VERIFY FIRST TRAINING STUDENT
// =====================================================

        System.out.println();
        System.out.println("FIRST TRAINING STUDENT");
        System.out.println("----------------------");

        System.out.println(
                "Original Course Code: "
                        + trainingFeatures[0][1]
        );

        System.out.println(
                "Original Feature Count: "
                        + trainingFeatures[0].length
        );

        System.out.println(
                "Encoded Feature Count: "
                        + encodedTraining[0].length
        );


// =====================================================
// VERIFY ONE-HOT ENCODING
// =====================================================

        int courseCount = encoder.getCourseCategoryCount();

        int activeCourseColumns = 0;

        for (int i = 1; i <= courseCount; i++) {

            if (encodedTraining[0][i] == 1.0) {
                activeCourseColumns++;
            }
        }

        System.out.println(
                "Active Course Columns: "
                        + activeCourseColumns
        );

        if (activeCourseColumns != 1) {

            throw new IllegalStateException(
                    "One-hot encoding validation failed."
            );
        }

        System.out.println(
                "One-Hot Encoding Validation: PASSED"
        );
        // =====================================================
// FEATURE STANDARDIZATION
// =====================================================

        System.out.println();
        System.out.println("FEATURE STANDARDIZATION");
        System.out.println("-----------------------");

// Create StandardScaler
        StandardScaler scaler = new StandardScaler();


// =====================================================
// FIT SCALER USING TRAINING DATA ONLY
// =====================================================

        scaler.fit(encodedTraining);


// =====================================================
// TRANSFORM TRAINING AND TESTING DATA
// =====================================================

        double[][] scaledTraining =
                scaler.transform(encodedTraining);

        double[][] scaledTesting =
                scaler.transform(encodedTesting);


// =====================================================
// PRINT DATASET INFORMATION
// =====================================================

        System.out.println(
                "Training Rows: " + scaledTraining.length
        );

        System.out.println(
                "Testing Rows: " + scaledTesting.length
        );

        System.out.println(
                "Training Columns: " + scaledTraining[0].length
        );

        System.out.println(
                "Testing Columns: " + scaledTesting[0].length
        );


// =====================================================
// COMPARE ORIGINAL AND STANDARDIZED VALUES
// =====================================================

        System.out.println();
        System.out.println("FIRST TRAINING STUDENT");
        System.out.println("----------------------");

        System.out.println(
                "Original Admission Grade: "
                        + encodedTraining[0][20]
        );

        System.out.println(
                "Scaled Admission Grade: "
                        + df.format(scaledTraining[0][20])
        );

        System.out.println(
                "Original Age: "
                        + encodedTraining[0][24]
        );

        System.out.println(
                "Scaled Age: "
                        + df.format(scaledTraining[0][24])
        );


// =====================================================
// DISPLAY TRAINING STATISTICS
// =====================================================

        System.out.println();
        System.out.println("TRAINING SCALER PARAMETERS");
        System.out.println("--------------------------");

        System.out.println(
                "Admission Grade Mean: "
                        + df.format(scaler.getMean(20))
        );

        System.out.println(
                "Admission Grade Std Dev: "
                        + df.format(scaler.getStandardDeviation(20))
        );

        System.out.println(
                "Age Mean: "
                        + df.format(scaler.getMean(24))
        );

        System.out.println(
                "Age Std Dev: "
                        + df.format(scaler.getStandardDeviation(24))
        );


// =====================================================
// VERIFY BINARY FEATURES REMAIN UNCHANGED
// =====================================================

        boolean binaryUnchanged = true;

        int[] binaryColumns = {18, 21, 22, 23};

        for (int i = 0; i < encodedTraining.length; i++) {

            for (int column : binaryColumns) {

                if (encodedTraining[i][column]
                        != scaledTraining[i][column]) {

                    binaryUnchanged = false;
                }
            }
        }

        System.out.println();
        System.out.println(
                "Binary Features Unchanged: "
                        + binaryUnchanged
        );


// =====================================================
// VERIFY SCALING
// =====================================================

        if (scaledTraining.length != 3539 ||
                scaledTesting.length != 885) {

            throw new IllegalStateException(
                    "Data size validation failed."
            );
        }

        if (scaledTraining[0].length != 31 ||
                scaledTesting[0].length != 31) {

            throw new IllegalStateException(
                    "Feature count validation failed."
            );
        }

        if (!binaryUnchanged) {

            throw new IllegalStateException(
                    "Binary feature validation failed."
            );
        }

        System.out.println(
                "Standardization Validation: PASSED"
        );

        // =====================================================
// PREPARE TRAINING TARGET LABELS
// =====================================================

        System.out.println();
        System.out.println("TARGET ENCODING");
        System.out.println("--------------------");


        LogisticRegression model = new LogisticRegression(
                scaledTraining[0].length, Outcome.values().length, 0.1, 500);
        model.fit(scaledTraining, Outcome.encode(trainingData));

        int[] testingLabels = Outcome.encode(testingData);
        int[][] matrix = new ModelEvaluator().calculateConfusionMatrix(
                model, scaledTesting, testingLabels);
        EvaluationReport.print(matrix);
        PredictionReport.printSamples(model, scaledTesting, testingLabels);
    }
}
