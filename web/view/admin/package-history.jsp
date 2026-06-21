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
    </head>

    <body>
        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content p-4">

                    <h2 class="fw-bold mb-2">Lịch sử mua gói</h2>
                    <p class="text-muted">Danh sách người dùng đã mua gói dịch vụ</p>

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

                </div>
            </main>

        </div>
    </body>
</html>