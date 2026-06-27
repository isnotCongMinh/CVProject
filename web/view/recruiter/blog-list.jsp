<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <base href="${pageContext.request.contextPath}/">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Bài đăng – CV Project</title>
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
                    <div class="page-header d-flex align-items-center justify-content-between">
                        <div>
                            <h5><i class="bi bi-journals text-primary me-2"></i>Bài đăng</h5>
                            <p>Xem và quản lý bài đăng cộng đồng</p>
                        </div>
                        
                        <div class="dropdown me-2">
                            <button class="btn btn-light position-relative shadow-sm"
                                    id="recruiterBlogNotificationBtn"
                                    type="button"
                                    data-notification-toggle="dropdown"
                                    data-bs-auto-close="outside"
                                    title="Thong bao">
                                <i class="bi bi-bell"></i>
                                <c:if test="${blogUnreadNotifications > 0}">
                                    <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                                        ${blogUnreadNotifications}
                                    </span>
                                </c:if>
                            </button>
                            <div class="dropdown-menu dropdown-menu-end shadow border-0 p-2"
                                 id="recruiterBlogNotificationMenu"
                                 style="min-width:320px;border-radius:14px">
                                <div class="fw-semibold px-2 py-2">Thong bao</div>
                                <c:choose>
                                    <c:when test="${empty blogNotifications}">
                                        <div class="text-muted px-2 py-3" style="font-size:13px">
                                            Chua co thong bao nao.
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${blogNotifications}" var="noti">
                                            <a class="dropdown-item rounded-3 py-2 ${noti.isRead ? '' : 'fw-semibold bg-light'}"
                                               href="${pageContext.request.contextPath}/notification/read?id=${noti.id}">
                                                <div class="fw-semibold" style="font-size:13px">
                                                    <c:out value="${noti.title}"/>
                                                </div>
                                                <div class="text-muted" style="font-size:12px;white-space:normal">
                                                    <c:out value="${noti.message}"/>
                                                </div>
                                            </a>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <c:if test="${locked != true}">
                            <a href="${pageContext.request.contextPath}/recruiter/blog/form" 
                               class="btn-create">
                                <i class="bi bi-lock-fill me-1"></i> Tạo bài mới
                            </a>
                        </c:if>
                    </div>

                    <%-- Tabs --%>
                    <div class="status-tabs">
                        <a href="${pageContext.request.contextPath}/recruiter/blog?keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${empty mine or mine ne '1' ? 'tab-all' : ''}">
                            <i class="bi bi-grid me-1"></i>Tất cả
                        </a>
                        <a href="${pageContext.request.contextPath}/recruiter/blog?mine=1&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${mine eq '1' ? 'tab-approve' : ''}">
                            <i class="bi bi-person-check me-1"></i>Bài của tôi
                        </a>
                    </div>

                    <%-- Filter --%>
                    <form action="${pageContext.request.contextPath}/recruiter/blog" method="get" class="filter-bar">
                        <input type="hidden" name="mine" value="${mine}">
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

                    <%-- Content --%>
                    <c:choose>
                        <c:when test="${empty posts}">
                            <div class="empty-wrap">
                                <i class="bi bi-chat-square-text"></i>
                                <p class="fw-semibold mb-1">Chưa có bài đăng nào</p>
                                <c:if test="${mine eq '1'}">
                                    <c:if test="${mine eq '1' && locked != true}">
                                        <a href="${pageContext.request.contextPath}/recruiter/blog/form" class="btn-create mt-3">
                                            <i class="bi bi-plus-lg"></i> Đăng bài ngay
                                        </a>
                                    </c:if>
                                </c:if>
                            </div>
                        </c:when>

                        <%-- Tab "Của tôi" → table có CRUD --%>
                        <c:when test="${mine eq '1'}">
                            <div class="table-card">
                                <table>
                                    <thead>
                                        <tr>
                                            <th style="width:48px">#</th>
                                            <th style="width:64px">Ảnh</th>
                                            <th>Tiêu đề</th>
                                            <th style="width:110px">Trạng thái</th>
                                            <th style="width:110px">Ngày tạo</th>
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
                                                    <c:if test="${post.createdAt != null}">
                                                        ${fn:substring(post.createdAt.toString(), 0, 10)}
                                                    </c:if>
                                                </td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/recruiter/blog/detail?postId=${post.postId}"
                                                       class="btn-icon btn-icon-view" title="Xem">
                                                        <i class="bi bi-eye"></i>
                                                    </a>
                                                    <c:if test="${locked != true}">
    <a href="${pageContext.request.contextPath}/recruiter/blog/form?postId=${post.postId}"
       class="btn-icon btn-icon-edit" title="Sửa">
        <i class="bi bi-pencil"></i>
    </a>

    <button class="btn-icon btn-icon-del" title="Xóa"
            onclick="confirmDelete('${post.postId}')">
        <i class="bi bi-trash"></i>
    </button>
