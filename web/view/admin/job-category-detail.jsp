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
                        <div class="job-category-table-head job-category-skill-head">
                            <div>
                                <h2>Danh sách kỹ năng</h2>
                                <p>Các kỹ năng thuộc danh mục nghề nghiệp này</p>
                            </div>
                            <div class="job-category-skill-head-actions">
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
                                <c:choose>
                                    <c:when test="${categoryActive}">
                                        <button type="button"
                                                class="job-category-primary-btn job-category-add-skill-btn"
                                                data-bs-toggle="modal"
                                                data-bs-target="#createSkillModal">
                                            <i class="bi bi-plus-lg"></i>
                                            <span>Thêm kỹ năng</span>
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="job-category-disabled-control"
                                              title="Không thể thêm kỹ năng khi danh mục nghề nghiệp đang ngừng hoạt động.">
                                            <button type="button"
                                                    class="job-category-primary-btn job-category-add-skill-btn"
                                                    disabled>
                                                <i class="bi bi-plus-lg"></i>
                                                <span>Thêm kỹ năng</span>
                                            </button>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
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
                                                        <strong>Danh mục nghề nghiệp này chưa có kỹ năng nào.</strong>
                                                        <c:choose>
                                                            <c:when test="${categoryActive}">
                                                                <button type="button"
                                                                        class="job-category-primary-btn job-category-empty-action"
                                                                        data-bs-toggle="modal"
                                                                        data-bs-target="#createSkillModal">
                                                                    <i class="bi bi-plus-lg"></i>
                                                                    <span>Thêm kỹ năng đầu tiên</span>
                                                                </button>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-category-disabled-control"
                                                                      title="Không thể thêm kỹ năng khi danh mục nghề nghiệp đang ngừng hoạt động.">
                                                                    <button type="button"
                                                                            class="job-category-primary-btn job-category-empty-action"
                                                                            disabled>
                                                                        <i class="bi bi-plus-lg"></i>
                                                                        <span>Thêm kỹ năng đầu tiên</span>
                                                                    </button>
                                                                </span>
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
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${categoryActive && skillStatusValue == 'active'}">
                                                                <span class="job-category-status is-active">Đang hoạt động</span>
                                                            </c:when>
                                                            <c:when test="${not categoryActive && skillStatusValue == 'active'}">
                                                                <span class="job-category-status is-suspended"
                                                                      title="Kỹ năng này đang hoạt động nhưng tạm thời không thể sử dụng vì danh mục nghề nghiệp đang ngừng hoạt động.">
                                                                    Tạm ngừng theo danh mục
                                                                </span>
                                                            </c:when>
                                                            <c:when test="${skillStatusValue == 'inactive'}">
                                                                <span class="job-category-status is-inactive">Ngừng hoạt động</span>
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
                                                                    class="job-category-action-btn is-edit js-edit-skill"
                                                                    data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                    data-skill-name="${fn:escapeXml(skill.name)}"
                                                                    data-bs-toggle="modal"
                                                                    data-bs-target="#editSkillModal">
                                                                <span>Sửa</span>
                                                            </button>
                                                            <c:choose>
                                                                <c:when test="${categoryActive}">
                                                                    <c:if test="${skillStatusValue == 'active'}">
                                                                        <button type="button"
                                                                                class="job-category-action-btn is-delete js-deactivate-skill"
                                                                                data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                                data-skill-name="${fn:escapeXml(skill.name)}"
                                                                                data-bs-toggle="modal"
                                                                                data-bs-target="#deactivateSkillModal">
                                                                            <span>Ngừng hoạt động</span>
                                                                        </button>
                                                                    </c:if>
                                                                    <c:if test="${skillStatusValue == 'inactive'}">
                                                                        <button type="button"
                                                                                class="job-category-action-btn is-activate js-activate-skill"
                                                                                data-skill-id="${fn:escapeXml(skill.skillId)}"
                                                                                data-skill-name="${fn:escapeXml(skill.name)}"
                                                                                data-bs-toggle="modal"
                                                                                data-bs-target="#activateSkillModal">
                                                                            <span>Kích hoạt lại</span>
                                                                        </button>
                                                                    </c:if>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="job-category-disabled-control"
                                                                          title="Hãy kích hoạt lại danh mục nghề nghiệp trước khi thay đổi trạng thái kỹ năng.">
                                                                        <c:choose>
                                                                            <c:when test="${skillStatusValue == 'active'}">
                                                                                <button type="button"
                                                                                        class="job-category-action-btn is-delete is-disabled"
                                                                                        disabled>
                                                                                    <span>Ngừng hoạt động</span>
                                                                                </button>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                            <button type="button"
                                                                                    class="job-category-action-btn is-activate is-disabled"
                                                                                    disabled>
                                                                                <i class="bi bi-arrow-counterclockwise"></i>
                                                                                <span>Kích hoạt lại</span>
                                                                            </button>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </span>
                                                                </c:otherwise>
                                                            </c:choose>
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

                        <div class="modal-header">
                            <div>
                                <h2 class="modal-title" id="editSkillModalLabel">Sửa kỹ năng</h2>
                                <p>Cập nhật tên và trạng thái kỹ năng.</p>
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
                                <i class="bi bi-pause-circle"></i>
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
                                <i class="bi bi-arrow-counterclockwise"></i>
                                <span>Kích hoạt lại</span>
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <script>
            document.querySelectorAll('.js-edit-skill').forEach(function (button) {
                button.addEventListener('click', function () {
                    document.getElementById('editSkillId').value = button.dataset.skillId || '';
                    document.getElementById('editSkillName').value = button.dataset.skillName || '';
                });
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

            <c:if test="${skillFormMode == 'create'}">
                bootstrap.Modal.getOrCreateInstance(
                        document.getElementById('createSkillModal')).show();
            </c:if>
            <c:if test="${skillFormMode == 'edit'}">
                bootstrap.Modal.getOrCreateInstance(
                        document.getElementById('editSkillModal')).show();
            </c:if>
        </script>
    </body>
</html>
