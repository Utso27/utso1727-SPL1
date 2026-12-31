package test;

import preprocessing.Encoder;
import preprocessing.StandardScaler;

public class StandardScalerTest {
    public static void main(String[] args) {
        // Two courses make 16 encoded columns. All continuous fields vary except age.
        double[][] raw = {
                {1, 10, 1, 100, 110, 0, 1, 0, 19, 0, 4, 5, 2, 10, 0},
                {3, 20, 0, 140, 150, 1, 0, 1, 19, 2, 6, 7, 4, 14, 1}
        };
        Encoder encoder = new Encoder();
        encoder.fit(raw);
        double[][] encoded = encoder.transform(raw);
        StandardScaler scaler = new StandardScaler();
        scaler.fit(encoded);
        double[][] scaled = scaler.transform(encoded);
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 16; column++) {
                double expected = switch (column) {
                    case 1, 2, 3, 6, 7, 8 -> encoded[row][column];
                    case 9 -> 0.0; // Constant age
                    default -> row == 0 ? -1.0 : 1.0;
                };
                if (scaled[row][column] != expected) {
                    throw new AssertionError("Incorrect scaling at " + row + ", " + column);
                }
            }
        }
        System.out.println("Variable course count passed");
    }
}
