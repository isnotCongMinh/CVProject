package filters;

import enums.CompanyStatus;
import enums.Role;

/**
 * Dependency-free authorization regression suite.
 *
 * Run with:
 * java -ea -cp build/web/WEB-INF/classes;build/test/classes
 * filters.AuthorizationPolicyTest
 */
public final class AuthorizationPolicyTest {

    private static int assertions;

    private AuthorizationPolicyTest() {
    }

    public static void main(String[] args) {
        testCandidate();
        testGuest();
        testRecruiter();
        testAdmin();
        testRejectedRecruiter();
        testResubmit();
        System.out.println("Authorization policy: " + assertions
                + " assertions passed.");
    }

    private static void testCandidate() {
        allow(Role.CANDIDATE, null,
                "/home", "/jobs", "/job-detail", "/companies",
                "/company-detail", "/blog", "/blog/detail", "/packages",
                "/cv", "/create-cv", "/detail-cv", "/update-cv",
                "/saved-jobs", "/user-detail", "/candidate/profile");
        deny(Role.CANDIDATE, null,
                "/admin/dashboard", "/admin/blog",
                "/recruiter/dashboard", "/recruiter/blog",
                "/find-cv-detail",
                "/resubmit-company");
    }

    private static void testGuest() {
        allow(null, null,
                "/home", "/jobs", "/job-detail", "/companies",
                "/company-detail", "/blog", "/blog/detail", "/packages",
                "/login", "/register");
        deny(null, null,
                "/cv", "/create-cv", "/detail-cv", "/update-cv",
                "/saved-jobs", "/user-detail", "/candidate/profile",
                "/find-cv-detail",
                "/recruiter/dashboard", "/admin/dashboard",
                "/resubmit-company");
    }

    private static void testRecruiter() {
        allow(Role.RECRUITER, CompanyStatus.APPROVED,
                "/recruiter/dashboard", "/recruiter/blog",
                "/recruiter/job-list", "/find-cv-detail", "/logout");
        deny(Role.RECRUITER, CompanyStatus.APPROVED,
                "/home", "/jobs", "/job-detail", "/companies",
                "/company-detail", "/blog", "/blog/detail", "/packages",
                "/cv", "/detail-cv", "/candidate/profile", "/user-detail",
                "/admin/dashboard", "/resubmit-company");
    }

    private static void testAdmin() {
        allow(Role.SYSTEM_ADMIN, null,
                "/admin/dashboard", "/admin/blog", "/logout");
        deny(Role.SYSTEM_ADMIN, null,
                "/home", "/jobs", "/job-detail", "/companies",
                "/company-detail", "/blog", "/blog/detail", "/packages",
                "/cv", "/detail-cv", "/candidate/profile", "/user-detail",
                "/find-cv-detail", "/recruiter/dashboard", "/resubmit-company");
    }

    private static void testRejectedRecruiter() {
        allow(Role.RECRUITER, CompanyStatus.REJECTED,
                "/resubmit-company", "/logout");
        deny(Role.RECRUITER, CompanyStatus.REJECTED,
                "/recruiter/dashboard", "/recruiter/profile",
                "/recruiter/blog", "/home", "/cv",
                "/candidate/profile", "/admin/dashboard");
    }

    private static void testResubmit() {
        deny(null, null, "/resubmit-company");
        deny(Role.CANDIDATE, null, "/resubmit-company");
        deny(Role.SYSTEM_ADMIN, null, "/resubmit-company");
        deny(Role.RECRUITER, CompanyStatus.PENDING, "/resubmit-company");
        deny(Role.RECRUITER, CompanyStatus.APPROVED, "/resubmit-company");
        deny(Role.RECRUITER, CompanyStatus.LOCKED, "/resubmit-company");
    }

    private static void allow(
            Role role,
            CompanyStatus status,
            String... paths) {
        for (String path : paths) {
            check(true, role, status, path);
        }
    }

    private static void deny(
            Role role,
            CompanyStatus status,
            String... paths) {
        for (String path : paths) {
            check(false, role, status, path);
        }
    }

    private static void check(
            boolean expected,
            Role role,
            CompanyStatus status,
            String path) {
        boolean actual = AuthorizationPolicy.isAuthorized(path, role, status);
        assertions++;
        if (actual != expected) {
            throw new AssertionError(
                    "Expected " + (expected ? "ALLOW" : "DENY")
                    + " for role=" + role
                    + ", companyStatus=" + status
                    + ", path=" + path
                    + " but was " + (actual ? "ALLOW" : "DENY"));
        }
    }
}
