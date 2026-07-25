<%-- 
    Document   : view-list-account
    Created on : May 28, 2026, 2:54:55 AM
    Author     : THIS PC
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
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
              href="${pageContext.request.contextPath}/css/acccountlist.css">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/sidebar.css">
        

    </head>
    <body>
        <div class="admin-wrapper">

            <!-- SIDEBAR -->
            <%@ include file="./sidebar.jsp" %>

            <!-- MAIN CONTENT -->
            <div class="main-content">
                <div class="page-content">
                    <c:if test="${not empty param.error}">
                        <div class="alert alert-danger"><c:out value="${param.error}"/></div>
                    </c:if>

                    <div class="title">
                        Danh sách tài khoản - Trung tâm quản lí người dùng
                    </div>

                    <!-- FILTER -->

                    <div class="card shadow-sm border-0 mb-4">
                        <div class="card-body">
                            <form action="${pageContext.request.contextPath}/admin/account"
                                  method="post">
                                <div class="row g-2">
                                    <div class="col-md-4">
                                        <input type="text"
                                               name="search"
                                               class="form-control"
                                               placeholder="Tìm kiếm bằng tên"
                                               value="${param.search}">
                                    </div>

                                    <div class="col-md-3">
                                        <select name="role"
                                                class="form-select"
                                                onchange="this.form.submit()">
                                            <option value="">Tất cả vai trò</option>
                                            <option value="Candidate"
                                                    ${param.role == 'Candidate' ? 'selected' : ''}>
                                                Candidate
                                            </option>
                                            <option value="Recruiter"
                                                    ${param.role == 'Recruiter' ? 'selected' : ''}>
                                                Recruiter
                                            </option>
                                            <option value="SYSTEM_ADMIN"
                                                    ${param.role == 'SYSTEM_ADMIN' ? 'selected' : ''}>
                                                Admin
                                            </option>
                                        </select>
                                    </div>

                                    <div class="col-md-3">
                                        <select name="sort"
                                                class="form-select"
                                                onchange="this.form.submit()">
                                            <option value=""
                                                    ${empty param.sort ? 'selected' : ''}>
                                                Mặc định
                                            </option>
                                            <option value="newest"
                                                    ${param.sort == 'newest' ? 'selected' : ''}>
                                                Mới nhất
                                            </option>
                                            <option value="oldest"
                                                    ${param.sort == 'oldest' ? 'selected' : ''}>
                                                Cũ nhất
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

                    <div class="table-box">

                        <table>

                            <thead>

                                <tr>
                                    <th>Tên</th>
                                    <th>Vai trò</th>
                                    <th>Ngày tạo</th>
                                    <th>Hành động</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach items="${listUser}" var="u">

                                    <tr class="${u.status == 'BANNED' ? 'banned-row' : ''}">

                                        <td>${u.fullName}</td>

                                        <td>${u.role}</td>

                                        <td>${u.createdAtDisplay}</td>

                                        <td>

                                            <a href="userDetail?id=${u.userId}"
                                               class="btn view">
                                                Xem 
                                            </a>
                                            <c:if test="${u.role != 'SYSTEM_ADMIN'}">
                                                <c:choose>

                                                    <c:when test="${u.status == 'BANNED'}">

                                                        <form action="${pageContext.request.contextPath}/admin/unbanUser"
                                                              method="post" class="d-inline">
                                                            <input type="hidden" name="id" value="${u.userId}">
                                                            <button type="submit" class="btn btn-success">
                                                            Hủy cấm
                                                            </button>
                                                        </form>

                                                    </c:when>

                                                    <c:otherwise>

                                                        <form action="${pageContext.request.contextPath}/admin/banUser"
                                                              method="post" class="d-inline">
                                                            <input type="hidden" name="id" value="${u.userId}">
                                                            <button type="submit" class="btn ban">
                                                            Cấm
                                                            </button>
                                                        </form>

                                                    </c:otherwise>

                                                </c:choose>
                                            </c:if>
                                        </td>

                                    </tr>

                                </c:forEach>

                            </tbody>

                        </table>

                        <!-- PAGINATION -->

                        <div class="pagination">

                            <!-- PREV -->

                            <c:if test="${currentPage > 1}">

                                <a class="page-btn"
                                   href="account?page=${currentPage-1}&search=${param.search}&role=${param.role}&sort=${param.sort}">
                                    Prev
                                </a>

                            </c:if>

                            <!-- PAGE NUMBER -->

                            <c:forEach begin="1"
                                       end="${totalPages}"
                                       var="i">

                                <a href="account?page=${i}&search=${param.search}&role=${param.role}&sort=${param.sort}"
                                   class="page-btn ${i == currentPage ? 'active-page' : ''}">
                                    ${i}
                                </a>

                            </c:forEach>

                            <!-- NEXT -->

                            <c:if test="${currentPage < totalPages}">

                                <a class="page-btn"
                                   href="account?page=${currentPage+1}&search=${param.search}&role=${param.role}&sort=${param.sort}">
                                    Next
                                </a>

                            </c:if>

                        </div>

                    </div>

                </div>
            </div> <!-- end main -->

        </div> <!-- end main-content -->
        <%@ include file="./../public/notify.jsp" %> 
    </body>
</html>
