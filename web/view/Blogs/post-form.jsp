<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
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

    <!-- Breadcrumb — dùng contextPath, không bao giờ bị sai URL -->
    <div class="breadcrumb-bar">
        <a href="${pageContext.request.contextPath}/blogs">
            <i class="bi bi-journals me-1"></i>Bài đăng
        </a>
        <i class="bi bi-chevron-right"></i>
        <span>${empty post ? 'Tạo bài đăng mới' : 'Chỉnh sửa bài đăng'}</span>
    </div>

    <div class="form-card">

        <!-- Header card -->
        <div class="form-card-header">
            <c:if test="${not empty post}">
                <div class="edit-badge">
                    <i class="bi bi-pencil-square"></i> Chế độ chỉnh sửa
                </div>
            </c:if>
            <div class="header-icon">
                <i class="bi bi-${empty post ? 'plus-square' : 'pencil-square'}"></i>
            </div>
            <h4>${empty post ? 'Tạo bài đăng mới' : 'Chỉnh sửa bài đăng'}</h4>
            <p>${empty post ? 'Chia sẻ kiến thức, kinh nghiệm của bạn với cộng đồng' : 'Cập nhật nội dung bài đăng của bạn'}</p>
        </div>

        <!-- Body -->
        <div class="form-card-body">

            <%-- enctype multipart để upload file --%>
            <form action="${pageContext.request.contextPath}/${empty post ? 'blog/create' : 'blog/update'}"
                  method="post"
                  enctype="multipart/form-data"
                  id="postForm">

                <c:if test="${not empty post}">
                    <input type="hidden" name="postId" value="${post.postId}">
                </c:if>

                <!-- Nội dung -->
                <div class="mb-4">
                    <label class="form-label-custom">
                        <i class="bi bi-type-h1"></i>
                        Tiêu đề
                        <span class="required">*</span>
                    </label>
                    <input type="text"
                           name="title"
                           class="form-control"
                           maxlength="255"
                           placeholder="Nhập tiêu đề bài đăng..."
                           value="${fn:escapeXml(post.title)}"
                           required>
                    <label class="form-label-custom">
                        <i class="bi bi-card-text"></i>
                        Nội dung bài đăng
                        <span class="required">*</span>
                    </label>
                    <textarea id="contentArea"
                              name="content"
                              class="content-area"
                              maxlength="5000"
                              placeholder="Chia sẻ kiến thức, kinh nghiệm, câu hỏi hoặc thông tin hữu ích với cộng đồng..."
                              oninput="updateCount()"
                              required><c:if test="${not empty post}">${fn:escapeXml(post.content)}</c:if></textarea>
                    <div class="char-count" id="charCount">0 / 5000 ký tự</div>
                </div>

                <!-- Đính kèm -->
                <div class="mb-4">
                    <label class="form-label-custom">
                        <i class="bi bi-paperclip"></i>
                        Đính kèm hình ảnh
                        <span style="font-size:12px;color:#94a3b8;font-weight:400">(tối đa 5 ảnh)</span>
                    </label>

                    <!-- Tab chọn kiểu -->
                    <div class="attach-tabs">
                        <button type="button" class="attach-tab active" onclick="switchTab('upload')">
                            <i class="bi bi-upload me-1"></i> Upload file
                        </button>
                        <button type="button" class="attach-tab" onclick="switchTab('url')">
                            <i class="bi bi-link-45deg me-1"></i> Nhập URL
                        </button>
                    </div>

                    <!-- Panel: Upload file -->
                    <div class="attach-panel active" id="panel-upload">
                        <div class="drop-zone" id="dropZone" onclick="document.getElementById('fileInput').click()">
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
                        <div class="file-count" id="fileCount"></div>
                    </div>

                    <!-- Panel: URL -->
                    <div class="attach-panel" id="panel-url">
                        <div class="url-row">
                            <input type="text"
                                   id="urlInput"
                                   placeholder="https://example.com/image.jpg"
                                   onkeydown="if(event.key==='Enter'){event.preventDefault();addUrl()}">
                            <button type="button" class="btn-add-url" onclick="addUrl()">
                                <i class="bi bi-plus-lg me-1"></i> Thêm
                            </button>
                        </div>
                        <div class="url-preview-list" id="urlPreviewList"></div>
                        <!-- Hidden inputs sẽ được tạo bằng JS -->
                    </div>
                </div>

                <!-- Tips -->
                <div class="tips-box">
                    <h6><i class="bi bi-lightbulb-fill"></i> Gợi ý viết bài hay</h6>
                    <ul>
                        <li>Trình bày rõ ràng, nêu thẳng vấn đề muốn chia sẻ</li>
                        <li>Trình bày theo thứ tự: vấn đề → giải pháp → kết quả</li>
                        <li>Sử dụng ngôn ngữ đơn giản, dễ hiểu với mọi người</li>
                        <li>Không đăng thông tin cá nhân hoặc nội dung quảng cáo</li>
                    </ul>
                </div>

                <!-- Notice pending -->
                <div class="notice-pending">
                    <i class="bi bi-info-circle-fill"></i>
                    <span>
                        Bài đăng sẽ chuyển sang trạng thái
                        <strong>"Chờ duyệt"</strong> và hiển thị công khai
                        sau khi admin phê duyệt.
                    </span>
                </div>

                <hr class="form-divider">

                <!-- Buttons -->
                <div class="d-flex align-items-center gap-3 flex-wrap">
                    <button type="submit" class="btn-submit" id="submitBtn">
                        <i class="bi bi-${empty post ? 'send' : 'check-lg'}"></i>
                        ${empty post ? 'Đăng bài' : 'Lưu thay đổi'}
                    </button>
                    <a href="${pageContext.request.contextPath}/blogs" class="btn-cancel">
                        <i class="bi bi-x-lg"></i> Huỷ
                    </a>
                    <span id="validationMsg" style="font-size:13px;color:#ef4444;display:none">
                        <i class="bi bi-exclamation-circle me-1"></i>
                        Vui lòng nhập nội dung bài đăng!
                    </span>
                </div>

            </form>
        </div>
    </div>
