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
                            <h1>
                                Danh sách kỹ năng -
                                <c:choose>
                                    <c:when test="${not empty category.name}">
                                        <c:out value="${category.name}" />
                                    </c:when>
                                    <c:otherwise>Chưa cập nhật</c:otherwise>
                                </c:choose>
                            </h1>
                            <p>Các kỹ năng đang thuộc danh mục nghề nghiệp này</p>
                        </div>
                        <div class="job-category-page-actions">
                            <a href="${pageContext.request.contextPath}/admin/job-category-management"
                               class="job-category-secondary-btn">
                                <i class="bi bi-arrow-left"></i>
                                <span>Quay lại danh sách</span>
                            </a>
                        </div>
                    </div>

                    <section class="job-category-table-card job-category-skills-card">
                        <div class="job-category-table-head">
                            <div>
                                <h2>Danh sách kỹ năng</h2>
                                <p>Các kỹ năng thuộc danh mục nghề nghiệp này</p>
                            </div>
                            <span class="job-category-count">
                                <c:out value="${fn:length(skills)}" /> kỹ năng
                            </span>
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
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty skills}">
                                            <tr>
                                                <td colspan="5" class="job-category-empty-cell">
                                                    <div class="job-category-empty-state">
                                                        <span class="job-category-empty-icon">
                                                            <i class="bi bi-tools"></i>
                                                        </span>
                                                        <strong>Danh mục nghề nghiệp này chưa có kỹ năng nào.</strong>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach items="${skills}" var="skill" varStatus="loop">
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
                                                            <c:when test="${skill.status.value == 'active'}">
                                                                <span class="job-category-status is-active">Đang hoạt động</span>
                                                            </c:when>
                                                            <c:when test="${skill.status.value == 'inactive'}">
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
    </body>
</html>
