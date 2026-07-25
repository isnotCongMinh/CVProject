package service;

import dal.invitation.CandidateInvitationDAO.PendingCreationResult;
import dal.invitation.CandidateInvitationDAO.PendingCreationStatus;
import enums.CompanyStatus;
import enums.CvStatus;
import enums.JobStatus;
import enums.NotificationType;
import enums.Role;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Candidate;
import model.CandidateInvitation;
import model.Company;
import model.Job;
import model.User;
import model.cv.Cv;
import service.CandidateInvitationService.EmailSender;
import service.CandidateInvitationService.InviteCommand;
import service.CandidateInvitationService.InviteResult;
import service.CandidateInvitationService.NotificationSender;
import service.CandidateInvitationService.Repository;
import service.CandidateInvitationService.ResultType;

public final class CandidateInvitationServiceRegressionTest {

    private CandidateInvitationServiceRegressionTest() {
    }

    public static void main(String[] args) {
        testSuccessfulInvitation();
        testUnauthenticated();
        testNonRecruiter();
        testCompanyNotApproved();
        testCandidateNotFound();
        testCvNotFound();
        testCvNotPublic();
        testCvBelongsToAnotherCandidate();
        testJobNotFound();
        testJobBelongsToAnotherCompany();
        testExpiredJob();
        testInactiveJob();
        testBlankSubject();
        testSubjectTooLong();
        testBlankMessage();
        testMessageTooLong();
        testCandidateEmailMissing();
        testSmtpFailure();
        testDoubleClick();
        testRecentDuplicate();
        testVietnameseContent();
        testDangerousHtmlEscaped();
        testSelectedJobIsUsed();
        testNotificationOnlyAfterSuccessfulEmail();
        System.out.println("Candidate invitation regressions passed (24 cases).");
    }

    private static void testSuccessfulInvitation() {
        Fixture fixture = new Fixture();
        InviteResult result = fixture.service().invite(validCommand());
        assertEquals(ResultType.SUCCESS, result.type(), "TC1 result");
        assertEquals(1, fixture.email.calls, "TC1 email");
        assertTrue(fixture.repository.sent, "TC1 SENT status");
        assertEquals(1, fixture.notification.calls, "TC1 notification");
    }

    private static void testUnauthenticated() {
        Fixture fixture = new Fixture();
        InviteCommand command = new InviteCommand(
                null, "candidate-1", "cv-1", "job-1",
                "Tiêu đề hợp lệ", "Nội dung lời mời hợp lệ.", "https://app");
        InviteResult result = fixture.service().invite(command);
        assertEquals(ResultType.UNAUTHENTICATED, result.type(), "TC2 result");
        assertEquals(0, fixture.email.calls, "TC2 email");
    }

    private static void testNonRecruiter() {
        Fixture fixture = new Fixture();
        fixture.repository.recruiter.setRole(Role.CANDIDATE);
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC3");
    }

    private static void testCompanyNotApproved() {
        Fixture fixture = new Fixture();
        fixture.repository.company.setStatus(CompanyStatus.PENDING);
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC4");
    }

    private static void testCandidateNotFound() {
        Fixture fixture = new Fixture();
        fixture.repository.candidate = null;
        assertBlocked(fixture, ResultType.NOT_FOUND, "TC5");
    }

    private static void testCvNotFound() {
        Fixture fixture = new Fixture();
        fixture.repository.cv = null;
        assertBlocked(fixture, ResultType.NOT_FOUND, "TC6");
    }

    private static void testCvNotPublic() {
        Fixture fixture = new Fixture();
        fixture.repository.cv.setStatus(CvStatus.PRIVATE);
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC7");
    }

    private static void testCvBelongsToAnotherCandidate() {
        Fixture fixture = new Fixture();
        fixture.repository.cv.setCandidateId("candidate-other");
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC8");
    }

    private static void testJobNotFound() {
        Fixture fixture = new Fixture();
        fixture.repository.job = null;
        assertBlocked(fixture, ResultType.NOT_FOUND, "TC9");
    }

    private static void testJobBelongsToAnotherCompany() {
        Fixture fixture = new Fixture();
        fixture.repository.job.setCompanyId("company-other");
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC10");
    }

    private static void testExpiredJob() {
        Fixture fixture = new Fixture();
        fixture.repository.job.setExpiredAt(LocalDateTime.now().minusMinutes(1));
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC11");
    }

    private static void testInactiveJob() {
        Fixture fixture = new Fixture();
        fixture.repository.job.setStatus(JobStatus.PENDING);
        assertBlocked(fixture, ResultType.FORBIDDEN, "TC12");
    }

    private static void testBlankSubject() {
        Fixture fixture = new Fixture();
        InviteCommand command = withSubject("   ");
        assertValidationBlocked(fixture, command, "TC13");
    }

    private static void testSubjectTooLong() {
        Fixture fixture = new Fixture();
        InviteCommand command = withSubject(
                "x".repeat(CandidateInvitationService.SUBJECT_MAX_LENGTH + 1));
        assertValidationBlocked(fixture, command, "TC14");
    }

