<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Lịch sử mua gói</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">

        <style>
            body {
                background: #f8fafc;
            }

            .table td {
                vertical-align: middle;
            }

            .table th {
                white-space: nowrap;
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
                <div class="page-content p-4">

                    <h2 class="fw-bold mb-2">Lịch sử mua gói</h2>
                    <p class="text-muted">Danh sách người dùng đã mua gói dịch vụ</p>
                    <div class="card shadow-sm border-0 mb-4">
                        <div class="card-body">
                            <form method="get" action="${pageContext.request.contextPath}/admin/package-history">
                                <div class="row g-2">

                                    <div class="col-md-3">
                                        <input type="text"
                                               name="keyword"
                                               class="form-control"
                                               placeholder="Tìm người mua, email, gói..."
                                               value="${param.keyword}">
                                    </div>

                                    <div class="col-md-2">
                                        <select name="role" class="form-select" onchange="this.form.submit()">
                                            <option value="" ${empty param.role ? 'selected' : ''}>Tất cả vai trò</option>
                                            <option value="CANDIDATE" ${param.role == 'CANDIDATE' ? 'selected' : ''}>Ứng viên</option>
                                            <option value="RECRUITER" ${param.role == 'RECRUITER' ? 'selected' : ''}>Nhà tuyển dụng</option>
                                        </select>
                                    </div>

                                    <div class="col-md-2">
                                        <select name="status" class="form-select" onchange="this.form.submit()">
                                            <option value="" ${empty param.status ? 'selected' : ''}>Tất cả trạng thái</option>
                                            <option value="SUCCESS" ${param.status == 'SUCCESS' ? 'selected' : ''}>Thành công</option>
                                            <option value="PENDING" ${param.status == 'PENDING' ? 'selected' : ''}>Đang chờ</option>
                                            <option value="FAILED" ${param.status == 'FAILED' ? 'selected' : ''}>Thất bại</option>
                                        </select>
                                    </div>

                                    <div class="col-md-3">
                                        <select name="sort" class="form-select" onchange="this.form.submit()">
                                            <option value="newest" ${param.sort == 'newest' ? 'selected' : ''}>Mới nhất</option>
                                            <option value="oldest" ${param.sort == 'oldest' ? 'selected' : ''}>Cũ nhất</option>
                                            <option value="amountAsc" ${param.sort == 'amountAsc' ? 'selected' : ''}>Số tiền tăng dần</option>
                                            <option value="amountDesc" ${param.sort == 'amountDesc' ? 'selected' : ''}>Số tiền giảm dần</option>
                                            <option value="nameAsc" ${param.sort == 'nameAsc' ? 'selected' : ''}>Tên A-Z</option>
                                            <option value="nameDesc" ${param.sort == 'nameDesc' ? 'selected' : ''}>Tên Z-A</option>
                                        </select>
                                    </div>

                                    <div class="col-md-2">
                                        <button type="submit" class="btn btn-primary w-100">
                                            Tìm kiếm
                                        </button>
                                    </div>

                                </div>
                            </form>
                        </div>
                    </div>
                    <div class="card shadow-sm border-0">
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Người mua</th>
                                        <th>Email</th>
                                        <th>Vai trò</th>
                                        <th>Gói</th>
                                        <th>Số tiền</th>
                                        <th>Phương thức</th>
                                        <th>Trạng thái</th>
                                        <th>Ngày tạo</th>
                                        <th>Ngày thanh toán</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty histories}">
                                            <tr>
                                                <td colspan="9" class="text-center text-muted py-5">
                                                    Chưa có lịch sử mua gói
                                                </td>
                                            </tr>
                                        </c:when>

                                        <c:otherwise>
                                            <c:forEach items="${histories}" var="h">
                                                <tr>
                                                    <td class="fw-semibold">${h.userFullName}</td>
                                                    <td>${h.userEmail}</td>
                                                    <td>${h.userRole}</td>
                                                    <td>${h.packageName}</td>
                                                    <td>${h.amount}</td>
                                                    <td>${h.paymentMethod}</td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${h.status == 'SUCCESS'}">
                                                                <span class="badge bg-success">Thành công</span>
                                                            </c:when>
                                                            <c:when test="${h.status == 'PENDING'}">
                                                                <span class="badge bg-warning text-dark">Đang chờ</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="badge bg-danger">Thất bại</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td>${h.createdAt}</td>
                                                    <td>${h.paidAt}</td>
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
                                       href="${pageContext.request.contextPath}/admin/package-history?page=${currentPage - 1}&keyword=${param.keyword}&role=${param.role}&status=${param.status}&sort=${param.sort}">
                                        Prev
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/admin/package-history?page=${i}&keyword=${param.keyword}&role=${param.role}&status=${param.status}&sort=${param.sort}">
                                            ${i}
                                        </a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/admin/package-history?page=${currentPage + 1}&keyword=${param.keyword}&role=${param.role}&status=${param.status}&sort=${param.sort}">
                                        Next
                                    </a>
                                </li>

                            </ul>
                        </nav>
                    </c:if>
                </div>
            </main>

        </div>
    </body>
</html>