package utils;

public final class NotificationRoutes {

    private NotificationRoutes() {
    }

    public static String blogDetail(String roleName, String postId) {
        return rolePrefix(roleName) + "/blog/detail?postId=" + postId;
    }

    public static String blogList(String roleName) {
        return rolePrefix(roleName) + "/blog?mine=1";
    }

    public static String packagePage(String roleName) {
        return isRecruiter(roleName) ? "/recruiter/packagesRecruiter" : "/packages";
    }

    public static String adminPendingJobs() {
        return "/admin/list-job?statusFilter=PENDING";
    }

    public static String adminPendingCompanies() {
        return "/admin/company-management?status=PENDING";
    }

    public static String recruiterJobDetail(String jobId) {
        return "/recruiter/detail-job?id=" + jobId;
    }

    public static String recruiterJobApplications(String jobId) {
        return "/recruiter/job-applications?jobId=" + jobId;
    }

    public static String candidateJobDetail(String jobId) {
        return "/job-detail?id=" + jobId;
    }

    public static String savedJobs(String jobId) {
        return "/saved-jobs?jobId=" + jobId;
    }

    public static String recruiterCompanyDetail() {
        return "/recruiter/detail-companies";
    }

    public static String resubmitCompany() {
        return "/resubmit-company";
    }

    public static String notificationList(String roleName) {
        if ("SYSTEM_ADMIN".equalsIgnoreCase(normalize(roleName))) return "/admin/noti-list";
        if (isRecruiter(roleName)) return "/recruiter/noti-list";
        return "/candidate/noti-list";
    }

    private static String rolePrefix(String roleName) {
        if ("SYSTEM_ADMIN".equalsIgnoreCase(normalize(roleName))) return "/admin";
        if (isRecruiter(roleName)) return "/recruiter";
        return "";
    }

    private static boolean isRecruiter(String roleName) {
        return "RECRUITER".equalsIgnoreCase(normalize(roleName));
    }

    private static String normalize(String roleName) {
        return roleName == null ? "" : roleName.trim();
    }
}
