package service;

import ml.LogisticRegression;
import model.Outcome;
import model.Student;
import preprocessing.Encoder;
import preprocessing.FeatureSelector;
import preprocessing.StandardScaler;
import java.util.ArrayList;

public class TrainingPipeline {
    private static final double LEARNING_RATE = 0.1;
    private static final int EPOCHS = 500;

    public static FittedPipeline train(ArrayList<Student> training) {
        double[][] raw = new FeatureSelector().selectAllFeatures(training);
        Encoder encoder = new Encoder();
        encoder.fit(raw);
        double[][] encoded = encoder.transform(raw);

        StandardScaler scaler = new StandardScaler();
        scaler.fit(encoded);
        double[][] scaled = scaler.transform(encoded);

        LogisticRegression model = new LogisticRegression(
                encoder.getEncodedFeatureCount(), Outcome.values().length, LEARNING_RATE, EPOCHS);
        model.fit(scaled, Outcome.encode(training));
        return new FittedPipeline(encoder, scaler, model);
    }
}
