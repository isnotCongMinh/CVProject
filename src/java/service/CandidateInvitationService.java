package service;

import dal.CandidateDAO;
import dal.UserDAO;
import dal.company.CompanyDAO;
import dal.cv.CvDAO;
import dal.invitation.CandidateInvitationDAO;
import dal.invitation.CandidateInvitationDAO.PendingCreationResult;
import dal.invitation.CandidateInvitationDAO.PendingCreationStatus;
import dal.job.JobDAO;
import enums.CandidateInvitationStatus;
import enums.CompanyStatus;
import enums.CvStatus;
import enums.JobStatus;
import enums.NotificationType;
import enums.Role;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import model.Candidate;
import model.CandidateInvitation;
import model.Company;
import model.Job;
import model.User;
import model.cv.Cv;
import utils.MailUtil;
import utils.NotificationRoutes;
import utils.ValidationUtils;

public class CandidateInvitationService {

    public static final int DUPLICATE_WINDOW_HOURS = 24;
    public static final int SUBJECT_MIN_LENGTH = 5;
    public static final int SUBJECT_MAX_LENGTH = 200;
    public static final int MESSAGE_MIN_LENGTH = 10;
    public static final int MESSAGE_MAX_LENGTH = 2000;

    public enum ResultType {
        SUCCESS,
        VALIDATION_ERROR,
        UNAUTHENTICATED,
        FORBIDDEN,
        NOT_FOUND,
        DUPLICATE,
        EMAIL_FAILED,
        SYSTEM_ERROR
    }

    public record InviteCommand(
            String sessionUserId,
            String candidateId,
            String cvId,
            String jobId,
            String subject,
            String message,
            String applicationBaseUrl) {
    }

    public record InviteResult(
            ResultType type,
            String message,
            String candidateName) {

        public boolean isSuccess() {
            return type == ResultType.SUCCESS;
        }
    }

    @FunctionalInterface
    public interface EmailSender {

        boolean send(String recipient, String subject, String htmlContent);
    }

    @FunctionalInterface
    public interface NotificationSender {

        boolean send(String userId, String senderId, NotificationType type,
                String title, String message, String actionUrl);
    }

    public interface Repository {

        User findUserById(String userId);

        Company findCompanyByRecruiterId(String recruiterId);

        Candidate findCandidateById(String candidateId);

        Cv findCvById(String cvId);

        Job findJobById(String jobId);

        boolean canManageJob(String jobId, String recruiterId,
                String companyId);

        List<Job> findEligibleJobs(String recruiterId, String companyId);

        PendingCreationResult createPending(
                CandidateInvitation invitation,
                int duplicateWindowHours);

        boolean markSent(String invitationId);

        boolean markFailed(String invitationId, String failureReason);
    }

    private final Repository repository;
    private final EmailSender emailSender;
    private final NotificationSender notificationSender;

    public CandidateInvitationService() {
        this(new DefaultRepository(),
                MailUtil::sendEmailWithResult,
                new NotificationService()::send);
    }

    public CandidateInvitationService(Repository repository,
            EmailSender emailSender,
            NotificationSender notificationSender) {
        this.repository = repository;
        this.emailSender = emailSender;
        this.notificationSender = notificationSender;
    }

    public List<Job> getEligibleJobs(String sessionUserId) {
        if (isBlank(sessionUserId)) {
            return List.of();
        }
        User recruiter = repository.findUserById(sessionUserId);
        if (recruiter == null || recruiter.getRole() != Role.RECRUITER) {
            return List.of();
        }
        Company company = repository.findCompanyByRecruiterId(sessionUserId);
        if (!isApprovedCompany(company)) {
            return List.of();
        }
        return repository.findEligibleJobs(
                recruiter.getUserId(), company.getCompanyId());
    }

