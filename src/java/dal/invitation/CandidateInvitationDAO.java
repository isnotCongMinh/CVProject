package dal.invitation;

import dal.DAO;
import enums.CandidateInvitationStatus;
import enums.JobStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.CandidateInvitation;
import model.Job;

public class CandidateInvitationDAO extends DAO {

    public enum PendingCreationStatus {
        CREATED,
        DUPLICATE,
        ERROR
    }

    public record PendingCreationResult(
            PendingCreationStatus status,
            String invitationId) {
    }

    public CandidateInvitationDAO() {
        super();
    }

    public CandidateInvitationDAO(Connection connection) {
        super(connection);
    }

    public List<Job> getEligibleJobs(String recruiterId, String companyId) {
        List<Job> jobs = new ArrayList<>();
        if (isBlank(recruiterId) || isBlank(companyId) || connection == null) {
            return jobs;
        }

        String sql = """
                SELECT job_id, company_id, user_created, title, expired_at,
                       status
                FROM tb_jobs
                WHERE company_id = ?
                  AND (user_created = ? OR company_id = ?)
                  AND UPPER(status) = ?
                  AND expired_at > GETDATE()
                ORDER BY created_at DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, companyId);
            ps.setString(2, recruiterId);
            ps.setString(3, companyId);
            ps.setString(4, JobStatus.APPROVE.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Job job = new Job();
                    job.setJobId(rs.getString("job_id"));
                    job.setCompanyId(rs.getString("company_id"));
                    job.setUserCreated(rs.getString("user_created"));
                    job.setTitle(rs.getString("title"));
                    Timestamp expiredAt = rs.getTimestamp("expired_at");
                    if (expiredAt != null) {
                        job.setExpiredAt(expiredAt.toLocalDateTime());
                    }
                    String statusValue = rs.getString("status");
                    if (statusValue != null) {
                        job.setStatus(JobStatus.fromValue(statusValue));
                    }
                    jobs.add(job);
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Unable to load eligible invitation jobs: "
                    + e.getMessage());
        }
        return jobs;
    }

    public PendingCreationResult createPendingIfNotRecent(
            CandidateInvitation invitation,
            int duplicateWindowHours) {
        if (invitation == null || duplicateWindowHours <= 0
                || connection == null) {
            return new PendingCreationResult(
                    PendingCreationStatus.ERROR, null);
        }

        String duplicateSql = """
                SELECT TOP (1) invitation_id
                FROM tb_candidate_invitations WITH (UPDLOCK, HOLDLOCK)
                WHERE recruiter_id = ?
                  AND candidate_id = ?
                  AND job_id = ?
                  AND created_at >= DATEADD(HOUR, ?, SYSUTCDATETIME())
                  AND status IN (?, ?)
                ORDER BY created_at DESC
                """;
        String insertSql = """
                INSERT INTO tb_candidate_invitations
                    (invitation_id, recruiter_id, candidate_id, cv_id, job_id,
                     company_id, recipient_email, subject, message, status,
                     created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, SYSUTCDATETIME(),
                        SYSUTCDATETIME())
                """;

        boolean originalAutoCommit = true;
        int originalIsolation = Connection.TRANSACTION_READ_COMMITTED;
        try {
            originalAutoCommit = connection.getAutoCommit();
            originalIsolation = connection.getTransactionIsolation();
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

            try (PreparedStatement ps = connection.prepareStatement(duplicateSql)) {
                ps.setString(1, invitation.getRecruiterId());
                ps.setString(2, invitation.getCandidateId());
                ps.setString(3, invitation.getJobId());
                ps.setInt(4, -duplicateWindowHours);
                ps.setString(5, CandidateInvitationStatus.PENDING.name());
                ps.setString(6, CandidateInvitationStatus.SENT.name());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        connection.rollback();
                        return new PendingCreationResult(
                                PendingCreationStatus.DUPLICATE, null);
                    }
                }
            }

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
                ps.setString(1, invitation.getInvitationId());
                ps.setString(2, invitation.getRecruiterId());
                ps.setString(3, invitation.getCandidateId());
                ps.setString(4, invitation.getCvId());
                ps.setString(5, invitation.getJobId());
                ps.setString(6, invitation.getCompanyId());
                ps.setString(7, invitation.getRecipientEmail());
                ps.setString(8, invitation.getSubject());
                ps.setString(9, invitation.getMessage());
                ps.setString(10, CandidateInvitationStatus.PENDING.name());
                if (ps.executeUpdate() != 1) {
                    connection.rollback();
                    return new PendingCreationResult(
                            PendingCreationStatus.ERROR, null);
                }
            }

            connection.commit();
            return new PendingCreationResult(
                    PendingCreationStatus.CREATED,
                    invitation.getInvitationId());
        } catch (SQLException e) {
            rollbackQuietly();
            System.err.println("Unable to create candidate invitation: "
                    + e.getMessage());
            return new PendingCreationResult(
                    PendingCreationStatus.ERROR, null);
        } finally {
            restoreConnection(originalAutoCommit, originalIsolation);
        }
    }

    public boolean markSent(String invitationId) {
        String sql = """
                UPDATE tb_candidate_invitations
                SET status = ?, sent_at = SYSUTCDATETIME(),
                    updated_at = SYSUTCDATETIME(), failure_reason = NULL
                WHERE invitation_id = ? AND status = ?
                """;
        return updateStatus(sql, invitationId,
                CandidateInvitationStatus.SENT, null);
    }

    public boolean markFailed(String invitationId, String failureReason) {
        String sql = """
                UPDATE tb_candidate_invitations
                SET status = ?, failure_reason = ?,
                    updated_at = SYSUTCDATETIME()
                WHERE invitation_id = ? AND status = ?
                """;
        return updateStatus(sql, invitationId,
                CandidateInvitationStatus.FAILED, failureReason);
    }

    private boolean updateStatus(String sql, String invitationId,
            CandidateInvitationStatus statusValue, String failureReason) {
        if (isBlank(invitationId) || connection == null) {
            return false;
        }
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, statusValue.name());
            if (statusValue == CandidateInvitationStatus.FAILED) {
                ps.setString(2, truncate(failureReason, 500));
                ps.setString(3, invitationId);
                ps.setString(4, CandidateInvitationStatus.PENDING.name());
            } else {
                ps.setString(2, invitationId);
                ps.setString(3, CandidateInvitationStatus.PENDING.name());
            }
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Unable to update candidate invitation status: "
                    + e.getMessage());
            return false;
        }
    }

    private void rollbackQuietly() {
        try {
            if (connection != null) {
                connection.rollback();
            }
        } catch (SQLException ignored) {
            // The original database error is the useful failure to retain.
        }
    }

    private void restoreConnection(boolean autoCommit, int isolation) {
        if (connection == null) {
            return;
        }
        try {
            connection.setTransactionIsolation(isolation);
            connection.setAutoCommit(autoCommit);
        } catch (SQLException e) {
            System.err.println("Unable to restore invitation connection: "
                    + e.getMessage());
        }
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength
                ? value : value.substring(0, maxLength);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
