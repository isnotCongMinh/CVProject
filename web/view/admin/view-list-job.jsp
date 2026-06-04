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
                                                   placeholder="Tìm kiếm công việc..."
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
                                        <th>Mã JD</th>
                                        <th>Công việc</th>
                                        <th>Công ty</th>
                                        <th>Số lượng</th>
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

                                                    <td class="fw-semibold">
                                                        ${job.jobId}
                                                    </td>

                                                    <td>

                                                        <div class="fw-semibold">
                                                            ${job.title}
                                                        </div>

                                                        <small class="text-muted">
                                                            ${job.location}
                                                        </small>

                                                    </td>

                                                    <td>

                                                        <div class="d-flex align-items-center gap-2">

                                                            <img src="${companyDAO.getDetailCompany(job.companyId).getLogoUrl()}"
                                                                 class="company-logo">

                                                            <div>

                                                                <div class="fw-semibold small">
                                                                    ${companyDAO.getDetailCompany(job.companyId).getCompanyName()}
                                                                </div>

                                                            </div>

                                                        </div>

                                                    </td>

                                                    <td>
                                                        ${job.quantity}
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
                                                            <a href="approve-job?id=${job.jobId}"
                                                               class="btn btn-success btn-sm"
                                                               onclick="return confirm('Bạn có chắc muốn phê duyệt tin tuyển dụng này?')">

                                                                Phê duyệt

                                                            </a>

                                                            <!-- Từ chối -->
                                                            <a href="reject-job?id=${job.jobId}"
                                                               class="btn btn-danger btn-sm"
                                                               onclick="return confirm('Bạn có chắc muốn từ chối tin tuyển dụng này?')">

                                                                Từ chối

                                                            </a>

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

        </div>
        <%@ include file="./../public/notify.jsp" %>    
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