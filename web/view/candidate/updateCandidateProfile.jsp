<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <title>Chỉnh sửa hồ sơ ứng viên</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/updateCandidateProfile.css">
    </head>
    <body>
        <%@ include file="./../public/header.jsp" %>

        <main class="update-profile-page">
            <div class="container update-profile-shell">
                <div class="update-page-head">
                    <div>
                        <div class="breadcrumb-text">Trang chủ / Hồ sơ / Hồ sơ ứng viên / Chỉnh sửa hồ sơ</div>
                        <h1 class="page-title">Chỉnh sửa hồ sơ ứng viên</h1>
                        <p class="page-subtitle">Cập nhật thông tin cá nhân, hồ sơ nghề nghiệp và liên kết của bạn.</p>
                    </div>
                    <a href="${pageContext.request.contextPath}/candidate/profile" class="cancel-top-btn">
                        <i class="bi bi-arrow-left"></i>
                        Quay lại hồ sơ
                    </a>
                </div>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger update-alert" role="alert">
                        <i class="bi bi-exclamation-circle"></i>
                        <span><c:out value="${errorMessage}"/></span>
                    </div>
                </c:if>

                <form id="updateProfileForm"
                      action="${pageContext.request.contextPath}/candidate/update-profile"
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
                                <p>Ảnh đại diện sẽ hiển thị trên hồ sơ ứng viên.</p>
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
                                                <c:otherwise>U</c:otherwise>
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
                                                <c:otherwise>U</c:otherwise>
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
                                    Chọn ảnh mới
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

                    <section class="update-card">
                        <div class="card-heading">
                            <div class="card-icon">
                                <i class="bi bi-person-vcard"></i>
                            </div>
                            <div>
                                <h2>Thông tin cá nhân</h2>
                                <p>Nếu bạn muốn thay đổi email đăng nhập, vui lòng gửi yêu cầu hỗ trợ đến <strong>hotro@cvproject.vn</strong>. Nội dung email cần nêu rõ email hiện tại, email mới muốn thay đổi và lý do thay đổi. Sau khi tiếp nhận yêu cầu, CV Project sẽ kiểm tra và hỗ trợ cập nhật email đăng nhập cho bạn.</p>
                            </div>
                        </div>

                        <div class="form-grid two-columns">
                            <div>
                                <label for="username" class="form-label update-label">Tên người dùng</label>
                                <input type="text"
                                       id="username"
                                       class="form-control update-input readonly-input"
                                       value="<c:out value='${profileUser.username}'/>"
                                       readonly>
                            </div>

                            <div>
                                <label for="email" class="form-label update-label">Email</label>
                                <input type="email"
                                       id="email"
                                       class="form-control update-input readonly-input"
                                       value="<c:out value='${profileUser.email}'/>"
                                       readonly>
                            </div>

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
                                <label for="phoneNumber" class="form-label update-label">Số điện thoại</label>
                                <input type="tel"
                                       id="phoneNumber"
                                       name="phoneNumber"
                                       class="form-control update-input ${not empty fieldErrors.phoneNumber ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.phoneNumber}'/>"                                      
                                       data-track="true"
                                       data-validate="phoneNumber">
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
                                       data-track="true"
                                       data-validate="dateOfBirth">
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
                                        data-track="true"
                                        data-validate="gender">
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
                                <i class="bi bi-briefcase"></i>
                            </div>
                            <div>
                                <h2>Thông tin nghề nghiệp</h2>
                                <p>Tóm tắt kinh nghiệm và phần giới thiệu hiển thị với nhà tuyển dụng.</p>
                            </div>
                        </div>

                        <div class="form-grid">
                            <div>
                                <label for="jobTitle" class="form-label update-label">Chức danh nghề nghiệp</label>
                                <select id="jobTitle"
                                        name="jobTitle"
                                        class="form-select update-input ${not empty fieldErrors.jobTitle ? 'is-invalid' : ''}"
                                        data-track="true"
                                        data-validate="jobTitle">
                                    <option value="" ${empty formValues.jobTitle ? 'selected' : ''}>Chưa cập nhật</option>
                                    <option value="Backend Developer" ${formValues.jobTitle == 'Backend Developer' ? 'selected' : ''}>Backend Developer</option>
                                    <option value="Frontend Developer" ${formValues.jobTitle == 'Frontend Developer' ? 'selected' : ''}>Frontend Developer</option>
                                    <option value="Fullstack Developer" ${formValues.jobTitle == 'Fullstack Developer' ? 'selected' : ''}>Fullstack Developer</option>
                                    <option value="Mobile Developer" ${formValues.jobTitle == 'Mobile Developer' ? 'selected' : ''}>Mobile Developer</option>
                                    <option value="Java Developer" ${formValues.jobTitle == 'Java Developer' ? 'selected' : ''}>Java Developer</option>
                                    <option value="Tester / QA" ${formValues.jobTitle == 'Tester / QA' ? 'selected' : ''}>Tester / QA</option>
                                    <option value="Business Analyst" ${formValues.jobTitle == 'Business Analyst' ? 'selected' : ''}>Business Analyst</option>
                                    <option value="UI/UX Designer" ${formValues.jobTitle == 'UI/UX Designer' ? 'selected' : ''}>UI/UX Designer</option>
                                    <option value="Data Analyst" ${formValues.jobTitle == 'Data Analyst' ? 'selected' : ''}>Data Analyst</option>
                                    <option value="DevOps Engineer" ${formValues.jobTitle == 'DevOps Engineer' ? 'selected' : ''}>DevOps Engineer</option>
                                    <option value="Project Manager" ${formValues.jobTitle == 'Project Manager' ? 'selected' : ''}>Project Manager</option>
                                    <option value="Other" ${formValues.jobTitle == 'Other' ? 'selected' : ''}>Other</option>
                                </select>
                                <div id="jobTitleClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.jobTitle}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.jobTitle}"/></div>
                                </c:if>
                            </div>

                            <div id="customJobTitleGroup" class="${formValues.jobTitle == 'Other' ? '' : 'd-none'}">
                                <label for="customJobTitle" class="form-label update-label">Chức danh khác</label>
                                <input type="text"
                                       id="customJobTitle"
                                       name="customJobTitle"
                                       class="form-control update-input ${not empty fieldErrors.customJobTitle ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.customJobTitle}'/>"
                                       placeholder="Ví dụ: BrSE, AI Engineer..."
                                       data-track="true">
                                <div id="customJobTitleClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.customJobTitle}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.customJobTitle}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="yearsOfExperience" class="form-label update-label">Kinh nghiệm làm việc</label>
                                <select id="yearsOfExperience"
                                        name="yearsOfExperience"
                                        class="form-select update-input ${not empty fieldErrors.yearsOfExperience ? 'is-invalid' : ''}"
                                        data-track="true"
                                        data-validate="yearsOfExperience">
                                    <option value="" ${empty formValues.yearsOfExperience ? 'selected' : ''}>Chưa cập nhật</option>
                                    <option value="0" ${formValues.yearsOfExperience == '0' ? 'selected' : ''}>Chưa có kinh nghiệm</option>
                                    <option value="0.5" ${formValues.yearsOfExperience == '0.5' ? 'selected' : ''}>Dưới 1 năm</option>
                                    <option value="1" ${formValues.yearsOfExperience == '1' ? 'selected' : ''}>1 năm</option>
                                    <option value="2" ${formValues.yearsOfExperience == '2' ? 'selected' : ''}>2 năm</option>
                                    <option value="3" ${formValues.yearsOfExperience == '3' ? 'selected' : ''}>3 năm</option>
                                    <option value="4" ${formValues.yearsOfExperience == '4' ? 'selected' : ''}>4 năm</option>
                                    <option value="5" ${formValues.yearsOfExperience == '5' ? 'selected' : ''}>5 năm</option>
                                    <option value="6" ${formValues.yearsOfExperience == '6' ? 'selected' : ''}>Trên 5 năm</option>
                                </select>
                                <div id="yearsOfExperienceClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.yearsOfExperience}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.yearsOfExperience}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="aboutMe" class="form-label update-label">Giới thiệu</label>
                                <textarea id="aboutMe"
                                          name="aboutMe"
                                          class="form-control update-input update-textarea ${not empty fieldErrors.aboutMe ? 'is-invalid' : ''}"
                                          rows="5"
                                          data-track="true"><c:out value="${formValues.aboutMe}"/></textarea>
                                <c:if test="${not empty fieldErrors.aboutMe}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.aboutMe}"/></div>
                                </c:if>
                            </div>
                        </div>
                    </section>

                    <section class="update-card">
                        <div class="card-heading">
                            <div class="card-icon">
                                <i class="bi bi-link-45deg"></i>
                            </div>
                            <div>
                                <h2>Liên kết cá nhân</h2>
                                <p>Các liên kết này được hiển thị trên hồ sơ ứng viên.</p>
                            </div>
                        </div>

                        <div class="form-grid">
                            <div>
                                <label for="linkedinUrl" class="form-label update-label">LinkedIn URL</label>
                                <input type="url"
                                       id="linkedinUrl"
                                       name="linkedinUrl"
                                       class="form-control update-input ${not empty fieldErrors.linkedinUrl ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.linkedinUrl}'/>"
                                       placeholder="https://linkedin.com/in/username"
                                       data-track="true"
                                       data-validate="url">
                                <div id="linkedinUrlClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.linkedinUrl}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.linkedinUrl}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="githubUrl" class="form-label update-label">GitHub URL</label>
                                <input type="url"
                                       id="githubUrl"
                                       name="githubUrl"
                                       class="form-control update-input ${not empty fieldErrors.githubUrl ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.githubUrl}'/>"
                                       placeholder="https://github.com/username"
                                       data-track="true"
                                       data-validate="url">
                                <div id="githubUrlClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.githubUrl}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.githubUrl}"/></div>
                                </c:if>
                            </div>

                            <div>
                                <label for="portfolioUrl" class="form-label update-label">Portfolio URL</label>
                                <input type="url"
                                       id="portfolioUrl"
                                       name="portfolioUrl"
                                       class="form-control update-input ${not empty fieldErrors.portfolioUrl ? 'is-invalid' : ''}"
                                       value="<c:out value='${formValues.portfolioUrl}'/>"
                                       placeholder="https://your-portfolio.com"
                                       data-track="true"
                                       data-validate="url">
                                <div id="portfolioUrlClientError" class="invalid-feedback"></div>
                                <c:if test="${not empty fieldErrors.portfolioUrl}">
                                    <div class="invalid-feedback d-block"><c:out value="${fieldErrors.portfolioUrl}"/></div>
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
        </main>

        <script>
            (() => {
                const form = document.getElementById('updateProfileForm');
                const saveButton = document.getElementById('saveButton');
                const avatarInput = document.getElementById('avatarFile');
                const avatarFileName = document.getElementById('avatarFileName');
                const avatarPreview = document.getElementById('avatarPreview');
                const avatarFallback = document.getElementById('avatarFallback');
                const jobTitleSelect = document.getElementById('jobTitle');
                const customJobTitleGroup = document.getElementById('customJobTitleGroup');
                const customJobTitleInput = document.getElementById('customJobTitle');
                const trackedFields = Array.from(form.querySelectorAll('[data-track="true"]'));
                const initialValues = new Map();
                const allowedGenders = ['', 'Male', 'Female', 'Other', 'PreferNotToSay'];
                const allowedExperienceValues = ['', '0', '0.5', '1', '2', '3', '4', '5', '6'];
                const allowedJobTitleValues = [
                    '',
                    'Backend Developer',
                    'Frontend Developer',
                    'Fullstack Developer',
                    'Mobile Developer',
                    'Java Developer',
                    'Tester / QA',
                    'Business Analyst',
                    'UI/UX Designer',
                    'Data Analyst',
                    'DevOps Engineer',
                    'Project Manager',
                    'Other'
                ];
                const maxAvatarSize = 10 * 1024 * 1024;
                const allowedAvatarExtensions = ['jpg', 'jpeg', 'png', 'webp'];

                trackedFields.forEach((field) => {
                    initialValues.set(field.name, field.type === 'file' ? '' : field.value);
                });

                const hasChanged = () => trackedFields.some((field) => {
                    if (field.type === 'file') {
                        return field.files.length > 0;
                    }

                    if (field.name === 'customJobTitle' && jobTitleSelect.value !== 'Other') {
                        return false;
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

                const clearFieldError = (field) => {
                    const clientError = document.getElementById(field.id + 'ClientError');

                    field.classList.remove('is-invalid');

                    if (clientError) {
                        clientError.textContent = '';
                        clientError.style.display = 'none';
                    }
                };

                const clearClientErrors = () => {
                    trackedFields.forEach(clearFieldError);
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
                    const value = field.value.trim();

                    if (field.name === 'phoneNumber') {
                        return setFieldError(field, value && !/^0\d{9}$/.test(value)
                            ? 'Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.'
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

                    if (field.name === 'jobTitle') {
                        return setFieldError(field, !allowedJobTitleValues.includes(value)
                            ? 'Chức danh nghề nghiệp không hợp lệ.'
                            : '');
                    }

                    if (field.name === 'customJobTitle') {
                        if (jobTitleSelect.value !== 'Other') {
                            return setFieldError(field, '');
                        }

                        if (!value) {
                            return setFieldError(field, 'Vui lòng nhập chức danh khác.');
                        }

                        if (value.length > 255) {
                            return setFieldError(field, 'Chức danh khác tối đa 255 ký tự.');
                        }

                        return setFieldError(field, Array.from(value).length < 2
                            ? 'Chức danh khác phải có ít nhất 2 ký tự.'
                            : '');
                    }

                    if (field.name === 'yearsOfExperience') {
                        return setFieldError(field, !allowedExperienceValues.includes(value)
                            ? 'Kinh nghiệm làm việc không hợp lệ.'
                            : '');
                    }

                    if (field.dataset.validate === 'url') {
                        return setFieldError(field, !isValidUrl(value) ? 'URL không hợp lệ.' : '');
                    }

                    if (field.type === 'file' && field.files.length > 0) {
                        const file = field.files[0];
                        const extension = file.name.split('.').pop().toLowerCase();

                        if (!allowedAvatarExtensions.includes(extension)) {
                            return setFieldError(field, 'Ảnh đại diện chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.');
                        }

                        if (file.size > maxAvatarSize) {
                            return setFieldError(field, 'Ảnh đại diện tối đa 10MB.');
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

                const refreshCustomJobTitle = () => {
                    const isOther = jobTitleSelect.value === 'Other';

                    customJobTitleGroup.classList.toggle('d-none', !isOther);

                    if (!isOther) {
                        clearFieldError(customJobTitleInput);
                    }
                };

                avatarInput.addEventListener('change', () => {
                    const file = avatarInput.files[0];

                    avatarFileName.textContent = file ? file.name : 'Chưa chọn ảnh mới';

                    if (file && file.type.startsWith('image/')) {
                        avatarPreview.src = URL.createObjectURL(file);
                        avatarPreview.classList.remove('d-none');
                        avatarFallback.classList.add('d-none');
                    }

                    refreshSaveButton();
                });

                jobTitleSelect.addEventListener('change', () => {
                    refreshCustomJobTitle();
                    refreshSaveButton();
                });

                trackedFields.forEach((field) => {
                    field.addEventListener('input', () => {
                        refreshSaveButton();
                    });
                    field.addEventListener('change', () => {
                        refreshSaveButton();
                    });
                });

                form.addEventListener('submit', (event) => {
                    clearClientErrors();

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

                refreshCustomJobTitle();
                refreshSaveButton();
            })();
        </script>
    </body>
</html>
