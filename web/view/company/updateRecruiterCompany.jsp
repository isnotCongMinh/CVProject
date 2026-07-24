<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="companyLogoSrc" value="" />
<c:set var="registrationCertificateSrc" value="" />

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

<c:if test="${not empty company.registrationCertificate}">
    <c:choose>
        <c:when test="${fn:startsWith(company.registrationCertificate, 'http://') or fn:startsWith(company.registrationCertificate, 'https://')}">
            <c:set var="registrationCertificateSrc" value="${company.registrationCertificate}" />
        </c:when>
        <c:when test="${fn:startsWith(company.registrationCertificate, '/')}">
            <c:set var="registrationCertificateSrc" value="${contextPath}${company.registrationCertificate}" />
        </c:when>
        <c:otherwise>
            <c:set var="registrationCertificateSrc" value="${contextPath}/${company.registrationCertificate}" />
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

            .certificate-upload-layout {
                display: grid;
                grid-template-columns: 150px minmax(0, 1fr);
                gap: 22px;
                align-items: center;
            }

            .certificate-preview-card {
                width: 150px;
                height: 128px;
                border: 1px solid #e2e8f0;
                border-radius: 18px;
                background: #f8fafc;
                display: flex;
                align-items: center;
                justify-content: center;
                padding: 12px;
                overflow: hidden;
                box-shadow: 0 8px 20px rgba(15, 23, 42, 0.04);
            }

            .certificate-preview-image {
                width: 100%;
                height: 100%;
                object-fit: contain;
                border-radius: 12px;
                display: block;
            }

            .certificate-pdf-preview {
                width: 72px;
                height: 72px;
                border-radius: 18px;
                background: #fef2f2;
                color: #dc2626;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 46px;
            }

            .certificate-empty-preview {
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                gap: 8px;
                color: #94a3b8;
                font-size: 13px;
                font-weight: 700;
                line-height: 1.35;
                text-align: center;
            }

            .certificate-empty-preview i {
                color: #cbd5e1;
                font-size: 32px;
            }

            .certificate-upload-actions {
                min-width: 0;
            }

            .certificate-upload-btn {
                max-width: 100%;
                text-align: center;
            }

            .certificate-selected-name {
                max-width: 100%;
                color: #475569;
                font-size: 14px;
                font-weight: 600;
                margin-top: 10px;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
            }

            .certificate-helper-text {
                color: var(--update-muted);
                font-size: 13px;
                line-height: 1.55;
                margin-top: 7px;
                max-width: 620px;
            }

            @media (max-width: 767px) {
                .certificate-upload-layout {
                    grid-template-columns: 1fr;
                    align-items: flex-start;
                }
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
                                <a href="${contextPath}/recruiter/detail-companies" class="cancel-top-btn">
                                    <i class="bi bi-arrow-left"></i>
                                    Quay lại
                                </a>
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
                                            <i class="bi bi-file-earmark-check"></i>
                                        </div>
                                        <div>
                                            <h2>Giấy chứng nhận công ty</h2>
                                            <p>Tài liệu xác minh đăng ký doanh nghiệp của công ty.</p>
                                        </div>
                                    </div>

                                    <div class="certificate-upload-layout">
                                        <div class="certificate-preview-card" id="certificatePreviewCard">
                                            <c:choose>
                                                <c:when test="${not empty registrationCertificateSrc and registrationCertificateIsImage}">
                                                    <img src="${fn:escapeXml(registrationCertificateSrc)}"
                                                         alt="Giấy chứng nhận công ty"
                                                         class="certificate-preview-image"
                                                         onerror="this.classList.add('d-none'); this.nextElementSibling.classList.remove('d-none');">
                                                    <div class="certificate-empty-preview d-none">
                                                        <i class="bi bi-file-earmark"></i>
                                                        <span>Chưa có giấy chứng nhận</span>
                                                    </div>
                                                </c:when>
                                                <c:when test="${not empty registrationCertificateSrc and registrationCertificateIsPdf}">
                                                    <div class="certificate-pdf-preview">
                                                        <i class="bi bi-file-earmark-pdf-fill"></i>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="certificate-empty-preview">
                                                        <i class="bi bi-file-earmark"></i>
                                                        <span>Chưa có giấy chứng nhận</span>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>

                                        <div class="certificate-upload-actions">
                                            <input type="file"
                                                   id="registrationCertificate"
                                                   name="registrationCertificate"
                                                   class="avatar-file-input ${not empty fieldErrors.registrationCertificate ? 'is-invalid' : ''}"
                                                   accept=".jpg,.jpeg,.png,.webp,.pdf,image/jpeg,image/png,image/webp,application/pdf"
                                                   data-track="true">
                                            <label for="registrationCertificate" class="avatar-upload-btn certificate-upload-btn">
                                                <i class="bi bi-upload"></i>
                                                Chọn giấy chứng nhận mới
                                            </label>
                                            <div id="registrationCertificateFileName" class="certificate-selected-name">Chưa chọn giấy chứng nhận mới</div>
                                            <div class="certificate-helper-text">Chỉ chấp nhận JPG, PNG, WEBP hoặc PDF. Tối đa 10MB. Nếu không chọn file mới, hệ thống giữ giấy chứng nhận hiện tại.</div>
                                            <div id="registrationCertificateClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.registrationCertificate}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.registrationCertificate}"/></div>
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
                                            <label for="companyName" class="form-label update-label">Tên công ty <span class="text-danger">*</span></label>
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
                                            <label for="taxCode" class="form-label update-label">Mã số thuế <span class="text-danger">*</span></label>
                                            <input type="text"
                                                   id="taxCode"
                                                   name="taxCode"
                                                   class="form-control update-input ${not empty fieldErrors.taxCode ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.taxCode}'/>"
                                                   data-track="true">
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
                                                   inputmode="numeric"
                                                   data-track="true">
                                            <div id="companySizeClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companySize}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companySize}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="companyEmail" class="form-label update-label">Email công ty <span class="text-danger">*</span></label>
                                            <input type="email"
                                                   id="companyEmail"
                                                   name="companyEmail"
                                                   class="form-control update-input ${not empty fieldErrors.companyEmail ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.companyEmail}'/>"
                                                   data-track="true">
                                            <div id="companyEmailClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companyEmail}">
                                                <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companyEmail}"/></div>
                                            </c:if>
                                        </div>

                                        <div>
                                            <label for="companyPhoneNumber" class="form-label update-label">Số điện thoại công ty <span class="text-danger">*</span></label>
                                            <input type="text"
                                                   id="companyPhoneNumber"
                                                   name="companyPhoneNumber"
                                                   class="form-control update-input ${not empty fieldErrors.companyPhoneNumber ? 'is-invalid' : ''}"
                                                   value="<c:out value='${formValues.companyPhoneNumber}'/>"
                                                   maxlength="12"
                                                   data-track="true">
                                            <div id="companyPhoneNumberClientError" class="invalid-feedback"></div>
                                            <c:if test="${not empty fieldErrors.companyPhoneNumber}">
                                                <div id="companyPhoneNumberServerError" class="invalid-feedback d-block"><c:out value="${fieldErrors.companyPhoneNumber}"/></div>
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
                const maxCertificateSize = 10 * 1024 * 1024;
                const allowedImageExtensions = ['jpg', 'jpeg', 'png', 'webp'];
                const allowedCertificateExtensions = ['jpg', 'jpeg', 'png', 'webp', 'pdf'];
                const allowedCertificateTypes = ['image/jpeg', 'image/png', 'image/webp', 'application/pdf'];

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
                    const serverError = document.getElementById(field.id + 'ServerError');

                    if (serverError) {
                        serverError.classList.remove('d-block');
                        serverError.classList.add('d-none');
                    }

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
                        if (!value) {
                            return setFieldError(field, 'Tên công ty không được để trống.');
                        }

                        return setFieldError(field, !/^[\p{L}\p{N} ]+$/u.test(value)
                            ? 'Tên công ty không được chứa ký tự đặc biệt.'
                            : '');
                    }

                    if (field.name === 'taxCode') {
                        const digitsOnly = value.replace(/-/g, '');
                        const validDigits = /^\d{10}$/.test(digitsOnly) || /^\d{13}$/.test(digitsOnly);
                        const validHyphen = !value.includes('-') || /^\d{10}-\d{3}$/.test(value);

                        if (!value) {
                            return setFieldError(field, 'Mã số thuế không được để trống.');
                        }

                        return setFieldError(field, (!validDigits || !validHyphen)
                            ? 'Mã số thuế phải gồm 10 chữ số hoặc 10 chữ số - 3 chữ số.'
                            : '');
                    }

                    if (field.name === 'companySize') {
                        const validCompanySize = !value
                            || (/^[1-9]\d*$/.test(value) && Number(value) <= 2147483647);

                        return setFieldError(field, !validCompanySize
                            ? 'Quy mô công ty phải là số nguyên dương lớn hơn 0 và không được chứa kí tự.'
                            : '');
                    }

                    if (field.name === 'companyEmail') {
                        if (!value) {
                            return setFieldError(field, 'Email công ty không được để trống.');
                        }

                        return setFieldError(field, !isValidEmail(value) ? 'Email công ty không hợp lệ.' : '');
                    }

                    if (field.name === 'companyPhoneNumber') {
                        if (!value) {
                            return setFieldError(field, 'Số điện thoại công ty không được để trống.');
                        }

                        return setFieldError(field, !/^(?:0\d{9}|\+84\d{9})$/.test(value)
                            ? 'Số điện thoại công ty phải có định dạng 0xxxxxxxxx hoặc +84xxxxxxxxx.'
                            : '');
                    }

                    if (field.name === 'websiteUrl') {
                        return setFieldError(field, !isValidUrl(value) ? 'Website công ty không hợp lệ.' : '');
                    }

                    if (field.name === 'logoFile' && field.files.length > 0) {
                        const file = field.files[0];
                        const extension = file.name.split('.').pop().toLowerCase();

                        if (!allowedImageExtensions.includes(extension)) {
                            return setFieldError(field, 'Chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.');
                        }

                        if (file.size > maxImageSize) {
                            return setFieldError(field, 'Logo công ty tối đa 10MB.');
                        }
                    }

                    if (field.name === 'registrationCertificate' && field.files.length > 0) {
                        const file = field.files[0];
                        const extension = file.name.split('.').pop().toLowerCase();
                        const type = (file.type || '').toLowerCase();

                        if (!allowedCertificateExtensions.includes(extension)
                            || (type && !allowedCertificateTypes.includes(type))) {
                            return setFieldError(field, 'Giấy chứng nhận công ty chỉ hỗ trợ JPG, JPEG, PNG, WEBP hoặc PDF.');
                        }

                        if (file.size > maxCertificateSize) {
                            return setFieldError(field, 'Giấy chứng nhận công ty tối đa 10MB.');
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

                const bindCertificateInput = () => {
                    const input = document.getElementById('registrationCertificate');
                    const fileName = document.getElementById('registrationCertificateFileName');
                    const previewCard = document.getElementById('certificatePreviewCard');
                    const initialCertificatePreviewHtml = previewCard ? previewCard.innerHTML : '';
                    let currentCertificateObjectUrl = null;

                    const clearCertificateObjectUrl = () => {
                        if (currentCertificateObjectUrl) {
                            URL.revokeObjectURL(currentCertificateObjectUrl);
                            currentCertificateObjectUrl = null;
                        }
                    };

                    const restoreInitialCertificatePreview = () => {
                        clearCertificateObjectUrl();
                        previewCard.innerHTML = initialCertificatePreviewHtml;
                    };

                    const renderCertificateImage = (src) => {
                        previewCard.innerHTML = '';

                        const image = document.createElement('img');
                        image.src = src;
                        image.alt = 'Giấy chứng nhận công ty';
                        image.className = 'certificate-preview-image';
                        previewCard.appendChild(image);
                    };

                    const renderCertificatePdf = () => {
                        previewCard.innerHTML = ''
                            + '<div class="certificate-pdf-preview">'
                            + '<i class="bi bi-file-earmark-pdf-fill"></i>'
                            + '</div>';
                    };

                    if (!input || !fileName || !previewCard) {
                        return;
                    }

                    input.addEventListener('change', () => {
                        const file = input.files[0];

                        if (!file) {
                            restoreInitialCertificatePreview();
                            fileName.textContent = 'Chưa chọn giấy chứng nhận mới';
                            refreshSaveButton();
                            return;
                        }

                        const extension = file.name.split('.').pop().toLowerCase();
                        const type = (file.type || '').toLowerCase();
                        const isImageType = !type
                            || type === 'image/jpeg'
                            || type === 'image/png'
                            || type === 'image/webp';
                        const isImage = allowedImageExtensions.includes(extension)
                            && isImageType;
                        const isPdf = extension === 'pdf'
                            && (!type || type === 'application/pdf');
                        const isAllowedType = isImage || isPdf;

                        if (!isAllowedType) {
                            setFieldError(input, 'Giấy chứng nhận công ty chỉ hỗ trợ JPG, JPEG, PNG, WEBP hoặc PDF.');
                            restoreInitialCertificatePreview();
                            input.value = '';
                            fileName.textContent = 'Chưa chọn giấy chứng nhận mới';
                            refreshSaveButton();
                            return;
                        }

                        if (file.size > maxCertificateSize) {
                            setFieldError(input, 'Giấy chứng nhận công ty tối đa 10MB.');
                            restoreInitialCertificatePreview();
                            input.value = '';
                            fileName.textContent = 'Chưa chọn giấy chứng nhận mới';
                            refreshSaveButton();
                            return;
                        }

                        setFieldError(input, '');

                        clearCertificateObjectUrl();

                        if (isImage) {
                            currentCertificateObjectUrl = URL.createObjectURL(file);
                            renderCertificateImage(currentCertificateObjectUrl);
                        } else {
                            renderCertificatePdf();
                        }

                        fileName.textContent = 'Đã chọn: ' + file.name;
                        refreshSaveButton();
                    });
                };

                trackedFields.forEach((field) => {
                    field.addEventListener('input', refreshSaveButton);
                    field.addEventListener('change', refreshSaveButton);
                });

                bindImagePreview();
                bindCertificateInput();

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
