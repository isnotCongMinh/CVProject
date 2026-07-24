<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Quản lý danh mục nghề nghiệp</title>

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
                            <h1>Quản lý danh mục nghề nghiệp</h1>
                            <p>Quản lý các nhóm nghề nghiệp trong hệ thống</p>
                        </div>
                        <button type="button"
                                class="job-category-primary-btn"
                                data-bs-toggle="modal"
                                data-bs-target="#createCategoryModal">
                            <i class="bi bi-plus-lg"></i>
                            <span>Thêm danh mục nghề nghiệp</span>
                        </button>
                    </div>

                    <c:if test="${not empty successMessage}">
                        <div class="alert alert-success job-category-alert" role="alert">
                            <i class="bi bi-check-circle"></i>
                            <c:out value="${successMessage}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty infoMessage}">
                        <div class="alert alert-info job-category-alert" role="alert">
                            <i class="bi bi-info-circle"></i>
                            <c:out value="${infoMessage}" />
                        </div>
                    </c:if>
                    <c:if test="${not empty errorMessage}">
                        <div class="alert alert-danger job-category-alert" role="alert">
                            <i class="bi bi-exclamation-circle"></i>
                            <c:out value="${errorMessage}" />
                        </div>
                    </c:if>

                    <section class="job-category-table-card">
                        <div class="job-category-table-head">
                            <div class="job-category-table-head-top">
                                <div>
                                    <h2>Danh sách danh mục</h2>
                                    <p>Dữ liệu hiện có trong hệ thống</p>
                                </div>
                                <div class="job-category-table-actions"
                                     id="jobCategoryResultSummary">
                                    <span class="job-category-count">
                                        <c:out value="${totalCategoryCount}" /> danh mục
                                    </span>
                                    <span class="job-category-count is-active">
                                        <c:out value="${activeCategoryCount}" /> đang hoạt động
                                    </span>
                                    <span class="job-category-count is-inactive">
                                        <c:out value="${inactiveCategoryCount}" /> ngừng hoạt động
                                    </span>
                                </div>
                            </div>

                            <form action="${pageContext.request.contextPath}/admin/job-category-management"
                                  method="get" class="job-category-table-head-controls" id="jobCategoryFilterForm">
                                <input type="hidden" name="page" value="1">
                                <div class="job-category-search-control">
                                    <i class="bi bi-search job-category-control-icon"></i>
                                    <input type="text"
                                           id="jobCategoryKeyword"
                                           name="keyword"
                                           value="${fn:escapeXml(keywordParam)}"
                                           placeholder="Tìm kiếm theo tên danh mục..."
                                           aria-label="Tìm kiếm theo tên danh mục">
                                    <button type="button"
                                            class="job-category-search-clear ${empty keywordParam ? 'd-none' : ''}"
                                            id="jobCategoryClearKeyword"
                                            aria-label="Xóa nội dung tìm kiếm">
                                        <i class="bi bi-x"></i>
                                    </button>
                                </div>

                                <label class="job-category-select-control">
                                    <i class="bi bi-funnel job-category-control-icon"></i>
                                    <select name="status"
                                            class="job-category-filter-select js-job-category-auto-submit"
                                            aria-label="Trạng thái">
                                        <option value="" ${empty statusParam ? 'selected' : ''}>
                                            Tất cả trạng thái
                                        </option>
                                        <option value="active" ${statusParam == 'active' ? 'selected' : ''}>
                                            Đang hoạt động
                                        </option>
                                        <option value="inactive" ${statusParam == 'inactive' ? 'selected' : ''}>
                                            Ngừng hoạt động
                                        </option>
                                    </select>
                                    <i class="bi bi-chevron-down job-category-select-chevron"></i>
                                </label>

                                <label class="job-category-select-control">
                                    <i class="bi bi-tags job-category-control-icon"></i>
                                    <select name="categoryType"
                                            class="job-category-filter-select js-job-category-auto-submit"
                                            aria-label="Loại danh mục">
                                        <option value="" ${empty categoryTypeParam ? 'selected' : ''}>
                                            Tất cả loại danh mục
                                        </option>
                                        <option value="TECHNICAL" ${categoryTypeParam == 'TECHNICAL' ? 'selected' : ''}>
                                            Technical Skill
                                        </option>
                                        <option value="LANGUAGE" ${categoryTypeParam == 'LANGUAGE' ? 'selected' : ''}>
                                            Language
                                        </option>
                                    </select>
                                    <i class="bi bi-chevron-down job-category-select-chevron"></i>
                                </label>

                                <label class="job-category-select-control">
                                    <i class="bi bi-sort-down job-category-control-icon"></i>
                                    <select name="sort"
                                            class="job-category-filter-select js-job-category-auto-submit"
                                            aria-label="Sắp xếp">
                                        <option value="created_desc" ${sortParam == 'created_desc' ? 'selected' : ''}>
                                            Mới tạo gần đây
                                        </option>
                                        <option value="created_asc" ${sortParam == 'created_asc' ? 'selected' : ''}>
                                            Cũ nhất
                                        </option>
                                        <option value="updated_desc" ${sortParam == 'updated_desc' ? 'selected' : ''}>
                                            Cập nhật gần đây
                                        </option>
                                        <option value="updated_asc" ${sortParam == 'updated_asc' ? 'selected' : ''}>
                                            Cập nhật lâu nhất
                                        </option>
                                    </select>
                                    <i class="bi bi-chevron-down job-category-select-chevron"></i>
                                </label>

                                <button type="submit" class="job-category-filter-submit">
                                    <i class="bi bi-search"></i>
                                    <span>Tìm kiếm</span>
                                </button>
                            </form>
                        </div>

                        <div id="jobCategoryResults" aria-live="polite">
                        <div class="table-responsive">
                            <table class="table job-category-table job-category-list-table mb-0">
                                <colgroup>
                                    <col class="job-category-col-index">
                                    <col class="job-category-col-name">
                                    <col class="job-category-col-description">
                                    <col class="job-category-col-status">
                                    <col class="job-category-col-actions">
                                </colgroup>
                                <thead>
                                    <tr>
                                        <th class="job-category-index-column">STT</th>
                                        <th class="job-category-name-column">Tên danh mục nghề nghiệp</th>
                                        <th class="job-category-description-column">Mô tả danh mục</th>
                                        <th class="job-category-status-column">Trạng thái</th>
                                        <th class="job-category-action-column">Hành động</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${loadFailed}">
                                            <tr>
                                                <td colspan="5" class="job-category-empty-cell text-center text-danger">
                                                    Không thể tải dữ liệu danh mục nghề nghiệp.
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:when test="${empty jobCategories}">
                                            <tr>
                                                <td colspan="5" class="job-category-empty-cell">
                                                    <div class="job-category-empty-state">
                                                        <span class="job-category-empty-icon">
                                                            <i class="bi bi-tags"></i>
                                                        </span>
                                                        <c:choose>
                                                            <c:when test="${hasActiveFilters}">
                                                                <strong>Không tìm thấy danh mục nghề nghiệp phù hợp.</strong>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <strong>Chưa có danh mục nghề nghiệp nào.</strong>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach items="${jobCategories}" var="category" varStatus="loop">
                                                <c:url var="detailUrl" value="/admin/job-category-management">
                                                    <c:param name="action" value="detail" />
                                                    <c:param name="id" value="${category.jobCategoryId}" />
                                                </c:url>
                                                <c:set var="rowCategoryType"
                                                       value="${empty category.categoryType ? 'TECHNICAL' : category.categoryType}" />
                                                <tr>
                                                    <td class="job-category-index">
                                                        <c:out value="${startItem + loop.index}" />
                                                    </td>
                                                    <td class="job-category-name-column">
                                                        <div class="job-category-name">
                                                            <c:choose>
                                                                <c:when test="${not empty category.name}">
                                                                    <c:out value="${category.name}" />
                                                                </c:when>
                                                                <c:otherwise>Chưa cập nhật</c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                        <div class="job-category-type-label">
                                                            <c:choose>
                                                                <c:when test="${rowCategoryType == 'LANGUAGE'}">
                                                                    (Language)
                                                                </c:when>
                                                                <c:otherwise>
                                                                    (Technical Skill)
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                    </td>
                                                    <td class="job-category-description-column">
                                                        <c:choose>
                                                            <c:when test="${not empty category.description}">
                                                                <div class="job-category-description"
                                                                     title="${fn:escapeXml(category.description)}">
                                                                    <c:out value="${category.description}" />
                                                                </div>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-category-empty-text">Chưa có mô tả</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td class="job-category-status-column">
                                                        <c:choose>
                                                            <c:when test="${category.status.value == 'active'}">
                                                                <div class="job-category-status-control">
                                                                    <button type="button"
                                                                            class="job-category-status-switch is-active"
                                                                            role="switch"
                                                                            aria-checked="true"
                                                                            aria-label="Ngừng hoạt động danh mục ${fn:escapeXml(category.name)}"
                                                                            title="Ngừng hoạt động danh mục"
                                                                            data-category-id="${fn:escapeXml(category.jobCategoryId)}"
                                                                            data-category-name="${fn:escapeXml(category.name)}"
                                                                            data-bs-toggle="modal"
                                                                            data-bs-target="#deactivateCategoryModal">
                                                                        <span class="job-category-status-switch-thumb"
                                                                              aria-hidden="true"></span>
                                                                    </button>
                                                                    <span class="job-category-status-label is-active">
                                                                        Đang hoạt động
                                                                    </span>
                                                                </div>
                                                            </c:when>
                                                            <c:when test="${category.status.value == 'inactive'}">
                                                                <div class="job-category-status-control">
                                                                    <button type="button"
                                                                            class="job-category-status-switch is-inactive"
                                                                            role="switch"
                                                                            aria-checked="false"
                                                                            aria-label="Kích hoạt lại danh mục ${fn:escapeXml(category.name)}"
                                                                            title="Kích hoạt lại danh mục"
                                                                            data-category-id="${fn:escapeXml(category.jobCategoryId)}"
                                                                            data-category-name="${fn:escapeXml(category.name)}"
                                                                            data-bs-toggle="modal"
                                                                            data-bs-target="#activateCategoryModal">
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
                                                    <td class="job-category-action-column">
                                                        <div class="job-category-row-actions">
                                                            <a href="${detailUrl}"
                                                               class="job-category-action-btn is-detail is-icon-only"
                                                               title="Xem chi tiết"
                                                               aria-label="Xem chi tiết danh mục nghề nghiệp">
                                                                <i class="bi bi-eye" aria-hidden="true"></i>
                                                            </a>
                                                            <button type="button"
                                                                    class="job-category-action-btn is-edit is-icon-only js-edit-category"
                                                                    title="Sửa"
                                                                    aria-label="Sửa danh mục nghề nghiệp"
                                                                    data-category-id="${fn:escapeXml(category.jobCategoryId)}"
                                                                    data-category-name="${fn:escapeXml(category.name)}"
                                                                    data-category-type="${fn:escapeXml(rowCategoryType)}"
                                                                    data-description-source="categoryDescriptionData-${loop.index}"
                                                                    data-bs-toggle="modal"
                                                                    data-bs-target="#editCategoryModal">
                                                                <i class="bi bi-pencil-square" aria-hidden="true"></i>
                                                            </button>
                                                            <textarea id="categoryDescriptionData-${loop.index}"
                                                                      hidden
                                                                      aria-hidden="true"
                                                                      tabindex="-1"><c:out value="${category.description}" /></textarea>
                                                            <button type="button"
                                                                    class="job-category-action-btn is-delete is-icon-only js-delete-category"
                                                                    title="Xóa danh mục nghề nghiệp"
                                                                    aria-label="Xóa danh mục nghề nghiệp"
                                                                    data-category-id="${fn:escapeXml(category.jobCategoryId)}"
                                                                    data-category-name="${fn:escapeXml(category.name)}"
                                                                    data-bs-toggle="modal"
                                                                    data-bs-target="#deleteCategoryModal">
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

                        <c:if test="${totalItems > 0}">
                            <div class="job-category-pagination-section">
                                <nav class="job-category-pagination"
                                     aria-label="Phân trang danh mục nghề nghiệp">
                                                    <c:choose>
                                                        <c:when test="${currentPage <= 1}">
                                                            <span class="job-category-page-link is-disabled"
                                                                  aria-disabled="true">
                                                                <i class="bi bi-chevron-left"></i>
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:url var="previousPageUrl"
                                                                   value="/admin/job-category-management">
                                                                    <c:param name="keyword" value="${keywordParam}" />
                                                                    <c:param name="status" value="${statusParam}" />
                                                                    <c:param name="categoryType" value="${categoryTypeParam}" />
                                                                    <c:param name="sort" value="${sortParam}" />
                                                                    <c:param name="page" value="${currentPage - 1}" />
                                                                </c:url>
                                                            <a href="${previousPageUrl}"
                                                               class="job-category-page-link"
                                                               aria-label="Trang trước">
                                                                <i class="bi bi-chevron-left"></i>
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>

                                                    <c:choose>
                                                        <c:when test="${totalPages == 1}">
                                                            <span class="job-category-page-link is-active"
                                                                  aria-current="page">1</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:forEach items="${paginationItems}" var="pageNumber">
                                                                <c:choose>
                                                                    <c:when test="${pageNumber == -1}">
                                                                        <span class="job-category-page-ellipsis">...</span>
                                                                    </c:when>
                                                                    <c:when test="${pageNumber == currentPage}">
                                                                        <span class="job-category-page-link is-active"
                                                                              aria-current="page">
                                                                            <c:out value="${pageNumber}" />
                                                                        </span>
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                            <c:url var="pageUrl"
                                                                                   value="/admin/job-category-management">
                                                                                <c:param name="keyword" value="${keywordParam}" />
                                                                                <c:param name="status" value="${statusParam}" />
                                                                                <c:param name="categoryType" value="${categoryTypeParam}" />
                                                                                <c:param name="sort" value="${sortParam}" />
                                                                                <c:param name="page" value="${pageNumber}" />
                                                                            </c:url>
                                                                        <a href="${pageUrl}"
                                                                           class="job-category-page-link">
                                                                            <c:out value="${pageNumber}" />
                                                                        </a>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </c:forEach>
                                                        </c:otherwise>
                                                    </c:choose>

                                                    <c:choose>
                                                        <c:when test="${currentPage >= totalPages}">
                                                            <span class="job-category-page-link is-disabled"
                                                                  aria-disabled="true">
                                                                <i class="bi bi-chevron-right"></i>
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:url var="nextPageUrl"
                                                                   value="/admin/job-category-management">
                                                                <c:param name="keyword" value="${keywordParam}" />
                                                                <c:param name="status" value="${statusParam}" />
                                                                <c:param name="categoryType" value="${categoryTypeParam}" />
                                                                <c:param name="sort" value="${sortParam}" />
                                                                <c:param name="page" value="${currentPage + 1}" />
                                                            </c:url>
                                                            <a href="${nextPageUrl}"
                                                               class="job-category-page-link"
                                                               aria-label="Trang sau">
                                                                <i class="bi bi-chevron-right"></i>
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>
                                </nav>
                            </div>
                        </c:if>
                        </div>
                    </section>
                </div>
            </main>
        </div>

        <div class="modal fade" id="createCategoryModal" tabindex="-1"
             aria-labelledby="createCategoryModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered job-category-create-modal-dialog">
                <div class="modal-content job-category-skill-modal job-category-create-modal">
                    <form action="${pageContext.request.contextPath}/admin/job-category-management"
                          method="post" novalidate>
                        <input type="hidden" name="action" value="create">
                        <input type="hidden" name="keyword" value="${fn:escapeXml(keywordParam)}">
                        <input type="hidden" name="status" value="${fn:escapeXml(statusParam)}">
                        <input type="hidden" name="filterCategoryType" value="${fn:escapeXml(categoryTypeParam)}">
                        <input type="hidden" name="sort" value="${fn:escapeXml(sortParam)}">
                        <input type="hidden" name="page" value="${currentPage}">

                        <div class="modal-header">
                            <div>
                                <h2 class="modal-title" id="createCategoryModalLabel">
                                    Thêm danh mục nghề nghiệp
                                </h2>
                                <p>Tạo nhóm nghề nghiệp mới cho hệ thống.</p>
                            </div>
                            <button type="button" class="btn-close"
                                    data-bs-dismiss="modal" aria-label="Đóng"></button>
                        </div>

                        <div class="modal-body job-category-skill-form">
                            <c:if test="${not editMode && not empty formError}">
                                <div class="alert alert-danger job-category-alert" role="alert">
                                    <i class="bi bi-exclamation-circle"></i>
                                    <c:out value="${formError}" />
                                </div>
                            </c:if>

                            <div class="job-category-field">
                                <label for="createCategoryName" class="form-label">
                                    Tên danh mục nghề nghiệp
                                    <span class="job-category-required">*</span>
                                </label>
                                <input type="text"
                                       id="createCategoryName"
                                       name="name"
                                       value="${not editMode ? fn:escapeXml(nameValue) : ''}"
                                       maxlength="255"
                                       required
                                       autocomplete="off"
                                       class="form-control ${not editMode && not empty fieldErrors.name ? 'is-invalid' : ''}"
                                       placeholder="Ví dụ: Phát triển phần mềm">
                                <c:if test="${not editMode && not empty fieldErrors.name}">
                                    <div class="invalid-feedback">
                                        <c:out value="${fieldErrors.name}" />
                                    </div>
                                </c:if>
                                <div class="form-text">
                                    Tối đa 255 ký tự và không được trùng với danh mục đã có.
                                </div>
                            </div>

                            <div class="job-category-field">
                                <label for="createCategoryType" class="form-label">
                                    Loại danh mục
                                    <span class="job-category-required">*</span>
                                </label>
                                <select id="createCategoryType"
                                        name="categoryType"
                                        required
                                        class="form-select ${not editMode && not empty fieldErrors.categoryType ? 'is-invalid' : ''}">
                                    <option value="TECHNICAL" ${not editMode && categoryTypeValue != 'LANGUAGE' ? 'selected' : ''}>
                                        Technical Skill
                                    </option>
                                    <option value="LANGUAGE" ${not editMode && categoryTypeValue == 'LANGUAGE' ? 'selected' : ''}>
                                        Language
                                    </option>
                                </select>
                                <c:if test="${not editMode && not empty fieldErrors.categoryType}">
                                    <div class="invalid-feedback">
                                        <c:out value="${fieldErrors.categoryType}" />
                                    </div>
                                </c:if>
                                <div class="form-text">
                                    Technical Skills được tính vào điểm kỹ năng kỹ thuật. Languages được tính vào điểm ngoại ngữ.
                                </div>
                            </div>

                            <div class="job-category-field">
                                <label for="createCategoryDescription" class="form-label">
                                    Mô tả
                                </label>
                                <textarea id="createCategoryDescription"
                                          name="description"
                                          rows="5"
                                          class="form-control"
                                          placeholder="Mô tả ngắn về nhóm nghề nghiệp này"><c:if test="${not editMode}"><c:out value="${descriptionValue}" /></c:if></textarea>
                            </div>
                        </div>

                        <div class="modal-footer job-category-skill-modal-actions">
                            <button type="button" class="job-category-secondary-btn"
                                    data-bs-dismiss="modal">Hủy</button>
                            <button type="submit" class="job-category-primary-btn">
                                <i class="bi bi-plus-lg"></i>
                                <span>Thêm danh mục</span>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="modal fade" id="editCategoryModal" tabindex="-1"
             aria-labelledby="editCategoryModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered job-category-create-modal-dialog">
                <div class="modal-content job-category-skill-modal job-category-create-modal">
                    <form action="${pageContext.request.contextPath}/admin/job-category-management"
                          method="post" novalidate>
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="jobCategoryId" id="editCategoryId"
                               value="${editMode ? fn:escapeXml(jobCategoryId) : ''}">
                        <input type="hidden" name="keyword" value="${fn:escapeXml(keywordParam)}">
                        <input type="hidden" name="status" value="${fn:escapeXml(statusParam)}">
                        <input type="hidden" name="filterCategoryType" value="${fn:escapeXml(categoryTypeParam)}">
                        <input type="hidden" name="sort" value="${fn:escapeXml(sortParam)}">
                        <input type="hidden" name="page" value="${currentPage}">

                        <div class="modal-header">
                            <div>
                                <h2 class="modal-title" id="editCategoryModalLabel">
                                    Sửa danh mục nghề nghiệp
                                </h2>
                                <p>Cập nhật thông tin danh mục nghề nghiệp trong hệ thống.</p>
                            </div>
                            <button type="button" class="btn-close"
                                    data-bs-dismiss="modal" aria-label="Đóng"></button>
                        </div>

                        <div class="modal-body job-category-skill-form">
                            <c:if test="${editMode && not empty formError}">
                                <div class="alert alert-danger job-category-alert" role="alert">
                                    <i class="bi bi-exclamation-circle"></i>
                                    <c:out value="${formError}" />
                                </div>
                            </c:if>

                            <div class="job-category-field">
                                <label for="editCategoryName" class="form-label">
                                    Tên danh mục nghề nghiệp
                                    <span class="job-category-required">*</span>
                                </label>
                                <input type="text"
                                       id="editCategoryName"
                                       name="name"
                                       value="${editMode ? fn:escapeXml(nameValue) : ''}"
                                       maxlength="255"
                                       required
                                       autocomplete="off"
                                       class="form-control ${editMode && not empty fieldErrors.name ? 'is-invalid' : ''}"
                                       placeholder="Ví dụ: Phát triển phần mềm">
                                <c:if test="${editMode && not empty fieldErrors.name}">
                                    <div class="invalid-feedback">
                                        <c:out value="${fieldErrors.name}" />
                                    </div>
                                </c:if>
                                <div class="form-text">
                                    Tối đa 255 ký tự và không được trùng với danh mục đã có.
                                </div>
                            </div>

                            <div class="job-category-field">
                                <label for="editCategoryType" class="form-label">
                                    Loại danh mục
                                    <span class="job-category-required">*</span>
                                </label>
                                <select id="editCategoryType"
                                        name="categoryType"
                                        required
                                        class="form-select ${editMode && not empty fieldErrors.categoryType ? 'is-invalid' : ''}">
                                    <option value="TECHNICAL" ${editMode && categoryTypeValue != 'LANGUAGE' ? 'selected' : ''}>
                                        Technical Skill
                                    </option>
                                    <option value="LANGUAGE" ${editMode && categoryTypeValue == 'LANGUAGE' ? 'selected' : ''}>
                                        Language
                                    </option>
                                </select>
                                <c:if test="${editMode && not empty fieldErrors.categoryType}">
                                    <div class="invalid-feedback">
                                        <c:out value="${fieldErrors.categoryType}" />
                                    </div>
                                </c:if>
                                <div class="form-text">
                                    Technical Skills được tính vào điểm kỹ năng kỹ thuật. Languages được tính vào điểm ngoại ngữ.
                                </div>
                            </div>

                            <div class="job-category-field">
                                <label for="editCategoryDescription" class="form-label">
                                    Mô tả
                                </label>
                                <textarea id="editCategoryDescription"
                                          name="description"
                                          rows="5"
                                          class="form-control"
                                          placeholder="Mô tả ngắn về nhóm nghề nghiệp này"><c:if test="${editMode}"><c:out value="${descriptionValue}" /></c:if></textarea>
                            </div>
                        </div>

                        <div class="modal-footer job-category-skill-modal-actions">
                            <button type="button" class="job-category-secondary-btn"
                                    data-bs-dismiss="modal">Hủy</button>
                            <button type="submit" class="job-category-primary-btn">
                                <span>Lưu thay đổi</span>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="modal fade" id="deactivateCategoryModal" tabindex="-1"
             aria-labelledby="deactivateCategoryModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="deactivateCategoryModalLabel">
                                Ngừng hoạt động danh mục nghề nghiệp
                            </h2>
                            <p id="deactivateCategoryName" class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>Bạn có chắc chắn muốn ngừng hoạt động danh mục này không?</p>
                        <div class="job-category-confirm-note">
                            <i class="bi bi-info-circle"></i>
                            <span>Các kỹ năng thuộc danh mục sẽ tạm thời không thể được chọn trong CV và tin tuyển dụng mới.</span>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Hủy</button>
                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post" class="m-0">
                            <input type="hidden" name="action" value="deactivate">
                            <input type="hidden" name="jobCategoryId" id="deactivateJobCategoryId">
                            <input type="hidden" name="keyword" value="${fn:escapeXml(keywordParam)}">
                            <input type="hidden" name="status" value="${fn:escapeXml(statusParam)}">
                            <input type="hidden" name="categoryType" value="${fn:escapeXml(categoryTypeParam)}">
                            <input type="hidden" name="sort" value="${fn:escapeXml(sortParam)}">
                            <input type="hidden" name="page" value="${currentPage}">
                            <button type="submit" class="btn btn-danger">
                                Ngừng hoạt động
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="activateCategoryModal" tabindex="-1"
             aria-labelledby="activateCategoryModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="activateCategoryModalLabel">
                                Kích hoạt lại danh mục nghề nghiệp
                            </h2>
                            <p id="activateCategoryName" class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>Bạn có chắc chắn muốn kích hoạt lại danh mục nghề nghiệp này không?</p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light" data-bs-dismiss="modal">Hủy</button>
                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post" class="m-0">
                            <input type="hidden" name="action" value="activate">
                            <input type="hidden" name="jobCategoryId" id="activateJobCategoryId">
                            <input type="hidden" name="keyword" value="${fn:escapeXml(keywordParam)}">
                            <input type="hidden" name="status" value="${fn:escapeXml(statusParam)}">
                            <input type="hidden" name="categoryType" value="${fn:escapeXml(categoryTypeParam)}">
                            <input type="hidden" name="sort" value="${fn:escapeXml(sortParam)}">
                            <input type="hidden" name="page" value="${currentPage}">
                            <button type="submit" class="btn btn-success">Kích hoạt lại</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <div class="modal fade" id="deleteCategoryModal" tabindex="-1"
             aria-labelledby="deleteCategoryModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content job-category-confirm-modal">
                    <div class="modal-header">
                        <div>
                            <h2 class="modal-title" id="deleteCategoryModalLabel">
                                Xóa danh mục nghề nghiệp
                            </h2>
                            <p id="deleteCategoryName" class="job-category-confirm-name"></p>
                        </div>
                        <button type="button" class="btn-close"
                                data-bs-dismiss="modal" aria-label="Đóng"></button>
                    </div>
                    <div class="modal-body">
                        <p>Bạn có chắc chắn muốn xóa danh mục nghề nghiệp này khỏi danh sách quản lý không?</p>
                        <div class="job-category-confirm-note">
                            <i class="bi bi-info-circle"></i>
                            <span>Danh mục và các kỹ năng bên trong sẽ bị ẩn và không còn khả dụng để lựa chọn cho CV hoặc tin tuyển dụng mới.</span>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-light"
                                data-bs-dismiss="modal">Hủy</button>
                        <form action="${pageContext.request.contextPath}/admin/job-category-management"
                              method="post" class="m-0">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="jobCategoryId" id="deleteJobCategoryId">
                            <input type="hidden" name="keyword" value="${fn:escapeXml(keywordParam)}">
                            <input type="hidden" name="status" value="${fn:escapeXml(statusParam)}">
                            <input type="hidden" name="categoryType" value="${fn:escapeXml(categoryTypeParam)}">
                            <input type="hidden" name="sort" value="${fn:escapeXml(sortParam)}">
                            <input type="hidden" name="page" value="${currentPage}">
                            <button type="submit" class="btn btn-danger">
                                <i class="bi bi-trash3"></i>
                                Xóa khỏi danh sách
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <script>
            const createCategoryModalElement =
                    document.getElementById('createCategoryModal');
            const editCategoryModalElement =
                    document.getElementById('editCategoryModal');

            createCategoryModalElement.addEventListener('shown.bs.modal', function () {
                document.getElementById('createCategoryName').focus();
            });

            <c:if test="${createCategoryRouteMode}">
                createCategoryModalElement.addEventListener('hidden.bs.modal', function () {
                    window.history.replaceState(
                            {},
                            document.title,
                            '${pageContext.request.contextPath}/admin/job-category-management');
                });
            </c:if>

            editCategoryModalElement.addEventListener('show.bs.modal', function (event) {
                const trigger = event.relatedTarget;
                if (!trigger) {
                    return;
                }

                const descriptionSource = document.getElementById(
                        trigger.dataset.descriptionSource || '');
                document.getElementById('editCategoryId').value =
                        trigger.dataset.categoryId || '';
                document.getElementById('editCategoryName').value =
                        trigger.dataset.categoryName || '';
                document.getElementById('editCategoryType').value =
                        trigger.dataset.categoryType === 'LANGUAGE'
                        ? 'LANGUAGE' : 'TECHNICAL';
                document.getElementById('editCategoryDescription').value =
                        descriptionSource ? descriptionSource.value : '';
            });

            editCategoryModalElement.addEventListener('shown.bs.modal', function () {
                document.getElementById('editCategoryName').focus();
            });

            <c:if test="${editCategoryRouteMode}">
                editCategoryModalElement.addEventListener('hidden.bs.modal', function () {
                    window.history.replaceState(
                            {},
                            document.title,
                            '${pageContext.request.contextPath}/admin/job-category-management');
                });
            </c:if>

            document.getElementById('deactivateCategoryModal').addEventListener('show.bs.modal', function (event) {
                const trigger = event.relatedTarget;
                document.getElementById('deactivateJobCategoryId').value = trigger.dataset.categoryId || '';
                document.getElementById('deactivateCategoryName').textContent = trigger.dataset.categoryName || '';
            });

            document.getElementById('activateCategoryModal').addEventListener('show.bs.modal', function (event) {
                const trigger = event.relatedTarget;
                document.getElementById('activateJobCategoryId').value = trigger.dataset.categoryId || '';
                document.getElementById('activateCategoryName').textContent = trigger.dataset.categoryName || '';
            });

            document.getElementById('deleteCategoryModal').addEventListener('show.bs.modal', function (event) {
                const trigger = event.relatedTarget;
                document.getElementById('deleteJobCategoryId').value = trigger.dataset.categoryId || '';
                document.getElementById('deleteCategoryName').textContent = trigger.dataset.categoryName || '';
            });

            const jobCategoryFilterForm =
                    document.getElementById('jobCategoryFilterForm');
            const jobCategoryKeyword =
                    document.getElementById('jobCategoryKeyword');
            const clearKeywordButton = document.getElementById('jobCategoryClearKeyword');
            const jobCategoryResults =
                    document.getElementById('jobCategoryResults');
            const jobCategoryResultSummary =
                    document.getElementById('jobCategoryResultSummary');
            const jobCategorySearchDelay = 350;
            let jobCategorySearchTimer;
            let jobCategoryRequestController;

            function buildJobCategorySearchUrl(page) {
                const url = new URL(jobCategoryFilterForm.action, window.location.href);
                const formData = new FormData(jobCategoryFilterForm);
                formData.set('page', page || '1');

                formData.forEach(function (value, name) {
                    if (String(value).length > 0) {
                        url.searchParams.set(name, value);
                    } else {
                        url.searchParams.delete(name);
                    }
                });
                return url;
            }

            function setJobCategoryLoading(isLoading) {
                jobCategoryResults.classList.toggle('is-loading', isLoading);
                jobCategoryResults.setAttribute('aria-busy', String(isLoading));
            }

            async function updateJobCategoryResults(url) {
                if (jobCategoryRequestController) {
                    jobCategoryRequestController.abort();
                }

                const requestController = new AbortController();
                jobCategoryRequestController = requestController;
                setJobCategoryLoading(true);

                try {
                    const response = await fetch(url.toString(), {
                        headers: {'X-Requested-With': 'XMLHttpRequest'},
                        signal: requestController.signal
                    });
                    if (!response.ok) {
                        throw new Error('Không thể tải danh sách danh mục.');
                    }

                    const responseDocument = new DOMParser().parseFromString(
                            await response.text(), 'text/html');
                    const nextResults =
                            responseDocument.getElementById('jobCategoryResults');
                    const nextSummary =
                            responseDocument.getElementById('jobCategoryResultSummary');
                    if (!nextResults || !nextSummary) {
                        throw new Error('Phản hồi tìm kiếm không hợp lệ.');
                    }

                    jobCategoryResults.innerHTML = nextResults.innerHTML;
                    jobCategoryResultSummary.innerHTML = nextSummary.innerHTML;
                    jobCategoryFilterForm.elements.page.value =
                            url.searchParams.get('page') || '1';
                    window.history.replaceState(
                            {}, document.title, url.toString());
                } catch (error) {
                    if (error.name !== 'AbortError') {
                        console.error(error);
                    }
                } finally {
                    if (jobCategoryRequestController === requestController) {
                        jobCategoryRequestController = null;
                        setJobCategoryLoading(false);
                    }
                }
            }

            function searchJobCategories(page) {
                clearTimeout(jobCategorySearchTimer);
                updateJobCategoryResults(buildJobCategorySearchUrl(page));
            }

            jobCategoryFilterForm.addEventListener('submit', function (event) {
                event.preventDefault();
                searchJobCategories('1');
            });

            jobCategoryKeyword.addEventListener('input', function () {
                clearKeywordButton.classList.toggle(
                        'd-none', jobCategoryKeyword.value.length === 0);
                clearTimeout(jobCategorySearchTimer);
                jobCategorySearchTimer = setTimeout(function () {
                    searchJobCategories('1');
                }, jobCategorySearchDelay);
            });

            clearKeywordButton.addEventListener('click', function () {
                jobCategoryKeyword.value = '';
                clearKeywordButton.classList.add('d-none');
                jobCategoryKeyword.focus();
                searchJobCategories('1');
            });

            document.querySelectorAll('.js-job-category-auto-submit').forEach(function (select) {
                select.addEventListener('change', function () {
                    searchJobCategories('1');
                });
            });

            jobCategoryResults.addEventListener('click', function (event) {
                const pageLink = event.target.closest(
                        'a.job-category-page-link[href]');
                if (!pageLink) {
                    return;
                }

                event.preventDefault();
                searchJobCategories(
                        new URL(pageLink.href, window.location.href)
                                .searchParams.get('page') || '1');
            });

            <c:if test="${showCreateCategoryModal}">
                bootstrap.Modal.getOrCreateInstance(createCategoryModalElement).show();
            </c:if>
            <c:if test="${showEditCategoryModal}">
                bootstrap.Modal.getOrCreateInstance(editCategoryModalElement).show();
            </c:if>
        </script>
    </body>
</html>
