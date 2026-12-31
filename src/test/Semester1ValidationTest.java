package test;

import model.Semester1Input;

public class Semester1ValidationTest {
    private static void reject(String field, Runnable action) {
        try {
            action.run();
            throw new AssertionError("Accepted invalid " + field);
        } catch (IllegalArgumentException e) {
            if (!e.getMessage().startsWith(field)) throw new AssertionError(e);
        }
    }

    private static Semester1Input input(int debtor, double admission, int enrolled,
                                         int approved, double grade) {
        return new Semester1Input(0, 9119, 1, 200, admission, debtor, 1, 0, 19,
                0, enrolled, 0, approved, grade, 0);
    }

    public static void main(String[] args) {
        input(0, 0, 0, 0, 0);
        input(1, 200, 6, 6, 20);
        reject("Debtor", () -> input(2, 135, 6, 5, 12));
        reject("Admission grade", () -> input(0, Double.NaN, 6, 5, 12));
        reject("Admission grade", () -> input(0, 201, 6, 5, 12));
        reject("Enrolled units", () -> input(0, 135, -1, 0, 0));
        reject("Approved units", () -> input(0, 135, 6, 7, 12));
        reject("Semester grade", () -> input(0, 135, 6, 5, Double.POSITIVE_INFINITY));
        reject("Semester grade", () -> input(0, 135, 6, 5, 21));
    }
}