    private static void testBlankMessage() {
        Fixture fixture = new Fixture();
        InviteCommand command = withMessage("   ");
        assertValidationBlocked(fixture, command, "TC15");
    }

    private static void testMessageTooLong() {
        Fixture fixture = new Fixture();
        InviteCommand command = withMessage(
                "x".repeat(CandidateInvitationService.MESSAGE_MAX_LENGTH + 1));
        assertValidationBlocked(fixture, command, "TC16");
    }

    private static void testCandidateEmailMissing() {
        Fixture fixture = new Fixture();
        fixture.repository.candidateUser.setEmail(" ");
        assertBlocked(fixture, ResultType.VALIDATION_ERROR, "TC17");
    }

    private static void testSmtpFailure() {
        Fixture fixture = new Fixture();
        fixture.email.result = false;
        InviteResult result = fixture.service().invite(validCommand());
        assertEquals(ResultType.EMAIL_FAILED, result.type(), "TC18 result");
        assertTrue(fixture.repository.failed, "TC18 FAILED status");
        assertTrue(!fixture.repository.sent, "TC18 not SENT");
        assertEquals(0, fixture.notification.calls, "TC18 notification");
    }

    private static void testDoubleClick() {
        Fixture fixture = new Fixture();
        fixture.repository.creationStatuses.add(PendingCreationStatus.CREATED);
        fixture.repository.creationStatuses.add(PendingCreationStatus.DUPLICATE);
        InviteResult first = fixture.service().invite(validCommand());
        InviteResult second = fixture.service().invite(validCommand());
        assertEquals(ResultType.SUCCESS, first.type(), "TC19 first");
        assertEquals(ResultType.DUPLICATE, second.type(), "TC19 second");
        assertEquals(1, fixture.email.calls, "TC19 email once");
    }

    private static void testRecentDuplicate() {
        Fixture fixture = new Fixture();
        fixture.repository.creationStatuses.add(PendingCreationStatus.DUPLICATE);
        InviteResult result = fixture.service().invite(validCommand());
        assertEquals(ResultType.DUPLICATE, result.type(), "TC20 result");
        assertEquals(0, fixture.email.calls, "TC20 email");
    }

    private static void testVietnameseContent() {
        Fixture fixture = new Fixture();
        InviteCommand command = withMessage(
                "Mời bạn ứng tuyển vị trí kỹ sư phần mềm tại Hà Nội.");
        InviteResult result = fixture.service().invite(command);
        assertEquals(ResultType.SUCCESS, result.type(), "TC21 result");
        assertContains(fixture.email.html, "kỹ sư phần mềm", "TC21 body");
    }

    private static void testDangerousHtmlEscaped() {
        Fixture fixture = new Fixture();
        InviteCommand command = withMessage(
                "<script>alert('x')</script> Nội dung lời mời hợp lệ.");
        InviteResult result = fixture.service().invite(command);
        assertEquals(ResultType.SUCCESS, result.type(), "TC22 result");
        assertTrue(!fixture.email.html.contains("<script>"),
                "TC22 raw script absent");
        assertContains(fixture.email.html, "&lt;script&gt;",
                "TC22 script escaped");
    }

    private static void testSelectedJobIsUsed() {
        Fixture fixture = new Fixture();
        fixture.repository.job.setTitle("Backend Engineer");
        fixture.service().invite(validCommand());
        assertContains(fixture.email.html, "Backend Engineer",
                "TC23 email job");
        assertEquals("/job-detail?id=job-1", fixture.notification.actionUrl,
                "TC23 notification URL");
    }

    private static void testNotificationOnlyAfterSuccessfulEmail() {
        Fixture failed = new Fixture();
        failed.email.result = false;
        failed.service().invite(validCommand());
        assertEquals(0, failed.notification.calls,
                "TC24 failed notification");

        Fixture succeeded = new Fixture();
        succeeded.service().invite(validCommand());
        assertEquals(1, succeeded.notification.calls,
                "TC24 success notification");
    }

    private static void assertBlocked(Fixture fixture,
            ResultType expected, String name) {
        InviteResult result = fixture.service().invite(validCommand());
        assertEquals(expected, result.type(), name + " result");
        assertEquals(0, fixture.email.calls, name + " email");
        assertEquals(0, fixture.notification.calls, name + " notification");
    }

    private static void assertValidationBlocked(Fixture fixture,
            InviteCommand command, String name) {
        InviteResult result = fixture.service().invite(command);
        assertEquals(ResultType.VALIDATION_ERROR, result.type(),
                name + " result");
        assertEquals(0, fixture.email.calls, name + " email");
    }

    private static InviteCommand validCommand() {
        return new InviteCommand(
                "recruiter-1",
                "candidate-1",
                "cv-1",
                "job-1",
                "[CV Project] Lời mời ứng tuyển",
                "Chúng tôi muốn mời bạn ứng tuyển vị trí phù hợp.",
                "https://cvproject.example/app");
    }

