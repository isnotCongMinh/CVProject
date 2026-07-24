<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="displayUser" value="${adminUser}" />
<c:if test="${empty displayUser}">
    <c:set var="displayUser" value="${profileUser}" />
</c:if>
<c:if test="${empty displayUser}">
    <c:set var="displayUser" value="${sessionScope.user}" />
</c:if>

<c:set var="initialSource" value="${displayUser.fullName}" />
<c:if test="${empty initialSource}">
    <c:set var="initialSource" value="${displayUser.username}" />
</c:if>
<c:if test="${empty initialSource}">
    <c:set var="initialSource" value="A" />
</c:if>

<c:if test="${not empty displayUser.avatarUrl}">
    <c:choose>
        <c:when test="${fn:startsWith(displayUser.avatarUrl, 'http://') or fn:startsWith(displayUser.avatarUrl, 'https://')}">
            <c:set var="avatarSrc" value="${displayUser.avatarUrl}" />
        </c:when>
        <c:when test="${fn:startsWith(displayUser.avatarUrl, '/')}">
            <c:set var="avatarSrc" value="${contextPath}${displayUser.avatarUrl}" />
        </c:when>
        <c:otherwise>
            <c:set var="avatarSrc" value="${contextPath}/${displayUser.avatarUrl}" />
        </c:otherwise>
    </c:choose>
