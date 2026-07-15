package utils;

import dal.UserDAO;
import dal.job.JobDAO;
import enums.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import model.Company;
import model.User;

public final class RecruiterJobAccessUtils {

    private static final String FREE_PACKAGE_NAME = "FREE";

    private RecruiterJobAccessUtils() {
    }

    public static User getAuthenticatedRecruiter(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("user") instanceof User)) {
            return null;
        }

        User user = (User) session.getAttribute("user");
        return user.getRole() == Role.RECRUITER ? user : null;
    }

    public static User getCurrentAuthenticatedRecruiter(
            HttpServletRequest request) {
        User sessionRecruiter = getAuthenticatedRecruiter(request);
        if (sessionRecruiter == null) {
            return null;
        }

        User currentRecruiter = new UserDAO()
                .getUserById(sessionRecruiter.getUserId());
        return currentRecruiter != null
                && currentRecruiter.getRole() == Role.RECRUITER
                ? currentRecruiter : null;
    }

    public static boolean canManageJob(HttpServletRequest request,
            JobDAO jobDAO, String jobId, User recruiter) {
        HttpSession session = request.getSession(false);
        String companyId = "";
        if (session != null && session.getAttribute("company") instanceof Company) {
            Company company = (Company) session.getAttribute("company");
            companyId = company.getCompanyId();
        }
        return jobDAO.canRecruiterManageJob(
                jobId, recruiter.getUserId(), companyId);
    }

    public static boolean hasAiMatchingAccess(User recruiter) {
        if (recruiter == null
                || recruiter.getRole() != Role.RECRUITER
                || recruiter.getMembershipLevel() == null
                || recruiter.getMembershipLevel().isBlank()) {
            return false;
        }

        if (FREE_PACKAGE_NAME.equalsIgnoreCase(
                recruiter.getMembershipLevel().trim())) {
            return false;
        }

        return recruiter.getMembershipExpiredAt() == null
                || recruiter.getMembershipExpiredAt().isAfter(LocalDateTime.now());
    }
}
