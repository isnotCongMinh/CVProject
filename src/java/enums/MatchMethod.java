package enums;

/** Only Java may map these validated methods to a scoring factor. */
public enum MatchMethod {
    CODE_EXACT,
    CODE_SYNONYM,
    CODE_NUMERIC_COMPARE,
    GEMINI_EQUIVALENT,
    GEMINI_STRONG,
    GEMINI_MODERATE,
    GEMINI_WEAK,
    GEMINI_NONE
}
