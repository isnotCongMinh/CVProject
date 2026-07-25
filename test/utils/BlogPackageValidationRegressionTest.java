package utils;

/**
 * Standalone boundary checks for ADM-017.
 */
public final class BlogPackageValidationRegressionTest {

    private BlogPackageValidationRegressionTest() {
    }

    public static void main(String[] args) {
        testBlogPostBoundaries();
        testCommentBoundaries();
        testPackageBoundaries();
        testNormalization();
        System.out.println("Blog/package validation regressions passed.");
    }

    private static void testBlogPostBoundaries() {
        assertNull(BlogPackageValidation.getPostError(
                repeat('t', BlogPackageValidation.POST_TITLE_MAX_LENGTH),
                repeat('c', BlogPackageValidation.POST_CONTENT_MAX_LENGTH)),
                "blog values at the limits");
        assertContains(BlogPackageValidation.getPostError(
                repeat('t', BlogPackageValidation.POST_TITLE_MAX_LENGTH + 1), "content"),
                "255", "blog title over the limit");
        assertContains(BlogPackageValidation.getPostError(
                "title", repeat('c', BlogPackageValidation.POST_CONTENT_MAX_LENGTH + 1)),
                "5000", "blog content over the limit");
        assertNotNull(BlogPackageValidation.getPostError(" ", "content"),
                "blank blog title");
    }

    private static void testCommentBoundaries() {
        assertNull(BlogPackageValidation.getCommentError(
                repeat('c', BlogPackageValidation.COMMENT_MAX_LENGTH)),
                "comment at the limit");
        assertContains(BlogPackageValidation.getCommentError(
                repeat('c', BlogPackageValidation.COMMENT_MAX_LENGTH + 1)),
                "1000", "comment over the limit");
        assertNotNull(BlogPackageValidation.getCommentError("\t\r\n"),
                "blank comment");
    }

    private static void testPackageBoundaries() {
        assertNull(BlogPackageValidation.getPackageNameError(
                repeat('n', BlogPackageValidation.PACKAGE_NAME_MAX_LENGTH)),
                "package name at the limit");
        assertContains(BlogPackageValidation.getPackageNameError(
                repeat('n', BlogPackageValidation.PACKAGE_NAME_MAX_LENGTH + 1)),
                "255", "package name over the limit");
        assertNull(BlogPackageValidation.getPackageDescriptionError(
                repeat('d', BlogPackageValidation.PACKAGE_DESCRIPTION_MAX_LENGTH)),
                "package description at the limit");
        assertContains(BlogPackageValidation.getPackageDescriptionError(
                repeat('d', BlogPackageValidation.PACKAGE_DESCRIPTION_MAX_LENGTH + 1)),
                "5000", "package description over the limit");
        assertNull(BlogPackageValidation.getPackageDurationError(
                BlogPackageValidation.PACKAGE_DURATION_MIN_MONTHS),
                "minimum package duration");
        assertNull(BlogPackageValidation.getPackageDurationError(
                BlogPackageValidation.PACKAGE_DURATION_MAX_MONTHS),
                "maximum package duration");
        assertNotNull(BlogPackageValidation.getPackageDurationError(0),
                "package duration below the limit");
        assertNotNull(BlogPackageValidation.getPackageDurationError(
                BlogPackageValidation.PACKAGE_DURATION_MAX_MONTHS + 1),
                "package duration over the limit");
    }

    private static void testNormalization() {
        assertEquals("value", BlogPackageValidation.normalize("  value  "),
                "required value normalization");
        assertNull(BlogPackageValidation.normalize(" \n "),
                "blank required value normalization");
        assertEquals("", BlogPackageValidation.normalizeOptional(null),
                "null optional value normalization");
    }

    private static String repeat(char value, int count) {
        return String.valueOf(value).repeat(count);
    }

    private static void assertNull(Object value, String message) {
        if (value != null) {
            throw new AssertionError(message + ": expected null but was " + value);
        }
    }

    private static void assertNotNull(Object value, String message) {
        if (value == null) {
            throw new AssertionError(message + ": expected a value");
        }
    }

    private static void assertContains(String value, String expected, String message) {
        if (value == null || !value.contains(expected)) {
            throw new AssertionError(message + ": expected \"" + expected
                    + "\" in \"" + value + "\"");
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": expected " + expected
                    + " but was " + actual);
        }
    }
}
