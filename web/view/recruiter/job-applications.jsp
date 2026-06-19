<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Danh sách CV ứng tuyển</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/recruiterJobApplications.css" rel="stylesheet">
    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="job-applications-page">
                    <header class="job-applications-header">
                        <div>
                            <h1>Danh sách CV ứng tuyển</h1>
                            <p class="job-applications-job-title">
                                <c:out value="${job.title}" />
                            </p>
                        </div>
                        <c:url var="jobDetailUrl" value="/recruiter/detail-job">
                            <c:param name="id" value="${job.jobId}" />
                        </c:url>
                        <a href="${jobDetailUrl}" class="job-applications-back">
                            <i class="bi bi-arrow-left"></i>
                            <span>Quay lại chi tiết tin tuyển dụng</span>
                        </a>
                    </header>

                    <section class="job-applications-card">
                        <div class="job-applications-card-head">
                            <div>
                                <h2>Hồ sơ đã ứng tuyển</h2>
                                <p>Danh sách được sắp xếp theo thời gian ứng tuyển mới nhất.</p>
                            </div>
                            <div class="job-applications-card-tools">
                                <div class="job-applications-summary">
                                    <span class="job-applications-summary-badge">
                                        <c:out value="${applicationSummary.total}" /> hồ sơ
                                    </span>
                                    <span class="job-applications-summary-badge is-unread">
                                        <c:out value="${applicationSummary.unread}" /> chưa xem
                                    </span>
                                </div>
                                <c:choose>
                                    <c:when test="${recruiterHasPro}">
                                        <button type="button"
                                                class="job-applications-ai-action"
                                                title="AI CV Matching cho toàn bộ hồ sơ ứng tuyển"
                                                aria-label="AI CV Matching cho toàn bộ hồ sơ ứng tuyển">
                                            <i class="bi bi-stars"></i>
                                            <span>AI Matching</span>
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="job-applications-ai-tooltip"
                                              title="Nâng cấp tài khoản Pro để sử dụng tính năng AI CV Matching."
                                              tabindex="0">
                                            <button type="button"
                                                    class="job-applications-ai-action"
                                                    disabled
                                                    aria-disabled="true"
                                                    aria-label="Nâng cấp tài khoản Pro để sử dụng tính năng AI CV Matching.">
                                                <i class="bi bi-lock-fill"></i>
                                                <span>AI Matching</span>
                                            </button>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${empty applications}">
                                <div class="job-applications-empty">
                                    <span class="job-applications-empty-icon">
                                        <i class="bi bi-file-earmark-person"></i>
                                    </span>
                                    <strong>Tin tuyển dụng này chưa có CV ứng tuyển.</strong>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="table-responsive">
                                    <table class="table job-applications-table mb-0">
                                        <colgroup>
                                            <col class="job-applications-col-index">
                                            <col class="job-applications-col-candidate">
                                            <col class="job-applications-col-read">
                                            <col class="job-applications-col-status">
                                            <col class="job-applications-col-score">
                                            <col class="job-applications-col-action">
                                        </colgroup>
                                        <thead>
                                            <tr>
                                                <th>STT</th>
                                                <th>Ứng viên</th>
                                                <th>Trạng thái xem</th>
                                                <th>Trạng thái hồ sơ</th>
                                                <th>Điểm phù hợp</th>
                                                <th>Hành động</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach items="${applications}" var="application" varStatus="loop">
                                                <tr class="${application.isReading ? '' : 'is-unread'}">
                                                    <td><c:out value="${loop.index + 1}" /></td>
                                                    <td class="job-applications-candidate-cell">
                                                        <div class="job-applications-candidate">
                                                            <span class="job-applications-candidate-info">
                                                                <span class="job-applications-candidate-name">
                                                                    <c:out value="${empty application.fullName ? 'Chưa cập nhật' : application.fullName}" />
                                                                </span>
                                                                <span class="job-applications-candidate-title">
                                                                    <c:out value="${empty application.expectedJobTitle ? 'Chưa cập nhật vị trí mong muốn' : application.expectedJobTitle}" />
                                                                </span>
                                                            </span>
                                                        </div>
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${application.isReading}">
                                                                <span class="job-applications-badge is-read">
                                                                    Đã xem
                                                                </span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-applications-badge is-unread">
                                                                    <span class="job-applications-dot"></span>
                                                                    Chưa xem
                                                                </span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${application.status.value == 'pending'}">
                                                                <span class="job-applications-badge is-pending">Chờ duyệt</span>
                                                            </c:when>
                                                            <c:when test="${application.status.value == 'approve'}">
                                                                <span class="job-applications-badge is-approved">Đã duyệt</span>
                                                            </c:when>
                                                            <c:when test="${application.status.value == 'reject'}">
                                                                <span class="job-applications-badge is-rejected">Từ chối</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-applications-badge is-read">Chưa xác định</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${recruiterHasPro
                                                                            and not empty application.score
                                                                            and application.score > 0}">
                                                                <span class="job-applications-score">
                                                                    <fmt:formatNumber value="${application.score}" maxFractionDigits="0" />%
                                                                </span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-applications-score-empty">
                                                                    Chưa phân tích
                                                                </span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td>
                                                        <c:url var="applicationDetailUrl" value="/recruiter/job-application-detail">
                                                            <c:param name="cvApplyId" value="${application.cvId}" />
                                                        </c:url>
                                                        <a href="${applicationDetailUrl}"
                                                           class="job-applications-view"
                                                           title="Xem chi tiết CV ứng tuyển"
                                                           aria-label="Xem chi tiết CV ứng tuyển">
                                                            <i class="bi bi-eye"></i>
                                                        </a>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </section>
                </div>
            </main>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
