package service.matching;

import enums.ApplyStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import model.cvapply.CvApply;

/**
 * Selects and executes the eligible applications for one recruiter AI Matching
 * batch. This class deliberately contains no matching or persistence logic so
 * eligibility can be verified without invoking Gemini.
 */
public final class RecruiterAiMatchingBatchExecutor {

    public BatchPlan prepare(List<CvApply> applications) {
        List<CvApply> source = applications == null
                ? Collections.emptyList()
                : applications;
        List<CvApply> pendingApplications = new ArrayList<>();
        int skippedNonPending = 0;

        for (CvApply application : source) {
            if (isPending(application)) {
                pendingApplications.add(application);
            } else {
                skippedNonPending++;
            }
        }

        return new BatchPlan(source.size(), pendingApplications, skippedNonPending);
    }

    public BatchSummary execute(BatchPlan plan, ApplicationProcessor processor) {
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(processor, "processor");

        BatchSummary summary = BatchSummary.fromPlan(plan);
        for (CvApply application : plan.getPendingApplications()) {
            // Defensive validation in the loop in case the prepared object was
            // changed before processing began.
            if (!isPending(application)) {
                summary.skippedStatusChangedCount++;
                continue;
            }

            try {
                ProcessingOutcome outcome = processor.process(application);
                summary.record(outcome == null ? ProcessingOutcome.FAILED : outcome);
            } catch (Exception ex) {
                summary.failedCount++;
            }
        }
        return summary;
    }

    public static boolean isPending(CvApply application) {
        return application != null && application.getStatus() == ApplyStatus.PENDING;
    }

    @FunctionalInterface
    public interface ApplicationProcessor {

        ProcessingOutcome process(CvApply application) throws Exception;
    }

    public enum ProcessingOutcome {
        SYSTEM_MATCHED,
        ATTACHED_MATCHED,
        STATUS_CHANGED,
        SKIPPED_UNSUPPORTED,
        ALREADY_MATCHED,
        FAILED
    }

    public static final class BatchPlan {

        private final int totalApplications;
        private final List<CvApply> pendingApplications;
        private final int skippedNonPendingCount;

        private BatchPlan(int totalApplications, List<CvApply> pendingApplications,
                int skippedNonPendingCount) {
            this.totalApplications = totalApplications;
            this.pendingApplications = Collections.unmodifiableList(
                    new ArrayList<>(pendingApplications));
            this.skippedNonPendingCount = skippedNonPendingCount;
        }

        public int getTotalApplications() {
            return totalApplications;
        }

        public List<CvApply> getPendingApplications() {
            return pendingApplications;
        }

        public int getPendingEligibleCount() {
            return pendingApplications.size();
        }

        public int getSkippedNonPendingCount() {
            return skippedNonPendingCount;
        }
    }

    public static final class BatchSummary {

        private int totalApplications;
        private int pendingEligibleCount;
        private int systemMatchedCount;
        private int attachedMatchedCount;
        private int failedCount;
        private int skippedNonPendingCount;
        private int skippedStatusChangedCount;
        private int skippedUnsupportedCount;
        private int alreadyMatchedCount;

        private BatchSummary() {
        }

        public static BatchSummary empty() {
            return new BatchSummary();
        }

        public static BatchSummary fromPlan(BatchPlan plan) {
            BatchSummary summary = new BatchSummary();
            summary.totalApplications = plan.getTotalApplications();
            summary.pendingEligibleCount = plan.getPendingEligibleCount();
            summary.skippedNonPendingCount = plan.getSkippedNonPendingCount();
            return summary;
        }

        private void record(ProcessingOutcome outcome) {
            switch (outcome) {
                case SYSTEM_MATCHED:
                    systemMatchedCount++;
                    break;
                case ATTACHED_MATCHED:
                    attachedMatchedCount++;
                    break;
                case STATUS_CHANGED:
                    skippedStatusChangedCount++;
                    break;
                case SKIPPED_UNSUPPORTED:
                    skippedUnsupportedCount++;
                    break;
                case ALREADY_MATCHED:
                    alreadyMatchedCount++;
                    break;
                case FAILED:
                default:
                    failedCount++;
                    break;
            }
        }

        public int getTotalApplications() {
            return totalApplications;
        }

        public int getPendingEligibleCount() {
            return pendingEligibleCount;
        }

        public int getSystemMatchedCount() {
            return systemMatchedCount;
        }

        public int getAttachedMatchedCount() {
            return attachedMatchedCount;
        }

        public int getSuccessCount() {
            return systemMatchedCount + attachedMatchedCount;
        }

        public int getFailedCount() {
            return failedCount;
        }

        public int getSkippedNonPendingCount() {
            return skippedNonPendingCount;
        }

        public int getSkippedStatusChangedCount() {
            return skippedStatusChangedCount;
        }

        public int getSkippedUnsupportedCount() {
            return skippedUnsupportedCount;
        }

        public int getAlreadyMatchedCount() {
            return alreadyMatchedCount;
        }

        public int getSkippedCount() {
            return skippedNonPendingCount + skippedStatusChangedCount
                    + skippedUnsupportedCount + alreadyMatchedCount;
        }
    }
}
