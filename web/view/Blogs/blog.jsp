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
        <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
    </head>
    <body>

        <%@ include file="./../public/header.jsp" %>

        <!-- Topbar -->
        <div class="post-topbar">
            <div class="container">
                <div class="d-flex align-items-center gap-3">
                    <h5><i class="bi bi-journals text-primary me-2"></i>Bài đăng</h5>

                    <form action="${pageContext.request.contextPath}/blog" method="get" class="search-box">
                        <i class="bi bi-search"></i>
                        <input type="text" name="keyword"
                               placeholder="Tìm kiếm bài đăng..."
                               value="${fn:escapeXml(param.keyword)}">
                    </form>
            <div class="ms-auto d-flex align-items-center gap-2">
                        <c:if test="${not empty sessionScope.user}">
                            <div class="dropdown">
                                <button class="btn btn-light position-relative shadow-sm"
                                        type="button"
                                        data-bs-toggle="dropdown"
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
                        </c:if>
                        <a href="${pageContext.request.contextPath}/blog/create" class="btn-create d-inline-flex mt-3">
                            <i class="bi bi-plus-lg"></i> Tạo bài đăng
                        </a>
                    </div>
                </div>
            </div>
        </div>

        <!-- Main content -->
        <div class="container py-4">

            <!-- Toolbar -->
            <div class="d-flex align-items-center justify-content-between mb-4">
                <div class="status-tabs">
        <a href="${pageContext.request.contextPath}/blog?keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
           class="status-tab ${empty mine or mine ne '1' ? 'tab-all' : ''}">
            <i class="bi bi-grid me-1"></i>Tất cả
        </a>

        <c:if test="${not empty sessionScope.user}">
            <a href="${pageContext.request.contextPath}/blog?mine=1&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
               class="status-tab ${mine eq '1' ? 'tab-approve' : ''}">
                <i class="bi bi-person-check me-1"></i>Bài của tôi
            </a>
        </c:if>
    </div>
                <select class="form-select form-select-sm w-auto shadow-sm border-0 bg-white"
                        style="border-radius:10px;font-size:13px"
                        onchange="location = '${pageContext.request.contextPath}/blog?mine=${mine}&sort=' + this.value + '&keyword=${fn:escapeXml(param.keyword)}'">
                    <option value="newest" ${param.sort eq 'newest' or empty param.sort ? 'selected' : ''}>Mới nhất</option>
                    <option value="oldest" ${param.sort eq 'oldest' ? 'selected' : ''}>Cũ nhất</option>
                </select>
            </div>

            <c:choose>

                <%-- EMPTY STATE --%>
                <c:when test="${empty posts}">
                    <div class="empty-wrap">
                        <i class="bi bi-chat-square-text"></i>
                        <p class="fw-semibold mb-1" style="font-size:16px;color:#475569">Chưa có bài đăng nào</p>
                        <p style="font-size:13px">Hãy là người đầu tiên chia sẻ với cộng đồng!</p>
                        <a href="${pageContext.request.contextPath}/blog/create" class="btn-create">
                            <i class="bi bi-plus-lg"></i> Đăng bài ngay
                        </a>
                    </div>
                </c:when>

                <%-- GRID --%>
                <c:otherwise>
                    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
                        <c:forEach items="${posts}" var="post">
                            <div class="col">
                                <div class="post-card"
                                     onclick="location = '${pageContext.request.contextPath}/blog/detail?postId=${post.postId}'">

                                    <%-- Thumbnail --%>
                                    <div class="post-thumb">
                                        <c:choose>
                                            <c:when test="${not empty post.attachments}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(post.attachments[0].url,'http')}">
                                                        <img src="${post.attachments[0].url}"
                                                             alt="thumbnail"
                                                             style="width:100%;height:100%;object-fit:cover">
                                                    </c:when>

                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}${post.attachments[0].url}"
                                                             alt="thumbnail"
                                                             style="width:100%;height:100%;object-fit:cover">
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:when>
                                            <c:otherwise>
                                                <i class="bi bi-file-earmark-text thumb-icon"></i>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <%-- Body --%>
                                    <div class="post-card-body">
                                        <div class="author-row">

                                            <div class="post-avatar">
                                                <c:choose>
                                                    <c:when test="${post.userCreated != null and not empty post.userCreated.avatarUrl}">
                                                        <img src="${pageContext.request.contextPath}/${post.userCreated.avatarUrl}"
                                                             alt="avatar"
                                                             style="width:100%;height:100%;object-fit:cover;border-radius:50%;">
                                                    </c:when>

                                                    <c:when test="${post.userCreated != null and not empty post.userCreated.fullName}">
                                                        ${fn:toUpperCase(fn:substring(post.userCreated.fullName,0,1))}
                                                    </c:when>

                                                    <c:otherwise>
                                                        U
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>

                                            <div>
                                                <div class="author-name">
                                                    ${fn:escapeXml(post.title)}
                                                </div>

                                                <div class="author-time">
                                                    <i class="bi bi-person me-1"></i>
                                                    <c:out value="${post.userCreated.fullName}" default="Unknown User"/>
                                                </div>

                                                <div class="author-time">
                                                    <i class="bi bi-clock me-1"></i>
                                                    <c:if test="${post.createdAt != null}">
                                                        ${fn:substring(post.createdAt.toString(), 0, 10)}
                                                    </c:if>
                                                </div>
                                            </div>

                                        </div>

                                        <div class="post-excerpt">
                                            ${fn:escapeXml(post.content)}
                                        </div>
                                    </div>

                                    <%-- Footer --%>
                                    <div class="post-card-footer" onclick="event.stopPropagation()">

                                        <a href="${pageContext.request.contextPath}/blog/detail?postId=${post.postId}"
                                           class="cmt-link">
                                            <i class="bi bi-chat-dots"></i>
                                            Bình luận
                                        </a>

                                        <div class="d-flex align-items-center gap-2">

                                            <%-- Badge trạng thái --%>
                                            <c:choose>
                                                <c:when test="${post.status.name() eq 'APPROVE'}">
                                                    <span class="badge-approve">Đã duyệt</span>
                                                </c:when>
                                                <c:when test="${post.status.name() eq 'PENDING'}">
                                                    <span class="badge-pending">Chờ duyệt</span>
                                                </c:when>
                                                <c:when test="${post.status.name() eq 'REJECT'}">
                                                    <span class="badge-reject">Từ chối</span>
                                                </c:when>
                                            </c:choose>

                                            <%-- Sửa / Xoá chỉ hiện với chủ bài hoặc admin --%>
                                            <c:if test="${sessionScope.user.userId eq post.userCreated.userId
                                                          or sessionScope.user.role eq 'SYSTEM_ADMIN'}">
                                                  <a href="${pageContext.request.contextPath}/blog/edit?postId=${post.postId}"
                                                     class="btn-icon btn-icon-edit"
                                                     title="Sửa bài"
                                                     onclick="event.stopPropagation()">
                                                      <i class="bi bi-pencil"></i>
                                                  </a>
                                                  <button class="btn-icon btn-icon-del"
                                                          title="Xoá bài"
                                                          onclick="event.stopPropagation(); confirmDelete('${post.postId}')">
                                                      <i class="bi bi-trash"></i>
                                                  </button>
                                            </c:if>
                                        </div>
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
                                    <a class="page-link"
                                      href="${pageContext.request.contextPath}/blog?page=${currentPage - 1}&mine=${mine}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                        <i class="bi bi-chevron-left"></i>
                                    </a>
                                </li>
                                <c:forEach begin="1" end="${totalPages}" var="p">
                                    <li class="page-item ${p eq currentPage ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/blog?page=${p}&mine=${mine}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">${p}</a>
                                    </li>
                                </c:forEach>
                                <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/blog?page=${currentPage + 1}&mine=${mine}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}">
                                        <i class="bi bi-chevron-right"></i>
                                    </a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>

        <%-- Form ẩn để submit DELETE --%>
        <form id="deleteForm" action="${pageContext.request.contextPath}/blog/delete" method="post" style="display:none">
            <input type="hidden" name="postId" id="deletePostId">
        </form>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
        <script>
                                                              function confirmDelete(postId) {
                                                                  Swal.fire({
                                                                      icon: 'warning',
                                                                      title: 'Xoá bài đăng?',
                                                                      text: 'Hành động này không thể hoàn tác.',
                                                                      showCancelButton: true,
                                                                      confirmButtonColor: '#ef4444',
                                                                      cancelButtonColor: '#64748b',
                                                                      confirmButtonText: 'Xoá',
                                                                      cancelButtonText: 'Huỷ'
                                                                  }).then(result => {
                                                                      if (result.isConfirmed) {
                                                                          document.getElementById('deletePostId').value = postId;
                                                                          document.getElementById('deleteForm').submit();
                                                                      }
                                                                  });
                                                              }
        </script>

        <%@ include file="./../public/notify.jsp" %>
    </body>
</html>
