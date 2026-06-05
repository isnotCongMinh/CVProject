<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <title>Chỉnh sửa hồ sơ nhà tuyển dụng</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recruiterProfile.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/updateRecruiterProfile.css">
    </head>
    <body>
        <div class="admin-wrapper recruiter-layout">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content recruiter-page">
                    <div class="update-profile-page">
                        <div class="update-profile-shell">
                <div class="update-page-head">
                    <div>
                        <h1 class="page-title">Chỉnh sửa hồ sơ</h1>
                        <p class="page-subtitle">Cập nhật thông tin cá nhân và hồ sơ công ty.</p>
                    </div>
                </div>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger update-alert" role="alert">
                        <i class="bi bi-exclamation-circle"></i>
                        <span><c:out value="${errorMessage}"/></span>
                    </div>
                </c:if>

                <form id="updateRecruiterProfileForm"
                      action="${pageContext.request.contextPath}/recruiter/update-profile"
                      method="post"
                      enctype="multipart/form-data"
                      class="update-profile-form"
                      novalidate>

                    <section class="update-card avatar-card">
                        <div class="card-heading">
                            <div class="card-icon">
                                <i class="bi bi-person-bounding-box"></i>
                            </div>
                            <div>
                                <h2>Avatar</h2>
                                <p>Ảnh đại diện cá nhân của nhà tuyển dụng.</p>
                            </div>
                        </div>

                        <div class="avatar-editor">
                            <div class="avatar-preview-frame">
                                <c:choose>
                                    <c:when test="${not empty profileUser.avatarUrl}">
                                        <img id="avatarPreview" src="${profileUser.avatarUrl}" alt="Avatar preview" class="update-avatar-img">
                                        <div id="avatarFallback" class="update-avatar-fallback d-none">
                                            <c:choose>
                                                <c:when test="${not empty profileUser.fullName}">
                                                    <c:out value="${fn:toUpperCase(fn:substring(profileUser.fullName, 0, 1))}"/>
                                                </c:when>
                                                <c:when test="${not empty profileUser.username}">
                                                    <c:out value="${fn:toUpperCase(fn:substring(profileUser.username, 0, 1))}"/>
                                                </c:when>
                                                <c:otherwise>R</c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <img id="avatarPreview" src="" alt="Avatar preview" class="update-avatar-img d-none">
                                        <div id="avatarFallback" class="update-avatar-fallback">
                                            <c:choose>
                                                <c:when test="${not empty profileUser.fullName}">
                                                    <c:out value="${fn:toUpperCase(fn:substring(profileUser.fullName, 0, 1))}"/>
                                                </c:when>
                                                <c:when test="${not empty profileUser.username}">
                                                    <c:out value="${fn:toUpperCase(fn:substring(profileUser.username, 0, 1))}"/>
                                                </c:when>
                                                <c:otherwise>R</c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="avatar-input-area">
                                <input type="file"
                                       id="avatarFile"
                                       name="avatarFile"
                                       class="avatar-file-input ${not empty fieldErrors.avatarFile ? 'is-invalid' : ''}"
                                       accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp"
                                       data-track="true">
                                <label for="avatarFile" class="avatar-upload-btn">
                                    <i class="bi bi-image"></i>
                                    Chọn avatar mới
                                </label>
                                <div id="avatarFileName" class="avatar-file-name">Chưa chọn ảnh mới</div>
                                <div class="form-hint">JPG, PNG, WEBP. Tối đa 10MB. Nếu không chọn ảnh mới, hệ thống giữ avatar hiện tại.</div>
                                <div id="avatarFileClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.avatarFile}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.avatarFile}"/></div>
                                </c:if>
                            </div>
                        </div>
                    </section>

                    <section class="update-card avatar-card">
                        <div class="card-heading">
                            <div class="card-icon">
                                <i class="bi bi-building"></i>
                            </div>
                            <div>
                                <h2>Logo công ty</h2>
                                <p>Logo này hiển thị trên hồ sơ nhà tuyển dụng và thông tin công ty.</p>
                            </div>
                        </div>

                        <div class="avatar-editor">
                            <div class="avatar-preview-frame">
                                <c:choose>
                                    <c:when test="${not empty company.logoUrl}">
                                        <img id="logoPreview" src="${company.logoUrl}" alt="Company logo preview" class="update-avatar-img">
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
                                        <img id="logoPreview" src="" alt="Company logo preview" class="update-avatar-img d-none">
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
                                <i class="bi bi-person-vcard"></i>
                            </div>
                            <div>
                                <h2>Thông tin cá nhân</h2>
                                <p>Cập nhật thông tin liên hệ cá nhân hiển thị trên hồ sơ nhà tuyển dụng.</p>
                            </div>
                        </div>

                        <div class="form-grid two-columns">
                            <div>
                                <label for="fullName" class="form-label update-label">Họ và tên</label>
                                <input type="text"
                                       id="fullName"
                                       name="fullName"
                                       class="form-control update-input ${not empty fieldErrors.fullName ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.fullName}'/>"
                                       data-track="true">
                                <c:if test="${not empty fieldErrors.fullName}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.fullName}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="phoneNumber" class="form-label update-label">Số điện thoại cá nhân</label>
                                <input type="tel"
                                       id="phoneNumber"
                                       name="phoneNumber"
                                       class="form-control update-input ${not empty fieldErrors.phoneNumber ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.phoneNumber}'/>"
                                       placeholder="0901234567"
                                       data-track="true">
                                <div id="phoneNumberClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.phoneNumber}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.phoneNumber}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="dateOfBirth" class="form-label update-label">Ngày sinh</label>
                                <input type="text"
                                       id="dateOfBirth"
                                       name="dateOfBirth"
                                       class="form-control update-input ${not empty fieldErrors.dateOfBirth ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.dateOfBirth}'/>"
                                       placeholder="dd/mm/yyyy"
                                       inputmode="numeric"
                                       autocomplete="off"
                                       data-track="true">
                                <div id="dateOfBirthClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.dateOfBirth}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.dateOfBirth}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="gender" class="form-label update-label">Giới tính</label>
                                <select id="gender"
                                        name="gender"
                                        class="form-select update-input ${not empty fieldErrors.gender ? 'is-invalid' : ''}"
                                        data-track="true">
                                    <option value="" ${empty formValues.gender ? 'selected' : ''}>Chưa cập nhật</option>
                                    <option value="Male" ${formValues.gender == 'Male' ? 'selected' : ''}>Nam</option>
                                    <option value="Female" ${formValues.gender == 'Female' ? 'selected' : ''}>Nữ</option>
                                    <option value="Other" ${formValues.gender == 'Other' ? 'selected' : ''}>Khác</option>
                                    <option value="PreferNotToSay" ${formValues.gender == 'PreferNotToSay' ? 'selected' : ''}>Không muốn tiết lộ</option>
                                </select>
                                <div id="genderClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.gender}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.gender}"/></div>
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
                                <p>Các thông tin tổng quan này hiển thị trên hồ sơ công ty của nhà tuyển dụng.</p>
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
                                       placeholder="0100111111230"
                                       data-track="true"
                                       data-required="${not empty company.taxCode ? 'true' : 'false'}">
                                <div class="form-hint">Nhập 13 chữ số. Ví dụ: 0100111111230. Hệ thống sẽ tự hiển thị thành 0100111111-230.</div>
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
                                       placeholder="Ví dụ: 50000"
                                       inputmode="numeric"
                                       data-track="true">
                                <div class="form-hint">Nhập số nguyên, ví dụ: 50000. Hồ sơ sẽ hiển thị thành 50.000.</div>
                                <div id="companySizeClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.companySize}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.companySize}"/></div>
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

                            <div class="two-columns">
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

                            <div>
                                <label for="registrationCertificateUrl" class="form-label update-label">URL giấy phép đăng ký</label>
                                <input type="url"
                                       id="registrationCertificateUrl"
                                       name="registrationCertificateUrl"
                                       class="form-control update-input ${not empty fieldErrors.registrationCertificateUrl ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.registrationCertificateUrl}'/>"
                                       placeholder="https://..."
                                       data-track="true">
                                <div id="registrationCertificateUrlClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.registrationCertificateUrl}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.registrationCertificateUrl}"/></div>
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
                            Lưu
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
                const form = document.getElementById('updateRecruiterProfileForm');
                const saveButton = document.getElementById('saveButton');
                const trackedFields = Array.from(form.querySelectorAll('[data-track="true"]'));
                const initialValues = new Map();
                const allowedGenders = ['', 'Male', 'Female', 'Other', 'PreferNotToSay'];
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

                const parseDateOfBirth = (value) => {
                    const match = value.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);

                    if (!match) {
                        return null;
                    }

                    const day = Number(match[1]);
                    const month = Number(match[2]);
                    const year = Number(match[3]);
                    const parsedDate = new Date(year, month - 1, day);

                    if (parsedDate.getFullYear() !== year
                            || parsedDate.getMonth() !== month - 1
                            || parsedDate.getDate() !== day) {
                        return null;
                    }

                    return parsedDate;
                };

                const validateField = (field) => {
                    const value = field.type === 'file' ? '' : field.value.trim();

                    if (field.name === 'phoneNumber') {
                        return setFieldError(field, value && !/^0\d{9}$/.test(value)
                            ? 'Số điện thoại cá nhân phải gồm 10 chữ số và bắt đầu bằng 0.'
                            : '');
                    }

                    if (field.name === 'companyPhoneNumber') {
                        return setFieldError(field, value && !/^\+84\d{9}$/.test(value)
                            ? 'Số điện thoại công ty phải có định dạng +84xxxxxxxxx.'
                            : '');
                    }

                    if (field.name === 'dateOfBirth') {
                        const today = new Date();
                        today.setHours(0, 0, 0, 0);

                        if (value) {
                            const selectedDate = parseDateOfBirth(value);

                            if (!selectedDate) {
                                return setFieldError(field, 'Ngày sinh phải có định dạng dd/mm/yyyy.');
                            }

                            if (selectedDate > today) {
                                return setFieldError(field, 'Ngày sinh không được lớn hơn ngày hiện tại.');
                            }
                        }

                        return setFieldError(field, '');
                    }

                    if (field.name === 'gender') {
                        return setFieldError(field, !allowedGenders.includes(value) ? 'Giới tính không hợp lệ.' : '');
                    }

                    if (field.name === 'companySize') {
                        if (value.length > 100) {
                            return setFieldError(field, 'Quy mô công ty tối đa 100 ký tự.');
                        }

                        if (value && !/^[1-9]\d*$/.test(value)) {
                            return setFieldError(field, 'Quy mô công ty phải là số nguyên dương.');
                        }
                    }

                    if (field.name === 'taxCode') {
                        const digitsOnly = value.replace(/-/g, '');

                        if (!value) {
                            return setFieldError(field, field.dataset.required === 'true'
                                ? 'Mã số thuế không được để trống.'
                                : '');
                        }

                        return setFieldError(field, !/^\d{13}$/.test(digitsOnly)
                            ? 'Mã số thuế phải gồm 13 chữ số. Ví dụ: 0100111111230.'
                            : '');
                    }

                    if (field.name === 'websiteUrl' || field.name === 'registrationCertificateUrl') {
                        return setFieldError(field, !isValidUrl(value) ? 'URL không hợp lệ.' : '');
                    }

                    if (field.type === 'file' && field.files.length > 0) {
                        const file = field.files[0];
                        const extension = file.name.split('.').pop().toLowerCase();

                        if (!allowedImageExtensions.includes(extension)) {
                            return setFieldError(field, 'Chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.');
                        }

                        if (file.size > maxImageSize) {
                            return setFieldError(field, 'Ảnh tối đa 10MB.');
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

                const bindImagePreview = (inputId, previewId, fallbackId, fileNameId, emptyText) => {
                    const input = document.getElementById(inputId);
                    const preview = document.getElementById(previewId);
                    const fallback = document.getElementById(fallbackId);
                    const fileName = document.getElementById(fileNameId);

                    input.addEventListener('change', () => {
                        const file = input.files[0];

                        fileName.textContent = file ? file.name : emptyText;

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

                bindImagePreview('avatarFile', 'avatarPreview', 'avatarFallback', 'avatarFileName', 'Chưa chọn ảnh mới');
                bindImagePreview('logoFile', 'logoPreview', 'logoFallback', 'logoFileName', 'Chưa chọn logo mới');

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