</c:if>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chỉnh sửa hồ sơ</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
        <link href="${contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${contextPath}/css/updateAdminProfile.css" rel="stylesheet">

    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="admin-update-page">
                    <div class="admin-update-shell">
                        <div class="admin-update-head">
                            <div>
                                <h1 class="admin-update-title">Chỉnh sửa hồ sơ</h1>
                                <p class="admin-update-subtitle">
                                    Cập nhật thông tin tài khoản quản trị viên.
                                </p>
                            </div>
                            <a href="${contextPath}/admin/profile" class="cancel-top-btn">
                                <i class="bi bi-arrow-left"></i>
                                Quay lại
                            </a>
                        </div>

                        <c:if test="${not empty errorMessage}">
                            <div class="alert alert-danger admin-update-alert" role="alert">
                                <i class="bi bi-exclamation-circle"></i>
                                <span><c:out value="${errorMessage}" /></span>
                            </div>
                        </c:if>

                        <form id="updateAdminProfileForm"
                              action="${contextPath}/admin/update-profile"
                              method="post"
                              enctype="multipart/form-data"
                              class="admin-update-form"
                              novalidate>

                            <section class="admin-update-card">
                                <div class="admin-card-heading">
                                    <div class="admin-card-icon">
                                        <i class="bi bi-person-bounding-box"></i>
                                    </div>
                                    <div>
                                        <h2 class="admin-card-title">Avatar</h2>
                                        <p class="admin-card-subtitle">Ảnh đại diện hiển thị trên hồ sơ quản trị viên.</p>
                                    </div>
                                </div>

                                <div class="admin-avatar-editor">
                                    <div class="admin-avatar-frame">
                                        <c:choose>
                                            <c:when test="${not empty avatarSrc}">
                                                <img id="avatarPreview"
                                                     class="admin-update-avatar-img"
                                                     src="${fn:escapeXml(avatarSrc)}"
                                                     alt="Avatar preview">
                                                <div id="avatarFallback" class="admin-update-avatar-fallback d-none">
                                                    <c:out value="${fn:toUpperCase(fn:substring(initialSource, 0, 1))}" />
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <img id="avatarPreview"
                                                     class="admin-update-avatar-img d-none"
                                                     src=""
                                                     alt="Avatar preview">
                                                <div id="avatarFallback" class="admin-update-avatar-fallback">
                                                    <c:out value="${fn:toUpperCase(fn:substring(initialSource, 0, 1))}" />
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <div>
                                        <input type="file"
                                               id="avatarFile"
                                               name="avatarFile"
                                               class="admin-file-input ${not empty fieldErrors.avatarFile ? 'is-invalid' : ''}"
                                               accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp">
                                        <label for="avatarFile" class="admin-upload-btn">
                                            <i class="bi bi-image"></i>
                                            Chọn avatar mới
                                        </label>
                                        <div id="avatarFileName" class="admin-file-name">Chưa chọn ảnh mới</div>
                                        <div class="admin-form-hint">
                                            JPG, PNG, WEBP. Tối đa 10MB. Nếu không chọn ảnh mới, hệ thống giữ avatar hiện tại.
                                        </div>
                                        <c:if test="${not empty fieldErrors.avatarFile}">
                                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors.avatarFile}" /></div>
                                        </c:if>
                                    </div>
                                </div>
                            </section>

                            <section class="admin-update-card">
                                <div class="admin-card-heading">
                                    <div class="admin-card-icon">
                                        <i class="bi bi-person-vcard"></i>
                                    </div>
                                    <div>
                                        <h2 class="admin-card-title">Thông tin tài khoản</h2>
                                        <p class="admin-card-subtitle">Chỉ cập nhật các thông tin được phép chỉnh sửa.</p>
                                    </div>
                                </div>

                                <div class="admin-form-grid">
                                    <div>
                                        <label for="fullName" class="form-label admin-update-label">Họ và tên</label>
                                        <input type="text"
                                               id="fullName"
                                               name="fullName"
                                               class="form-control admin-update-input ${not empty fieldErrors.fullName ? 'is-invalid' : ''}"
                                               value="${fn:escapeXml(formValues.fullName)}">
                                        <c:if test="${not empty fieldErrors.fullName}">
                                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors.fullName}" /></div>
                                        </c:if>
                                    </div>

                                    <div>
                                        <label for="username" class="form-label admin-update-label">Tên đăng nhập <span class="text-danger">*</span></label>
                                        <input type="text"
                                               id="username"
                                               name="username"
                                               class="form-control admin-update-input ${not empty fieldErrors.username ? 'is-invalid' : ''}"
                                               value="${fn:escapeXml(formValues.username)}">
                                        <c:if test="${not empty fieldErrors.username}">
                                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors.username}" /></div>
                                        </c:if>
                                    </div>

                                    <div>
                                        <label for="email" class="form-label admin-update-label">Email</label>
                                        <input type="email"
                                               id="email"
                                               name="email"
                                               class="form-control admin-update-input ${not empty fieldErrors.email ? 'is-invalid' : ''}"
                                               value="${fn:escapeXml(formValues.email)}">
                                        <c:if test="${not empty fieldErrors.email}">
                                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors.email}" /></div>
                                        </c:if>
                                    </div>

                                    <div>
                                        <label for="phoneNumber" class="form-label admin-update-label">Số điện thoại</label>
                                        <input type="tel"
                                               id="phoneNumber"
                                               name="phoneNumber"
                                               class="form-control admin-update-input ${not empty fieldErrors.phoneNumber ? 'is-invalid' : ''}"
                                               value="${fn:escapeXml(formValues.phoneNumber)}"
                                               placeholder="0901234567">
                                        <c:if test="${not empty fieldErrors.phoneNumber}">
                                            <div class="invalid-feedback d-block"><c:out value="${fieldErrors.phoneNumber}" /></div>
                                        </c:if>
                                    </div>
                                </div>
                            </section>

                            <div class="admin-form-actions">
                                <button type="submit" class="admin-save-btn">
                                    <i class="bi bi-check-circle"></i>
                                    Lưu thay đổi
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </main>
        </div>

        <script>
            (() => {
                const avatarInput = document.getElementById('avatarFile');
                const avatarPreview = document.getElementById('avatarPreview');
                const avatarFallback = document.getElementById('avatarFallback');
                const avatarFileName = document.getElementById('avatarFileName');

                avatarInput.addEventListener('change', () => {
                    const file = avatarInput.files[0];
                    avatarFileName.textContent = file ? file.name : 'Chưa chọn ảnh mới';

                    if (file && file.type.startsWith('image/')) {
                        avatarPreview.src = URL.createObjectURL(file);
                        avatarPreview.classList.remove('d-none');
                        avatarFallback.classList.add('d-none');
                    }
                });
            })();
        </script>
    </body>
</html>
