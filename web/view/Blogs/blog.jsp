<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <base href="${pageContext.request.contextPath}/">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>B&#224;i &#273;&#259;ng - CV Project</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
    </head>
    <body>

        <%@ include file="./../public/header.jsp" %>

        <div class="container py-5">
            <div class="blog-page-head d-flex flex-column flex-lg-row justify-content-between align-items-lg-center mb-4">
                <div>
                    <h2 class="blog-page-title">C&#7897;ng &#272;&#7891;ng</h2>
                    <p class="blog-page-subtitle">Chia s&#7867; kinh nghi&#7879;m l&#224;m vi&#7879;c, c&#7853;p nh&#7853;t th&#244;ng tin th&#7883; tr&#432;&#7901;ng tuy&#7875;n d&#7909;ng.</p>
                </div>

                <c:if test="${not empty sessionScope.user}">
                    <a href="${pageContext.request.contextPath}/blog/create"
                       class="blog-create-btn btn btn-primary rounded-pill px-4 mt-3 mt-lg-0">
                        <i class="bi bi-plus-circle me-2"></i>
                        T&#7841;o b&#224;i &#273;&#259;ng
                    </a>
                </c:if>
            </div>

            <form action="${pageContext.request.contextPath}/blog"
                  method="get"
                  class="blog-filter-card bg-white border rounded-4 shadow-sm p-4 mb-5">
                <div class="row g-3 align-items-center">
                    <div class="col-lg-6">
                        <input type="text"
                               class="form-control rounded-3"
                               name="keyword"
                               placeholder="T&#236;m ki&#7871;m b&#224;i &#273;&#259;ng"
                               value="${fn:escapeXml(param.keyword)}">
                    </div>

                    <div class="col-lg-3">
                        <select class="form-select rounded-3" name="mine">
                            <option value="" ${empty mine or mine ne '1' ? 'selected' : ''}>
                                T&#7845;t c&#7843; b&#224;i vi&#7871;t
                            </option>
                            <c:if test="${not empty sessionScope.user}">
                                <option value="1" ${mine eq '1' ? 'selected' : ''}>
                                    B&#224;i c&#7911;a t&#244;i
                                </option>
                            </c:if>
                        </select>
                    </div>

                    <div class="col-lg-3">
                        <button class="btn btn-primary rounded-pill w-100">
                            <i class="bi bi-search me-2"></i>
                            T&#236;m ki&#7871;m
                        </button>
                    </div>
                </div>
            </form>

            <c:choose>
                <c:when test="${empty posts}">
                    <div class="empty-wrap">
                        <i class="bi bi-chat-square-text"></i>
                        <p class="fw-semibold mb-1" style="font-size:16px;color:#475569">Ch&#432;a c&#243; b&#224;i &#273;&#259;ng n&#224;o</p>
                        <p style="font-size:13px">H&#227;y l&#224; ng&#432;&#7901;i &#273;&#7847;u ti&#234;n chia s&#7867; v&#7899;i c&#7897;ng &#273;&#7891;ng!</p>
                        <c:if test="${not empty sessionScope.user}">
                            <a href="${pageContext.request.contextPath}/blog/create" class="blog-create-btn btn btn-primary rounded-pill px-4">
                                <i class="bi bi-plus-circle me-2"></i>
                                &#272;&#259;ng b&#224;i ngay
                            </a>
                        </c:if>
                    </div>
                </c:when>

                <c:otherwise>
                    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
                        <c:forEach items="${posts}" var="post">
                            <div class="col">
                                <div class="post-card"
                                     onclick="location = '${pageContext.request.contextPath}/blog/detail?postId=${post.postId}'">

                                    <div class="post-thumb">
                                        <c:choose>
                                            <c:when test="${not empty post.attachments}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(post.attachments[0].url,'http')}">
                                                        <img src="${post.attachments[0].url}" alt="thumbnail">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}${post.attachments[0].url}" alt="thumbnail">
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

                                    <div class="post-card-footer" onclick="event.stopPropagation()">
                                        <a href="${pageContext.request.contextPath}/blog/detail?postId=${post.postId}"
                                           class="cmt-link">
                                            <i class="bi bi-chat-dots"></i>
                                            B&#236;nh lu&#7853;n
                                        </a>

                                        <div class="d-flex align-items-center gap-2">
                                            <c:choose>
                                                <c:when test="${post.status.name() eq 'APPROVE'}">
                                                    <span class="badge-approve">&#272;&#227; duy&#7879;t</span>
                                                </c:when>
                                                <c:when test="${post.status.name() eq 'PENDING'}">
                                                    <span class="badge-pending">Ch&#7901; duy&#7879;t</span>
                                                </c:when>
                                                <c:when test="${post.status.name() eq 'REJECT'}">
                                                    <span class="badge-reject">T&#7915; ch&#7889;i</span>
                                                </c:when>
                                            </c:choose>

                                            <c:if test="${sessionScope.user.userId eq post.userCreated.userId
                                                          or sessionScope.user.role eq 'SYSTEM_ADMIN'}">
                                                <a href="${pageContext.request.contextPath}/blog/edit?postId=${post.postId}"
                                                   class="btn-icon btn-icon-edit"
                                                   title="S&#7917;a b&#224;i"
                                                   onclick="event.stopPropagation()">
                                                    <i class="bi bi-pencil"></i>
                                                </a>
                                                <button class="btn-icon btn-icon-del"
                                                        title="X&#243;a b&#224;i"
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

                    <c:if test="${totalPages > 1}">
                        <nav class="mt-5 d-flex justify-content-center">
                            <ul class="pagination">
                                <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/blog?page=${currentPage - 1}&mine=${mine}&keyword=${fn:escapeXml(param.keyword)}">
                                        <i class="bi bi-chevron-left"></i>
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="p">
                                    <li class="page-item ${p eq currentPage ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/blog?page=${p}&mine=${mine}&keyword=${fn:escapeXml(param.keyword)}">${p}</a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/blog?page=${currentPage + 1}&mine=${mine}&keyword=${fn:escapeXml(param.keyword)}">
                                        <i class="bi bi-chevron-right"></i>
                                    </a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>

        <form id="deleteForm" action="${pageContext.request.contextPath}/blog/delete" method="post" style="display:none">
            <input type="hidden" name="postId" id="deletePostId">
        </form>

        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
        <script>
            function confirmDelete(postId) {
                Swal.fire({
                    icon: 'warning',
                    title: 'X\u00f3a b\u00e0i \u0111\u0103ng?',
                    text: 'H\u00e0nh \u0111\u1ed9ng n\u00e0y kh\u00f4ng th\u1ec3 ho\u00e0n t\u00e1c.',
                    showCancelButton: true,
                    confirmButtonColor: '#ef4444',
                    cancelButtonColor: '#64748b',
                    confirmButtonText: 'X\u00f3a',
                    cancelButtonText: 'H\u1ee7y'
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
