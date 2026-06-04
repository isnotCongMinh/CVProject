<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Quản lý công ty</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">

        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">

        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" rel="stylesheet">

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

            /* TABLE */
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
        </style>
    </head>

    <body>

        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <div class="main-content">

                <main class="page-content">

                    <div class="mb-4">
                        <h2 class="fw-bold">
                            Quản lý công ty
                        </h2>
                        <p class="text-muted mb-0">
                            Quản lý và phê duyệt thông tin các công ty trên hệ thống
                        </p>
                    </div>

                    <div class="card shadow-sm border-0 mb-4">
                        <div class="card-body">
                            <div class="d-flex gap-2">
                                <a href="${pageContext.request.contextPath}/admin/company-management" 
                                   class="btn btn-outline-primary ${param.status == null ? 'active' : ''}">
                                    Tất cả
                                </a>
                                <a href="${pageContext.request.contextPath}/admin/company-management?status=PENDING" 
                                   class="btn btn-outline-warning ${param.status == 'PENDING' ? 'active' : ''}">
                                    Chờ duyệt
                                </a>
                                <a href="${pageContext.request.contextPath}/admin/company-management?status=APPROVED" 
                                   class="btn btn-outline-success ${param.status == 'APPROVED' ? 'active' : ''}">
                                    Đã duyệt
                                </a>
                                <a href="${pageContext.request.contextPath}/admin/company-management?status=REJECTED" 
                                   class="btn btn-outline-danger ${param.status == 'REJECTED' ? 'active' : ''}">
                                    Từ chối
                                </a>
                            </div>
                        </div>
                    </div>

                    <div class="card shadow-sm border-0">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Tên công ty</th>
                                        <th>Email</th>
                                        <th>Số điện thoại</th>
                                        <th>Trạng thái</th>
                                        <th>Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty companies}">
                                            <tr>
                                                <td colspan="5" class="text-center py-5 text-muted">
                                                    Không tìm thấy dữ liệu công ty
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach items="${companies}" var="c">
                                                <tr>
                                                    <td class="fw-semibold">
                                                        ${c.companyName}
                                                    </td>
                                                    <td>
                                                        ${c.email}
                                                    </td>
                                                    <td>
                                                        ${c.phoneNumber}
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${c.status == 'PENDING'}">
                                                                <span class="badge bg-warning text-dark">Chờ duyệt</span>
                                                            </c:when>
                                                            <c:when test="${c.status == 'APPROVED'}">
                                                                <span class="badge bg-success">Đã duyệt</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="badge bg-danger">Từ chối</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td>
                                                        <div class="d-flex align-items-center gap-2 flex-nowrap">
                                                            <a href="${pageContext.request.contextPath}/admin/company-management?action=detail&companyId=${c.companyId}"
                                                               class="btn btn-outline-primary btn-sm">
                                                                Xem chi tiết
                                                            </a>

                                                            <c:if test="${c.status == 'PENDING'}">
                                                                <form action="${pageContext.request.contextPath}/admin/company-management" method="post" class="mb-0 d-inline">
                                                                    <input type="hidden" name="companyId" value="${c.companyId}">
                                                                    <button type="submit" name="action" value="approve" 
                                                                            class="btn btn-success btn-sm"
                                                                            onclick="return confirm('Bạn có chắc muốn phê duyệt công ty này?')">
                                                                        Phê duyệt
                                                                    </button>
                                                                </form>

                                                                <form action="${pageContext.request.contextPath}/admin/company-management" method="post" class="mb-0 d-inline">
                                                                    <input type="hidden" name="companyId" value="${c.companyId}">
                                                                    <button type="submit" name="action" value="reject" 
                                                                            class="btn btn-danger btn-sm"
                                                                            onclick="return confirm('Bạn có chắc muốn từ chối công ty này?')">
                                                                        Từ chối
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

                </main>
            </div>
        </div>

        <%@ include file="./../public/notify.jsp" %>
    </body>
</html>