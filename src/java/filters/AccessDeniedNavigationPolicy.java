package filters;

public final class AccessDeniedNavigationPolicy {

    private AccessDeniedNavigationPolicy() {
    }

    public static String resolveBackUrl(
            String currentUrl,
            String preferredBackUrl,
            String lastValidPage,
            String safePage) {
        String backUrl = preferredBackUrl;
        if (backUrl == null || backUrl.isBlank()) {
            backUrl = lastValidPage;
        }
        if (backUrl == null || backUrl.isBlank()
                || backUrl.equals(currentUrl)) {
            return safePage;
        }
        return backUrl;
    }
}
