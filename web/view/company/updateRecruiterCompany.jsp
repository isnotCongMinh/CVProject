<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="companyLogoSrc" value="" />

<c:if test="${not empty company.logoUrl}">
    <c:choose>
        <c:when test="${fn:startsWith(company.logoUrl, 'http://') or fn:startsWith(company.logoUrl, 'https://')}">
            <c:set var="companyLogoSrc" value="${company.logoUrl}" />
        </c:when>
        <c:when test="${fn:startsWith(company.logoUrl, '/')}">
            <c:set var="companyLogoSrc" value="${contextPath}${company.logoUrl}" />
        </c:when>
        <c:otherwise>
            <c:set var="companyLogoSrc" value="${contextPath}/${company.logoUrl}" />
        </c:otherwise>
    </c:choose>
</c:if>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${contextPath}/">
        <title>Chỉnh sửa thông tin công ty</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${contextPath}/css/recruiterProfile.css">
        <link rel="stylesheet" href="${contextPath}/css/updateRecruiterProfile.css">

        <style>
            .company-logo-frame {
                border-radius: 16px;
            }

            .company-logo-frame .update-avatar-img,
            .company-logo-frame .update-avatar-fallback {
                border-radius: 16px;
            }

            .company-logo-frame .update-avatar-img {
                object-fit: contain;
                padding: 10px;
                background: #ffffff;
            }
        </style>
    </head>
    <body>
        <div class="admin-wrapper recruiter-layout">
            <%@ include file="./../recruiter/sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content recruiter-page">
                    <div class="update-profile-page">
                        <div class="update-profile-shell">
                            <div class="update-page-head">
                                <div>
                                    <h1 class="page-title">Chỉnh sửa thông tin công ty</h1>
                                    <p class="page-subtitle">Cập nhật thông tin doanh nghiệp hiển thị trên hồ sơ công ty.</p>
                                </div>
                            </div>

                            <c:if test="${not empty errorMessage}">
                                <div class="alert alert-danger update-alert" role="alert">
                                    <i class="bi bi-exclamation-circle"></i>
                                    <span><c:out value="${errorMessage}"/></span>
                                </div>
                            </c:if>

                            <form id="updateRecruiterCompanyForm"
                                  action="${contextPath}/recruiter/update-company"
                                  method="post"
                                  enctype="multipart/form-data"
                                  class="update-profile-form"
                                  novalidate>

                                <section class="update-card avatar-card">
                                    <div class="card-heading">
                                        <div class="card-icon">
                                            <i class="bi bi-building"></i>
                                        </div>
                                        <div>
                                            <h2>Logo công ty</h2>
                                            <p>Logo hiển thị trên trang thông tin công ty.</p>
                                        </div>
                                    </div>

                                    <div class="avatar-editor">
                                        <div class="avatar-preview-frame company-logo-frame">
                                            <c:choose>
                                                <c:when test="${not empty companyLogoSrc}">
                                                    <img id="logoPreview"
                                                         src="${fn:escapeXml(companyLogoSrc)}"
                                                         alt=""
                                                         class="update-avatar-img"
                                                         onerror="this.style.display='none'; this.nextElementSibling.classList.remove('d-none');">
                                                    <div id="logoFallback" class="update-avatar-fallback d-none">
                                                        <c:choose>
                                                            <c:when test="${not empty company.companyName}">
                                                                <c:out value="${fn:toUpperCase(fn:substring(company.companyName, 0, 1))}"/>
                                                            </c:when>
                                                            <c:otherwise>C</c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <img id="logoPreview" src="" alt="" class="update-avatar-img d-none">
                                                    <div id="logoFallback" class="update-avatar-fallback">
                                                        <c:choose>
                                                            <c:when test="${not empty company.companyName}">
                                                                <c:out value="${fn:toUpperCase(fn:substring(company.companyName, 0, 1))}"/>
                                                            </c:when>
                                                            <c:otherwise>C</c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>

                                        <div class="avatar-input-area">
                                            <input type="file"
                                                   id="logoFile"
                                                   name="logoFile"
                                                   class="avatar-file-input ${not empty fieldErrors.logoFile ? 'is-invalid' : ''}"
                                                   accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                                                   data-track="true">
                                            <label for="logoFile" class="avatar-upload-btn">
                                                <i class="bi bi-image"></i>
                                                Chọn logo mới
                                            </label>
                                            <div id="logoFileName" class="avatar-file-name">Chưa chọn logo mới</div>
                                            <div class="form-hint">JPG, PNG, WEBP. Tối đa 10MB. Nếu không chọn logo mới, hệ thống giữ logo hiện tại.</div>
                                            <div id="logoFileClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.logoFile}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.logoFile}"/></div>
                                            </c:if>
                                        </div>
                                    </div>
                                </section>

                                <section class="update-card">
                                    <div class="card-heading">
                                        <div class="card-icon">
                                            <i class="bi bi-building-gear"></i>
                                        </div>
                                        <div>
                                            <h2>Thông tin công ty</h2>
                                            <p>Các thông tin này hiển thị trên trang chi tiết công ty.</p>
                                        </div>
                                    </div>

                                    <div class="form-grid two-columns">
                                        <div>
                                            <label for="companyName" class="form-label update-label">Tên công ty</label>
                                            <input type="text"
                                                   id="companyName"
                                                   name="companyName"
                                                   class="form-control update-input ${not empty fieldErrors.companyName ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.companyName}'/>"
                                                   data-track="true">
                                            <div id="companyNameClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companyName}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companyName}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="taxCode" class="form-label update-label">Mã số thuế</label>
                                            <input type="text"
                                                   id="taxCode"
                                                   name="taxCode"
                                                   class="form-control update-input ${not empty fieldErrors.taxCode ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.taxCode}'/>"
                                                   placeholder="0102575014 hoặc 0100111111-230"
                                                   data-track="true"
                                                   data-required="${not empty company.taxCode ? 'true' : 'false'}">
                                            <div class="form-hint">Nhập 10 chữ số hoặc 10 chữ số - 3 chữ số.</div>
                                            <div id="taxCodeClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.taxCode}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.taxCode}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="companySize" class="form-label update-label">Quy mô công ty</label>
                                            <input type="text"
                                                   id="companySize"
                                                   name="companySize"
                                                   class="form-control update-input ${not empty fieldErrors.companySize ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.companySize}'/>"
                                                   data-track="true">
                                            <div id="companySizeClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companySize}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companySize}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="companyEmail" class="form-label update-label">Email công ty</label>
                                            <input type="email"
                                                   id="companyEmail"
                                                   name="companyEmail"
                                                   class="form-control update-input ${not empty fieldErrors.companyEmail ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.companyEmail}'/>"
                                                   placeholder="hr@company.com"
                                                   data-track="true"
                                                   data-required="${not empty company.email ? 'true' : 'false'}">
                                            <div id="companyEmailClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companyEmail}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companyEmail}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="companyPhoneNumber" class="form-label update-label">Số điện thoại công ty</label>
                                            <input type="tel"
                                                   id="companyPhoneNumber"
                                                   name="companyPhoneNumber"
                                                   class="form-control update-input ${not empty fieldErrors.companyPhoneNumber ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.companyPhoneNumber}'/>"
                                                   placeholder="+84901234567"
                                                   data-track="true">
                                            <div id="companyPhoneNumberClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companyPhoneNumber}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companyPhoneNumber}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="websiteUrl" class="form-label update-label">Website công ty</label>
                                            <input type="url"
                                                   id="websiteUrl"
                                                   name="websiteUrl"
                                                   class="form-control update-input ${not empty fieldErrors.websiteUrl ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.websiteUrl}'/>"
                                                   placeholder="https://company.com"
                                                   data-track="true">
                                            <div id="websiteUrlClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.websiteUrl}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.websiteUrl}"/></div>
                                            </c:if>
                                        </div>

                                        <div class="form-grid-full">
                                            <label for="address" class="form-label update-label">Địa chỉ</label>
                                            <input type="text"
                                                   id="address"
                                                   name="address"
                                                   class="form-control update-input ${not empty fieldErrors.address ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.address}'/>"
                                                   data-track="true">
                                            <c:if test="${not empty fieldErrors.address}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.address}"/></div>
                                            </c:if>
                                        </div>

                                        <div class="form-grid-full">
                                            <label for="description" class="form-label update-label">Giới thiệu công ty</label>
                                            <textarea id="description"
                                                      name="description"
                                                      class="form-control update-input update-textarea ${not empty fieldErrors.description ? 'is-invalid' : ''}"
                                                      rows="6"
                                                      data-track="true"><c:out value="${formValues.description}"/></textarea>
                                            <c:if test="${not empty fieldErrors.description}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.description}"/></div>
                                            </c:if>
                                        </div>
                                    </div>
                                </section>

                                <div class="form-actions">
                                    <button type="submit" id="saveButton" class="save-btn" disabled>
                                        <i class="bi bi-check-circle"></i>
                                        Lưu thay đổi
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </main>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            (() => {
                const form = document.getElementById('updateRecruiterCompanyForm');
                const saveButton = document.getElementById('saveButton');
                const trackedFields = Array.from(form.querySelectorAll('[data-track="true"]'));
                const initialValues = new Map();
                const maxImageSize = 10 * 1024 * 1024;
                const allowedImageExtensions = ['jpg', 'jpeg', 'png', 'webp'];

                trackedFields.forEach((field) => {
                    initialValues.set(field.name, field.type === 'file' ? '' : field.value);
                });

                const hasChanged = () => trackedFields.some((field) => {
                    if (field.type === 'file') {
                        return field.files.length > 0;
                    }

                    return field.value !== initialValues.get(field.name);
                });

                const setFieldError = (field, message) => {
                    const clientError = document.getElementById(field.id + 'ClientError');

                    if (message) {
                        field.classList.add('is-invalid');

                        if (clientError) {
                            clientError.textContent = message;
                            clientError.style.display = 'block';
                        }

                        return false;
                    }

                    field.classList.remove('is-invalid');

                    if (clientError) {
                        clientError.textContent = '';
                        clientError.style.display = 'none';
                    }

                    return true;
                };

                const isValidUrl = (value) => {
                    if (!value) {
                        return true;
                    }

                    try {
                        const url = new URL(value);
                        return url.protocol === 'http:' || url.protocol === 'https:';
                    } catch (error) {
                        return false;
                    }
                };

                const isValidEmail = (value) => {
                    if (!value) {
                        return true;
                    }

                    return /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(value);
                };

                const validateField = (field) => {
                    const value = field.type === 'file' ? '' : field.value.trim();

                    if (field.name === 'companyName') {
                        return setFieldError(field, value ? '' : 'Tên công ty không được để trống.');
                    }

                    if (field.name === 'taxCode') {
                        const digitsOnly = value.replace(/-/g, '');
                        const validDigits = /^\d{10}$/.test(digitsOnly) || /^\d{13}$/.test(digitsOnly);
                        const validHyphen = !value.includes('-') || /^\d{10}-\d{3}$/.test(value);

                        if (!value) {
                            return setFieldError(field, field.dataset.required === 'true'
                                ? 'Mã số thuế không được để trống.'
                                : '');
                        }

                        return setFieldError(field, (!validDigits || !validHyphen)
                            ? 'Mã số thuế phải gồm 10 chữ số hoặc 10 chữ số - 3 chữ số.'
                            : '');
                    }

                    if (field.name === 'companySize') {
                        return setFieldError(field, value.length > 100 ? 'Quy mô công ty tối đa 100 ký tự.' : '');
                    }

                    if (field.name === 'companyEmail') {
                        if (!value) {
                            return setFieldError(field, field.dataset.required === 'true'
                                ? 'Email công ty không được để trống.'
                                : '');
                        }

                        return setFieldError(field, !isValidEmail(value) ? 'Email công ty không hợp lệ.' : '');
                    }

                    if (field.name === 'companyPhoneNumber') {
                        return setFieldError(field, value && !/^\+84\d{9}$/.test(value)
                            ? 'Số điện thoại công ty phải có định dạng +84xxxxxxxxx.'
                            : '');
                    }

                    if (field.name === 'websiteUrl') {
                        return setFieldError(field, !isValidUrl(value) ? 'Website công ty không hợp lệ.' : '');
                    }

                    if (field.type === 'file' && field.files.length > 0) {
                        const file = field.files[0];
                        const extension = file.name.split('.').pop().toLowerCase();

                        if (!allowedImageExtensions.includes(extension)) {
                            return setFieldError(field, 'Chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.');
                        }

                        if (file.size > maxImageSize) {
                            return setFieldError(field, 'Logo công ty tối đa 10MB.');
                        }
                    }

                    return setFieldError(field, '');
                };

                const validateForm = () => {
                    let valid = true;

                    trackedFields.forEach((field) => {
                        if (!validateField(field)) {
                            valid = false;
                        }
                    });

                    return valid;
                };

                const refreshSaveButton = () => {
                    const changed = hasChanged();

                    saveButton.disabled = !changed;
                    saveButton.classList.toggle('is-ready', changed);
                };

                const bindImagePreview = () => {
                    const input = document.getElementById('logoFile');
                    const preview = document.getElementById('logoPreview');
                    const fallback = document.getElementById('logoFallback');
                    const fileName = document.getElementById('logoFileName');

                    input.addEventListener('change', () => {
                        const file = input.files[0];

                        fileName.textContent = file ? file.name : 'Chưa chọn logo mới';

                        if (file && file.type.startsWith('image/')) {
                            preview.src = URL.createObjectURL(file);
                            preview.classList.remove('d-none');
                            fallback.classList.add('d-none');
                        }

                        refreshSaveButton();
                    });
                };

                trackedFields.forEach((field) => {
                    field.addEventListener('input', refreshSaveButton);
                    field.addEventListener('change', refreshSaveButton);
                });

                bindImagePreview();

                form.addEventListener('submit', (event) => {
                    if (!hasChanged()) {
                        event.preventDefault();
                        refreshSaveButton();
                        return;
                    }

                    if (!validateForm()) {
                        event.preventDefault();
                        refreshSaveButton();
                        return;
                    }

                    saveButton.disabled = true;
                    saveButton.innerHTML = '<span class="spinner-border spinner-border-sm" aria-hidden="true"></span> Đang lưu...';
                });

                refreshSaveButton();
            })();
        </script>
    </body>
</html>