</div>

<script>
    // ── Char count ──
    const textarea  = document.getElementById('contentArea');
    const charCount = document.getElementById('charCount');
    const submitBtn = document.getElementById('submitBtn');
    const validMsg  = document.getElementById('validationMsg');

    function updateCount() {
        const len = textarea.value.length;
        charCount.textContent = len + ' / 5000 ký tự';
        charCount.className = 'char-count';
        if (len > 4500) charCount.classList.add('warn');
        if (len >= 5000) charCount.classList.add('limit');
    }

    document.getElementById('postForm').addEventListener('submit', function(e) {
        const val = textarea.value.trim();
        if (!val) {
            e.preventDefault();
            validMsg.style.display = 'inline-flex';
            textarea.focus();
            textarea.style.borderColor = '#ef4444';
            return;
        }
        validMsg.style.display = 'none';
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Đang gửi...';
    });

    textarea.addEventListener('input', function() {
        textarea.style.borderColor = '';
        validMsg.style.display = 'none';
    });

    updateCount();

    // ── Tab switch ──
    function switchTab(tab) {
        document.querySelectorAll('.attach-tab').forEach((t, i) => {
            t.classList.toggle('active', (i === 0 && tab === 'upload') || (i === 1 && tab === 'url'));
        });
        document.getElementById('panel-upload').classList.toggle('active', tab === 'upload');
        document.getElementById('panel-url').classList.toggle('active', tab === 'url');
    }

    // ── Upload file ──
    const MAX_FILES = 5;
    let selectedFiles = [];

    const dropZone = document.getElementById('dropZone');
    dropZone.addEventListener('dragover',  e => { e.preventDefault(); dropZone.classList.add('dragover'); });
    dropZone.addEventListener('dragleave', () => dropZone.classList.remove('dragover'));
    dropZone.addEventListener('drop', e => {
        e.preventDefault();
        dropZone.classList.remove('dragover');
        handleFiles(e.dataTransfer.files);
    });

    function handleFiles(files) {
        for (const file of files) {
            if (!file.type.startsWith('image/')) continue;
            if (selectedFiles.length >= MAX_FILES) break;
            if (file.size > 5 * 1024 * 1024) {
                alert(file.name + ' vượt quá 5MB, bỏ qua.');
                continue;
            }
            selectedFiles.push(file);
        }
        renderPreviews();
        syncFileInput();
    }

    function renderPreviews() {
        const grid = document.getElementById('previewGrid');
        const countEl = document.getElementById('fileCount');
        grid.innerHTML = '';
        selectedFiles.forEach((file, idx) => {
            const url = URL.createObjectURL(file);
            const item = document.createElement('div');
            item.className = 'preview-item';
            item.innerHTML = `
                <img src="${url}" alt="">
                <button type="button" class="remove-btn" onclick="removeFile(${idx})">
                    <i class="bi bi-x"></i>
                </button>`;
            grid.appendChild(item);
        });
        const n = selectedFiles.length;
        countEl.textContent = n > 0 ? `Đã chọn ${n}/${MAX_FILES} ảnh` : '';
        countEl.className = 'file-count' + (n >= MAX_FILES ? ' warn' : '');
    }

    function removeFile(idx) {
        selectedFiles.splice(idx, 1);
        renderPreviews();
        syncFileInput();
    }

    // Đồng bộ FileList vào input[type=file] bằng DataTransfer
    function syncFileInput() {
        const dt = new DataTransfer();
        selectedFiles.forEach(f => dt.items.add(f));
        document.getElementById('fileInput').files = dt.files;
    }

    // ── URL attachment ──
    let urlList = [];

    function addUrl() {
        const input = document.getElementById('urlInput');
        const val = input.value.trim();
        if (!val) return;
        if (!/^https?:\/\/.+/.test(val)) {
            alert('URL không hợp lệ, phải bắt đầu bằng http:// hoặc https://');
            return;
        }
        if (urlList.length >= MAX_FILES) {
            alert('Tối đa 5 ảnh đính kèm.');
            return;
        }
        urlList.push(val);
        input.value = '';
        renderUrls();
    }

    function removeUrl(idx) {
        urlList.splice(idx, 1);
        renderUrls();
    }

    function renderUrls() {
        const list = document.getElementById('urlPreviewList');
        list.innerHTML = '';

        // Xóa hidden inputs cũ
        document.querySelectorAll('input[name="attachmentUrls"]').forEach(el => el.remove());

        urlList.forEach((url, idx) => {
            // Preview item
            const item = document.createElement('div');
            item.className = 'url-preview-item';
            item.innerHTML = `
                <img src="${url}" alt="" onerror="this.style.display='none'">
                <span class="url-text" title="${url}">${url}</span>
                <button type="button" class="remove-url" onclick="removeUrl(${idx})">
                    <i class="bi bi-x-circle"></i>
                </button>`;
            list.appendChild(item);

            // Hidden input để submit cùng form
            const hidden = document.createElement('input');
            hidden.type = 'hidden';
            hidden.name = 'attachmentUrls';
            hidden.value = url;
            document.getElementById('postForm').appendChild(hidden);
        });
    }
</script>

<%@ include file="./../public/notify.jsp" %>
</body>
</html>