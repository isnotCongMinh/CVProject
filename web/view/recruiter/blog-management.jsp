<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <base href="${pageContext.request.contextPath}/">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bài đăng của tôi – CV Project</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/blog-management.css" rel="stylesheet">
</head>
<body>
<div class="admin-wrapper">
    <%@ include file="./sidebar.jsp" %>

    <div class="main-content">
        <div class="page-content">

            <%-- Header --%>
            <div class="page-header d-flex align-items-start justify-content-between">
                <div>
                    <h5><i class="bi bi-journals text-primary me-2"></i>Bài đăng của tôi</h5>
                    <p>Quản lý các bài đăng bạn đã tạo</p>
                </div>
                <a href="${pageContext.request.contextPath}/blog/create" class="btn-create">
                    <i class="bi bi-plus-lg"></i> Tạo bài mới
                </a>
            </div>

            <%-- Filter bar --%>
            <form action="${pageContext.request.contextPath}/recruiter/blog" method="get" class="filter-bar">
                <div class="search-wrap">
                    <i class="bi bi-search"></i>
                    <input type="text" name="keyword"
                           placeholder="Tìm theo tiêu đề, nội dung..."
                           value="${fn:escapeXml(param.keyword)}">
                </div>
                <select name="sort" class="filter-select">
                    <option value="newest" ${param.sort eq 'newest' or empty param.sort ? 'selected' : ''}>Mới nhất</option>
                    <option value="oldest" ${param.sort eq 'oldest' ? 'selected' : ''}>Cũ nhất</option>
                </select>
                <button type="submit" class="btn-filter">Lọc</button>
            </form>

            <%-- Table --%>
            <div class="table-card">
                <c:choose>
                    <c:when test="${empty posts}">
                        <div class="empty-state">
                            <i class="bi bi-chat-square-text"></i>
                            <p class="fw-semibold mb-1">Chưa có bài đăng nào</p>
                            <p>Hãy tạo bài đăng đầu tiên của bạn!</p>
                            <a href="${pageContext.request.contextPath}/blog/create" class="btn-create mt-3">
                                <i class="bi bi-plus-lg"></i> Đăng bài ngay
                            </a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th style="width:48px">#</th>
                                    <th style="width:64px">Ảnh</th>
                                    <th>Tiêu đề</th>
                                    <th style="width:110px">Trạng thái</th>
                                    <th style="width:110px">Ngày cập nhật</th>
                                    <th style="width:120px" class="text-center">Hành động</th>
                                </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${posts}" var="post" varStatus="st">
                                <tr>
                                    <td class="text-muted">${st.index + 1}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty post.attachments}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(post.attachments[0].url,'http')}">
                                                        <img src="${post.attachments[0].url}" class="thumb-mini" alt="">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}${post.attachments[0].url}" class="thumb-mini" alt="">
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="thumb-placeholder"><i class="bi bi-file-earmark-text"></i></div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="cell-title">
                                            <span class="t-title">${fn:escapeXml(post.title)}</span>
                                            <span class="t-excerpt">${fn:escapeXml(post.content)}</span>
                                        </div>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${post.status.name() eq 'APPROVE'}"><span class="badge-approve">Đã duyệt</span></c:when>
                                            <c:when test="${post.status.name() eq 'PENDING'}"><span class="badge-pending">Chờ duyệt</span></c:when>
                                            <c:when test="${post.status.name() eq 'REJECT'}"><span class="badge-reject">Từ chối</span></c:when>
                                        </c:choose>
                                    </td>
                                    <td class="text-muted">
                                        <c:if test="${post.updatedAt != null}">
                                            ${fn:substring(post.updatedAt.toString(), 0, 10)}
                                        </c:if>
                                    </td>
                                    <td class="text-center">
                                        <a href="${pageContext.request.contextPath}/blog/detail?postId=${post.postId}"
                                           class="btn-icon btn-icon-view" title="Xem">
                                            <i class="bi bi-eye"></i>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/blog/edit?postId=${post.postId}"
                                           class="btn-icon btn-icon-edit" title="Sửa">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <button class="btn-icon btn-icon-del" title="Xóa"
                                                onclick="confirmDelete('${post.postId}')">
                                            <i class="bi bi-trash"></i>
                                        </button>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>

        </div><%-- /page-content --%>
    </div><%-- /main-content --%>
</div><%-- /admin-wrapper --%>

<form id="deleteForm" action="${pageContext.request.contextPath}/blog/delete" method="post" style="display:none">
    <input type="hidden" name="postId" id="deletePostId">
    <input type="hidden" name="back" value="/recruiter/blog">
</form>

<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
<script>
function confirmDelete(postId) {
    Swal.fire({
        icon: 'warning', title: 'Xoá bài đăng?',
        text: 'Hành động này không thể hoàn tác.',
        showCancelButton: true,
        confirmButtonColor: '#ef4444', cancelButtonColor: '#64748b',
        confirmButtonText: 'Xoá', cancelButtonText: 'Huỷ'
    }).then(r => {
        if (r.isConfirmed) {
            document.getElementById('deletePostId').value = postId;
            document.getElementById('deleteForm').submit();
        }
    });
}
</script>
<%@ include file="./../public/notify.jsp" %>
</body>
</html>