    public InviteResult invite(InviteCommand command) {
        if (command == null) {
            return result(ResultType.VALIDATION_ERROR,
                    "Dữ liệu lời mời không hợp lệ.");
        }
        if (isBlank(command.sessionUserId())) {
            return result(ResultType.UNAUTHENTICATED,
                    "Phiên đăng nhập không còn hợp lệ. Vui lòng đăng nhập lại.");
        }
        String validationError = validateCommand(command);
        if (validationError != null) {
            return result(ResultType.VALIDATION_ERROR, validationError);
        }

        String recruiterId = command.sessionUserId().trim();
        User recruiter = repository.findUserById(recruiterId);
        if (recruiter == null) {
            return result(ResultType.UNAUTHENTICATED,
                    "Phiên đăng nhập không còn hợp lệ. Vui lòng đăng nhập lại.");
        }
        if (recruiter.getRole() != Role.RECRUITER) {
            return result(ResultType.FORBIDDEN,
                    "Bạn không có quyền gửi lời mời ứng tuyển.");
        }

        Company company = repository.findCompanyByRecruiterId(recruiterId);
        if (company == null || isBlank(company.getCompanyId())) {
            return result(ResultType.FORBIDDEN,
                    "Tài khoản của bạn chưa có thông tin công ty.");
        }
        if (company.getStatus() != CompanyStatus.APPROVED) {
            return result(ResultType.FORBIDDEN,
                    "Công ty phải được phê duyệt trước khi gửi lời mời.");
        }

        String candidateId = command.candidateId().trim();
        Candidate candidate = repository.findCandidateById(candidateId);
        if (candidate == null || isBlank(candidate.getUserId())) {
            return result(ResultType.NOT_FOUND,
                    "Không tìm thấy ứng viên được chọn.");
        }
        User candidateUser = repository.findUserById(candidate.getUserId());
        if (candidateUser == null || candidateUser.getRole() != Role.CANDIDATE) {
            return result(ResultType.NOT_FOUND,
                    "Không tìm thấy tài khoản ứng viên hợp lệ.");
        }

        Cv cv = repository.findCvById(command.cvId().trim());
        if (cv == null) {
            return result(ResultType.NOT_FOUND,
                    "Không tìm thấy CV được chọn.");
        }
        if (!candidateId.equals(cv.getCandidateId())) {
            return result(ResultType.FORBIDDEN,
                    "CV không thuộc ứng viên được chọn.");
        }
        if (cv.getStatus() != CvStatus.PUBLIC) {
            return result(ResultType.FORBIDDEN,
                    "CV này không còn ở trạng thái công khai.");
        }

        String recipientEmail = normalize(candidateUser.getEmail());
        String emailError = ValidationUtils.getEmailError(
                recipientEmail, "Email ứng viên");
        if (emailError != null) {
            return result(ResultType.VALIDATION_ERROR, emailError);
        }

        String jobId = command.jobId().trim();
        Job job = repository.findJobById(jobId);
        InviteResult jobError = validateJob(
                job, recruiterId, company.getCompanyId());
        if (jobError != null) {
            return jobError;
        }

        String subject = command.subject().trim();
        String recruiterMessage = command.message().trim();
        CandidateInvitation invitation = createPendingInvitation(
                recruiterId, candidateId, cv.getCvId(), jobId,
                company.getCompanyId(), recipientEmail, subject,
                recruiterMessage);
        PendingCreationResult creation = repository.createPending(
                invitation,
                DUPLICATE_WINDOW_HOURS);

        if (creation == null || creation.status() == PendingCreationStatus.ERROR) {
            return result(ResultType.SYSTEM_ERROR,
                    "Không thể lưu lời mời lúc này. Vui lòng thử lại sau.");
        }
        if (creation.status() == PendingCreationStatus.DUPLICATE) {
            return result(ResultType.DUPLICATE,
                    "Bạn đã gửi lời mời ứng viên này cho công việc đã chọn gần đây.");
        }

        String candidateName = firstNonBlank(
                cv.getFullName(), candidateUser.getFullName(), "ứng viên");
        String jobDetailPath = NotificationRoutes.candidateJobDetail(jobId);
        String jobDetailUrl = buildAbsoluteUrl(
                command.applicationBaseUrl(), jobDetailPath);
        String emailBody = buildEmailBody(
                candidateName,
                firstNonBlank(recruiter.getFullName(), "Nhà tuyển dụng"),
                firstNonBlank(company.getCompanyName(), "Công ty"),
                job.getTitle(),
                recruiterMessage,
                jobDetailUrl);

        boolean emailSent;
        try {
            emailSent = emailSender.send(
                    recipientEmail, subject, emailBody);
        } catch (RuntimeException e) {
            emailSent = false;
            System.err.println("Candidate invitation email failed: "
                    + e.getClass().getSimpleName());
        }

        if (!emailSent) {
            repository.markFailed(
                    invitation.getInvitationId(), "SMTP_SEND_FAILED");
            return new InviteResult(
                    ResultType.EMAIL_FAILED,
                    "Không thể gửi email lời mời lúc này. Vui lòng thử lại sau.",
                    candidateName);
        }

        if (!repository.markSent(invitation.getInvitationId())) {
            System.err.println("Invitation email was sent but status could "
                    + "not be changed to SENT. Invitation: "
                    + invitation.getInvitationId());
            return new InviteResult(
                    ResultType.SYSTEM_ERROR,
                    "Email có thể đã được gửi nhưng hệ thống chưa thể hoàn tất "
                    + "lịch sử lời mời. Vui lòng không gửi lại ngay.",
                    candidateName);
        }

        boolean notificationCreated = false;
        try {
            notificationCreated = notificationSender.send(
                    candidateUser.getUserId(),
                    recruiter.getUserId(),
                    NotificationType.JOB_INVITATION,
                    "Bạn nhận được lời mời ứng tuyển",
                    firstNonBlank(company.getCompanyName(), "Một công ty")
                    + " đã mời bạn ứng tuyển vị trí "
                    + firstNonBlank(job.getTitle(), "đang tuyển") + ".",
                    jobDetailPath);
        } catch (RuntimeException e) {
            System.err.println("Candidate invitation notification failed: "
                    + e.getClass().getSimpleName());
        }
        if (!notificationCreated) {
            System.err.println("Invitation email sent, but candidate "
                    + "notification could not be created. Invitation: "
                    + invitation.getInvitationId());
        }

        return new InviteResult(
                ResultType.SUCCESS,
                "Đã gửi lời mời ứng tuyển đến " + candidateName + ".",
                candidateName);
    }

