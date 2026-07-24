package filters;

import enums.CompanyStatus;
import enums.Role;

/**
 * Central route policy kept independent from servlet/DAO code so the complete
 * role matrix can be regression tested without a running application server.
 */
public final class AuthorizationPolicy {

    private AuthorizationPolicy() {
    }

    public static boolean isAuthorized(
            String path,
            Role role,
            CompanyStatus companyStatus) {
        if (path == null) {
            return false;
        }

        if (role == Role.RECRUITER
                && companyStatus == CompanyStatus.REJECTED) {
            return path.equals("/resubmit-company")
                    || path.equals("/logout");
        }

        if (path.equals("/resubmit-company")) {
            return false;
        }

        if (path.startsWith("/admin/")) {
            return role == Role.SYSTEM_ADMIN;
        }

        if (path.startsWith("/recruiter/")) {
            return role == Role.RECRUITER;
        }

        if (path.equals("/find-cv-detail")) {
            return role == Role.RECRUITER;
        }

        if (path.startsWith("/candidate/")
                || isCandidateOnlyPage(path)) {
            return role == Role.CANDIDATE;
        }

        if (isGuestContentPage(path)) {
            return role == null || role == Role.CANDIDATE;
        }

        return true;
    }

    static boolean isCandidateOnlyPage(String path) {
        return path.equals("/cv")
                || path.equals("/create-cv")
                || path.equals("/detail-cv")
                || path.equals("/update-cv")
                || path.equals("/saved-jobs")
                || path.equals("/user-detail")
                || path.equals("/blog/new")
                || path.equals("/blog/create")
                || path.equals("/blog/edit")
                || path.equals("/blog/update")
                || path.equals("/blog/delete");
    }

    static boolean isGuestContentPage(String path) {
        return path.equals("/home")
                || path.equals("/jobs")
                || path.equals("/job-detail")
                || path.equals("/companies")
                || path.equals("/company-detail")
                || path.equals("/blog")
                || path.equals("/blog/detail")
                || path.equals("/packages");
    }
}
