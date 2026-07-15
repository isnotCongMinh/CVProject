package config;

public final class GeminiConfig {

    public static final String API_KEY_SYSTEM_PROPERTY = "GEMINI_API_KEY";
    public static final String API_KEY_ENVIRONMENT_VARIABLE = "GEMINI_API_KEY";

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

    /**
     * Resolves one shared API key for every Gemini feature. The checked JVM
     * property and environment variable allow secret-safe deployment; the
     * existing local-demo value remains the final fallback for this project.
     */
    public static ApiKeyConfiguration resolveApiKeyConfiguration() {
        String systemPropertyValue = trimToNull(
                System.getProperty(API_KEY_SYSTEM_PROPERTY));
        String environmentValue = trimToNull(
                System.getenv(API_KEY_ENVIRONMENT_VARIABLE));
        String localDemoFallback = trimToNull(API_KEY);
        String resolvedValue = systemPropertyValue != null
                ? systemPropertyValue
                : environmentValue != null
                        ? environmentValue : localDemoFallback;
        return new ApiKeyConfiguration(resolvedValue,
                systemPropertyValue != null,
                environmentValue != null,
                localDemoFallback != null);
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public static final class ApiKeyConfiguration {

        private final String value;
        private final boolean systemPropertyConfigured;
        private final boolean environmentConfigured;
        private final boolean localDemoFallbackConfigured;

        private ApiKeyConfiguration(String value,
                boolean systemPropertyConfigured,
                boolean environmentConfigured,
                boolean localDemoFallbackConfigured) {
            this.value = value;
            this.systemPropertyConfigured = systemPropertyConfigured;
            this.environmentConfigured = environmentConfigured;
            this.localDemoFallbackConfigured = localDemoFallbackConfigured;
        }

        public String getValue() {
            return value;
        }

        public boolean isConfigured() {
            return value != null;
        }

        public boolean isSystemPropertyConfigured() {
            return systemPropertyConfigured;
        }

        public boolean isEnvironmentConfigured() {
            return environmentConfigured;
        }

        public boolean isLocalDemoFallbackConfigured() {
            return localDemoFallbackConfigured;
        }
    }

    private GeminiConfig() {
    }
}
