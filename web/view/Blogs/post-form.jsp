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

    <!-- Breadcrumb -->
    <div class="breadcrumb-bar">
        <a href="${pageContext.request.contextPath}/blogs">
            <i class="bi bi-journals me-1"></i>Bài đăng
        </a>
        <i class="bi bi-chevron-right"></i>
        <span>${empty post ? 'Tạo bài đăng mới' : 'Chỉnh sửa bài đăng'}</span>
    </div>

    <div class="form-card">

        <!-- Header -->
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

            <form action="${pageContext.request.contextPath}/${empty post ? 'blog/create' : 'blog/update'}"
                  method="post" id="postForm">

                <c:if test="${not empty post}">
                    <input type="hidden" name="postId" value="${post.postId}">
                </c:if>

                <!-- Nội dung -->
                <div class="mb-2">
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

                <!-- Notice -->
                <div class="notice-pending">
                    <i class="bi bi-info-circle-fill"></i>
                    <span>
                        Bài đăng sẽ được chuyển sang trạng thái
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

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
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
</script>

<%@ include file="./../public/notify.jsp" %>
</body>
</html>