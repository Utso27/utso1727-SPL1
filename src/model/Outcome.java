package model;

import java.util.List;

public enum Outcome {
    DROPOUT(0, "Dropout"),
    ENROLLED(1, "Enrolled"),
    GRADUATE(2, "Graduate");

    public final int code;
    public final String label;

    Outcome(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static Outcome fromLabel(String label) {
        for (Outcome outcome : values()) {
            if (outcome.label.equals(label)) return outcome;
        }
        throw new IllegalArgumentException("Unknown target: " + label);
    }

    public static Outcome fromCode(int code) {
        for (Outcome outcome : values()) {
            if (outcome.code == code) return outcome;
        }
        throw new IllegalArgumentException("Unknown outcome code: " + code);
    }

    public static int[] encode(List<Student> students) {
        int[] labels = new int[students.size()];
        for (int i = 0; i < students.size(); i++) {
            labels[i] = fromLabel(students.get(i).getTarget()).code;
        }
        return labels;
    }
}
