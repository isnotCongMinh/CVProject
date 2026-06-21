<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi tiết danh mục nghề nghiệp</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/adminJobCategoryManagement.css" rel="stylesheet">
    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content job-category-management-page">
                    <div class="job-category-page-head job-category-page-head-with-action">
                        <div>
                            <h1>Chi tiết danh mục nghề nghiệp</h1>
                            <p>
                                <c:choose>
                                    <c:when test="${not empty category.name}">
                                        <c:out value="${category.name}" />
                                    </c:when>
                                    <c:otherwise>Chưa cập nhật</c:otherwise>
                                </c:choose>
                            </p>
                        </div>
                        <div class="job-category-page-actions">
                            <a href="${pageContext.request.contextPath}/admin/job-category-management"
                               class="job-category-secondary-btn">
                                <i class="bi bi-arrow-left"></i>
                                <span>Quay lại danh sách</span>
                            </a>
                        </div>
                    </div>

                    <c:if test="${not empty successMessage}">
                        <div class="alert alert-success job-category-alert" role="alert">
                            <i class="bi bi-check-circle"></i>
                            <c:out value="${successMessage}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty errorMessage}">
                        <div class="alert alert-danger job-category-alert" role="alert">
                            <i class="bi bi-exclamation-circle"></i>
                            <c:out value="${errorMessage}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty infoMessage}">
                        <div class="alert alert-info job-category-alert" role="alert">
                            <i class="bi bi-info-circle"></i>
                            <c:out value="${infoMessage}" />
                        </div>
                    </c:if>

                    <section class="job-category-table-card job-category-skills-card">
                        <div class="job-category-table-head">
                            <div class="skill-card-header">
                                <div class="skill-card-title-section">
                                    <h2>Danh sách kỹ năng</h2>
                                    <p>Các kỹ năng thuộc danh mục nghề nghiệp này</p>
                                </div>
                                <div class="skill-card-actions">
                                    <div class="job-category-skill-stats">
                                        <span class="job-category-skill-stat is-total">
                                            <c:out value="${totalSkillCount}" /> kỹ năng
                                        </span>
                                        <span class="job-category-skill-stat is-active">
                                            <c:out value="${activeSkillCount}" /> đang hoạt động
                                        </span>
                                        <span class="job-category-skill-stat is-inactive">
                                            <c:out value="${inactiveSkillCount}" /> ngừng hoạt động
                                        </span>
                                    </div>
                                    <button type="button"
                                            class="job-category-primary-btn job-category-add-skill-btn"
                                            data-bs-toggle="modal"
                                            data-bs-target="#createSkillModal">
                                        <i class="bi bi-plus-lg"></i>
                                        <span>Thêm kỹ năng</span>
                                    </button>
                                </div>
                            </div>

                            <form action="${pageContext.request.contextPath}/admin/job-category-management"
                                  method="get"
                                  class="skill-filter-row">
                                <input type="hidden" name="action" value="detail">
                                <input type="hidden" name="id"
                                       value="${fn:escapeXml(category.jobCategoryId)}">

                                <div class="job-category-search-control skill-filter-search">
                                    <i class="bi bi-search job-category-control-icon"></i>
                                    <input type="text"
                                           name="skillKeyword"
                                           value="${fn:escapeXml(skillKeywordParam)}"
                                           placeholder="Tìm kiếm theo tên kỹ năng..."
                                           aria-label="Tìm kiếm theo tên kỹ năng">
                                </div>

                                <label class="job-category-select-control skill-filter-status">
                                    <i class="bi bi-funnel job-category-control-icon"></i>
                                    <select name="skillStatus"
                                            class="job-category-filter-select"
                                            aria-label="Trạng thái kỹ năng">
                                        <option value="all" ${skillStatusParam == 'all' ? 'selected' : ''}>
                                            Tất cả trạng thái
                                        </option>
                                        <option value="active" ${skillStatusParam == 'active' ? 'selected' : ''}>
                                            Đang hoạt động
                                        </option>
                                        <option value="inactive" ${skillStatusParam == 'inactive' ? 'selected' : ''}>
                                            Ngừng hoạt động
                                        </option>
                                    </select>
                                    <i class="bi bi-chevron-down job-category-select-chevron"></i>
                                </label>

                                <label class="job-category-select-control skill-filter-sort">
                                    <i class="bi bi-sort-down job-category-control-icon"></i>
                                    <select name="skillSort"
                                            class="job-category-filter-select"
                                            aria-label="Sắp xếp kỹ năng">
                                        <option value="newest" ${skillSortParam == 'newest' ? 'selected' : ''}>
                                            Mới tạo gần đây
                                        </option>
                                        <option value="oldest" ${skillSortParam == 'oldest' ? 'selected' : ''}>
                                            Cũ nhất
                                        </option>
                                        <option value="updated_desc" ${skillSortParam == 'updated_desc' ? 'selected' : ''}>
                                            Mới cập nhật gần đây
                                        </option>
                                        <option value="updated_asc" ${skillSortParam == 'updated_asc' ? 'selected' : ''}>
                                            Cũ cập nhật nhất
                                        </option>
                                        <option value="name_asc" ${skillSortParam == 'name_asc' ? 'selected' : ''}>
                                            Tên A-Z
                                        </option>
                                        <option value="name_desc" ${skillSortParam == 'name_desc' ? 'selected' : ''}>
                                            Tên Z-A
                                        </option>
                                    </select>
                                    <i class="bi bi-chevron-down job-category-select-chevron"></i>
                                </label>

                                <button type="submit"
                                        class="job-category-filter-submit skill-filter-submit">
                                    <i class="bi bi-search"></i>
                                    <span>Tìm kiếm</span>
                                </button>
                            </form>
                        </div>

                        <div class="table-responsive">
                            <table class="table job-category-table job-category-skill-table mb-0">
                                <thead>
                                    <tr>
                                        <th class="job-category-index-column">STT</th>
                                        <th>Tên kỹ năng</th>
                                        <th>Trạng thái</th>
                                        <th>Ngày tạo</th>
                                        <th>Ngày cập nhật</th>
                                        <th class="job-category-action-column">Hành động</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty skills}">
                                            <tr>
                                                <td colspan="6" class="job-category-empty-cell">
                                                    <div class="job-category-empty-state">
                                                        <span class="job-category-empty-icon">
                                                            <i class="bi bi-tools"></i>
                                                        </span>
                                                        <c:choose>
                                                            <c:when test="${hasSkillFilters}">
                                                                <strong>Không tìm thấy kỹ năng phù hợp.</strong>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <strong>Danh mục nghề nghiệp này chưa có kỹ năng nào.</strong>
                                                                <button type="button"
                                                                        class="job-category-primary-btn job-category-empty-action"
                                                                        data-bs-toggle="modal"
                                                                        data-bs-target="#createSkillModal">
                                                                    <i class="bi bi-plus-lg"></i>
                                                                    <span>Thêm kỹ năng đầu tiên</span>
                                                                </button>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach items="${skills}" var="skill" varStatus="loop">
                                                <c:set var="skillStatusValue"
                                                       value="${fn:toLowerCase(skill.status.value)}" />
                                                <tr>
                                                    <td class="job-category-index">
                                                        <c:out value="${loop.index + 1}" />
                                                    </td>
                                                    <td class="job-category-name">
                                                        <c:choose>
                                                            <c:when test="${not empty skill.name}">
                                                                <c:out value="${skill.name}" />
                                                            </c:when>
                                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="job-category-skill-status-column">
                                                        <c:choose>
                                                            <c:when test="${not categoryActive}">
                                                                <div class="job-category-status-control is-disabled"
                                                                     title="Kỹ năng tạm thời không thể sử dụng vì danh mục nghề nghiệp đang ngừng hoạt động.">
                                                                    <button type="button"
                                                                            class="job-category-status-switch is-inactive"
                                                                            role="switch"
                                                                            aria-checked="false"
                                                                            aria-disabled="true"
                                                                            aria-label="Kỹ năng ${fn:escapeXml(skill.name)} tạm ngừng theo danh mục"
                                                                            disabled>
                                                                        <span class="job-category-status-switch-thumb"
                                                                              aria-hidden="true"></span>
                                                                    </button>
                                                                    <span class="job-category-status-label is-suspended">
                                                                        Tạm ngừng theo danh mục
                                                                    </span>
                                                                </div>
                                                            </c:when>
                                                            <c:when test="${skillStatusValue == 'active'}">
                                                                <div class="job-category-status-control">
                                                                    <button type="button"
                                                                            class="job-category-status-switch is-active js-deactivate-skill"
                                                                            role="switch"
                                                                            aria-checked="true"
                                                                            aria-label="Ngừng hoạt động kỹ năng ${fn:escapeXml(skill.name)}"
                                                                            title="Ngừng hoạt động kỹ năng"
                                                                            data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                            data-skill-name="${fn:escapeXml(skill.name)}"
                                                                            data-bs-toggle="modal"
                                                                            data-bs-target="#deactivateSkillModal">
                                                                        <span class="job-category-status-switch-thumb"
                                                                              aria-hidden="true"></span>
                                                                    </button>
                                                                    <span class="job-category-status-label is-active">
                                                                        Đang hoạt động
                                                                    </span>
                                                                </div>
                                                            </c:when>
                                                            <c:when test="${skillStatusValue == 'inactive'}">
                                                                <div class="job-category-status-control">
                                                                    <button type="button"
                                                                            class="job-category-status-switch is-inactive js-activate-skill"
                                                                            role="switch"
                                                                            aria-checked="false"
                                                                            aria-label="Kích hoạt lại kỹ năng ${fn:escapeXml(skill.name)}"
                                                                            title="Kích hoạt lại kỹ năng"
                                                                            data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                            data-skill-name="${fn:escapeXml(skill.name)}"
                                                                            data-bs-toggle="modal"
                                                                            data-bs-target="#activateSkillModal">
                                                                        <span class="job-category-status-switch-thumb"
                                                                              aria-hidden="true"></span>
                                                                    </button>
                                                                    <span class="job-category-status-label is-inactive">
                                                                        Ngừng hoạt động
                                                                    </span>
                                                                </div>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-category-status is-neutral">Chưa xác định</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="job-category-date">
                                                        <c:out value="${skillCreatedAtTexts[skill.skillId]}" />
                                                    </td>
                                                    <td class="job-category-date">
                                                        <c:out value="${skillUpdatedAtTexts[skill.skillId]}" />
                                                    </td>
                                                    <td class="job-category-action-column">
                                                        <div class="job-category-row-actions">
                                                            <button type="button"
                                                                    class="job-category-action-btn is-edit is-icon-only js-edit-skill"
                                                                    title="Sửa kỹ năng"
                                                                    aria-label="Sửa kỹ năng"
                                                                    data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                    data-skill-name="${fn:escapeXml(skill.name)}"
                                                                    data-category-id="${fn:escapeXml(skill.jobCategoryId)}"
                                                                    data-category-name="${fn:escapeXml(category.name)}"
                                                                    data-bs-toggle="modal"
                                                                    data-bs-target="#editSkillModal">
                                                                <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                                            </button>
                                                            <button type="button"
                                                                    class="job-category-action-btn is-delete is-icon-only js-delete-skill"
                                                                    title="Xóa kỹ năng"
                                                                    aria-label="Xóa kỹ năng"
                                                                    data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                    data-skill-name="${fn:escapeXml(skill.name)}"
                                                                    data-bs-toggle="modal"
                                                                    data-bs-target="#deleteSkillModal">
                                                                <i class="bi bi-trash3" aria-hidden="true"></i>
                                                            </button>
                                                        </div>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </div>
            </main>
        </div>

        <div class="modal fade" id="createSkillModal" tabindex="-1"
             aria-labelledby="createSkillModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-skill-modal">
                    <form action="${pageContext.request.contextPath}/admin/job-category-management"
                          id="editSkillForm"
                          method="post" novalidate>
                        <input type="hidden" name="action" value="createSkill">
                        <input type="hidden" name="jobCategoryId"
                               value="${fn:escapeXml(category.jobCategoryId)}">

                        <div class="modal-header">
                            <div>
                                <h2 class="modal-title" id="createSkillModalLabel">Thêm kỹ năng</h2>
                                <p>Thêm kỹ năng vào danh mục <c:out value="${category.name}" />.</p>
                            </div>
                            <button type="button" class="btn-close"
                                    data-bs-dismiss="modal" aria-label="Đóng"></button>
                        </div>
                        <div class="modal-body job-category-skill-form">
                            <c:if test="${skillFormMode == 'create' && not empty skillFormError}">
                                <div class="alert alert-danger job-category-alert" role="alert">
                                    <i class="bi bi-exclamation-circle"></i>
                                    <c:out value="${skillFormError}" />
                                </div>
                            </c:if>

                            <div class="job-category-field">
                                <label for="createSkillName" class="form-label">
                                    Tên kỹ năng <span class="job-category-required">*</span>
                                </label>
                                <input type="text"
                                       id="createSkillName"
                                       name="skillName"
                                       maxlength="255"
                                       autocomplete="off"
                                       value="${skillFormMode == 'create' ? fn:escapeXml(skillNameValue) : ''}"
                                       class="form-control ${skillFormMode == 'create' && not empty skillFieldErrors.name ? 'is-invalid' : ''}"
                                       placeholder="Ví dụ: Java">
                                <c:if test="${skillFormMode == 'create' && not empty skillFieldErrors.name}">
                                    <div class="invalid-feedback">
                                        <c:out value="${skillFieldErrors.name}" />
                                    </div>
                                </c:if>
                            </div>
                        </div>
                        <div class="modal-footer job-category-skill-modal-actions">
                            <button type="button" class="job-category-secondary-btn"
                                    data-bs-dismiss="modal">Hủy</button>
                            <button type="submit" class="job-category-primary-btn">
                                <i class="bi bi-plus-lg"></i>
                                <span>Thêm kỹ năng</span>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="modal fade" id="editSkillModal" tabindex="-1"
             aria-labelledby="editSkillModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-skill-modal">
                    <form action="${pageContext.request.contextPath}/admin/job-category-management"
                          method="post" novalidate>
                        <input type="hidden" name="action" value="updateSkill">
                        <input type="hidden" name="jobCategoryId"
                               value="${fn:escapeXml(category.jobCategoryId)}">
                        <input type="hidden" id="editSkillId" name="skillId"
                               value="${skillFormMode == 'edit' ? fn:escapeXml(skillIdValue) : ''}">
                        <input type="hidden" id="editSkillOriginalCategoryId"
                               value="${fn:escapeXml(category.jobCategoryId)}">
                        <input type="hidden" id="editSkillOriginalCategoryName"
                               value="${fn:escapeXml(category.name)}">

                        <div class="modal-header">
                            <div>
                                <h2 class="modal-title" id="editSkillModalLabel">Sửa kỹ năng</h2>
                                <p>Cập nhật tên hoặc chuyển kỹ năng sang danh mục khác.</p>
                            </div>
                            <button type="button" class="btn-close"
                                    data-bs-dismiss="modal" aria-label="Đóng"></button>
                        </div>
                        <div class="modal-body job-category-skill-form">
                            <c:if test="${skillFormMode == 'edit' && not empty skillFormError}">
                                <div class="alert alert-danger job-category-alert" role="alert">
                                    <i class="bi bi-exclamation-circle"></i>
                                    <c:out value="${skillFormError}" />
                                </div>
                            </c:if>

                            <div class="job-category-field">
                                <label for="editSkillName" class="form-label">
                                    Tên kỹ năng <span class="job-category-required">*</span>
                                </label>
                                <input type="text"
                                       id="editSkillName"
                                       name="skillName"
                                       maxlength="255"
                                       autocomplete="off"
                                       value="${skillFormMode == 'edit' ? fn:escapeXml(skillNameValue) : ''}"
                                       class="form-control ${skillFormMode == 'edit' && not empty skillFieldErrors.name ? 'is-invalid' : ''}">
                                <c:if test="${skillFormMode == 'edit' && not empty skillFieldErrors.name}">
                                    <div class="invalid-feedback">
                                        <c:out value="${skillFieldErrors.name}" />
                                    </div>
                                </c:if>
                            </div>

                            <div class="job-category-field">
                                <label for="editSkillCategory" class="form-label">
                                    Danh mục nghề nghiệp <span class="job-category-required">*</span>
                                </label>
                                <select id="editSkillCategory"
                                        name="targetCategoryId"
                                        class="form-select ${skillFormMode == 'edit' && not empty skillFieldErrors.category ? 'is-invalid' : ''}">
                                    <c:forEach items="${manageableCategories}" var="availableCategory">
                                        <option value="${fn:escapeXml(availableCategory.jobCategoryId)}"
                                                data-category-name="${fn:escapeXml(availableCategory.name)}"
                                                ${(skillFormMode == 'edit'
                                                   ? skillCategoryIdValue
                                                   : category.jobCategoryId) == availableCategory.jobCategoryId
                                                  ? 'selected' : ''}>
                                            <c:out value="${availableCategory.name}" />
                                            <c:if test="${availableCategory.status.value == 'inactive'}">
                                                — Ngừng hoạt động
                                            </c:if>
                                        </option>
                                    </c:forEach>
                                </select>
                                <c:if test="${skillFormMode == 'edit' && not empty skillFieldErrors.category}">
                                    <div class="invalid-feedback">
                                        <c:out value="${skillFieldErrors.category}" />
                                    </div>
                                </c:if>
                            </div>
                        </div>
                        <div class="modal-footer job-category-skill-modal-actions">
                            <button type="button" class="job-category-secondary-btn"
                                    data-bs-dismiss="modal">Hủy</button>
                            <button type="submit" class="job-category-primary-btn">
                                <i class="bi bi-check2-circle"></i>
                                <span>Lưu thay đổi</span>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="modal fade" id="deactivateSkillModal" tabindex="-1"
             aria-labelledby="deactivateSkillModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="deactivateSkillModalLabel">
                                Ngừng hoạt động kỹ năng
                            </h2>
                            <p id="deactivateSkillName" class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close"
                                data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>Bạn có chắc chắn muốn ngừng hoạt động kỹ năng này không?</p>
                        <div class="job-category-confirm-note">
                            <i class="bi bi-info-circle"></i>
                            <span>Kỹ năng vẫn được giữ lại trong CV và tin tuyển dụng cũ.</span>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="job-category-secondary-btn"
                                data-bs-dismiss="modal">Hủy</button>
                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post">
                            <input type="hidden" name="action" value="deactivateSkill">
                            <input type="hidden" name="jobCategoryId"
                                   value="${fn:escapeXml(category.jobCategoryId)}">
                            <input type="hidden" id="deactivateSkillId" name="skillId">
                            <button type="submit" class="job-category-danger-btn">
                                <span>Ngừng hoạt động</span>
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="activateSkillModal" tabindex="-1"
             aria-labelledby="activateSkillModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="activateSkillModalLabel">
                                Kích hoạt lại kỹ năng
                            </h2>
                            <p id="activateSkillName" class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close"
                                data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>Bạn có chắc chắn muốn kích hoạt lại kỹ năng này không?</p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="job-category-secondary-btn"
                                data-bs-dismiss="modal">Hủy</button>
                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post">
                            <input type="hidden" name="action" value="activateSkill">
                            <input type="hidden" name="jobCategoryId"
                                   value="${fn:escapeXml(category.jobCategoryId)}">
                            <input type="hidden" id="activateSkillId" name="skillId">
                            <button type="submit" class="btn btn-success">
                                <span>Kích hoạt lại</span>
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="deleteSkillModal" tabindex="-1"
             aria-labelledby="deleteSkillModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="deleteSkillModalLabel">
                                Xóa kỹ năng
                            </h2>
                            <p id="deleteSkillName" class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close"
                                data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>Bạn có chắc chắn muốn xóa kỹ năng này khỏi danh sách quản lý không?</p>
                        <div class="job-category-confirm-note">
                            <i class="bi bi-info-circle"></i>
                            <span>Dữ liệu sẽ được ẩn khỏi hệ thống quản lý và không còn khả dụng để lựa chọn cho CV hoặc tin tuyển dụng mới. các CV và tin tuyển dụng cũ đã sử dụng kỹ năng này vẫn được giữ nguyên.</span>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="job-category-secondary-btn"
                                data-bs-dismiss="modal">Hủy</button>
                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post">
                            <input type="hidden" name="action" value="deleteSkill">
                            <input type="hidden" name="jobCategoryId"
                                   value="${fn:escapeXml(category.jobCategoryId)}">
                            <input type="hidden" id="deleteSkillId" name="skillId">
                            <button type="submit" class="job-category-danger-btn">
                                <i class="bi bi-trash3"></i>
                                <span>Xóa khỏi danh sách</span>
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="confirmMoveEditedSkillModal" tabindex="-1"
             aria-labelledby="confirmMoveEditedSkillModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="confirmMoveEditedSkillModalLabel">
                                Xác nhận chuyển kỹ năng
                            </h2>
                            <p id="confirmMoveEditedSkillName"
                               class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close"
                                data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>
                            Bạn có chắc chắn muốn chuyển kỹ năng
                            “<strong id="confirmMoveEditedSkillText"></strong>”
                            từ “<strong id="confirmMoveEditedSourceCategory"></strong>”
                            sang “<strong id="confirmMoveEditedTargetCategory"></strong>” không?
                        </p>
                        <div class="job-category-confirm-note">
                            <i class="bi bi-info-circle"></i>
                            <span>Các CV, tin tuyển dụng và hồ sơ ứng tuyển đã sử dụng kỹ năng này vẫn được giữ nguyên.</span>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="job-category-secondary-btn"
                                data-bs-dismiss="modal">Hủy</button>
                        <button type="button" id="confirmMoveEditedSkillButton"
                                class="job-category-primary-btn">
                            <i class="bi bi-arrow-left-right"></i>
                            <span>Chuyển kỹ năng</span>
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <c:if test="${showSkillResolutionModal}">
            <div class="modal fade" id="resolveExistingSkillModal" tabindex="-1"
                 aria-labelledby="resolveExistingSkillModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content job-category-confirm-modal">
                        <div class="modal-header">
                            <div>
                                <h2 class="modal-title" id="resolveExistingSkillModalLabel">
                                    <c:choose>
                                        <c:when test="${pendingSkillResolution.type == 'restore'}">
                                            Khôi phục kỹ năng
                                        </c:when>
                                        <c:when test="${pendingSkillResolution.type == 'restoreMove'}">
                                            Khôi phục và chuyển kỹ năng
                                        </c:when>
                                        <c:otherwise>Chuyển kỹ năng</c:otherwise>
                                    </c:choose>
                                </h2>
                                <p class="job-category-confirm-name">
                                    <c:out value="${pendingSkillResolution.skillName}" />
                                </p>
                            </div>
                            <button type="button" class="btn-close"
                                    data-bs-dismiss="modal" aria-label="Đóng"></button>
                        </div>
                        <div class="modal-body">
                            <c:choose>
                                <c:when test="${pendingSkillResolution.type == 'restore'}">
                                    <p>
                                        Kỹ năng “<strong><c:out value="${pendingSkillResolution.skillName}" /></strong>”
                                        đã từng tồn tại nhưng đang bị xóa khỏi danh sách.
                                    </p>
                                    <p>Bạn có muốn khôi phục kỹ năng này không?</p>
                                </c:when>
                                <c:when test="${pendingSkillResolution.type == 'restoreMove'}">
                                    <p>
                                        Kỹ năng “<strong><c:out value="${pendingSkillResolution.skillName}" /></strong>”
                                        đã từng tồn tại trong danh mục
                                        “<strong><c:out value="${pendingSkillResolution.sourceCategoryName}" /></strong>”
                                        nhưng hiện đang bị xóa khỏi danh sách.
                                    </p>
                                    <p>
                                        Bạn có muốn khôi phục và chuyển kỹ năng này sang
                                        “<strong><c:out value="${pendingSkillResolution.targetCategoryName}" /></strong>” không?
                                    </p>
                                </c:when>
                                <c:otherwise>
                                    <p>
                                        Kỹ năng “<strong><c:out value="${pendingSkillResolution.skillName}" /></strong>”
                                        đã tồn tại trong danh mục
                                        “<strong><c:out value="${pendingSkillResolution.sourceCategoryName}" /></strong>”.
                                    </p>
                                    <p>
                                        Bạn có muốn chuyển kỹ năng này sang
                                        “<strong><c:out value="${pendingSkillResolution.targetCategoryName}" /></strong>” không?
                                    </p>
                                </c:otherwise>
                            </c:choose>
                            <div class="job-category-confirm-note">
                                <i class="bi bi-info-circle"></i>
                                <span>Các CV, tin tuyển dụng và hồ sơ ứng tuyển đã sử dụng kỹ năng này vẫn được giữ nguyên.</span>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="job-category-secondary-btn"
                                    data-bs-dismiss="modal">Hủy</button>
                            <form action="${pageContext.request.contextPath}/admin/job-category-management"
                                  method="post">
                                <input type="hidden" name="action"
                                       value="resolveExistingSkill">
                                <input type="hidden" name="resolutionToken"
                                       value="${fn:escapeXml(pendingSkillResolution.token)}">
                                <button type="submit" class="job-category-primary-btn">
                                    <i class="bi bi-arrow-counterclockwise"></i>
                                    <span>
                                        <c:choose>
                                            <c:when test="${pendingSkillResolution.type == 'restore'}">
                                                Khôi phục kỹ năng
                                            </c:when>
                                            <c:when test="${pendingSkillResolution.type == 'restoreMove'}">
                                                Khôi phục và chuyển
                                            </c:when>
                                            <c:otherwise>Chuyển kỹ năng</c:otherwise>
                                        </c:choose>
                                    </span>
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <script>
            document.querySelectorAll('.js-edit-skill').forEach(function (button) {
                button.addEventListener('click', function () {
                    document.getElementById('editSkillId').value = button.dataset.skillId || '';
                    document.getElementById('editSkillName').value = button.dataset.skillName || '';
                    document.getElementById('editSkillCategory').value =
                            button.dataset.categoryId || '';
                    document.getElementById('editSkillOriginalCategoryId').value =
                            button.dataset.categoryId || '';
                    document.getElementById('editSkillOriginalCategoryName').value =
                            button.dataset.categoryName || '';
                });
            });

            const editSkillForm = document.getElementById('editSkillForm');
            const editSkillCategory = document.getElementById('editSkillCategory');
            const confirmEditedMoveModalElement =
                    document.getElementById('confirmMoveEditedSkillModal');
            let editMoveConfirmed = false;
            editSkillForm.addEventListener('submit', function (event) {
                const originalCategoryId =
                        document.getElementById('editSkillOriginalCategoryId').value;
                const targetCategoryId = editSkillCategory.value;
                if (editMoveConfirmed || !targetCategoryId
                        || targetCategoryId === originalCategoryId) {
                    return;
                }

                event.preventDefault();
                const targetOption =
                        editSkillCategory.options[editSkillCategory.selectedIndex];
                document.getElementById('confirmMoveEditedSkillText').textContent =
                        document.getElementById('editSkillName').value.trim();
                document.getElementById('confirmMoveEditedSourceCategory').textContent =
                        document.getElementById('editSkillOriginalCategoryName').value;
                document.getElementById('confirmMoveEditedTargetCategory').textContent =
                        targetOption ? targetOption.dataset.categoryName || targetOption.textContent.trim() : '';
                bootstrap.Modal.getOrCreateInstance(
                        confirmEditedMoveModalElement).show();
            });

            document.getElementById('confirmMoveEditedSkillButton')
                    .addEventListener('click', function () {
                        editMoveConfirmed = true;
                        bootstrap.Modal.getOrCreateInstance(
                                confirmEditedMoveModalElement).hide();
                        editSkillForm.requestSubmit();
                    });

            confirmEditedMoveModalElement.addEventListener(
                    'hidden.bs.modal', function () {
                        if (!editMoveConfirmed) {
                            editSkillCategory.value =
                                    document.getElementById(
                                            'editSkillOriginalCategoryId').value;
                        }
                    });

            document.querySelectorAll('.js-deactivate-skill').forEach(function (button) {
                button.addEventListener('click', function () {
                    document.getElementById('deactivateSkillId').value =
                            button.dataset.skillId || '';
                    document.getElementById('deactivateSkillName').textContent =
                            button.dataset.skillName || '';
                });
            });

            document.querySelectorAll('.js-activate-skill').forEach(function (button) {
                button.addEventListener('click', function () {
                    document.getElementById('activateSkillId').value =
                            button.dataset.skillId || '';
                    document.getElementById('activateSkillName').textContent =
                            button.dataset.skillName || '';
                });
            });

            document.querySelectorAll('.js-delete-skill').forEach(function (button) {
                button.addEventListener('click', function () {
                    document.getElementById('deleteSkillId').value =
                            button.dataset.skillId || '';
                    document.getElementById('deleteSkillName').textContent =
                            button.dataset.skillName || '';
                });
            });

            <c:if test="${skillFormMode == 'create'}">
                bootstrap.Modal.getOrCreateInstance(
                        document.getElementById('createSkillModal')).show();
            </c:if>
            <c:if test="${skillFormMode == 'edit'}">
                bootstrap.Modal.getOrCreateInstance(
                        document.getElementById('editSkillModal')).show();
            </c:if>
            <c:if test="${showSkillResolutionModal}">
                bootstrap.Modal.getOrCreateInstance(
                        document.getElementById('resolveExistingSkillModal')).show();
                if (window.history && window.history.replaceState) {
                    const currentUrl = new URL(window.location.href);
                    currentUrl.searchParams.delete('confirm');
                    window.history.replaceState({}, document.title, currentUrl.toString());
                }
            </c:if>
        </script>
    </body>
</html>
