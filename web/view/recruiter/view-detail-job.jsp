<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>

        <meta charset="UTF-8">
        <title>Chi tiết tin tuyển dụng</title>

        <!-- Bootstrap -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <!-- Bootstrap Icon -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css"
              rel="stylesheet">

        <!-- Font Awesome -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css"
              rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/user-content.css" rel="stylesheet">

        <style>

            body {
                background: #f8fafc;
                overflow-x: hidden;
            }

            /* WRAPPER */
            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            /* SIDEBAR */
            .sidebar {
                width: 280px;
                background: #fff;
                border-right: 1px solid #e5e7eb;
                display: flex;
                flex-direction: column;
                transition: .25s ease;
                position: sticky;
                top: 0;
                height: 100vh;
                z-index: 1000;
            }

            .sidebar.collapsed {
                width: 90px;
            }

            .sidebar-header {
                height: 72px;
                border-bottom: 1px solid #f1f5f9;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }

            .logo-box {
                width: 42px;
                height: 42px;
                border-radius: 14px;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 18px;
            }

            .sidebar-menu {
                flex: 1;
                padding: 20px 16px;
            }

            .sidebar .nav-link {
                display: flex;
                align-items: center;
                gap: 14px;
                padding: 13px 14px;
                border-radius: 14px;
                color: #475569;
                font-weight: 500;
                margin-bottom: 10px;
                transition: .2s ease;
            }

            .sidebar .nav-link:hover {
                background: #f8fafc;
                color: #111827;
            }

            .sidebar .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

            .sidebar .nav-link i {
                font-size: 18px;
                min-width: 20px;
            }

            .sidebar-footer {
                padding: 20px;
                border-top: 1px solid #f1f5f9;
            }

            .avatar-admin {
                width: 44px;
                height: 44px;
                border-radius: 50%;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 700;
            }

            /* COLLAPSE */
            .sidebar.collapsed .menu-text,
            .sidebar.collapsed .brand-text,
            .sidebar.collapsed .user-info {
                display: none;
            }

            .sidebar.collapsed .nav-link {
                justify-content: center;
            }

            .sidebar.collapsed .sidebar-footer {
                display: flex;
                justify-content: center;
            }

            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            .card {
                border: none;
                border-radius: 18px;
                box-shadow: 0 2px 8px rgba(0,0,0,.05);
            }

            .company-logo {
                width: 70px;
                height: 70px;
                object-fit: cover;
                border-radius: 16px;
            }

            .info-icon {
                width: 42px;
                height: 42px;
                border-radius: 12px;
                background: #f1f5f9;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #64748b;
            }

            .badge-status {
                font-size: .85rem;
                padding: 8px 14px;
                border-radius: 30px;
            }

            .job-content {
                line-height: 1.8;
                white-space: pre-line;
            }

            .sidebar-menu .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

        </style>

    </head>

    <body>

        <div class="admin-wrapper">

            <!-- SIDEBAR -->
            <%@ include file="./sidebar.jsp" %>

            <!-- MAIN -->
            <div class="main-content">

                <main class="page-content">

                    <!-- HEADER -->
                    <div class="mb-4">

                        <a href="job-list"
                           class="btn btn-light border mb-3">

                            <i class="fa-solid fa-arrow-left me-2"></i>
                            Quay lại danh sách

                        </a>

                        <div class="d-flex justify-content-between align-items-start flex-wrap gap-3">

                            <div>

                                <div class="d-flex align-items-center gap-3 mb-2">

                                    <h2 class="fw-bold mb-0">
                                        ${job.title}
                                    </h2>

                                    <!-- STATUS -->
                                    <c:choose>

                                        <c:when test="${job.status.getValue().equalsIgnoreCase('approve')}">
                                            <span class="badge bg-success badge-status">
                                                Đã duyệt
                                            </span>
                                        </c:when>

                                        <c:when test="${job.status.getValue().equalsIgnoreCase('pending')}">
                                            <span class="badge bg-warning text-dark badge-status">
                                                Chờ duyệt
                                            </span>
                                        </c:when>

                                        <c:when test="${job.status.getValue().equalsIgnoreCase('reject')}">
                                            <span class="badge bg-danger badge-status">
                                                Từ chối
                                            </span>
                                        </c:when>

                                        <c:when test="${job.status.getValue().equalsIgnoreCase('expired')}">
                                            <span class="badge bg-secondary badge-status">
                                                Hết hạn
                                            </span>
                                        </c:when>

                                        <c:when test="${job.status.getValue().equalsIgnoreCase('deleted')}">
                                            <span class="badge bg-dark badge-status">
                                                Đã xóa
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="badge bg-light text-dark badge-status">
                                                Không xác định
                                            </span>
                                        </c:otherwise>

                                    </c:choose>
                                </div>
                            </div>
                            <c:url var="jobApplicationsUrl" value="/recruiter/job-applications">
                                <c:param name="jobId" value="${job.jobId}" />
                            </c:url>
                                     <!-- Chỉ hiện khi company chưa bị khóa -->
     <c:if test="${!locked && !job.status.getValue().equalsIgnoreCase('deleted')}">
                            <a href="${jobApplicationsUrl}"
                               class="btn btn-primary">
                                <i class="bi bi-file-earmark-person me-2"></i>
                                Xem danh sách CV ứng tuyển
                                (<c:out value="${applicationCount}" />)
                            </a>
                            
                        </div>
                            <div class="d-flex align-items-center gap-2 flex-wrap">


        <c:if test="${!job.status.getValue().equalsIgnoreCase('approve')}">
            <a href="${pageContext.request.contextPath}/recruiter/edit-job?id=${job.jobId}"
               class="btn btn-outline-warning">
                <i class="fa-solid fa-pen-to-square me-1"></i>
                Sửa tin tuyển dụng
            </a>
        </c:if>

        <a href="${pageContext.request.contextPath}/recruiter/delete-job?id=${job.jobId}"
           class="btn btn-outline-danger"
           onclick="return confirm('Bạn có chắc muốn xóa tin tuyển dụng này không?')">
            <i class="fa-solid fa-trash me-1"></i>
            Xóa tin tuyển dụng
        </a>

    
                            </div>
           </c:if>
                    </div>

                                <c:if test="${job.status.getValue().equalsIgnoreCase('reject')}">
                                <div class="card border-0 shadow-sm mb-4 reject-card">
                                    <div class="card-body p-4">
                                        <div class="d-flex align-items-start">
                                            <!-- Icon -->
                                            <div class="reject-icon me-3">
                                                <i class="bi bi-x-circle-fill"></i>
                                            </div>
                                            <!-- Content -->
                                            <div class="flex-grow-1">
                                                <h5 class="mb-2 text-danger fw-bold">
                                                    Lý do từ chối
                                                </h5>

                                                <div class="reject-reason-box">
                                                    <div class="text-secondary user-content"><c:out value="${empty job.rejectReason ? 'Chưa có lý do cụ thể' : job.rejectReason}"/></div>
                                                </div>
                                            </div>

                                        </div>

                                    </div>
                                    <!-- Content -->
                                    <div class="flex-grow-1">
                                        <h5 class="mb-2 text-danger fw-bold">
                                            Lý do từ chối
                                        </h5>

                                        <div class="reject-reason-box">
                                            <div class="text-secondary">
                                                ${empty job.rejectReason
                                                  ? 'Chưa có lý do cụ thể'
                                                  : job.rejectReason}
                                            </div>
                                        </div>
                                    </div>

                                </div>

                            </div>
                        </div>
                    </c:if>
                    <div class="row g-4">

                        <!-- LEFT -->
                        <div class="col-lg-8">

                            <div class="card mb-4">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-3">
                                        Kỹ năng
                                    </h5>

                                    <div class="job-content">
                                        ${skills}
                                    </div>

                                </div>

                            </div>

                            <!-- DESCRIPTION -->
                            <div class="card mb-4">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-3">
                                        Mô tả công việc
                                    </h5>

                                    <div class="job-content user-content"><c:out value="${job.description}"/></div>

                                </div>

                            </div>

                            <!-- REQUIREMENT -->
                            <div class="card mb-4">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-3">
                                        Yêu cầu ứng viên
                                    </h5>

                                    <div class="job-content user-content"><c:out value="${job.requirements}"/></div>

                                </div>

                            </div>

                            <!-- BENEFIT -->
                            <div class="card">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-3">
                                        Quyền lợi
                                    </h5>

                                    <div class="job-content user-content"><c:out value="${job.benefits}"/></div>

                                </div>

                            </div>

                        </div>

                        <!-- RIGHT -->
                        <div class="col-lg-4">

                            <!-- JOB INFO -->
                            <div class="card mb-4">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-4">
                                        Thông tin tuyển dụng
                                    </h5>

                                    <div class="d-flex gap-3 mb-4">

                                        <div class="info-icon">
                                            <i class="fa-solid fa-money-bill"></i>
                                        </div>

                                        <div>
                                            <small class="text-muted">
                                                Mức lương
                                            </small>
                                            <div class="fw-semibold">
                                                ${job.salary.getValue()}
                                            </div>
                                        </div>

                                    </div>

                                    <div class="d-flex gap-3 mb-4">

                                        <div class="info-icon">
                                            <i class="fa-solid fa-location-dot"></i>
                                        </div>

                                        <div>
                                            <small class="text-muted">
                                                Địa điểm
                                            </small>
                                            <div class="fw-semibold">
                                                ${job.location}
                                            </div>
                                        </div>

                                    </div>

                                    <div class="d-flex gap-3 mb-4">

                                        <div class="info-icon">
                                            <i class="fa-solid fa-briefcase"></i>
                                        </div>

                                        <div>
                                            <small class="text-muted">
                                                Kinh nghiệm
                                            </small>
                                            <div class="fw-semibold">
                                                ${job.experience.getValue()}
                                            </div>
                                        </div>

                                    </div>

                                    <div class="d-flex gap-3 mb-4">

                                        <div class="info-icon">
                                            <i class="fa-solid fa-users"></i>
                                        </div>

                                        <div>
                                            <small class="text-muted">
                                                Số lượng tuyển
                                            </small>
                                            <div class="fw-semibold">
                                                ${job.quantity} người
                                            </div>
                                        </div>

                                    </div>

                                </div>

                            </div>

                            <!-- TIMELINE -->
                            <div class="card">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-4">
                                        Thời gian
                                    </h5>

                                    <div class="mb-3">
                                        <small class="text-muted">
                                            Ngày tạo
                                        </small>
                                        <div class="fw-medium">
                                            ${createdAtAtFormatted}
                                        </div>
                                    </div>

                                    <div class="mb-3">
                                        <small class="text-muted">
                                            Cập nhật lần cuối
                                        </small>
                                        <div class="fw-medium">
                                            ${updatedAtFormatted}
                                        </div>
                                    </div>

                                    <div>
                                        <small class="text-muted">
                                            Hạn nộp hồ sơ
                                        </small>
                                        <div class="fw-medium">
                                            ${expiredAtFormatted}
                                        </div>
                                    </div>

                                </div>

                            </div>

                        </div>

                    </div>

                </main>

            </div>

        </div>

        <!-- REJECT MODAL -->
        <div class="modal fade"
             id="rejectModal"
             tabindex="-1">

            <div class="modal-dialog">

                <form action="reject-job"
                      method="post"
                      class="modal-content">

                    <input type="hidden"
                           name="jobId"
                           value="${job.jobId}">

                    <div class="modal-header">

                        <h5 class="modal-title">
                            Từ chối tin tuyển dụng
                        </h5>

                        <button type="button"
                                class="btn-close"
                                data-bs-dismiss="modal"></button>

                    </div>

                    <div class="modal-body">

                        <label class="form-label">
                            Lý do từ chối
                        </label>

                        <textarea class="form-control"
                                  name="reason"
                                  rows="5"
                                  required></textarea>

                    </div>

                    <div class="modal-footer">

                        <button type="button"
                                class="btn btn-light"
                                data-bs-dismiss="modal">

                            Hủy

                        </button>

                        <button type="submit"
                                class="btn btn-danger">

                            Xác nhận từ chối

                        </button>

                    </div>

                </form>

            </div>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            function toggleSidebar() {
                const sidebar = document.getElementById("sidebar");
                const icon = document.getElementById("collapseIcon");
                sidebar.classList.toggle("collapsed");

                if (sidebar.classList.contains("collapsed")) {

                    icon.classList.remove("bi-chevron-left");
                    icon.classList.add("bi-chevron-right");

                } else {

                    icon.classList.remove("bi-chevron-right");
                    icon.classList.add("bi-chevron-left");

                }

            }

        </script>
    </body>
</html>
