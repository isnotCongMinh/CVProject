    <%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
    <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
    <!DOCTYPE html>
    <html lang="vi">
        <head>
            <base href="${pageContext.request.contextPath}/">
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>${empty post ? 'Tạo bài đăng' : 'Chỉnh sửa bài đăng'} – CV Project</title>
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
            <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
            <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
        </head>
        <body>

            <%@ include file="./../public/header.jsp" %>

            <div class="form-wrapper">

                <div class="breadcrumb-bar">
                    <a href="${pageContext.request.contextPath}/blog">
                        <i class="bi bi-journals me-1"></i>Bài đăng
                    </a>
                    <i class="bi bi-chevron-right"></i>
                    <span>${empty post ? 'Tạo bài đăng mới' : 'Chỉnh sửa bài đăng'}</span>
                </div>

                <div class="form-card">

                    <div class="form-card-header">
                        <c:if test="${not empty post}">
                            <div class="edit-badge">
                                <i class="bi bi-pencil-square"></i> Chế độ chỉnh sửa
                            </div>
                        </c:if>
                        <div class="header-icon">
                            <i class="bi bi-${empty post ? 'plus-square' : 'pencil-square'}"></i>
                        </div>
                        <h1>${empty post ? 'Tạo bài đăng mới' : 'Chỉnh sửa bài đăng'}</h1>
                        <p>${empty post ? 'Chia sẻ kiến thức, kinh nghiệm của bạn với cộng đồng' : 'Cập nhật nội dung bài đăng của bạn'}</p>
                    </div>

                    <div class="form-card-body">
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger d-flex align-items-center gap-2" role="alert">
                                <i class="bi bi-exclamation-triangle-fill"></i>
                                <span>${fn:escapeXml(error)}</span>
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/${empty post ? 'blog/create' : 'blog/update'}"
                              method="post"
                              enctype="multipart/form-data"
                              id="postForm">

                            <c:if test="${not empty post}">
                                <input type="hidden" name="postId" value="${post.postId}">
                            </c:if>
                                <input type="hidden" name="back"
           value="${not empty param.back ? param.back : '/blog'}">
                                

                            <!-- Tiêu đề -->
                            <div class="mb-4">
                                <label class="form-label-custom">
                                    <i class="bi bi-card-heading"></i>
                                    Tiêu đề <span class="required">*</span>
                                </label>
                                <input type="text"
                                       id="titleInput"
                                       name="title"
                                       class="form-control"
                                       maxlength="255"
                                       placeholder="Nhập tiêu đề bài đăng..."
                                       value="${fn:escapeXml(requestScope.formTitle ne null ? formTitle : post.title)}"
                                       required>
                                <div class="char-count" id="titleCharCount">0 / 255 ký tự</div>
                            </div>

                            <!-- Nội dung -->
                            <div class="mb-4">
                                <label class="form-label-custom">
                                    <i class="bi bi-card-text"></i>
                                    Nội dung bài đăng <span class="required">*</span>
                                </label>
                                <textarea id="contentArea"
                                          name="content"
                                          class="content-area"
                                          maxlength="5000"
                                          placeholder="Chia sẻ kiến thức, kinh nghiệm..."
                                          oninput="updateCount()"
                                          required><c:choose><c:when test="${requestScope.formContent ne null}">${fn:escapeXml(formContent)}</c:when><c:when test="${not empty post}">${fn:escapeXml(post.content)}</c:when></c:choose></textarea>
                                          <div class="char-count" id="charCount">0 / 5000 ký tự</div>
                                </div>

                                <!-- Ảnh cũ (chỉ hiện khi edit) -->
                            <c:if test="${not empty existingAttachments}">
                                <div class="mb-4">
                                    <label class="form-label-custom">
                                        <i class="bi bi-images"></i>
                                        Ảnh đính kèm hiện tại
                                    </label>
                                    <div class="attach-preview-wrap" id="existingGrid">
                                        <c:forEach items="${existingAttachments}" var="att">
                                            <div class="preview-item" id="existing-${att.postAttachmentsId}">
                                                <c:choose>
                                                    <c:when test="${fn:startsWith(att.url, 'http')}">
                                                        <img src="${att.url}" alt="attachment"
                                                             onerror="this.parentElement.style.display='none'">
                                                    </c:when>
                                                    <c:otherwise>
                                                        <img src="${pageContext.request.contextPath}${att.url}" alt="attachment"
                                                             onerror="this.parentElement.style.display='none'">
                                                    </c:otherwise>
                                                </c:choose>
                                                <button type="button"
                                                        class="remove-btn"
                                                        onclick="removeExisting('${att.postAttachmentsId}')"
                                                        title="Click để đánh dấu xoá / bỏ đánh dấu">
                                                    <i class="bi bi-x"></i>
                                                </button>
                                                <input type="hidden" name="keepAttachmentIds"
                                                       id="keep-${att.postAttachmentsId}"
                                                       value="${att.postAttachmentsId}">
                                            </div>
                                        </c:forEach>
                                    </div>
                                    <p class="mt-2" style="font-size:12px;color:#94a3b8">
                                        <i class="bi bi-info-circle me-1"></i>
                                        Bỏ chọn ảnh nào để xoá, hoặc thêm ảnh mới bên dưới.
                                    </p>
                                </div>
                            </c:if>

                            <!-- Đính kèm mới -->
                            <div class="mb-4">
                                <label class="form-label-custom">
                                    <i class="bi bi-paperclip"></i>
                                    ${empty post ? 'Đính kèm hình ảnh' : 'Thêm ảnh mới'}
                                    <span style="font-size:12px;color:#94a3b8;font-weight:400">(tối đa 5 ảnh)</span>
                                </label>

                                <div class="attach-tabs">
                                    <button type="button" class="attach-tab active" onclick="switchTab('upload')">
                                        <i class="bi bi-upload me-1"></i> Upload file
                                    </button>
                                    <button type="button" class="attach-tab" onclick="switchTab('url')">
                                        <i class="bi bi-link-45deg me-1"></i> Nhập URL
                                    </button>
                                </div>

                                <div class="attach-panel active" id="panel-upload">
                                    <div class="drop-zone" id="dropZone"
                                         onclick="document.getElementById('fileInput').click()">
                                        <div class="dz-icon"><i class="bi bi-cloud-arrow-up"></i></div>
                                        <p>Kéo thả ảnh vào đây hoặc <strong style="color:#4f46e5">chọn file</strong></p>
                                        <span>PNG, JPG, WEBP – tối đa 5MB/ảnh</span>
                                    </div>
                                    <input type="file"
                                           id="fileInput"
                                           name="attachments"
                                           accept="image/*"
                                           multiple
                                           style="display:none"
                                           onchange="handleFiles(this.files)">
                                    <div class="preview-grid" id="previewGrid"></div>
                                    <div class="file-count"  id="fileCount"></div>
                                </div>

                                <div class="attach-panel" id="panel-url">
                                    <div class="url-row">
                                        <input type="text"
                                               id="urlInput"
                                               placeholder="https://example.com/image.jpg"
                                               onkeydown="if (event.key === 'Enter') {
                                                   event.preventDefault();
                                                   addUrl()
                                               }">
                                        <button type="button" class="btn-add-url" onclick="addUrl()">
                                            <i class="bi bi-plus-lg me-1"></i> Thêm
                                        </button>
                                    </div>
                                    <div class="url-preview-list" id="urlPreviewList"></div>
                                </div>
                            </div>

                            <!-- Notice -->
                            <div class="notice-pending">
                                <i class="bi bi-info-circle-fill"></i>
                                <span>
                                    Bài đăng sẽ chuyển sang trạng thái
                                    <strong>"Chờ duyệt"</strong> và hiển thị công khai sau khi admin phê duyệt.
                                </span>
                            </div>

                            <hr class="form-divider">

                            <div class="d-flex align-items-center gap-3 flex-wrap">
                                <button type="submit" class="btn-submit" id="submitBtn">
                                    <i class="bi bi-${empty post ? 'send' : 'check-lg'}"></i>
                                    ${empty post ? 'Đăng bài' : 'Lưu thay đổi'}
                                </button>
                               <a href="${pageContext.request.contextPath}${not empty param.back ? param.back : '/blog'}" class="btn-cancel">
                                    <i class="bi bi-x-lg"></i> Huỷ
                                </a>
                                <span id="validationMsg" style="font-size:13px;color:#ef4444;display:none">
                                    <i class="bi bi-exclamation-circle me-1"></i>
                                    Vui lòng nhập tiêu đề và nội dung bài đăng!
                                </span>
                            </div>

                        </form>
                    </div>
                </div>
            </div>

            <script src="${pageContext.request.contextPath}/js/blog-form.js"></script>
            <%@ include file="./../public/notify.jsp" %>
        </body>
    </html>