    public static String validateCommand(InviteCommand command) {
        if (command == null) {
            return "Dữ liệu lời mời không hợp lệ.";
        }
        if (isBlank(command.sessionUserId())) {
            return "Phiên đăng nhập không còn hợp lệ. Vui lòng đăng nhập lại.";
        }
        if (isBlank(command.candidateId())) {
            return "Vui lòng chọn ứng viên.";
        }
        if (isBlank(command.cvId())) {
            return "Vui lòng chọn CV.";
        }
        if (isBlank(command.jobId())) {
            return "Vui lòng chọn công việc cần mời.";
        }

        String subject = normalize(command.subject());
        if (isBlank(subject)) {
            return "Tiêu đề email không được để trống.";
        }
        if (subject.length() < SUBJECT_MIN_LENGTH
                || subject.length() > SUBJECT_MAX_LENGTH) {
            return "Tiêu đề email phải từ " + SUBJECT_MIN_LENGTH
                    + " đến " + SUBJECT_MAX_LENGTH + " ký tự.";
        }
        if (subject.indexOf('\r') >= 0 || subject.indexOf('\n') >= 0) {
            return "Tiêu đề email không được chứa ký tự xuống dòng.";
        }

        String message = normalize(command.message());
        if (isBlank(message)) {
            return "Nội dung lời mời không được để trống.";
        }
        if (message.length() < MESSAGE_MIN_LENGTH
                || message.length() > MESSAGE_MAX_LENGTH) {
            return "Nội dung lời mời phải từ " + MESSAGE_MIN_LENGTH
                    + " đến " + MESSAGE_MAX_LENGTH + " ký tự.";
        }
        return null;
    }

