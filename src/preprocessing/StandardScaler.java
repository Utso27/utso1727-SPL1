package preprocessing;

public class StandardScaler {

    // Numerical feature indexes after encoding
    // Indices in FeatureSelector, before course (index 1) expands into indicators.
    private static final int[] RAW_NUMERIC_COLUMNS = {0, 3, 4, 8, 9, 10, 11, 12, 13, 14};
    private int[] numericColumns;

    private double[] means;
    private double[] standardDeviations;

    private boolean fitted = false;


    // =====================================================
    // CALCULATE MEAN AND STANDARD DEVIATION
    // USING TRAINING DATA ONLY
    // =====================================================

    public void fit(double[][] trainingData) {

        validateData(trainingData, false);

        fitted = false;

        int rows = trainingData.length;
        int columns = trainingData[0].length;

        int extraColumns = columns - FeatureSelector.FEATURE_COUNT;
        if (extraColumns < 0) {
            throw new IllegalArgumentException("Encoded data must include at least one course.");
        }
        numericColumns = RAW_NUMERIC_COLUMNS.clone();
        for (int i = 0; i < numericColumns.length; i++) {
            if (numericColumns[i] > 1) numericColumns[i] += extraColumns;
        }

        means = new double[columns];
        standardDeviations = new double[columns];


        // Calculate mean for numerical columns
        for (int column : numericColumns) {

            double sum = 0;

            for (int i = 0; i < rows; i++) {

                sum += trainingData[i][column];
            }

            means[column] = sum / rows;
        }


        // Calculate standard deviation
        for (int column : numericColumns) {

            double sumSquaredDifference = 0;

            for (int i = 0; i < rows; i++) {

                double difference =
                        trainingData[i][column] - means[column];

                sumSquaredDifference +=
                        difference * difference;
            }

            double variance =
                    sumSquaredDifference / rows;

            standardDeviations[column] =
                    Math.sqrt(variance);

            // Prevent division by zero
            if (standardDeviations[column] == 0) {

                standardDeviations[column] = 1.0;
            }
        }

        fitted = true;
    }


    // =====================================================
    // STANDARDIZE FEATURES
    // =====================================================

    public double[][] transform(double[][] data) {

        if (!fitted) {
            throw new IllegalStateException(
                    "StandardScaler must be fitted first."
            );
        }

        validateData(data, true);

        double[][] scaled =
                new double[data.length][means.length];

        // Copy original values
        for (int i = 0; i < data.length; i++) {

            System.arraycopy(
                    data[i],
                    0,
                    scaled[i],
                    0,
                    means.length
            );
        }


        // Standardize numerical columns only
        for (int i = 0; i < scaled.length; i++) {

            for (int column : numericColumns) {

                scaled[i][column] =
                        (scaled[i][column] - means[column])
                                / standardDeviations[column];

                if (!Double.isFinite(scaled[i][column])) {

                    throw new IllegalStateException(
                            "Invalid scaled value at row "
                                    + i + ", column " + column
                    );
                }
            }
        }

        return scaled;
    }


    // =====================================================
    // VALIDATE INPUT DATA
    // =====================================================

    private void validateData(
            double[][] data,
            boolean useFittedColumnCount
    ) {

        if (data == null || data.length == 0) {

            throw new IllegalArgumentException(
                    "Dataset cannot be empty."
            );
        }

        int expectedColumns = useFittedColumnCount
                ? means.length
                : data[0] == null ? -1 : data[0].length;

        if (expectedColumns <= 0) {

            throw new IllegalArgumentException(
                    "Dataset must contain feature columns."
            );
        }

        for (int i = 0; i < data.length; i++) {

            if (data[i] == null ||
                    data[i].length != expectedColumns) {

                throw new IllegalArgumentException(
                        "Invalid feature count at row " + i
                );
            }

            for (double value : data[i]) {

                if (!Double.isFinite(value)) {

                    throw new IllegalArgumentException(
                            "Feature values must be finite."
                    );
                }
            }
        }
    }


    // =====================================================
    // RETURN MEAN OF A FEATURE
    // =====================================================

    public double getMean(int column) {

        if (!fitted) {
            throw new IllegalStateException(
                    "StandardScaler has not been fitted."
            );
        }

        return means[column];
    }


    // =====================================================
    // RETURN STANDARD DEVIATION OF A FEATURE
    // =====================================================

    public double getStandardDeviation(int column) {

        if (!fitted) {
            throw new IllegalStateException(
                    "StandardScaler has not been fitted."
            );
        }

        return standardDeviations[column];
    }
}
