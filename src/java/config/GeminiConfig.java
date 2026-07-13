package config;

public final class GeminiConfig {

    /*
     * Gemini configuration for this academic demo/internal project.
     * In a real production system, the API key should be stored in an
     * environment variable or a secret manager instead of source code.
     */
    public static final String API_KEY
            = "AQ.Ab8RN6JCT4uhb-9E0XKelEYZ-3__YQXG3Qc7M1tWxSL2H1jPVA";
    public static final String ENDPOINT
            = "https://generativelanguage.googleapis.com/v1beta/interactions";
    public static final String MODEL = "gemini-3.5-flash";

    private GeminiConfig() {
    }
}
