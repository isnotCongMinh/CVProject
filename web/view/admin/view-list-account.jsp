<%-- 
    Document   : view-list-account
    Created on : May 28, 2026, 2:54:55 AM
    Author     : THIS PC
--%>

<%@ taglib prefix="c"
           uri="http://java.sun.com/jsp/jstl/core" %>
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
              href="${pageContext.request.contextPath}/css/sidebar.css">
        <link rel="stylesheet"
              href="/CVProject/css/accountlist.css">

    </head>
    <body>
        <div class="admin-wrapper">

            <!-- SIDEBAR -->
            <%@ include file="./sidebar.jsp" %>

            <!-- MAIN CONTENT -->
            <div class="main-content">
                <div class="main">

                    <div class="title">
                        Account List - User Management Center
                    </div>

                    <!-- FILTER -->

                    <form action="searchAccount" method="get">

                        <div class="filter">

                            <!-- SEARCH -->

                            <div style="position: relative;">

                                <input type="text"
                                       name="search"
                                       placeholder="Search by name/email"
                                       value="${param.search}">

                                <!-- BUTTON SEARCH -->

                                <button type="submit"
                                        style="
                                        position:absolute;
                                        right:10px;
                                        top:10px;
                                        border:none;
                                        background:none;
                                        cursor:pointer;">

                                    <i class="fa-solid fa-magnifying-glass"></i>

                                </button>

                            </div>

                            <!-- ROLE -->

                            <select name="role">

                                <option value="">All Roles</option>

                                <option value="Candidate"
                                        ${param.role == 'Candidate' ? 'selected' : ''}>
                                    Candidate
                                </option>

                                <option value="Recruiter"
                                        ${param.role == 'Recruiter' ? 'selected' : ''}>
                                    Recruiter
                                </option>

                                <option value="Admin"
                                        ${param.role == 'Admin' ? 'selected' : ''}>
                                    Admin
                                </option>

                            </select>

                            <!-- SORT -->

                            <select name="sort">

                                <option value="">Default</option>

                                <option value="newest"
                                        ${param.sort == 'newest' ? 'selected' : ''}>
                                    Newest
                                </option>

                                <option value="oldest"
                                        ${param.sort == 'oldest' ? 'selected' : ''}>
                                    Oldest
                                </option>

                            </select>

                        </div>

                    </form>

                    <!-- TABLE -->

                    <div class="table-box">

                        <table>

                            <thead>

                                <tr>
                                    <th>Name</th>
                                    <th>Role</th>
                                    <th>Registration Date</th>
                                    <th>Actions</th>
                                </tr>

                            </thead>

                            <tbody>

                                <c:forEach items="${listUser}" var="u">
                                <style>
                                    .banned-row{
                                        opacity:0.4;
                                        background:#f5f5f5;
                                    }
                                </style>
                                <tr class="${u.status == 'BANNED' ? 'banned-row' : ''}">

                                    <td>${u.fullName}</td>

                                    <td>${u.role}</td>

                                    <td>${u.createdAt}</td>

                                    <td>

                                        <a href="userDetail?id=${u.userId}"
                                           class="btn view">
                                            View
                                        </a>

                                        <c:choose>

                                            <c:when test="${u.status == 'BANNED'}">

                                                <a href="unbanUser?id=${u.userId}"
                                                   class="btn btn-success">
                                                    Unban
                                                </a>

                                            </c:when>

                                            <c:otherwise>

                                                <a href="banUser?id=${u.userId}"
                                                   class="btn ban">
                                                    Ban
                                                </a>

                                            </c:otherwise>

                                        </c:choose>

                                    </td>

                                </tr>

                            </c:forEach>

                            </tbody>

                        </table>

                        <!-- PAGINATION -->

                        <div class="pagination">

                            <button>Prev</button>

                            <button class="active-page">1</button>

                            <button>2</button>

                            <button>3</button>

                            <button>Next</button>

                        </div>

                    </div>

                </div>
            </div> <!-- end main -->

        </div> <!-- end main-content -->

    </div> <!-- end admin-wrapper -->

</body>
</body>
</html>
