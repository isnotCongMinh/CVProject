<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Cộng đồng – CV Project</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/blog-management.css" rel="stylesheet">
</head>
<body>
<div class="admin-wrapper">
    <%@ include file="./sidebar.jsp" %>

    <div class="main-content">
        <div class="page-content">

            <%-- Header --%>
            <div class="page-header d-flex align-items-center justify-content-between">
                <div>
                    <h5><i class="bi bi-people text-primary me-2"></i>Cộng đồng</h5>
                    <p>Tất cả bài đăng từ cộng đồng</p>
                </div>
                <a href="${pageContext.request.contextPath}/blog/create?back=/recruiter/blog/list"
                   class="btn-create">
                    <i class="bi bi-plus-lg"></i> Tạo bài mới
                </a>
            </div>

            <%-- Filter --%>
            <form action="${pageContext.request.contextPath}/recruiter/blog/list" method="get" class="filter-bar">
                <div class="search-wrap">
                    <i class="bi bi-search"></i>
                    <input type="text" name="keyword"
                           placeholder="Tìm kiếm bài đăng..."
                           value="${fn:escapeXml(param.keyword)}">
                </div>
                <select name="sort" class="filter-select">
                    <option value="newest" ${param.sort eq 'newest' or empty param.sort ? 'selected' : ''}>Mới nhất</option>
                    <option value="oldest" ${param.sort eq 'oldest' ? 'selected' : ''}>Cũ nhất</option>
                </select>
                <button type="submit" class="btn-filter">Lọc</button>
            </form>

            <%-- Grid card --%>
            <c:choose>
                <c:when test="${empty posts}">
                    <div class="empty-wrap">
                        <i class="bi bi-chat-square-text"></i>
                        <p class="fw-semibold mb-1">Chưa có bài đăng nào</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
                        <c:forEach items="${posts}" var="post">
                            <div class="col">
                                <div class="post-card"
                                     onclick="location='${pageContext.request.contextPath}/blog/detail?postId=${post.postId}'">

                                    <div class="post-thumb">
                                        <c:choose>
                                            <c:when test="${not empty post.attachments}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(post.attachments[0].url,'http')}">
                                                        <img src="${post.attachments[0].url}" alt="thumbnail" style="width:100%;height:100%;object-fit:cover">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}${post.attachments[0].url}" alt="thumbnail" style="width:100%;height:100%;object-fit:cover">
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:when>
                                            <c:otherwise>
                                                <i class="bi bi-file-earmark-text thumb-icon"></i>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <div class="post-card-body">
                                        <div class="author-row">
                                            <div class="post-avatar">
                                                <c:choose>
                                                    <c:when test="${not empty post.userCreated.avatarUrl}">
                                                        <img src="${pageContext.request.contextPath}/${post.userCreated.avatarUrl}" alt="avatar" style="width:100%;height:100%;object-fit:cover;border-radius:50%">
                                                    </c:when>
                                                    <c:when test="${not empty post.userCreated.fullName}">
                                                        ${fn:toUpperCase(fn:substring(post.userCreated.fullName,0,1))}
                                                    </c:when>
                                                    <c:otherwise>U</c:otherwise>
                                                </c:choose>
                                            </div>
                                            <div>
                                                <div class="author-name">${fn:escapeXml(post.title)}</div>
                                                <div class="author-time"><i class="bi bi-person me-1"></i><c:out value="${post.userCreated.fullName}" default="Unknown"/></div>
                                                <div class="author-time"><i class="bi bi-clock me-1"></i>
                                                    <c:if test="${post.createdAt != null}">${fn:substring(post.createdAt.toString(),0,10)}</c:if>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="post-excerpt">${fn:escapeXml(post.content)}</div>
                                    </div>

                                    <div class="post-card-footer" onclick="event.stopPropagation()">
                                        <a href="${pageContext.request.contextPath}/blog/detail?postId=${post.postId}" class="cmt-link">
                                            <i class="bi bi-chat-dots"></i> Bình luận
                                        </a>
                                        <span class="badge-approve">Đã duyệt</span>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>

                    <%-- Pagination --%>
                    <c:if test="${totalPages > 1}">
                        <nav class="mt-5 d-flex justify-content-center">
                            <ul class="pagination">
                                <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog/list?page=${currentPage-1}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                        <i class="bi bi-chevron-left"></i>
                                    </a>
                                </li>
                                <c:forEach begin="1" end="${totalPages}" var="p">
                                    <li class="page-item ${p eq currentPage ? 'active' : ''}">
                                        <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog/list?page=${p}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">${p}</a>
                                    </li>
                                </c:forEach>
                                <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                    <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog/list?page=${currentPage+1}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                        <i class="bi bi-chevron-right"></i>
                                    </a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>
                </c:otherwise>
            </c:choose>

        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="./../public/notify.jsp" %>
</body>
</html>