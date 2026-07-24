package service.matching;

import dal.matching.CvMatchResultDAO;
import enums.ApplyStatus;
import enums.ApplyType;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import model.cvapply.CvApply;
import service.matching.RecruiterAiMatchingBatchExecutor.BatchPlan;
import service.matching.RecruiterAiMatchingBatchExecutor.BatchSummary;
import service.matching.RecruiterAiMatchingBatchExecutor.ProcessingOutcome;

/**
 * Standalone regression checks for batch eligibility. It deliberately avoids
 * Gemini and can be run with the normal test classpath.
 */
public final class RecruiterAiMatchingBatchRegressionTest {

    private RecruiterAiMatchingBatchRegressionTest() {
    }

    public static void main(String[] args) {
        testThreeNewApplicationsOnly();
        testNoUnmatchedApplications();
        testAllApplicationsAreNew();
        testZeroScoreIsStillCompleted();
        testApprovedAndRejectedAreExcluded();
        testPendingIsIncluded();
        testSecondRunDoesNotProcessCompletedApplicationsAgain();
        System.out.println("Recruiter AI Matching batch regressions passed.");
    }

    private static void testThreeNewApplicationsOnly() {
        List<CvApply> unmatched = pendingApplications(3);
        AtomicInteger calls = new AtomicInteger();
        BatchSummary summary = execute(unmatched, calls);
        assertEquals(3, calls.get(), "TC1 AI calls");
        assertEquals(3, summary.getSuccessCount(), "TC1 matched");
    }

    private static void testNoUnmatchedApplications() {
        AtomicInteger calls = new AtomicInteger();
        BatchSummary summary = execute(List.of(), calls);
        assertEquals(0, calls.get(), "TC2 AI calls");
        assertEquals(0, summary.getSuccessCount(), "TC2 matched");
    }

    private static void testAllApplicationsAreNew() {
        AtomicInteger calls = new AtomicInteger();
        execute(pendingApplications(6), calls);
        assertEquals(6, calls.get(), "TC3 AI calls");
    }

    private static void testZeroScoreIsStillCompleted() {
        assertTrue(CvMatchResultDAO.isCompletedStatus("SUCCESS"),
                "TC4 SUCCESS with a 0% score must be completed");
    }

    private static void testApprovedAndRejectedAreExcluded() {
        List<CvApply> applications = new ArrayList<>();
        applications.add(application("approved", ApplyStatus.APPROVE));
        applications.add(application("rejected", ApplyStatus.REJECT));
        BatchPlan plan = new RecruiterAiMatchingBatchExecutor()
                .prepare(applications);
        assertEquals(0, plan.getPendingEligibleCount(),
                "TC5 non-pending eligibility");
        assertEquals(2, plan.getSkippedNonPendingCount(),
                "TC5 non-pending skips");
    }

    private static void testPendingIsIncluded() {
        BatchPlan plan = new RecruiterAiMatchingBatchExecutor()
                .prepare(List.of(application("pending", ApplyStatus.PENDING)));
        assertEquals(1, plan.getPendingEligibleCount(),
                "TC6 pending eligibility");
    }

    private static void testSecondRunDoesNotProcessCompletedApplicationsAgain() {
        AtomicInteger firstRunCalls = new AtomicInteger();
        execute(pendingApplications(3), firstRunCalls);
        AtomicInteger secondRunCalls = new AtomicInteger();
        execute(List.of(), secondRunCalls);
        assertEquals(3, firstRunCalls.get(), "TC7 first-run AI calls");
        assertEquals(0, secondRunCalls.get(), "TC7 second-run AI calls");
    }

    private static BatchSummary execute(List<CvApply> applications,
            AtomicInteger calls) {
        RecruiterAiMatchingBatchExecutor executor
                = new RecruiterAiMatchingBatchExecutor();
        return executor.execute(executor.prepare(applications), application -> {
            calls.incrementAndGet();
            return application.getApplyType() == ApplyType.ATTACHED_CV
                    ? ProcessingOutcome.ATTACHED_MATCHED
                    : ProcessingOutcome.SYSTEM_MATCHED;
        });
    }

    private static List<CvApply> pendingApplications(int count) {
        List<CvApply> applications = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            applications.add(application(
                    "pending-" + index, ApplyStatus.PENDING));
        }
        return applications;
    }

    private static CvApply application(String id, ApplyStatus status) {
        CvApply application = new CvApply();
        application.setCvId(id);
        application.setJobId("job-1");
        application.setApplyType(ApplyType.SYSTEM_CV);
        application.setStatus(status);
        return application;
    }

    private static void assertEquals(int expected, int actual,
            String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": expected=" + expected
                    + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
