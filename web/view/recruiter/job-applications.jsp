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
                            <span>Quay lại</span>
                        </a>
                    </header>

                    <c:if test="${param.matchingStatus == 'success'}">
                        <div class="alert alert-success job-applications-alert" role="alert">
                            Đã phân tích <c:out value="${param.matched}" /> CV tạo trên hệ thống.
                            <c:if test="${param.skipped > 0}">
                                Đã bỏ qua <c:out value="${param.skipped}" /> CV đính kèm.
                            </c:if>
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'partial'}">
                        <div class="alert alert-warning job-applications-alert" role="alert">
                            Đã phân tích <c:out value="${param.matched}" /> CV,
                            bỏ qua <c:out value="${param.skipped}" /> CV đính kèm và có
                            <c:out value="${param.failed}" /> CV xử lý không thành công.
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'pro-required'}">
                        <div class="alert alert-warning job-applications-alert" role="alert">
                            Tính năng AI CV Matching chỉ dành cho tài khoản Recruiter Pro còn hiệu lực.
                        </div>
                    </c:if>
                    <c:if test="${param.matchingStatus == 'error'}">
                        <div class="alert alert-danger job-applications-alert" role="alert">
                            Không thể chạy AI CV Matching lúc này. Vui lòng thử lại sau.
                        </div>
                    </c:if>

                    <section class="job-applications-card">
                        <div class="job-applications-card-head">
                            <div>
                                <h2>Hồ sơ đã ứng tuyển</h2>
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
                                <label class="job-applications-sort-control">
                                    <i class="bi bi-sort-down job-applications-sort-icon"></i>
                                    <select id="jobApplicationScoreSort"
                                            class="job-applications-sort-select"
                                            aria-label="Sắp xếp danh sách CV ứng tuyển">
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
                                <c:choose>
                                    <c:when test="${recruiterHasPro}">
                                        <form method="post"
                                              class="job-applications-ai-form"
                                              action="${pageContext.request.contextPath}/recruiter/run-ai-matching">
                                            <input type="hidden" name="jobId" value="<c:out value='${job.jobId}' />">
                                            <button type="submit"
                                                    class="job-applications-ai-action"
                                                    title="AI CV Matching cho toàn bộ hồ sơ ứng tuyển"
                                                    aria-label="AI CV Matching cho toàn bộ hồ sơ ứng tuyển">
                                                <i class="bi bi-stars"></i>
                                                <span>AI Matching</span>
                                            </button>
                                        </form>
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
                                                            <c:when test="${application.score != null}">
                                                                <c:choose>
                                                                    <c:when test="${application.score < 50}">
                                                                        <c:set var="applicationScoreClass" value="match-score-low" />
                                                                    </c:when>
                                                                    <c:when test="${application.score <= 75}">
                                                                        <c:set var="applicationScoreClass" value="match-score-medium" />
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        <c:set var="applicationScoreClass" value="match-score-high" />
                                                                    </c:otherwise>
                                                                </c:choose>
                                                                <span class="job-applications-score ${applicationScoreClass}">
                                                                    <fmt:formatNumber value="${application.score}" maxFractionDigits="1" />%
                                                                </span>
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

       <form action="${pageContext.request.contextPath}/recruiter/approve-application"
      method="post"
      style="display:inline;">

    <input type="hidden"
           name="cvId"
           value="${application.cvId}">

    <input type="hidden"
           name="jobId"
           value="${job.jobId}">

    <button type="submit"
            class="btn btn-success btn-sm">

        <i class="bi bi-check-lg"></i>

    </button>

</form>

        <!-- Reject -->

        <!-- Reject -->
<button type="button"
        class="btn btn-danger btn-sm"
        data-bs-toggle="modal"
        data-bs-target="#rejectModal"
        data-cvid="${application.cvId}">
    <i class="bi bi-x-lg"></i>
</button>
    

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

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script>
const scoreSortSelect = document.getElementById('jobApplicationScoreSort');
if (scoreSortSelect) {
    scoreSortSelect.addEventListener('change', function () {
        const url = new URL(window.location.href);
        url.searchParams.set('scoreSort', this.value);
        window.location.assign(url.toString());
    });
}

document
    .getElementById('rejectModal')
    .addEventListener('show.bs.modal', function (event) {

        const button = event.relatedTarget;

        const cvId =
                button.getAttribute('data-cvid');

        document.getElementById(
                'rejectCvId'
        ).value = cvId;
    });
</script>
    </body>
</html>
