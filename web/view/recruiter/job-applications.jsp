<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:url var="recruiterPackagesUrl" value="/recruiter/packagesRecruiter" />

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
                            <span>Quay lại</span>
                        </a>
                    </header>

                    <c:if test="${param.matchingStatus == 'success'}">
                        <div class="alert alert-success job-applications-alert" role="alert">
                            <span>
                                <strong>AI Matching hoàn tất.</strong>
                                Đã phân tích <c:out value="${param.matched}" /> hồ sơ đang chờ duyệt
                                (<c:out value="${param.systemMatched}" /> CV hệ thống,
                                <c:out value="${param.attachedMatched}" /> CV đính kèm).
                                Các CV đã có kết quả được giữ nguyên.
                                <c:if test="${param.skippedNonPending > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedNonPending}" /> hồ sơ đã được xử lý hoặc không có trạng thái hợp lệ.
                                </c:if>
                                <c:if test="${param.skippedStatusChanged > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedStatusChanged}" /> hồ sơ vì trạng thái thay đổi trong lúc xử lý.
                                </c:if>
                            </span>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'partial'}">
                        <div class="alert alert-warning job-applications-alert" role="alert">
                            <i class="bi bi-exclamation-triangle-fill job-applications-alert-icon"></i>
                            <span>
                                <strong>AI Matching hoàn tất một phần.</strong>
                                Đã phân tích <c:out value="${param.matched}" /> hồ sơ đang chờ duyệt
                                (<c:out value="${param.systemMatched}" /> CV hệ thống,
                                <c:out value="${param.attachedMatched}" /> CV đính kèm).
                                Các CV đã có kết quả được giữ nguyên.
                                <c:if test="${param.failed > 0}">
                                    Không thể hoàn tất AI Matching cho
                                    <c:out value="${param.failed}" /> CV tại thời điểm này. Vui lòng thử lại sau.
                                </c:if>
                                <c:if test="${param.skippedUnsupported > 0}">
                                    Bỏ qua <c:out value="${param.skippedUnsupported}" /> CV vì nguồn chưa được hỗ trợ.
                                </c:if>
                                <c:if test="${param.skippedNonPending > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedNonPending}" /> hồ sơ đã được xử lý hoặc không có trạng thái hợp lệ.
                                </c:if>
                                <c:if test="${param.skippedStatusChanged > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedStatusChanged}" /> hồ sơ vì trạng thái thay đổi trong lúc xử lý.
                                </c:if>
                            </span>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'no-pending'}">
                        <div class="alert alert-info job-applications-alert" role="alert">
                            <i class="bi bi-info-circle-fill job-applications-alert-icon"></i>
                            <span>
                                <strong>Không có hồ sơ đang chờ duyệt để chạy AI Matching.</strong>
                                <c:if test="${param.skippedNonPending > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedNonPending}" /> hồ sơ đã được xử lý hoặc không có trạng thái hợp lệ.
                                </c:if>
                            </span>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'already-matched'}">
                        <div class="alert alert-info job-applications-alert" role="alert">
                            <i class="bi bi-check-circle-fill job-applications-alert-icon"></i>
                            <span>
                                <strong>Tất cả CV đang chờ duyệt đã được chấm điểm AI Matching.</strong>
                            </span>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'upgrade-required'}">
                        <div class="alert alert-warning job-applications-alert" role="alert">
                            <i class="bi bi-lock-fill job-applications-alert-icon"></i>
                            <span>
                                <strong>Không thể chạy AI Matching.</strong>
                                AI CV Matching yêu cầu Recruiter sử dụng một gói nâng cấp còn hiệu lực.
                            </span>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'configuration-error'}">
                        <div class="alert alert-warning job-applications-alert" role="alert">
                            <i class="bi bi-sliders job-applications-alert-icon"></i>
                            <span>
                                <strong>Không thể chạy AI Matching.</strong>
                                Tin tuyển dụng chưa có tiêu chí đánh giá. Vui lòng cập nhật yêu cầu tuyển dụng trước khi thử lại.
                            </span>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'error'}">
                        <div class="alert alert-danger job-applications-alert" role="alert">
                            <i class="bi bi-x-circle-fill job-applications-alert-icon"></i>
                            <span>
                                <strong>AI Matching thất bại.</strong>
                                Không thể hoàn tất AI CV Matching tại thời điểm này. Vui lòng thử lại sau.
                                <c:if test="${param.failed > 0}">
                                    Có <c:out value="${param.failed}" /> hồ sơ đang chờ duyệt xử lý thất bại.
                                </c:if>
                                <c:if test="${param.skippedNonPending > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedNonPending}" /> hồ sơ đã được xử lý hoặc không có trạng thái hợp lệ.
                                </c:if>
                                <c:if test="${param.skippedStatusChanged > 0}">
                                    Đã bỏ qua <c:out value="${param.skippedStatusChanged}" /> hồ sơ vì trạng thái thay đổi trong lúc xử lý.
                                </c:if>
                            </span>
                        </div>
                    </c:if>

                    <section class="job-applications-card">
                        <div class="job-applications-card-head">
                            <div class="job-applications-card-heading">
                                <h2>Hồ sơ đã ứng tuyển</h2>
                                <div class="job-applications-summary">
                                    <span class="job-applications-summary-badge">
                                        <c:out value="${applicationSummary.total}" /> hồ sơ
                                    </span>
                                    <span class="job-applications-summary-badge is-unread">
                                        <c:out value="${applicationSummary.unread}" /> chưa xem
                                    </span>
                                </div>
                            </div>
                            <div class="job-applications-card-tools">
                                <form method="get"
                                      id="applicationSearchForm"
                                      class="job-applications-filter-form"
                                      action="${pageContext.request.contextPath}/recruiter/job-applications">
                                    <input type="hidden" name="jobId" value="<c:out value='${job.jobId}' />">
                                    <div class="job-applications-search-control">
                                        <i class="bi bi-search job-applications-control-icon"></i>
                                        <input type="search"
                                               id="candidateSearchInput"
                                               name="keyword"
                                               class="job-applications-search-input"
                                               value="<c:out value='${keyword}' />"
                                               placeholder="Tìm kiếm ứng viên..."
                                               aria-label="Tìm kiếm ứng viên theo tên">
                                    </div>
                                    <label class="job-applications-select-control job-applications-view-filter-control">
                                        <i class="bi bi-eye job-applications-control-icon"></i>
                                        <select name="viewStatus"
                                                class="job-applications-control-select"
                                                aria-label="Lọc theo trạng thái xem"
                                                onchange="this.form.submit()">
                                            <option value="all" ${viewStatus == 'all' ? 'selected' : ''}>
                                                Tất cả trạng thái xem
                                            </option>
                                            <option value="read" ${viewStatus == 'read' ? 'selected' : ''}>
                                                Đã xem
                                            </option>
                                            <option value="unread" ${viewStatus == 'unread' ? 'selected' : ''}>
                                                Chưa xem
                                            </option>
                                        </select>
                                        <i class="bi bi-chevron-down job-applications-control-chevron"></i>
                                    </label>
                                    <label class="job-applications-sort-control">
                                        <i class="bi bi-sort-down job-applications-sort-icon"></i>
                                        <select id="jobApplicationScoreSort"
                                                name="scoreSort"
                                                class="job-applications-sort-select"
                                                aria-label="Sắp xếp danh sách CV ứng tuyển"
                                                onchange="this.form.submit()">
                                            <option value="newest"
                                                    ${scoreSort == 'newest' ? 'selected' : ''}>
                                                Mới ứng tuyển gần đây
                                            </option>
                                            <option value="desc"
                                                    ${scoreSort == 'desc' ? 'selected' : ''}>
                                                Điểm phù hợp cao đến thấp
                                            </option>
                                            <option value="asc"
                                                    ${scoreSort == 'asc' ? 'selected' : ''}>
                                                Điểm phù hợp thấp đến cao
                                            </option>
                                        </select>
                                        <i class="bi bi-chevron-down job-applications-sort-chevron"></i>
                                    </label>
                                </form>
                                <c:choose>
                                    <c:when test="${recruiterHasAiMatchingAccess}">
                                        <form method="post"
                                              class="job-applications-ai-form ai-matching-form"
                                              action="${pageContext.request.contextPath}/recruiter/run-ai-matching">
                                            <input type="hidden" name="jobId" value="<c:out value='${job.jobId}' />">
                                            <button type="submit"
                                                    class="job-applications-ai-action ai-matching-btn"
                                                    title="AI CV Matching cho các hồ sơ đang chờ duyệt"
                                                    aria-label="AI CV Matching cho các hồ sơ đang chờ duyệt">
                                                <i class="bi bi-stars"></i>
                                                <span>AI Matching</span>
                                            </button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <button type="button"
                                                class="job-applications-ai-action job-applications-ai-upgrade-trigger"
                                                data-bs-toggle="modal"
                                                data-bs-target="#aiMatchingUpgradeModal"
                                                aria-haspopup="dialog"
                                                aria-controls="aiMatchingUpgradeModal"
                                                aria-label="Mở thông báo nâng cấp gói để sử dụng AI Matching">
                                            <i class="bi bi-stars"></i>
                                            <span>AI Matching</span>
                                        </button>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${empty applications}">
                                <div class="job-applications-empty">
                                    <span class="job-applications-empty-icon">
                                        <i class="bi ${hasApplicationFilters ? 'bi-search' : 'bi-file-earmark-person'}"></i>
                                    </span>
                                    <strong>
                                        <c:choose>
                                            <c:when test="${hasApplicationFilters}">
                                                Không tìm thấy hồ sơ ứng tuyển phù hợp.
                                            </c:when>
                                            <c:otherwise>
                                                Tin tuyển dụng này chưa có CV ứng tuyển.
                                            </c:otherwise>
                                        </c:choose>
                                    </strong>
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
                                                    <td class="job-applications-score-cell">
                                                        <c:choose>
                                                            <c:when test="${application.score != null}">
                                                                <c:set var="applicationScoreValue" value="${application.score}" />
                                                                <c:if test="${applicationScoreValue < 0}">
                                                                    <c:set var="applicationScoreValue" value="0" />
                                                                </c:if>
                                                                <c:if test="${applicationScoreValue > 100}">
                                                                    <c:set var="applicationScoreValue" value="100" />
                                                                </c:if>
                                                                <fmt:formatNumber var="applicationScoreLabel"
                                                                                  value="${application.score}"
                                                                                  maxFractionDigits="1" />
                                                                <div class="job-applications-score-donut animated-score-donut"
                                                                     data-score="${applicationScoreValue}"
                                                                     data-score-label="${applicationScoreLabel}"
                                                                     aria-label="Điểm phù hợp ${applicationScoreLabel}">
                                                                    <svg class="job-applications-score-ring" viewBox="0 0 64 64" aria-hidden="true">
                                                                        <defs>
                                                                            <linearGradient id="jobApplicationsScoreGradient-${loop.index}" x1="0%" y1="0%" x2="100%" y2="100%">
                                                                                <stop offset="0%" stop-color="#22d3ee" />
                                                                                <stop offset="50%" stop-color="#3b82f6" />
                                                                                <stop offset="100%" stop-color="#5b5cf6" />
                                                                            </linearGradient>
                                                                        </defs>
                                                                        <circle class="job-applications-score-ring-bg"
                                                                                cx="32"
                                                                                cy="32"
                                                                                r="26"></circle>
                                                                        <circle class="job-applications-score-ring-progress"
                                                                                cx="32"
                                                                                cy="32"
                                                                                r="26"
                                                                                stroke="url(#jobApplicationsScoreGradient-${loop.index})"></circle>
                                                                    </svg>
                                                                    <span class="job-applications-score-text">
                                                                        ${applicationScoreLabel}
                                                                    </span>
                                                                </div>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="job-applications-score-empty">
                                                                    Chưa chấm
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
                                                            <c:if test="${application.status.value == 'pending'}">

       
    

    </c:if>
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
                                    <div class="modal fade"
     id="rejectModal"
     tabindex="-1">

    <div class="modal-dialog">

        <form method="post"
              action="${pageContext.request.contextPath}/recruiter/reject-application">

            <div class="modal-content">

                <div class="modal-header">
                    <h5 class="modal-title">
                        Từ chối hồ sơ
                    </h5>
                </div>

                <div class="modal-body">

                    <input type="hidden"
                           id="rejectCvId"
                           name="cvId">
