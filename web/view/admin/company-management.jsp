<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Company Management</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/user-content.css" rel="stylesheet">

        <style>

            body{
                background:#f8fafc;
            }

            .page-content{
                padding:30px;
            }

            .table td{
                vertical-align:middle;
            }

            .table th{
                white-space:nowrap;
            }

            .custom-pagination {
                gap: 12px;
            }

            .custom-pagination .page-link {
                border: none;
                background: #e5e7eb;
                color: #0f172a;
                border-radius: 10px;
                padding: 12px 18px;
                font-size: 18px;
                min-width: 52px;
                text-align: center;
            }

            .custom-pagination .page-item.active .page-link {
                background: #3b82f6;
                color: white;
            }

            .custom-pagination .page-item.disabled .page-link {
                opacity: 0.5;
                pointer-events: none;
            }

        </style>

    </head>

    <body>

        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content">

                    <div class="mb-4">

                        <h2 class="fw-bold">
                            Quản lý công ty
                        </h2>

                        <p class="text-muted">
                            Quản lý doanh nghiệp tuyển dụng
                        </p>

                    </div>

                    <!-- FILTER -->

                    <div class="card shadow-sm border-0 mb-4">
                        <div class="card-body">

                            <form method="get"
                                  action="${pageContext.request.contextPath}/admin/company-management">

                                <div class="row g-2">

                                    <div class="col-md-4">
                                        <input type="text"
                                               name="keyword"
                                               class="form-control"
                                               placeholder="Tìm kiếm công ty..."
                                               value="${param.keyword}">
                                    </div>

                                    <div class="col-md-3">

                                        <select name="status"
                                                class="form-select"
                                                onchange="this.form.submit()">

                                            <option value=""
                                                    ${empty param.status ? 'selected' : ''}>
                                                Tất cả trạng thái
                                            </option>

                                            <option value="PENDING"
                                                    ${param.status == 'PENDING' ? 'selected' : ''}>
                                                Đang chờ xét duyệt
                                            </option>

                                            <option value="APPROVED"
                                                    ${param.status == 'APPROVED' ? 'selected' : ''}>
                                                Đã chấp nhận
                                            </option>

                                            <option value="REJECTED"
                                                    ${param.status == 'REJECTED' ? 'selected' : ''}>
                                                Đã từ chối
                                            </option>

                                            <option value="LOCKED"
                                                    ${param.status == 'LOCKED' ? 'selected' : ''}>
                                                Đã khóa
                                            </option>

                                        </select>

                                    </div>

                                    <div class="col-md-3">
                                        <select name="sort"
                                                class="form-select"
                                                onchange="this.form.submit()">

                                            <option value="newest"
                                                    ${param.sort == 'newest' ? 'selected' : ''}>
                                                Ngày tạo mới nhất
                                            </option>

                                            <option value="oldest"
                                                    ${param.sort == 'oldest' ? 'selected' : ''}>
                                                Ngày tạo cũ nhất
                                            </option>

                                            <option value="nameAsc"
                                                    ${param.sort == 'nameAsc' ? 'selected' : ''}>
                                                Tên A-Z
                                            </option>

                                            <option value="nameDesc"
                                                    ${param.sort == 'nameDesc' ? 'selected' : ''}>
                                                Tên Z-A
                                            </option>

                                        </select>
                                    </div>

                                    <div class="col-md-2">
                                        <button type="submit"
                                                class="btn btn-primary w-100">
                                            Search
                                        </button>
                                    </div>

                                </div>

                            </form>

                        </div>
                    </div>

                    <!-- TABLE -->

                    <div class="card shadow-sm border-0">

                        <div class="table-responsive">

                            <table class="table table-hover mb-0">

                                <thead class="table-light">

                                    <tr>

                                        <th>Tên công ty</th>

                                        <th>Email</th>

                                        <th>Số điện thoại</th>

                                        <th>Ngày tạo</th>

                                        <th>Trạng thái</th>

                                        <th>Hành động</th>

                                    </tr>

                                </thead>

                                <tbody>

                                    <c:choose>

                                        <c:when test="${empty companies}">

                                            <tr>

                                                <td colspan="6"
                                                    class="text-center py-5 text-muted">

                                                    Không tìm thấy công ty

                                                </td>

                                            </tr>

                                        </c:when>

                                        <c:otherwise>

                                            <c:forEach items="${companies}" var="c">

                                                <tr id="company-row-${c.companyId}">

                                                    <td class="fw-semibold user-content"><c:out value="${c.companyName}"/></td>

                                                    <td>
                                                        ${c.email}
                                                    </td>

                                                    <td>
                                                        ${c.phoneNumber}
                                                    </td>

                                                    <td>
                                                        <c:out value="${c.formattedCreatedAt}"/>
                                                    </td>

                                                    <td>

                                                        <c:choose>

                                                            <c:when test="${c.status == 'PENDING'}">

                                                                <span class="badge bg-warning text-dark">
                                                                    Đang chờ xét duyệt
                                                                </span>

                                                            </c:when>

                                                            <c:when test="${c.status == 'APPROVED'}">

                                                                <span class="badge bg-success">
                                                                    Đã được chấp nhận
                                                                </span>

                                                            </c:when>

                                                            <c:when test="${c.status == 'REJECTED'}">

                                                                <span class="badge bg-danger">
                                                                    Đã bị từ chối
                                                                </span>

                                                            </c:when>

                                                            <c:otherwise>

                                                                <span class="badge bg-secondary">
                                                                    Đã khoá
                                                                </span>

                                                            </c:otherwise>

                                                        </c:choose>

                                                    </td>

                                                    <td>

                                                        <div class="d-flex gap-2">

                                                            <a href="${pageContext.request.contextPath}/admin/company?id=${c.companyId}"
                                                               class="btn btn-outline-primary btn-sm">

                                                                Chi tiết

                                                            </a>

                                                            <c:if test="${c.status == 'PENDING'}">

                                                                <form action="${pageContext.request.contextPath}/admin/company-management"
                                                                      method="post"
                                                                      class="d-inline"
                                                                      onsubmit="disableActionButtons('${c.companyId}')">

                                                                    <input type="hidden"
                                                                           name="companyId"
                                                                           value="${c.companyId}">

                                                                    <input type="hidden"
                                                                           name="action"
                                                                           value="approve">

                                                                    <button type="submit"
                                                                            class="btn btn-success btn-sm action-${c.companyId}">

                                                                        Chấp nhận

                                                                    </button>

                                                                </form>

                                                                <button type="button"
                                                                        class="btn btn-danger btn-sm action-${c.companyId}"
                                                                        onclick="rejectCompany('${c.companyId}')">

                                                                    Từ chối

                                                                </button>

                                                            </c:if>
                                                            <c:if test="${c.status == 'APPROVED'}">

                                                                <button type="button"
                                                                        class="btn btn-warning btn-sm action-${c.companyId} company-ban-btn"
                                                                        onclick="banCompany('${c.companyId}')">

                                                                    Cấm công ty

                                                                </button>

                                                            </c:if>
                                                            <c:if test="${c.status == 'LOCKED'}">

                                                                <form action="${pageContext.request.contextPath}/admin/unban-company"
                                                                      method="post"
                                                                      class="unban-company-form"
                                                                      data-company-id="${c.companyId}">

                                                                    <input type="hidden"
                                                                           name="companyId"
                                                                           value="${c.companyId}">

                                                                    <button type="submit"
                                                                            class="btn btn-success btn-sm action-${c.companyId} company-unban-btn">

                                                                        Bỏ cấm công ty

                                                                    </button>

                                                                </form>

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
                    <c:if test="${totalPages > 1}">
                        <nav class="mt-4">
                            <ul class="pagination custom-pagination justify-content-center">

                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/admin/company-management?page=${currentPage - 1}&keyword=${param.keyword}&status=${param.status}&sort=${param.sort}">
                                        Trước
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/admin/company-management?page=${i}&keyword=${param.keyword}&status=${param.status}&sort=${param.sort}">
                                            ${i}
                                        </a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/admin/company-management?page=${currentPage + 1}&keyword=${param.keyword}&status=${param.status}&sort=${param.sort}">
                                        Sau
                                    </a>
                                </li>

                            </ul>
                        </nav>
                    </c:if>
                </div>
            </main>
        </div>

        <!-- REJECT FORM -->

        <form id="rejectForm"
              action="${pageContext.request.contextPath}/admin/company-management"
              method="post"
              style="display:none;">

            <input type="hidden"
                   name="action"
                   value="reject">

            <input type="hidden"
                   name="companyId"
                   id="rejectCompanyId">

            <input type="hidden"
                   name="reason"
                   id="rejectReason">

        </form>
        <!-- Ban Form-->
        <form id="banForm"
              action="${pageContext.request.contextPath}/admin/ban-company"
              method="post"
              style="display:none;">

            <input type="hidden"
                   name="companyId"
                   id="banCompanyId">

            <input type="hidden"
                   name="reason"
                   id="banReason">

        </form>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

        <script>

                                                                            function rejectCompany(companyId) {

                                                                                Swal.fire({

                                                                                    title: 'Từ chối công ty',

                                                                                    input: 'textarea',

                                                                                    inputLabel: 'Lí do',

                                                                                    inputPlaceholder:
                                                                                            'Nhập lí do từ chối...',

                                                                                    showCancelButton: true,

                                                                                    confirmButtonText: 'Từ chối',

                                                                                    cancelButtonText: 'Huỷ',

                                                                                    inputValidator: (value) => {

                                                                                        if (!value) {
                                                                                            return 'Hãy nhập lí do từ chối!';
                                                                                        }

                                                                                    }

                                                                                }).then((result) => {

                                                                                    if (result.isConfirmed) {

                                                                                        disableActionButtons(companyId);

                                                                                        document.getElementById(
                                                                                                'rejectCompanyId'
                                                                                                ).value = companyId;

                                                                                        document.getElementById(
                                                                                                'rejectReason'
                                                                                                ).value = result.value;

                                                                                        document.getElementById(
                                                                                                'rejectForm'
                                                                                                ).submit();
                                                                                    }

                                                                                });

                                                                            }

                                                                            const processingCompanyIds = new Set();

                                                                            function disableActionButtons(companyId) {
                                                                                const buttons = document.querySelectorAll(
                                                                                        ".action-" + companyId
                                                                                        );

                                                                                buttons.forEach(function (button) {
                                                                                    button.disabled = true;
                                                                                    button.style.opacity = "0.5";
                                                                                    button.style.pointerEvents = "none";
                                                                                });
                                                                            }

                                                                            function beginCompanyAction(companyId, action) {
                                                                                if (processingCompanyIds.has(companyId)) {
                                                                                    return false;
                                                                                }

                                                                                processingCompanyIds.add(companyId);
                                                                                disableActionButtons(companyId);

                                                                                const button = document.querySelector(
                                                                                        ".company-" + action + "-btn.action-" + companyId
                                                                                        );
                                                                                if (button) {
                                                                                    const label = action === "ban"
                                                                                            ? "Đang cấm..."
                                                                                            : "Đang bỏ cấm...";
                                                                                    button.innerHTML =
                                                                                            '<span class="spinner-border spinner-border-sm me-1" '
                                                                                            + 'aria-hidden="true"></span>'
                                                                                            + label;
                                                                                }
                                                                                return true;
                                                                            }

                                                                            function banCompany(companyId) {

                                                                                if (processingCompanyIds.has(companyId)) {
                                                                                    return;
                                                                                }

                                                                                Swal.fire({

                                                                                    title: 'Cấm công ty',

                                                                                    input: 'textarea',

                                                                                    inputLabel: 'Lí do cấm',

                                                                                    inputPlaceholder:
                                                                                            'Hãy nhập lí do cấm công ty...',

                                                                                    showCancelButton: true,

                                                                                    confirmButtonText: 'Cấm',

                                                                                    cancelButtonText: 'Huỷ',

                                                                                    inputValidator: (value) => {

                                                                                        if (!value) {
                                                                                            return 'Hãy nhập lí do cấm!';
                                                                                        }

                                                                                    }

                                                                                }).then((result) => {

                                                                                    if (result.isConfirmed
                                                                                            && beginCompanyAction(companyId, "ban")) {

                                                                                        document.getElementById(
                                                                                                'banCompanyId'
                                                                                                ).value = companyId;

                                                                                        document.getElementById(
                                                                                                'banReason'
                                                                                                ).value = result.value;

                                                                                        document.getElementById(
                                                                                                'banForm'
                                                                                                ).submit();
                                                                                    }

                                                                                });

                                                                            }

                                                                            document.querySelectorAll(".unban-company-form")
                                                                                    .forEach(function (form) {
                                                                                        form.addEventListener("submit", function (event) {
                                                                                            const companyId = form.dataset.companyId;
                                                                                            if (!beginCompanyAction(companyId, "unban")) {
                                                                                                event.preventDefault();
                                                                                            }
                                                                                        });
                                                                                    });
        </script>

        <%@ include file="./../public/notify.jsp" %>

    </body>
</html>
