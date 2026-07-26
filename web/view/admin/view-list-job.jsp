<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>

        <meta charset="UTF-8">

        <title>
            Quản lý tin tuyển dụng
        </title>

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

            /* MAIN CONTENT */
            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            /* CARD */
            .stat-card {
                cursor: pointer;
                transition: .2s ease;
                border: 2px solid transparent;
                border-radius: 18px;
            }

            .stat-card:hover {
                transform: translateY(-3px);
            }

            .stat-card.active {
                border-color: #0d6efd;
            }

            /* TABLE */
            .company-logo {
                width: 42px;
                height: 42px;
                object-fit: cover;
                border-radius: 10px;
            }

            .table td {
                vertical-align: middle;
            }

            .table th {
                white-space: nowrap;
            }

            /* MOBILE */
            @media(max-width: 991px) {

                .sidebar {
                    position: fixed;
                    left: -100%;
                }

                .sidebar.show {
                    left: 0;
                }

                .main-content {
                    width: 100%;
                }

            }

            .sidebar-menu .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }
            .modal-overlay{
                display:none;
                position:fixed;
                inset:0;
                background:rgba(0,0,0,.4);
                z-index:9999;

                justify-content:center;
                align-items:center;
            }

            .custom-modal{
                background:#fff;
                width:500px;
                border-radius:12px;
                padding:25px;
                box-shadow:0 10px 30px rgba(0,0,0,.2);
            }

            .custom-modal h2{
                text-align:center;
                margin-bottom:20px;
            }

            .custom-modal textarea{
                width:100%;
                height:120px;
                padding:12px;
                resize:none;
                border:1px solid #ccc;
                border-radius:8px;
            }

            .modal-actions{
                margin-top:20px;
                text-align:center;
            }

            .btn-confirm{
                background:#dc3545;
                color:white;
                border:none;
                padding:10px 20px;
                border-radius:6px;
                margin-right:10px;
            }

            .btn-cancel{
                background:#6c757d;
                color:white;
                border:none;
                padding:10px 20px;
                border-radius:6px;
            }
            .company-locked-text {
                color: #dc3545;
                font-size: 13px;
                font-weight: 600;
                margin-top: 3px;
                white-space: nowrap;
            }

            .company-locked-text i {
                font-size: 12px;
            }
            .job-action-btn.disabled,
            .job-action-btn:disabled {
                opacity: 0.5;
                cursor: not-allowed;
                pointer-events: none;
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

                        <h2 class="fw-bold">
                            Quản lý tin tuyển dụng
                        </h2>

                        <p class="text-muted mb-0">
                            Quản lý và phê duyệt các tin tuyển dụng từ nhà tuyển dụng
                        </p>

                    </div>



                    <!-- FILTER -->
                    <div class="card shadow-sm border-0 mb-4">
                        <div class="card-body">
                            <form action="list-job" method="get">
                                <div class="row g-3">
                                    <div class="col-md">
                                        <div class="input-group">
                                            <span class="input-group-text bg-white">
                                                <i class="fa-solid fa-magnifying-glass text-secondary"></i>
                                            </span>
                                            <input type="text"
                                                   class="form-control"
                                                   name="keyword"
                                                   placeholder="Tìm kiếm tên công việc..."
                                                   value="${searchQuery}">
                                        </div>
                                    </div>
                                    <!-- STATUS FILTER -->
                                    <div class="col-md-3">
                                        <select class="form-select"
                                                name="statusFilter">
                                            <option value=""
                                                    ${empty statusFilter ? 'selected' : ''}>
                                                Chọn trạng thái
                                            </option>
                                            <c:forEach var="s" items="${jobStatusList}">
                                                <option value="${s.value}"
                                                        ${statusFilter eq s.value ? 'selected' : ''}>
                                                    ${s.value.equalsIgnoreCase("pending") ? "Chờ duyệt"
                                                      : s.value.equalsIgnoreCase("approve") ? "Đã duyệt"
                                                      : s.value.equalsIgnoreCase("reject") ? "Từ chối"
                                                      : s.value.equalsIgnoreCase("expired") ? "Hết hạn"
                                                      : s.value.equalsIgnoreCase("deleted") ? "Đã xóa"
                                                      : s.value}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>

                                    <!-- SORT -->
                                    <div class="col-md-3">
                                        <select class="form-select"
                                                name="sortBy">
                                            <option value="created_at"
                                                    ${sortBy eq 'created_at' ? 'selected' : ''}>
                                                Ngày tạo mới nhất
                                            </option>
                                            <option value="updated_at"
                                                    ${sortBy eq 'updated_at' ? 'selected' : ''}>
                                                Cập nhật gần nhất
                                            </option>
                                        </select>
                                    </div>

                                    <div class="col-md-1">
                                        <button type="submit" class="btn btn-outline-primary" name="search">Search</button>
                                    </div>
                                </div>
                            </form>
                        </div>
                    </div>

                    <!-- TABLE -->
                    <div class="card shadow-sm border-0">

                        <div class="table-responsive">

                            <table class="table table-hover align-middle mb-0">

                                <thead class="table-light">

                                    <tr>

                                        <th>Tên công việc</th>
                                        <th>Công ty</th>
                                        <th>Số lượng tuyển dụng</th>
                                        <th>Ngày tạo</th>
                                        <th>Trạng thái</th>
                                        <th>Thao tác</th>
                                    </tr>

                                </thead>

                                <tbody>

                                    <c:choose>

                                        <c:when test="${empty jobs}">

                                            <tr>

                                                <td colspan="5"
                                                    class="text-center py-5 text-muted">

                                                    Không tìm thấy tin tuyển dụng

                                                </td>

                                            </tr>

                                        </c:when>

                                        <c:otherwise>

                                            <c:forEach items="${jobs}" var="job">

                                                <tr>



                                                    <td>

                                                        <div class="fw-semibold">
                                                            <span class="user-content-inline"><c:out value="${job.title}"/></span>
                                                        </div>

                                                        <small class="text-muted">
                                                            <span class="user-content-inline"><c:out value="${job.location}"/></span>
                                                        </small>

                                                    </td>

                                                    <c:set var="company"
                                                           value="${companyDAO.getDetailCompany(job.companyId)}"/>

                                                    <td>
                                                        <div class="d-flex align-items-center gap-2">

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

                                                                <div class="fw-semibold small">
                                                                    <c:out value="${company.companyName}"/>
                                                                </div>

                                                                <c:if test="${company.status.value eq 'LOCKED'}">
                                                                    <div class="company-locked-text">
                                                                        <i class="fa-solid fa-lock me-1"></i>
                                                                        Công ty đã bị cấm
                                                                    </div>
                                                                </c:if>

                                                            </div>

                                                        </div>
                                                    </td>
                                                    <td>
                                                        ${job.quantity}
                                                    </td>
                                                    <td>
                                                        ${job.getCreatedAt().format(formatter)}
                                                    </td>

                                                    <td>
                                                        ${job.status.getValue().equalsIgnoreCase("pending") ? "Chờ duyệt"
                                                          : job.status.getValue().equalsIgnoreCase("approve") ? "Đã duyệt"
                                                          : job.status.getValue().equalsIgnoreCase("reject") ? "Từ chối"
                                                          : job.status.getValue().equalsIgnoreCase("expired") ? "Hết hạn"
                                                          : job.status.getValue().equalsIgnoreCase("deleted") ? "Đã xóa"
                                                          : ""
                                                        }
                                                    </td>
                                                    <td>
                                                        <div class="d-flex align-items-center gap-2 flex-nowrap">

                                                            <!-- Xem chi tiết -->
                                                            <a href="jobs-detail?id=${job.jobId}"
                                                               class="btn btn-outline-primary btn-sm">

                                                                Xem chi tiết

                                                            </a>

                                                            <!-- Phê duyệt -->
                                                            <c:if test="${job.status.value eq 'pending'
                                                                          and company.status.value ne 'LOCKED'}">

                                                                  <a href="${pageContext.request.contextPath}/admin/approve-job?id=${job.jobId}"
                                                                     id="approveBtn-${job.jobId}"
                                                                     class="btn btn-success btn-sm job-action-btn"
                                                                     onclick="return submitApprove(
                                                                                     event,
                                                                                     '${job.jobId}',
                                                                                     false
                                                                                     );">

                                                                      Phê duyệt
                                                                  </a>

                                                                  <button type="button"
                                                                          id="rejectBtn-${job.jobId}"
                                                                          class="btn btn-danger btn-sm job-action-btn"
                                                                          onclick="openRejectModal('${job.jobId}')">

                                                                      Từ chối
                                                                  </button>

                                                            </c:if>
                                                        </div>
                                                    </td>

                                                </tr>

                                            </c:forEach>

                                        </c:otherwise>

                                    </c:choose>

                                </tbody>

                            </table>

                        </div>

                    </div>

                    <div class="d-flex justify-content-center mt-4">

                        <!-- PAGINATION -->
                        <c:if test="${totalPages > 0}">

                            <div class="d-flex justify-content-center mt-4">

                                <nav aria-label="Page navigation">

                                    <ul class="pagination">

                                        <!-- Previous -->
                                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">

                                            <a class="page-link"
                                               href="${pageContext.request.contextPath}/admin/list-job?page=${currentPage - 1}&keyword=${searchQuery}&statusFilter=${statusFilter}&sortBy=${sortBy}"
                                               aria-label="Previous">

                                                <span aria-hidden="true">
                                                    &laquo;
                                                </span>

                                            </a>

                                        </li>

                                        <!-- Page Number -->
                                        <c:forEach begin="1" end="${totalPages}" var="i">

                                            <li class="page-item ${currentPage == i ? 'active' : ''}">

                                                <a class="page-link"
                                                   href="${pageContext.request.contextPath}/admin/list-job?page=${i}&keyword=${searchQuery}&statusFilter=${statusFilter}&sortBy=${sortBy}">

                                                    ${i}

                                                </a>

                                            </li>

                                        </c:forEach>

                                        <!-- Next -->
                                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">

                                            <a class="page-link"
                                               href="${pageContext.request.contextPath}/admin/list-job?page=${currentPage + 1}&keyword=${searchQuery}&statusFilter=${statusFilter}&sortBy=${sortBy}"
                                               aria-label="Next">

                                                <span aria-hidden="true">
                                                    &raquo;
                                                </span>

                                            </a>

                                        </li>

                                    </ul>

                                </nav>

                            </div>

                        </c:if>
                    </div>
                </main>

            </div>
            <!-- Reject Form -->
            <form id="rejectForm"
                  action="${pageContext.request.contextPath}/admin/reject-job"
                  method="post"
                  style="display:none;">

                <input type="hidden"
                       name="jobId"
                       id="rejectJobId">

                <input type="hidden"
                       name="reason"
                       id="rejectReason">
            </form>
            <div id="rejectModal" class="modal-overlay">

                <div class="custom-modal">

                    <h2>Từ chối tin tuyển dụng</h2>

                    <label>Lý do từ chối</label>

                    <textarea id="rejectReasonInput"
                              placeholder="Nhập lý do từ chối..."></textarea>

                    <div class="modal-actions">

                        <button class="btn-confirm"
                                onclick="submitReject()">
                            Từ chối
                        </button>

                        <button class="btn-cancel"
                                onclick="closeRejectModal()">
                            Hủy
                        </button>

                    </div>

                </div>

            </div>
        </div>
        <%@ include file="./../public/notify.jsp" %>    
    </body>
    <script>
        let selectedJobId = "";
        let isProcessingJobAction = false;

        function disableJobActionButtons(jobId, selectedAction) {
            const approveBtn =
                    document.getElementById("approveBtn-" + jobId);

            const rejectBtn =
                    document.getElementById("rejectBtn-" + jobId);

            if (approveBtn) {
                approveBtn.classList.add("disabled");
                approveBtn.style.pointerEvents = "none";
            }

            if (rejectBtn) {
                rejectBtn.disabled = true;
            }

            if (selectedAction === "approve" && approveBtn) {
                approveBtn.innerHTML =
                        '<span class="spinner-border spinner-border-sm me-1"></span>'
                        + 'Đang phê duyệt...';
            }

            if (selectedAction === "reject" && rejectBtn) {
                rejectBtn.innerHTML =
                        '<span class="spinner-border spinner-border-sm me-1"></span>'
                        + 'Đang từ chối...';
            }
        }

        function submitApprove(event, jobId, isCompanyLocked) {
            event.preventDefault();

            if (isProcessingJobAction) {
                return false;
            }

            let message = "Bạn có xác nhận duyệt job này?";

            if (isCompanyLocked) {
                message =
                        "Công ty này đã bị khóa. "
                        + "Bạn có xác nhận vẫn duyệt job này?";
            }

            if (!confirm(message)) {
                return false;
            }

            isProcessingJobAction = true;

            disableJobActionButtons(jobId, "approve");

            window.location.href = event.currentTarget.href;

            return false;
        }

        function openRejectModal(jobId) {
            if (isProcessingJobAction) {
                return;
            }

            selectedJobId = jobId;

            document.getElementById("rejectReasonInput").value = "";

            document.getElementById("rejectModal").style.display = "flex";

            document.getElementById("rejectReasonInput").focus();
        }

        function closeRejectModal() {
            if (isProcessingJobAction) {
                return;
            }

            selectedJobId = "";

            document.getElementById("rejectModal").style.display = "none";

            document.getElementById("rejectReasonInput").value = "";
        }

        function submitReject() {
            if (isProcessingJobAction) {
                return;
            }

            const reasonInput =
                    document.getElementById("rejectReasonInput");

            const reason = reasonInput.value.trim();

            if (reason === "") {
                alert("Vui lòng nhập lý do từ chối!");
                reasonInput.focus();
                return;
            }



            isProcessingJobAction = true;

            disableJobActionButtons(selectedJobId, "reject");

            document.getElementById("rejectJobId").value =
                    selectedJobId;

            document.getElementById("rejectReason").value =
                    reason;

            const modalButtons =
                    document.querySelectorAll("#rejectModal button");

            modalButtons.forEach(function (button) {
                button.disabled = true;
            });

            const confirmButton =
                    document.querySelector("#rejectModal .btn-confirm");

            if (confirmButton) {
                confirmButton.innerHTML =
                        '<span class="spinner-border spinner-border-sm me-1"></span>'
                        + 'Đang xử lý...';
            }

            document.getElementById("rejectForm").submit();
        }
    </script>
</html>
