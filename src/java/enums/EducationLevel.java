package enums;

/** Normalized education attainment used only for CV evidence and scoring. */
public enum EducationLevel {
    NO_EVIDENCE(0, "Kh\u00f4ng c\u00f3 b\u1eb1ng ch\u1ee9ng"),
    HIGH_SCHOOL(1, "T\u1ed1t nghi\u1ec7p THPT"),
    COLLEGE(2, "Cao \u0111\u1eb3ng"),
    UNIVERSITY(3, "\u0110\u1ea1i h\u1ecdc"),
    POSTGRADUATE(4, "Sau \u0111\u1ea1i h\u1ecdc");

    private final int rank;
    private final String displayName;

    EducationLevel(int rank, String displayName) {
        this.rank = rank;
        this.displayName = displayName;
    }

    public int getRank() {
        return rank;
    }

    public String getDisplayName() {
        return displayName;
    }
}
