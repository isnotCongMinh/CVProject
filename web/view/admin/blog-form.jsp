<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <base href="${pageContext.request.contextPath}/">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty post ? 'Tao bai dang' : 'Chinh sua bai dang'} - Admin</title>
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

            <div class="breadcrumb-bar mb-4">
                <a href="${pageContext.request.contextPath}/admin/blog">
                    <i class="bi bi-journals me-1"></i>Quan ly bai dang
                </a>
                <i class="bi bi-chevron-right"></i>
                <span>${empty post ? 'Tao bai moi' : 'Chinh sua'}</span>
            </div>

            <div style="max-width:780px">
                <div class="form-card">
                    <div class="form-card-header">
                        <c:if test="${not empty post}">
                            <div class="edit-badge">
                                <i class="bi bi-pencil-square"></i> Che do chinh sua
                            </div>
                        </c:if>
                        <div class="header-icon">
                            <i class="bi bi-${empty post ? 'plus-square' : 'pencil-square'}"></i>
                        </div>
                        <h1>${empty post ? 'Tao bai dang moi' : 'Chinh sua bai dang'}</h1>
                        <p>Bai dang cua admin se duoc hien thi cong khai sau khi luu.</p>
                    </div>

                    <div class="form-card-body">
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger d-flex align-items-center gap-2" role="alert">
                                <i class="bi bi-exclamation-triangle-fill"></i>
                                <span>${fn:escapeXml(error)}</span>
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/admin/blog/form"
                              method="post" enctype="multipart/form-data" id="postForm">

                            <c:if test="${not empty post}">
                                <input type="hidden" name="postId" value="${post.postId}">
                            </c:if>

                            <div class="mb-4">
                                <label class="form-label-custom">
                                    <i class="bi bi-card-heading"></i> Tieu de <span class="required">*</span>
                                </label>
                                <input type="text" name="title" class="form-control"
                                       maxlength="255" placeholder="Nhap tieu de bai dang..."
                                       value="${fn:escapeXml(post.title)}" required>
                            </div>

                            <div class="mb-4">
                                <label class="form-label-custom">
                                    <i class="bi bi-card-text"></i> Noi dung <span class="required">*</span>
                                </label>
                                <textarea id="contentArea" name="content" class="content-area"
                                          maxlength="5000" placeholder="Nhap noi dung bai dang..."
                                          oninput="updateCount()" required><c:if test="${not empty post}">${fn:escapeXml(post.content)}</c:if></textarea>
                                <div class="char-count" id="charCount">0 / 5000 ky tu</div>
                            </div>

                            <c:if test="${not empty existingAttachments}">
                                <div class="mb-4">
                                    <label class="form-label-custom">
                                        <i class="bi bi-images"></i> Anh dinh kem hien tai
                                    </label>
                                    <div class="attach-preview-wrap" id="existingGrid">
                                        <c:forEach items="${existingAttachments}" var="att">
                                            <div class="preview-item" id="existing-${att.postAttachmentsId}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(att.url,'http')}">
                                                        <img src="${att.url}" alt=""
                                                             onerror="this.parentElement.style.display='none'">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}${att.url}" alt=""
                                                             onerror="this.parentElement.style.display='none'">
                                                    </c:otherwise>
                                                </c:choose>
                                                <button type="button" class="remove-btn"
                                                        onclick="removeExisting('${att.postAttachmentsId}')">
                                                    <i class="bi bi-x"></i>
                                                </button>
                                                <input type="hidden" name="keepAttachmentIds"
                                                       id="keep-${att.postAttachmentsId}"
                                                       value="${att.postAttachmentsId}">
                                            </div>
                                        </c:forEach>
                                    </div>
                                    <p class="mt-2" style="font-size:12px;color:#94a3b8">
                                        <i class="bi bi-info-circle me-1"></i>Bo chon anh de xoa.
                                    </p>
                                </div>
                            </c:if>

                            <div class="mb-4">
                                <label class="form-label-custom">
                                    <i class="bi bi-paperclip"></i>
                                    ${empty post ? 'Dinh kem hinh anh' : 'Them anh moi'}
                                    <span style="font-size:12px;color:#94a3b8;font-weight:400">(toi da 5 anh)</span>
                                </label>
                                <div class="attach-tabs">
                                    <button type="button" class="attach-tab active" onclick="switchTab('upload')">
                                        <i class="bi bi-upload me-1"></i> Upload file
                                    </button>
                                    <button type="button" class="attach-tab" onclick="switchTab('url')">
                                        <i class="bi bi-link-45deg me-1"></i> Nhap URL
                                    </button>
                                </div>
                                <div class="attach-panel active" id="panel-upload">
                                    <div class="drop-zone" id="dropZone"
                                         onclick="document.getElementById('fileInput').click()">
                                        <div class="dz-icon"><i class="bi bi-cloud-arrow-up"></i></div>
                                        <p>Keo tha anh vao day hoac <strong style="color:#4f46e5">chon file</strong></p>
                                        <span>PNG, JPG, WEBP - toi da 5MB/anh</span>
                                    </div>
                                    <input type="file" id="fileInput" name="attachments"
                                           accept="image/*" multiple style="display:none"
                                           onchange="handleFiles(this.files)">
                                    <div class="preview-grid" id="previewGrid"></div>
                                    <div class="file-count" id="fileCount"></div>
                                </div>
                                <div class="attach-panel" id="panel-url">
                                    <div class="url-row">
                                        <input type="text" id="urlInput"
                                               placeholder="https://example.com/image.jpg"
                                               onkeydown="if(event.key==='Enter'){event.preventDefault();addUrl()}">
                                        <button type="button" class="btn-add-url" onclick="addUrl()">
                                            <i class="bi bi-plus-lg me-1"></i> Them
                                        </button>
                                    </div>
                                    <div class="url-preview-list" id="urlPreviewList"></div>
                                </div>
                            </div>

                            <div class="notice-pending">
                                <i class="bi bi-info-circle-fill"></i>
                                <span>Bai dang cua admin se duoc tu dong duyet va hien thi cong khai.</span>
                            </div>

                            <hr class="form-divider">

                            <div class="d-flex align-items-center gap-3 flex-wrap">
                                <button type="submit" class="btn-submit" id="submitBtn">
                                    <i class="bi bi-${empty post ? 'send' : 'check-lg'}"></i>
                                    ${empty post ? 'Dang bai' : 'Luu thay doi'}
                                </button>
                                <a href="${pageContext.request.contextPath}/admin/blog" class="btn-cancel">
                                    <i class="bi bi-x-lg"></i> Huy
                                </a>
                                <span id="validationMsg" style="font-size:13px;color:#ef4444;display:none">
                                    <i class="bi bi-exclamation-circle me-1"></i>
                                    Vui long nhap noi dung bai dang!
                                </span>
                            </div>

                        </form>
                    </div>
                </div>
            </div>

        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/blog-form.js"></script>
<%@ include file="./../public/notify.jsp" %>
</body>
</html>
