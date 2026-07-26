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

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/sidebar.css">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/user-content.css">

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

                        <a href="list-job"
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

                                <p class="text-muted mb-0">
                                    Mã JD: ${job.jobId}
                                </p>

                            </div>




                            <!-- BUTTON -->
                            <c:if test="${job.status.getValue().equalsIgnoreCase('pending') and company.status.value ne 'LOCKED'}">

                                <div class="d-flex gap-2">

                                    <button class="btn btn-outline-danger"
                                            data-bs-toggle="modal"
                                            data-bs-target="#rejectModal">

                                        <i class="fa-solid fa-xmark me-2"></i>
                                        Từ chối

                                    </button>

                                    <a href="approve-job?id=${job.jobId}"
                                       class="btn btn-primary">

                                        <i class="fa-solid fa-check me-2"></i>
                                        Phê duyệt

                                    </a>

                                </div>

                            </c:if>

                        </div>

                    </div>

                    <div class="row g-4">

                        <!-- LEFT -->
                        <div class="col-lg-8">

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
                                </div>
                            </c:if>

                            <!-- COMPANY -->
                            <div class="card mb-4">

                                <div class="card-body">

                                    <h5 class="fw-bold mb-4">
                                        Thông tin công ty
                                    </h5>

                                    <div class="d-flex gap-3">

                                        <c:choose>
                                            <c:when test="${not empty company.logoUrl}">
                                                <img src="${pageContext.request.contextPath}/${company.logoUrl}"
                                                     class="company-logo"
                                                     alt="Logo công ty">
                                            </c:when>

                                            <c:otherwise>
                                                <div class="company-logo d-flex align-items-center justify-content-center">
                                                    <i class="bi bi-building fs-1 text-secondary"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>

                                        <div>

                                            <h4 class="fw-semibold mb-1">
                                                ${company.companyName}
                                            </h4>

                                            <p class="text-muted mb-2">
                                                ${company.companySize}
                                            </p>

                                            <small class="text-secondary">
                                                Mã số thuế: ${company.taxCode}
                                            </small>

                                        </div>

                                    </div>

                                </div>

                            </div>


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
                                            <i class="fa-solid fa-graduation-cap"></i>
                                        </div>
                                        <div>
                                            <small class="text-muted">
                                                Học vấn
                                            </small>
                                            <div class="fw-semibold">
                                                ${job.education.getValue()}
                                            </div>
                                        </div>
                                    </div>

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
    </body>
</html>
