package utils;

import dal.UserDAO;
import enums.Role;
import java.time.LocalDateTime;
import model.User;

public final class CandidateAiMatchingPreviewAccessUtils {

    private static final String FREE_PACKAGE_NAME = "FREE";

    private CandidateAiMatchingPreviewAccessUtils() {
    }

    public static boolean hasAccess(User sessionCandidate) {
        if (sessionCandidate == null
                || sessionCandidate.getRole() != Role.CANDIDATE
                || sessionCandidate.getUserId() == null
                || sessionCandidate.getUserId().isBlank()) {
            return false;
        }

        User currentCandidate = new UserDAO()
                .getUserById(sessionCandidate.getUserId());
        return isEligibleMembership(currentCandidate);
    }

    public static boolean isEligibleMembership(User candidate) {
        if (candidate == null
                || candidate.getRole() != Role.CANDIDATE
                || candidate.getMembershipLevel() == null
                || candidate.getMembershipLevel().isBlank()) {
            return false;
        }

        if (FREE_PACKAGE_NAME.equalsIgnoreCase(
                candidate.getMembershipLevel().trim())) {
            return false;
        }

        return candidate.getMembershipExpiredAt() == null
                || candidate.getMembershipExpiredAt()
                        .isAfter(LocalDateTime.now());
    }
}