<input type="hidden"
       name="jobId"
       value="${job.jobId}">
                    <label>Lý do từ chối</label>

                    <textarea
                        class="form-control"
                        name="reason"
                        rows="4"
                        required></textarea>

                </div>

                <div class="modal-footer">

                    <button type="button"
                            class="btn btn-secondary"
                            data-bs-dismiss="modal">
                        Hủy
                    </button>

                    <button type="submit"
                            class="btn btn-danger">
                        Từ chối
                    </button>

                </div>

            </div>

        </form>

    </div>

</div>
        </div>

        <c:if test="${not recruiterHasAiMatchingAccess}">
            <div class="modal fade pro-upgrade-modal"
                 id="aiMatchingUpgradeModal"
                 tabindex="-1"
                 aria-labelledby="aiMatchingUpgradeModalTitle"
                 aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered pro-upgrade-dialog">
                    <div class="modal-content pro-upgrade-content">
                        <div class="pro-upgrade-inner">
                            <div class="pro-upgrade-top">
                                <span class="pro-upgrade-icon" aria-hidden="true">
                                    <i class="bi bi-gem"></i>
                                </span>
                                <button type="button"
                                        class="btn-close pro-upgrade-close"
                                        data-bs-dismiss="modal"
                                        aria-label="Đóng"></button>
                            </div>
                            <h2 class="pro-upgrade-title" id="aiMatchingUpgradeModalTitle">
                                Nâng cấp gói
                            </h2>
                            <p class="pro-upgrade-description">
                                Gói FREE chưa hỗ trợ tính năng AI Matching. Vui lòng nâng cấp gói để tiếp tục.
                            </p>
                            <a href="${recruiterPackagesUrl}"
                               class="pro-upgrade-button">
                                <span>Nâng cấp gói</span>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <div class="job-applications-ai-overlay" id="aiMatchingOverlay" aria-hidden="true">
            <div class="job-applications-ai-loading-card" role="status" aria-live="polite">
                <div class="job-applications-ai-spinner" aria-hidden="true"></div>
                <h3>Đang phân tích CV bằng AI Matching...</h3>
                <p>Vui lòng chờ trong giây lát.</p>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            document.addEventListener("DOMContentLoaded", function () {
                const searchForm = document.getElementById("applicationSearchForm");
                const searchInput = document.getElementById("candidateSearchInput");
                let searchTimer;
                let isComposing = false;

                function submitRealtimeSearch() {
                    clearTimeout(searchTimer);
                    searchTimer = setTimeout(function () {
                        try {
                            sessionStorage.setItem("jobApplicationsSearchFocus", "true");
                        } catch (ignored) {
                        }
                        searchForm.submit();
                    }, 300);
                }

                if (searchForm && searchInput) {
                    try {
                        if (sessionStorage.getItem("jobApplicationsSearchFocus") === "true") {
                            sessionStorage.removeItem("jobApplicationsSearchFocus");
                            searchInput.focus();
                            searchInput.setSelectionRange(
                                    searchInput.value.length,
                                    searchInput.value.length);
                        }
                    } catch (ignored) {
                    }

                    searchInput.addEventListener("compositionstart", function () {
                        isComposing = true;
                        clearTimeout(searchTimer);
                    });
                    searchInput.addEventListener("compositionend", function () {
                        isComposing = false;
                        submitRealtimeSearch();
                    });
                    searchInput.addEventListener("input", function () {
                        if (!isComposing) {
                            submitRealtimeSearch();
                        }
                    });
                }

                const aiForm = document.querySelector(".ai-matching-form");
                const aiButton = document.querySelector(".ai-matching-btn");
                const aiOverlay = document.getElementById("aiMatchingOverlay");

                if (aiForm && aiButton && aiOverlay) {
                    aiForm.addEventListener("submit", function () {
                        if (aiButton.disabled) {
                            return;
                        }

                        aiButton.classList.add("is-loading");
                        aiButton.disabled = true;
                        aiButton.setAttribute("aria-busy", "true");
                        aiButton.style.minWidth = Math.max(aiButton.offsetWidth, 154) + "px";
                        aiButton.innerHTML = '<span class="job-applications-ai-button-spinner" aria-hidden="true"></span><span>Đang matching...</span>';
                        aiOverlay.classList.add("show");
                        aiOverlay.setAttribute("aria-hidden", "false");
                    });
                }

                document.querySelectorAll(".animated-score-donut").forEach(function (donut) {
                    const progressCircle = donut.querySelector(".job-applications-score-ring-progress");
                    const scoreText = donut.querySelector(".job-applications-score-text");

                    if (!progressCircle) {
                        return;
                    }

                    const rawScore = Number(donut.dataset.score);
                    const score = Math.max(0, Math.min(100, Number.isNaN(rawScore) ? 0 : rawScore));
                    const finalLabel = donut.dataset.scoreLabel
                            || Math.round(score);
                    const radius = progressCircle.r.baseVal.value;
                    const circumference = 2 * Math.PI * radius;
                    const targetOffset = circumference - (score / 100) * circumference;

                    progressCircle.style.strokeDasharray = circumference;
                    progressCircle.style.strokeDashoffset = circumference;
                    donut.classList.add("score-animate-in");

                    if (scoreText) {
                        scoreText.textContent = "0";
                    }

                    requestAnimationFrame(function () {
                        requestAnimationFrame(function () {
                            progressCircle.style.strokeDashoffset = targetOffset;
                        });
                    });

                    if (scoreText) {
                        const duration = 900;
                        const start = performance.now();

                        function updateScore(now) {
                            const progress = Math.min((now - start) / duration, 1);
                            const value = Math.round(score * progress);
                            scoreText.textContent = value;

                            if (progress < 1) {
                                requestAnimationFrame(updateScore);
                            } else {
                                scoreText.textContent = finalLabel;
                            }
                        }

                        requestAnimationFrame(updateScore);
                    }
                });
            });
        </script>
        
    </body>
</html>
