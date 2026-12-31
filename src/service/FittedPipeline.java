package service;

import ml.LogisticRegression;
import ml.ModelEvaluator;
import model.Outcome;
import model.Student;
import preprocessing.Encoder;
import preprocessing.FeatureSelector;
import preprocessing.StandardScaler;
import java.util.ArrayList;

public class FittedPipeline {
    private final Encoder encoder;
    private final StandardScaler scaler;
    private final LogisticRegression model;
    private final FeatureSelector selector = new FeatureSelector();

    FittedPipeline(Encoder encoder, StandardScaler scaler, LogisticRegression model) {
        this.encoder = encoder;
        this.scaler = scaler;
        this.model = model;
    }

    public int featureCount() {
        return encoder.getEncodedFeatureCount();
    }

    // Holdout and individual rows must use the same fitted transformations.
    private double[][] transform(double[][] raw) {
        return scaler.transform(encoder.transform(raw));
    }

    public int[][] evaluate(ArrayList<Student> testing) {
        double[][] features = transform(selector.selectAllFeatures(testing));
        return new ModelEvaluator().calculateConfusionMatrix(model, features, Outcome.encode(testing));
    }

    public double[] probabilities(Student student) {
        double[][] oneRow = {selector.selectFeatures(student)};
        return model.predictProba(transform(oneRow)[0]);
    }
}
