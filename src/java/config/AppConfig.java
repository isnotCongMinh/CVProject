package config;

public final class AppConfig {

    private AppConfig() {
    }

    public static final String URL = "/upload";

    /**
     * Physical path
     */
    public static final String PATH = "web/upload";

    /**
     * Upload size
     */
    public static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5mb

    public static final long MAX_FILE_SIZE = 20 * 1024 * 1024; // 20mb

    public static String getPathFromUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.replaceFirst(URL, PATH);
    }
}
