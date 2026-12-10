package tutor.model;

/** Question difficulty, used to filter quizzes and colour badges. */
public enum Difficulty {

    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    private final String label;

    Difficulty(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Difficulty parse(String raw) {
        String value = raw.trim().toUpperCase();
        for (Difficulty difficulty : values()) {
            if (difficulty.name().equals(value) || difficulty.label.equalsIgnoreCase(raw.trim())) {
                return difficulty;
            }
        }
        throw new IllegalArgumentException("Unknown difficulty: " + raw);
    }

    public static String[] labels() {
        return new String[] {"All levels", "Easy", "Medium", "Hard"};
    }

    /** Maps the combo box index back to a difficulty, or null for "All levels". */
    public static Difficulty fromIndex(int index) {
        Difficulty[] all = values();
        if (index <= 0 || index > all.length) {
            return null;
        }
        return all[index - 1];
    }
}
