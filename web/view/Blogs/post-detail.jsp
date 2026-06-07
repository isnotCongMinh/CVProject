<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Chi tiết bài đăng – CV Project</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
    </head>
    <body>

        <%@ include file="./../public/header.jsp" %>

        <div class="container py-4" style="max-width:860px">

            <!-- Breadcrumb -->
            <div class="breadcrumb-bar mb-4">
                <a href="${pageContext.request.contextPath}/blog">
                    <i class="bi bi-journals me-1"></i>Bài đăng
                </a>
                <i class="bi bi-chevron-right"></i>
                <span>Chi tiết bài đăng</span>
            </div>

            <c:choose>
                <c:when test="${empty post}">
                    <div class="empty-wrap">
                        <i class="bi bi-file-earmark-x"></i>
                        <p class="fw-semibold mb-1" style="font-size:16px;color:#475569">Bài đăng không tồn tại</p>
                        <a href="${pageContext.request.contextPath}/blog" class="btn-create d-inline-flex mt-3">
                            <i class="bi bi-arrow-left me-1"></i> Quay lại
                        </a>
                    </div>
                </c:when>

                <c:otherwise>

                    <!-- ── POST CARD ── -->
                    <div class="form-card mb-4">

                        <!-- Header -->
                        <div class="detail-header">
                            <div class="d-flex align-items-center justify-content-between flex-wrap gap-3">

                                <!-- Author -->
                                <div class="d-flex align-items-center gap-3">
                                    <div class="post-avatar" style="width:48px;height:48px;font-size:18px">
                                        <c:choose>

                                            <c:when test="${not empty post.userCreated.avatarUrl}">
                                                <img src="${pageContext.request.contextPath}${post.userCreated.avatarUrl}"
                                                     alt="avatar"
                                                     style="width:100%;height:100%;object-fit:cover;border-radius:50%;">
                                            </c:when>

                                            <c:when test="${not empty post.userCreated.fullName}">
                                                ${fn:toUpperCase(fn:substring(post.userCreated.fullName,0,1))}
                                            </c:when>

                                            <c:otherwise>
                                                U
                                            </c:otherwise>

                                        </c:choose>
                                    </div>
                                    <div>
                                        <div class="author-name" style="font-size:15px">
                                            ${fn:escapeXml(post.userCreated)}
                                        </div>
                                        <div class="author-time">
                                            <i class="bi bi-clock me-1"></i>
                                            <c:if test="${post.createdAt != null}">
                                                ${fn:substring(post.createdAt.toString(), 0, 16).replace('T', ' ')}
                                            </c:if>
                                        </div>
                                    </div>
                                </div>

                                <!-- Badge + Actions -->
                                <div class="d-flex align-items-center gap-2">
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

                                    <c:if test="${sessionScope.user.userId eq post.userCreated
                                                  or sessionScope.user.role eq 'SYSTEM_ADMIN'}">
                                          <a href="${pageContext.request.contextPath}/blog/edit?postId=${post.postId}"
                                             class="btn-icon btn-icon-edit" title="Sửa bài">
                                              <i class="bi bi-pencil"></i>
                                          </a>
                                          <button class="btn-icon btn-icon-del"
                                                  title="Xoá bài"
                                                  onclick="confirmDelete('${post.postId}')">
                                              <i class="bi bi-trash"></i>
                                          </button>
                                    </c:if>
                                </div>
                            </div>
                        </div>

                        <!-- Content -->
                        <div class="detail-body">
                            <p class="detail-content">${fn:escapeXml(post.content)}</p>
                            <c:if test="${not empty post.attachments}">
                                <div class="attach-preview-wrap">
                                    <c:forEach items="${post.attachments}" var="att">
                                        <a href="${pageContext.request.contextPath}${att.url}" target="_blank" class="attach-preview-item">
                                            <img src="${pageContext.request.contextPath}${att.url}"
                                                 alt="attachment"
                                                 onerror="this.parentElement.style.display='none'">
                                        </a>
                                    </c:forEach>
                                </div>
                            </c:if>
                        </div>

                    </div>

                    <!-- ── COMMENT SECTION ── -->
                    <div class="form-card">

                        <!-- Comment header -->
                        <div class="cmt-section-header">
                            <i class="bi bi-chat-dots me-2 text-primary"></i>
                            <strong>${commentCount}</strong>&nbsp;Bình luận
                        </div>

                        <!-- Comment form — chỉ hiện khi đã login -->
                        <c:choose>
                            <c:when test="${not empty sessionScope.user}">
                                <div class="cmt-form-wrap">
                                    <div class="post-avatar" style="flex-shrink:0">
                                        ${fn:toUpperCase(fn:substring(sessionScope.user.userId, 0, 1))}
                                    </div>
                                    <form action="${pageContext.request.contextPath}/blog/comment/create"
                                          method="post" class="cmt-form" id="cmt-form">
                                        <input type="hidden" name="postId" value="${post.postId}">
                                        <textarea id="cmt-input"
                                                  name="content"
                                                  class="cmt-input"
                                                  placeholder="Viết bình luận của bạn..."
                                                  maxlength="1000"
                                                  rows="1"
                                                  oninput="autoResize(this)"
                                                  required></textarea>
                                        <div class="cmt-form-footer">
                                            <span class="cmt-char" id="cmt-char">0 / 1000</span>
                                            <button type="submit" class="btn-cmt-submit" id="cmt-submit">
                                                <i class="bi bi-send me-1"></i> Gửi
                                            </button>
                                        </div>
                                    </form>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="cmt-login-notice">
                                    <i class="bi bi-lock me-2"></i>
                                    <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                                    để bình luận
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <!-- Divider -->
                        <hr class="form-divider mx-4">

                        <!-- Comment list -->
                        <div class="cmt-list">
                            <c:choose>
                                <c:when test="${empty comments}">
                                    <div class="empty-wrap" style="padding:40px 20px">
                                        <i class="bi bi-chat-square" style="font-size:36px"></i>
                                        <p style="font-size:14px;margin-top:10px">Chưa có bình luận nào. Hãy là người đầu tiên!</p>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach items="${comments}" var="cmt">
                                        <div class="cmt-item" id="cmt-${cmt.commentId}">
                                            <div class="post-avatar" style="flex-shrink:0;align-self:flex-start">
                                                ${fn:toUpperCase(fn:substring(cmt.userCreated, 0, 1))}
                                            </div>
                                            <div class="cmt-bubble">
                                                <div class="cmt-meta">
                                                    <span class="cmt-author">${fn:escapeXml(post.userCreated.fullName)}</span>
                                                    <span class="cmt-time">
                                                        <c:if test="${cmt.createdAt != null}">
                                                            ${fn:substring(cmt.createdAt.toString(), 0, 16).replace('T', ' ')}
                                                        </c:if>
                                                    </span>
                                                </div>
                                                <p class="cmt-text">${fn:escapeXml(cmt.content)}</p>

                                                <c:if test="${sessionScope.user.userId eq post.userCreated.userId
                                                              or sessionScope.user.role eq 'SYSTEM_ADMIN'}">
                                                      <button class="btn-cmt-del"
                                                              onclick="confirmDeleteComment('${cmt.commentId}', '${post.postId}')">
                                                          <i class="bi bi-trash me-1"></i>Xoá
                                                      </button>
                                                </c:if>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </div>

                    </div>

                </c:otherwise>
            </c:choose>
        </div>

        <!-- Form ẩn xoá post -->
        <form id="deletePostForm"
              action="${pageContext.request.contextPath}/blog/delete"
              method="post" style="display:none">
            <input type="hidden" name="postId" id="deletePostId">
        </form>

        <!-- Form ẩn xoá comment -->
        <form id="deleteCommentForm"
              action="${pageContext.request.contextPath}/blog/comment/delete"
              method="post" style="display:none">
            <input type="hidden" name="commentId" id="deleteCommentId">
            <input type="hidden" name="postId"    id="deleteCommentPostId">
        </form>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
        <script>
                                                                  // Auto resize textarea
                                                                  function autoResize(el) {
                                                                      el.style.height = 'auto';
                                                                      el.style.height = el.scrollHeight + 'px';
                                                                      document.getElementById('cmt-char').textContent = el.value.length + ' / 1000';
                                                                  }

                                                                  // Submit comment — disable nút tránh double submit
                                                                  const cmtForm = document.getElementById('cmt-form');
                                                                  if (cmtForm) {
                                                                      cmtForm.addEventListener('submit', function () {
                                                                          const btn = document.getElementById('cmt-submit');
                                                                          btn.disabled = true;
                                                                          btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Đang gửi...';
                                                                      });
                                                                  }

                                                                  // Xoá post
                                                                  function confirmDelete(postId) {
                                                                      Swal.fire({
                                                                          icon: 'warning',
                                                                          title: 'Xoá bài đăng?',
                                                                          text: 'Toàn bộ bình luận cũng sẽ bị xoá.',
                                                                          showCancelButton: true,
                                                                          confirmButtonColor: '#ef4444',
                                                                          cancelButtonColor: '#64748b',
                                                                          confirmButtonText: 'Xoá',
                                                                          cancelButtonText: 'Huỷ'
                                                                      }).then(r => {
                                                                          if (r.isConfirmed) {
                                                                              document.getElementById('deletePostId').value = postId;
                                                                              document.getElementById('deletePostForm').submit();
                                                                          }
                                                                      });
                                                                  }

                                                                  // Xoá comment
                                                                  function confirmDeleteComment(commentId, postId) {
                                                                      Swal.fire({
                                                                          icon: 'warning',
                                                                          title: 'Xoá bình luận?',
                                                                          showCancelButton: true,
                                                                          confirmButtonColor: '#ef4444',
                                                                          cancelButtonColor: '#64748b',
                                                                          confirmButtonText: 'Xoá',
                                                                          cancelButtonText: 'Huỷ'
                                                                      }).then(r => {
                                                                          if (r.isConfirmed) {
                                                                              document.getElementById('deleteCommentId').value = commentId;
                                                                              document.getElementById('deleteCommentPostId').value = postId;
                                                                              document.getElementById('deleteCommentForm').submit();
                                                                          }
                                                                      });
                                                                  }
        </script>

        <%@ include file="./../public/notify.jsp" %>
    </body> 
</html>