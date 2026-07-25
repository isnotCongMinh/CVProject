<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
     <base href="${pageContext.request.contextPath}/">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Chi tiết bài đăng – Admin</title>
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

            <%-- Breadcrumb --%>
            <div class="breadcrumb-bar mb-4">
                <a href="${pageContext.request.contextPath}/admin/blog">
                    <i class="bi bi-journals me-1"></i>Quản lý bài đăng
                </a>
                <i class="bi bi-chevron-right"></i>
                <span>Chi tiết</span>
            </div>

            <c:choose>
                <c:when test="${empty post}">
                    <div class="empty-wrap">
                        <i class="bi bi-file-earmark-x"></i>
                        <p class="fw-semibold mb-1">Bài đăng không tồn tại</p>
                        <a href="${pageContext.request.contextPath}/admin/blog" class="btn-create mt-3">
                            <i class="bi bi-arrow-left me-1"></i> Quay lại
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div style="max-width:860px">

                        <%-- Post card --%>
                        <div class="form-card mb-4">
                            <div class="detail-header">
                                <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">

                                    <%-- Author --%>
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="post-avatar" style="width:48px;height:48px;font-size:18px">
                                            <c:choose>
                                                <c:when test="${not empty post.userCreated.avatarUrl}">
                                                    <img src="${pageContext.request.contextPath}/${post.userCreated.avatarUrl}"
                                                         alt="" style="width:100%;height:100%;object-fit:cover;border-radius:50%">
                                                </c:when>
                                                <c:when test="${not empty post.userCreated.fullName}">
                                                    ${fn:toUpperCase(fn:substring(post.userCreated.fullName,0,1))}
                                                </c:when>
                                                <c:otherwise>U</c:otherwise>
                                            </c:choose>
                                        </div>
                                        <div>
                                            <div class="author-name" style="font-size:15px">
                                                ${fn:escapeXml(post.userCreated.fullName)}
                                            </div>
                                            <div class="author-time">
                                                <i class="bi bi-clock me-1"></i>
                                                <c:if test="${post.createdAt != null}">
                                                    ${fn:substring(post.createdAt.toString(),0,16).replace('T',' ')}
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>

                                    <%-- Badge + Actions --%>
                                    <div class="d-flex align-items-center gap-2 flex-wrap">
                                        <c:choose>
                                            <c:when test="${post.status.name() eq 'APPROVE'}"><span class="badge-approve">Đã duyệt</span></c:when>
                                            <c:when test="${post.status.name() eq 'PENDING'}"><span class="badge-pending">Chờ duyệt</span></c:when>
                                            <c:when test="${post.status.name() eq 'REJECT'}"><span class="badge-reject">Từ chối</span></c:when>
                                        </c:choose>

                                        <%-- A pending post can receive exactly one final decision. --%>
                                        <c:if test="${post.status.name() eq 'PENDING'}">
                                            <form action="${pageContext.request.contextPath}/blog/approve"
                                                  method="post" style="display:inline">
                                                <input type="hidden" name="postId" value="${post.postId}">
                                                <input type="hidden" name="back" value="/admin/blog/detail?postId=${post.postId}">
                                                <button type="submit" class="btn-icon btn-icon-approve" title="Duyệt">
                                                    <i class="bi bi-check-lg"></i>
                                                </button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/blog/reject"
                                                  method="post" style="display:inline">
                                                <input type="hidden" name="postId" value="${post.postId}">
                                                <input type="hidden" name="back" value="/admin/blog/detail?postId=${post.postId}">
                                                <button type="submit" class="btn-icon btn-icon-reject" title="Từ chối">
                                                    <i class="bi bi-x-lg"></i>
                                                </button>
                                            </form>
                                        </c:if>

                                        <c:if test="${not empty post.userCreated
                                                      and sessionScope.user.userId eq post.userCreated.userId}">
                                            <a href="${pageContext.request.contextPath}/admin/blog/form?postId=${post.postId}"
                                               class="btn-icon btn-icon-edit" title="Chỉnh sửa">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                        </c:if>

                                        <%-- Posts can be deleted after a final moderation decision. --%>
                                        <c:if test="${post.status.name() eq 'APPROVE'
                                                      or post.status.name() eq 'REJECT'}">
                                            <button class="btn-icon btn-icon-del" title="Xóa"
                                                    onclick="confirmDelete('${post.postId}')">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </c:if>
                                    </div>
                                </div>
                            </div>

                            <%-- Content --%>
                            <div class="detail-body">
                                <h5 class="detail-title mb-3">${fn:escapeXml(post.title)}</h5>
                                <p class="detail-content">${fn:escapeXml(post.content)}</p>
                                <c:if test="${not empty post.attachments}">
                                    <div class="attach-preview-wrap">
                                        <c:forEach items="${post.attachments}" var="att">
                                            <c:choose>
                                                <c:when test="${fn:startsWith(att.url,'http')}">
                                                    <a class="attach-preview-item"
                                                       onclick="openLightbox('${att.url}')"
                                                       href="javascript:void(0)">
                                                        <img src="${att.url}" alt=""
                                                             onerror="this.parentElement.style.display='none'">
                                                    </a>
                                                </c:when>
                                                <c:otherwise>
                                                    <a class="attach-preview-item"
                                                       onclick="openLightbox('${pageContext.request.contextPath}${att.url}')"
                                                       href="javascript:void(0)">
                                                        <img src="${pageContext.request.contextPath}${att.url}" alt=""
                                                             onerror="this.parentElement.style.display='none'">
                                                    </a>
                                                </c:otherwise>
                                            </c:choose>
                                        </c:forEach>
                                    </div>
                                </c:if>
                            </div>
                        </div>

                        <%-- Comment section --%>
                        <div class="form-card">
                            <div class="cmt-section-header">
                                <i class="bi bi-chat-dots me-2 text-primary"></i>
                                <strong>${commentCount}</strong>&nbsp;Bình luận
                            </div>

                            <c:if test="${param.error eq 'comment_too_long'}">
                                <div class="alert alert-danger mx-4 mt-3 mb-0" role="alert">
                                    Bình luận không được vượt quá 1000 ký tự.
                                </div>
                            </c:if>

                            <c:if test="${post.status.name() eq 'APPROVE'}">
                            <div class="cmt-form-wrap">
                                <div class="post-avatar" style="flex-shrink:0">
                                    <c:choose>
                                        <c:when test="${not empty sessionScope.user.avatarUrl}">
                                            <img src="${pageContext.request.contextPath}/${sessionScope.user.avatarUrl}"
                                                 alt="avatar"
                                                 style="width:100%;height:100%;object-fit:cover;border-radius:50%;">
                                        </c:when>
                                        <c:when test="${not empty sessionScope.user.fullName}">
                                            ${fn:toUpperCase(fn:substring(sessionScope.user.fullName,0,1))}
                                        </c:when>
                                        <c:otherwise>A</c:otherwise>
                                    </c:choose>
                                </div>
                                <form action="${pageContext.request.contextPath}/blog/comment/create"
                                      method="post" class="cmt-form" id="cmt-form">
                                    <input type="hidden" name="postId" value="${post.postId}">
                                    <input type="hidden" name="back" value="/admin/blog/detail?postId=${post.postId}">
                                    <textarea id="cmt-input" name="content" class="cmt-input"
                                              placeholder="Viết bình luận..."
                                              maxlength="1000" rows="1"
                                              oninput="autoResize(this)" required></textarea>
                                    <div class="cmt-form-footer">
                                        <span class="cmt-char" id="cmt-char">0 / 1000</span>
                                        <button type="submit" class="btn-cmt-submit" id="cmt-submit">
                                            <i class="bi bi-send me-1"></i> Gửi
                                        </button>
                                    </div>
                                </form>
                            </div>
                            </c:if>
                            <c:if test="${post.status.name() ne 'APPROVE'}">
                                <div class="cmt-login-notice">
                                    <i class="bi bi-hourglass-split me-2"></i>
                                    Bài viết cần được duyệt trước khi có thể bình luận.
                                </div>
                            </c:if>

                            <hr class="form-divider mx-4">

                            <div class="cmt-list">
                                <c:choose>
                                    <c:when test="${empty comments}">
                                        <div class="empty-wrap" style="padding:40px 20px">
                                            <i class="bi bi-chat-square" style="font-size:36px"></i>
                                            <p style="font-size:14px;margin-top:10px">Chưa có bình luận nào.</p>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${comments}" var="cmt">
                                            <div class="cmt-item" id="cmt-${cmt.commentId}">
                                                <div class="post-avatar" style="flex-shrink:0;align-self:flex-start">
                                                    <c:choose>
                                                        <c:when test="${not empty cmt.user.avatarUrl}">
                                                            <img src="${pageContext.request.contextPath}/${cmt.user.avatarUrl}"
                                                                 alt="avatar"
                                                                 style="width:100%;height:100%;object-fit:cover;border-radius:50%;">
                                                        </c:when>
                                                        <c:when test="${not empty cmt.user.fullName}">
                                                            ${fn:toUpperCase(fn:substring(cmt.user.fullName,0,1))}
                                                        </c:when>
                                                        <c:otherwise>U</c:otherwise>
                                                    </c:choose>
                                                </div>
                                                <div class="cmt-bubble">
                                                    <div class="cmt-meta">
                                                        <span class="cmt-author">
                                                            <c:out value="${cmt.user.fullName}" default="Unknown"/>
                                                        </span>
                                                        <span class="cmt-time">
                                                            <c:if test="${cmt.createdAt != null}">
                                                                ${fn:substring(cmt.createdAt.toString(),0,16).replace('T',' ')}
                                                            </c:if>
                                                        </span>
                                                    </div>
                                                    <p class="cmt-text">${fn:escapeXml(cmt.content)}</p>
                                                    <button class="btn-cmt-del"
                                                            onclick="confirmDeleteComment('${cmt.commentId}','${post.postId}')">
                                                        <i class="bi bi-trash me-1"></i>Xoá
                                                    </button>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                    </div>
                </c:otherwise>
            </c:choose>

        </div>
    </div>
</div>

<%-- Form xóa post --%>
<form id="deleteForm" action="${pageContext.request.contextPath}/admin/blog"
      method="post" style="display:none">
    <input type="hidden" name="postId" id="deletePostId">
    <input type="hidden" name="back" value="/admin/blog">
</form>

<%-- Form xóa comment --%>
<form id="deleteCommentForm" action="${pageContext.request.contextPath}/blog/comment/delete"
      method="post" style="display:none">
    <input type="hidden" name="commentId" id="deleteCommentId">
    <input type="hidden" name="postId" id="deleteCommentPostId">
    <input type="hidden" name="back" value="/admin/blog/detail?postId=${post.postId}">
</form>

<%-- Lightbox --%>
<div class="lightbox" id="lightbox" onclick="closeLightbox()">
    <span class="lightbox-close" onclick="closeLightbox()">&times;</span>
    <img id="lightbox-img" src="" alt="">
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
<script src="${pageContext.request.contextPath}/js/post-detail.js"></script>
<script>
function confirmDelete(postId) {
    Swal.fire({
        icon: 'error', title: 'Xoá bài đăng?',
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
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