</c:if>
                                                    <button class="btn-icon btn-icon-del" title="Xóa"
                                                            onclick="confirmDelete('${post.postId}')">
                                                        <i class="bi bi-trash"></i>
                                                    </button>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <c:if test="${totalPages > 1}">
                                <nav class="mt-5 d-flex justify-content-center">
                                    <ul class="pagination">
                                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                                            <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog?mine=1&page=${currentPage-1}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                                <i class="bi bi-chevron-left"></i>
                                            </a>
                                        </li>
                                        <c:forEach begin="1" end="${totalPages}" var="p">
                                            <li class="page-item ${p eq currentPage ? 'active' : ''}">
                                                <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog?mine=1&page=${p}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">${p}</a>
                                            </li>
                                        </c:forEach>
                                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                            <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog?mine=1&page=${currentPage+1}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                                <i class="bi bi-chevron-right"></i>
                                            </a>
                                        </li>
                                    </ul>
                                </nav>
                            </c:if>
                        </c:when>

                        <%-- Tab "Tất cả" → card grid --%>
                        <c:otherwise>
                            <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
                                <c:forEach items="${posts}" var="post">
                                    <div class="col">
                                        <div class="post-card"
                                             onclick="location = '${pageContext.request.contextPath}/recruiter/blog/detail?postId=${post.postId}'">
                                            <div class="post-thumb">
                                                <c:choose>
                                                    <c:when test="${not empty post.attachments}">
                                                        <c:choose>
                                                            <c:when test="${fn:startsWith(post.attachments[0].url,'http')}">
                                                                <img src="${post.attachments[0].url}" alt="">
                                                            </c:when>
                                                            <c:otherwise>
                                                                <img src="${pageContext.request.contextPath}${post.attachments[0].url}" alt="">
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
                                                                <img src="${pageContext.request.contextPath}/${post.userCreated.avatarUrl}" alt="" style="width:100%;height:100%;object-fit:cover;border-radius:50%">
                                                            </c:when>
                                                            <c:when test="${not empty post.userCreated.fullName}">
                                                                ${fn:toUpperCase(fn:substring(post.userCreated.fullName,0,1))}
                                                            </c:when>
                                                            <c:otherwise>U</c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                    <div>
                                                        <div class="author-name"><c:out value="${post.userCreated.fullName}" default="Unknown"/></div>
                                                        <div class="author-time">
                                                            <i class="bi bi-clock me-1"></i>
                                                            <c:if test="${post.createdAt != null}">${fn:substring(post.createdAt.toString(),0,10)}</c:if>
                                                            </div>
                                                        </div>
                                                    </div>
                                                    <div class="post-title">${fn:escapeXml(post.title)}</div>
                                                <div class="post-excerpt">${fn:escapeXml(post.content)}</div>
                                            </div>
                                            <div class="post-card-footer" onclick="event.stopPropagation()">
                                                <a href="${pageContext.request.contextPath}/recruiter/blog/detail?postId=${post.postId}"
                                                   class="cmt-link">
                                                    <i class="bi bi-chat-dots"></i> Bình luận
                                                </a>
                                                <c:choose>
                                                    <c:when test="${post.status.name() eq 'APPROVE'}"><span class="badge-approve">Đã duyệt</span></c:when>
                                                    <c:when test="${post.status.name() eq 'PENDING'}"><span class="badge-pending">Chờ duyệt</span></c:when>
                                                    <c:when test="${post.status.name() eq 'REJECT'}"><span class="badge-reject">Từ chối</span></c:when>
                                                </c:choose>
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
                                            <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog?page=${currentPage-1}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                                <i class="bi bi-chevron-left"></i>
                                            </a>
                                        </li>
                                        <c:forEach begin="1" end="${totalPages}" var="p">
                                            <li class="page-item ${p eq currentPage ? 'active' : ''}">
                                                <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog?page=${p}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">${p}</a>
                                            </li>
                                        </c:forEach>
                                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                            <a class="page-link" href="${pageContext.request.contextPath}/recruiter/blog?page=${currentPage+1}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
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

        <form id="deleteForm" action="${pageContext.request.contextPath}/recruiter/blog/form"
              method="post" style="display:none">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="postId" id="deletePostId">
        </form>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
        <script>
                                                document.addEventListener('DOMContentLoaded', function () {
                                                    const btn = document.getElementById('recruiterBlogNotificationBtn');
                                                    const menu = document.getElementById('recruiterBlogNotificationMenu');
                                                    if (!btn || !menu)
                                                        return;
                                                    btn.addEventListener('click', function (event) {
                                                        event.preventDefault();
                                                        event.stopPropagation();
                                                        if (window.bootstrap && window.bootstrap.Dropdown) {
                                                            window.bootstrap.Dropdown.getOrCreateInstance(btn).toggle();
                                                            return;
                                                        }
                                                        menu.classList.toggle('show');
                                                    });
                                                    document.addEventListener('click', function (event) {
                                                        if (!menu.classList.contains('show'))
                                                            return;
                                                        if (menu.contains(event.target) || btn.contains(event.target))
                                                            return;
                                                        menu.classList.remove('show');
                                                    });
                                                });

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
