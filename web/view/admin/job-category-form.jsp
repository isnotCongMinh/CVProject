<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>${editMode ? 'Sửa danh mục nghề nghiệp' : 'Thêm danh mục nghề nghiệp'}</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/adminJobCategoryManagement.css" rel="stylesheet">
    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content job-category-management-page job-category-form-page">
                    <div class="job-category-page-head job-category-page-head-with-action">
                        <div>
                            <h1>${editMode ? 'Sửa danh mục nghề nghiệp' : 'Thêm danh mục nghề nghiệp'}</h1>
                            <p>
                                ${editMode
                                  ? 'Cập nhật tên và mô tả của danh mục.'
                                  : 'Tạo nhóm nghề nghiệp mới cho hệ thống.'}
                            </p>
                        </div>
                        <a href="${pageContext.request.contextPath}/admin/job-category-management"
                           class="job-category-secondary-btn">
                            <i class="bi bi-arrow-left"></i>
                            <span>Quay lại danh sách</span>
                        </a>
                    </div>

                    <section class="job-category-form-card">
                        <div class="job-category-form-card-head">
                            <span class="job-category-form-icon">
                                <i class="bi bi-tags"></i>
                            </span>
                            <div>
                                <h2>Thông tin danh mục</h2>
                                <p>Các trường có dấu <span aria-hidden="true">*</span> là bắt buộc.</p>
                            </div>
                        </div>

                        <c:if test="${not empty formError}">
                            <div class="alert alert-danger job-category-alert" role="alert">
                                <i class="bi bi-exclamation-circle"></i>
                                <c:out value="${formError}" />
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post" class="job-category-form" novalidate>
                            <input type="hidden" name="action" value="${editMode ? 'update' : 'create'}">
                            <c:if test="${editMode}">
                                <input type="hidden" name="jobCategoryId"
                                       value="${fn:escapeXml(jobCategoryId)}">
                            </c:if>

                            <div class="job-category-field">
                                <label for="categoryName" class="form-label">
                                    Tên danh mục nghề nghiệp <span class="job-category-required">*</span>
                                </label>
                                <input type="text"
                                       id="categoryName"
                                       name="name"
                                       value="${fn:escapeXml(nameValue)}"
                                       maxlength="255"
                                       class="form-control ${not empty fieldErrors.name ? 'is-invalid' : ''}"
                                       placeholder="Ví dụ: Phát triển phần mềm"
                                       autocomplete="off">
                                <c:if test="${not empty fieldErrors.name}">
                                    <div class="invalid-feedback">
                                        <c:out value="${fieldErrors.name}" />
                                    </div>
                                </c:if>
                                <div class="form-text">Tối đa 255 ký tự và không được trùng với danh mục đã có.</div>
                            </div>

                            <div class="job-category-field">
                                <label for="categoryDescription" class="form-label">Mô tả</label>
                                <textarea id="categoryDescription"
                                          name="description"
                                          rows="6"
                                          class="form-control"
                                          placeholder="Mô tả ngắn về nhóm nghề nghiệp này"><c:out value="${descriptionValue}" /></textarea>
                            </div>

                            <div class="job-category-form-actions">
                                <a href="${pageContext.request.contextPath}/admin/job-category-management"
                                   class="job-category-secondary-btn">Hủy</a>
                                <button type="submit" class="job-category-primary-btn">
                                    <i class="bi ${editMode ? 'bi-check2-circle' : 'bi-plus-lg'}"></i>
                                    <span>${editMode ? 'Lưu thay đổi' : 'Thêm danh mục'}</span>
                                </button>
                            </div>
                        </form>
                    </section>
                </div>
            </main>
        </div>
    </body>
</html>