    public static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '&' ->
                    escaped.append("&amp;");
                case '<' ->
                    escaped.append("&lt;");
                case '>' ->
                    escaped.append("&gt;");
                case '"' ->
                    escaped.append("&quot;");
                case '\'' ->
                    escaped.append("&#39;");
                default ->
                    escaped.append(character);
            }
        }
        return escaped.toString();
    }

    private InviteResult validateJob(Job job, String recruiterId,
            String companyId) {
        if (job == null) {
            return result(ResultType.NOT_FOUND,
                    "Không tìm thấy công việc được chọn.");
        }
        if (!companyId.equals(job.getCompanyId())) {
            return result(ResultType.FORBIDDEN,
                    "Công việc không thuộc công ty của bạn.");
        }
        if (!repository.canManageJob(
                job.getJobId(), recruiterId, companyId)) {
            return result(ResultType.FORBIDDEN,
                    "Bạn không có quyền sử dụng công việc này.");
        }
        if (job.getStatus() != JobStatus.APPROVE) {
            return result(ResultType.FORBIDDEN,
                    "Công việc chưa được phê duyệt hoặc không còn hoạt động.");
        }
        if (job.getExpiredAt() == null
                || !job.getExpiredAt().isAfter(LocalDateTime.now())) {
            return result(ResultType.FORBIDDEN,
                    "Công việc đã hết hạn hoặc không có hạn tuyển dụng hợp lệ.");
        }
        return null;
    }

    private CandidateInvitation createPendingInvitation(
            String recruiterId, String candidateId, String cvId,
            String jobId, String companyId, String recipientEmail,
            String subject, String message) {
        CandidateInvitation invitation = new CandidateInvitation();
        invitation.setInvitationId(UUID.randomUUID().toString());
        invitation.setRecruiterId(recruiterId);
        invitation.setCandidateId(candidateId);
        invitation.setCvId(cvId);
        invitation.setJobId(jobId);
        invitation.setCompanyId(companyId);
        invitation.setRecipientEmail(recipientEmail);
        invitation.setSubject(subject);
        invitation.setMessage(message);
        invitation.setStatus(CandidateInvitationStatus.PENDING);
        return invitation;
    }

    private String buildEmailBody(String candidateName, String recruiterName,
            String companyName, String jobTitle, String recruiterMessage,
            String jobDetailUrl) {
        String safeMessage = escapeHtml(recruiterMessage)
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replace("\n", "<br>");
        return """
                <div style="font-family:Arial,sans-serif;line-height:1.6;color:#1e293b">
                  <h2 style="color:#2563eb">Lời mời ứng tuyển từ CV Project</h2>
                  <p>Xin chào <strong>%s</strong>,</p>
                  <p>Nhà tuyển dụng <strong>%s</strong> từ
                     <strong>%s</strong> đã xem CV công khai của bạn và muốn
                     mời bạn ứng tuyển vào vị trí:</p>
                  <p style="font-size:18px"><strong>%s</strong></p>
                  <p><strong>Lời nhắn từ nhà tuyển dụng:</strong><br>%s</p>
                  <p>
                    <a href="%s" style="display:inline-block;padding:10px 18px;
                       background:#2563eb;color:#fff;text-decoration:none;
                       border-radius:8px">Xem chi tiết công việc</a>
                  </p>
                  <p>Bạn có thể đăng nhập vào CV Project để xem thông tin và
                     ứng tuyển.</p>
                  <p style="color:#64748b">Đây là email được gửi tự động từ
                     hệ thống CV Project.</p>
                  <p>Trân trọng,<br><strong>CV Project</strong></p>
                </div>
                """.formatted(
                escapeHtml(candidateName),
                escapeHtml(recruiterName),
                escapeHtml(companyName),
                escapeHtml(jobTitle),
                safeMessage,
                escapeHtml(jobDetailUrl));
    }

    private String buildAbsoluteUrl(String applicationBaseUrl,
            String applicationPath) {
        String baseUrl = normalize(applicationBaseUrl);
        if (baseUrl == null) {
            return applicationPath;
        }
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + applicationPath;
    }

    private InviteResult result(ResultType type, String message) {
        return new InviteResult(type, message, null);
    }

    private static boolean isApprovedCompany(Company company) {
        return company != null
                && !isBlank(company.getCompanyId())
                && company.getStatus() == CompanyStatus.APPROVED;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (!isBlank(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static final class DefaultRepository implements Repository {

        private final UserDAO userDAO = new UserDAO();
        private final CompanyDAO companyDAO = new CompanyDAO();
        private final CandidateDAO candidateDAO = new CandidateDAO();
        private final CvDAO cvDAO = new CvDAO();
        private final JobDAO jobDAO = new JobDAO();
        private final CandidateInvitationDAO invitationDAO
                = new CandidateInvitationDAO();

        @Override
        public User findUserById(String userId) {
            return userDAO.getUserById(userId);
        }

        @Override
        public Company findCompanyByRecruiterId(String recruiterId) {
            return companyDAO.getDetailCompanyByUserId(recruiterId);
        }

        @Override
        public Candidate findCandidateById(String candidateId) {
            return candidateDAO.getCandidateById(candidateId);
        }

        @Override
        public Cv findCvById(String cvId) {
            return cvDAO.getDetailCv(cvId);
        }

        @Override
        public Job findJobById(String jobId) {
            return jobDAO.getJobById(jobId);
        }

        @Override
        public boolean canManageJob(String jobId, String recruiterId,
                String companyId) {
            return jobDAO.canRecruiterManageJob(
                    jobId, recruiterId, companyId);
        }

        @Override
        public List<Job> findEligibleJobs(
                String recruiterId, String companyId) {
            return invitationDAO.getEligibleJobs(recruiterId, companyId);
        }

        @Override
        public PendingCreationResult createPending(
                CandidateInvitation invitation,
                int duplicateWindowHours) {
            return invitationDAO.createPendingIfNotRecent(
                    invitation, duplicateWindowHours);
        }

        @Override
        public boolean markSent(String invitationId) {
            return invitationDAO.markSent(invitationId);
        }

        @Override
        public boolean markFailed(
                String invitationId, String failureReason) {
            return invitationDAO.markFailed(invitationId, failureReason);
        }
    }
}