    private static InviteCommand withSubject(String subject) {
        InviteCommand valid = validCommand();
        return new InviteCommand(
                valid.sessionUserId(), valid.candidateId(), valid.cvId(),
                valid.jobId(), subject, valid.message(),
                valid.applicationBaseUrl());
    }

    private static InviteCommand withMessage(String message) {
        InviteCommand valid = validCommand();
        return new InviteCommand(
                valid.sessionUserId(), valid.candidateId(), valid.cvId(),
                valid.jobId(), valid.subject(), message,
                valid.applicationBaseUrl());
    }

    private static final class Fixture {

        private final FakeRepository repository = new FakeRepository();
        private final FakeEmailSender email = new FakeEmailSender();
        private final FakeNotificationSender notification
                = new FakeNotificationSender();

        private CandidateInvitationService service() {
            return new CandidateInvitationService(
                    repository, email, notification);
        }
    }

    private static final class FakeRepository implements Repository {

        private final User recruiter = user(
                "recruiter-1", "Nhà tuyển dụng", "recruiter@example.com",
                Role.RECRUITER);
        private final User candidateUser = user(
                "candidate-user-1", "Ứng viên", "candidate@example.com",
                Role.CANDIDATE);
        private Company company = company();
        private Candidate candidate = candidate();
        private Cv cv = cv();
        private Job job = job();
        private boolean canManage = true;
        private boolean sent;
        private boolean failed;
        private final List<PendingCreationStatus> creationStatuses
                = new ArrayList<>();
        private int creationIndex;

        @Override
        public User findUserById(String userId) {
            if ("recruiter-1".equals(userId)) {
                return recruiter;
            }
            if ("candidate-user-1".equals(userId)) {
                return candidateUser;
            }
            return null;
        }

        @Override
        public Company findCompanyByRecruiterId(String recruiterId) {
            return company;
        }

        @Override
        public Candidate findCandidateById(String candidateId) {
            return candidate;
        }

        @Override
        public Cv findCvById(String cvId) {
            return cv;
        }

        @Override
        public Job findJobById(String jobId) {
            return job;
        }

        @Override
        public boolean canManageJob(String jobId, String recruiterId,
                String companyId) {
            return canManage;
        }

        @Override
        public List<Job> findEligibleJobs(
                String recruiterId, String companyId) {
            return job == null ? List.of() : List.of(job);
        }

        @Override
        public PendingCreationResult createPending(
                CandidateInvitation invitation,
                int duplicateWindowHours) {
            PendingCreationStatus status = creationIndex
                    < creationStatuses.size()
                    ? creationStatuses.get(creationIndex++)
                    : PendingCreationStatus.CREATED;
            return new PendingCreationResult(
                    status,
                    status == PendingCreationStatus.CREATED
                            ? invitation.getInvitationId() : null);
        }

        @Override
        public boolean markSent(String invitationId) {
            sent = true;
            return true;
        }

        @Override
        public boolean markFailed(String invitationId, String failureReason) {
            failed = true;
            return true;
        }
    }

    private static final class FakeEmailSender implements EmailSender {

        private int calls;
        private boolean result = true;
        private String html;

        @Override
        public boolean send(String recipient, String subject,
                String htmlContent) {
            calls++;
            html = htmlContent;
            return result;
        }
    }

    private static final class FakeNotificationSender
            implements NotificationSender {

        private int calls;
        private String actionUrl;

        @Override
        public boolean send(String userId, String senderId,
                NotificationType type, String title, String message,
                String actionUrl) {
            calls++;
            this.actionUrl = actionUrl;
            return true;
        }
    }

    private static User user(String id, String fullName, String email,
            Role role) {
        User user = new User();
        user.setUserId(id);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setRole(role);
        return user;
    }

    private static Company company() {
        Company company = new Company();
        company.setCompanyId("company-1");
        company.setUserCreated("recruiter-1");
        company.setCompanyName("CV Project Company");
        company.setStatus(CompanyStatus.APPROVED);
        return company;
    }

    private static Candidate candidate() {
        Candidate candidate = new Candidate();
        candidate.setCandidateId("candidate-1");
        candidate.setUserId("candidate-user-1");
        return candidate;
    }

    private static Cv cv() {
        Cv cv = new Cv();
        cv.setCvId("cv-1");
        cv.setCandidateId("candidate-1");
        cv.setFullName("Ứng viên");
        cv.setStatus(CvStatus.PUBLIC);
        return cv;
    }

    private static Job job() {
        Job job = new Job();
        job.setJobId("job-1");
        job.setCompanyId("company-1");
        job.setUserCreated("recruiter-1");
        job.setTitle("Java Developer");
        job.setStatus(JobStatus.APPROVE);
        job.setExpiredAt(LocalDateTime.now().plusDays(1));
        return job;
    }

    private static void assertEquals(Object expected, Object actual,
            String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": expected=" + expected
                    + ", actual=" + actual);
        }
    }

    private static void assertContains(String actual, String expectedPart,
            String message) {
        if (actual == null || !actual.contains(expectedPart)) {
            throw new AssertionError(message + ": expected to contain "
                    + expectedPart + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
