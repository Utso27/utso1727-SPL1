package test;

import model.Outcome;
import model.Prediction;

public class PredictionTest {
    private static void reject(double... values) {
        try {
            new Prediction(values);
            throw new AssertionError("Accepted invalid probabilities");
        } catch (IllegalArgumentException expected) {
            // A prediction must be a complete probability distribution.
        }
    }

    public static void main(String[] args) {
        double[] p = {0.15, 0.65, 0.20};
        Prediction prediction = new Prediction(p);
        p[1] = 0;
        if (prediction.outcome() != Outcome.ENROLLED ||
                prediction.probability(Outcome.ENROLLED) != 0.65) {
            throw new AssertionError("Result changed with caller array");
        }
        if (new Prediction(new double[]{0.5, 0.5, 0}).outcome() != Outcome.DROPOUT) {
            throw new AssertionError("Tie breaking changed");
        }
        reject(0.2, 0.8);
        reject(0.1, 0.2, 0.3);
        reject(Double.NaN, 0, 1);
        reject(-0.1, 0.5, 0.6);
    }
}
