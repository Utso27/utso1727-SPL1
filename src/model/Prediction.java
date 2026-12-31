package model;

import ml.LogisticRegression;

public final class Prediction {
    private final double[] probabilities;
    private final Outcome outcome;

    public Prediction(double[] probabilities) {
        if (probabilities == null || probabilities.length != Outcome.values().length) {
            throw new IllegalArgumentException("Expected one probability for each outcome.");
        }
        this.probabilities = probabilities.clone();
        int best = LogisticRegression.mostLikelyClass(this.probabilities);
        outcome = Outcome.fromCode(best);
    }

    public Outcome outcome() {
        return outcome;
    }

    public double probability(Outcome category) {
        return probabilities[category.code];
    }
}
