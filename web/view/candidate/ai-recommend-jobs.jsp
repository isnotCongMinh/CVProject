<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Gợi ý công việc từ CV</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <style>
            body {
                background: #f6f8fb;
                color: #0f172a;
            }

            .recommend-page {
                padding-top: 36px;
                padding-bottom: 70px;
            }

            .page-title {
                font-size: 34px;
                font-weight: 800;
                color: #0f172a;
                margin-bottom: 6px;
            }

            .page-subtitle {
                color: #64748b;
                font-size: 16px;
                margin-bottom: 26px;
            }

            .ai-summary-card {
                border: none;
                border-radius: 18px;
                background: linear-gradient(135deg, #eff6ff, #f5f3ff);
                box-shadow: 0 8px 22px rgba(15, 23, 42, 0.07);
                margin-bottom: 24px;
            }

            .ai-summary-icon {
                width: 54px;
                height: 54px;
                border-radius: 16px;
                background: linear-gradient(135deg, #2563eb, #7c3aed);
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 26px;
                flex-shrink: 0;
            }

            .usage-box {
                background: white;
                border-radius: 14px;
                padding: 14px 18px;
                border: 1px solid #e2e8f0;
                height: 100%;
            }

            .usage-label {
                font-size: 13px;
                color: #64748b;
                margin-bottom: 4px;
            }

            .usage-value {
                font-size: 18px;
                font-weight: 700;
                color: #0f172a;
            }

            .job-card {
                border: none;
                border-radius: 20px;
                box-shadow: 0 8px 24px rgba(15, 23, 42, 0.07);
                transition: all 0.22s ease;
                overflow: hidden;
            }

            .job-card:hover {
                transform: translateY(-3px);
                box-shadow: 0 14px 34px rgba(15, 23, 42, 0.11);
            }

            .rank-badge {
                width: 42px;
                height: 42px;
                border-radius: 14px;
                background: #eff6ff;
                color: #2563eb;
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 800;
                font-size: 18px;
                flex-shrink: 0;
            }

            .job-title {
                font-size: 21px;
                font-weight: 800;
                color: #0f172a;
                margin-bottom: 8px;
            }

            .company-name {
                font-weight: 700;
                color: #2563eb;
                margin-bottom: 10px;
            }

            .job-info {
                color: #64748b;
                margin-bottom: 6px;
                font-size: 15px;
            }

            .job-info i {
                width: 22px;
                color: #64748b;
            }

            .match-box {
                min-width: 180px;
                text-align: center;
                background: transparent;
                border: none;
                padding: 0;
                display: flex;
                justify-content: center;
            }

            .score-octagon {
                --score: 0;
                --score-color: #72bf44;
                --track-color: #dfe3e6;

                width: 168px;
                height: 118px;
                position: relative;

                clip-path: polygon(
                    30% 0%,
                    70% 0%,
                    100% 30%,
                    100% 70%,
                    70% 100%,
                    30% 100%,
                    0% 70%,
                    0% 30%
                    );

                background:
                    conic-gradient(
                    from -90deg,
                    var(--score-color) calc(var(--score) * 1%),
                    var(--track-color) 0
                    );

                display: flex;
                align-items: center;
                justify-content: center;

                filter: drop-shadow(0 4px 5px rgba(15, 23, 42, 0.14));
            }

            .score-octagon::before {
                content: "";
                position: absolute;
                inset: 9px;

                background: white;

                clip-path: polygon(
                    30% 0%,
                    70% 0%,
                    100% 30%,
                    100% 70%,
                    70% 100%,
                    30% 100%,
                    0% 70%,
                    0% 30%
                    );
            }

            .score-octagon::after {
                content: "";
                position: absolute;
                inset: 15px;

                border: 3px solid #edf0f2;

                clip-path: polygon(
                    30% 0%,
                    70% 0%,
                    100% 30%,
                    100% 70%,
                    70% 100%,
                    30% 100%,
                    0% 70%,
                    0% 30%
                    );
            }

            .score-content {
                position: relative;
                z-index: 2;
                text-align: center;
            }

            .score-percent {
                font-size: 27px;
                font-weight: 900;
                color: #72bf44;
                line-height: 1;
                white-space: nowrap;
            }

            .score-label {
                margin-top: 5px;
                font-size: 12px;
                font-weight: 700;
                color: #7dbd45;
            }

            .skill-progress {
                height: 10px;
                border-radius: 999px;
                background: #e2e8f0;
                overflow: hidden;
            }

            .skill-progress-bar {
                width: calc(var(--progress-score, 0) * 1%);
                height: 100%;
                border-radius: 999px;
                background: linear-gradient(135deg, #2563eb, #7c3aed);
            }

            .ai-matching-criteria-grid strong {
                font-size: 18px;
                white-space: nowrap;
            }

            .btn-view-job {
                border-radius: 12px;
                padding: 10px 18px;
                font-weight: 700;
            }

            .btn-back-cv {
                border-radius: 12px;
                padding: 10px 18px;
                font-weight: 700;
                background: #eef4ff;
                color: #0d6efd;
                border: 1px solid #cfe0ff;
                text-decoration: none;
            }

            .btn-back-cv:hover {
                background: #0d6efd;
                color: white;
            }

            .empty-state {
                border: none;
                border-radius: 20px;
                background: white;
                box-shadow: 0 8px 24px rgba(15, 23, 42, 0.07);
                padding: 44px;
                text-align: center;
            }

            .empty-state i {
                font-size: 48px;
                color: #94a3b8;
                margin-bottom: 14px;
            }

            .alert {
                border-radius: 16px;
            }

            /*
                Force active navbar về "CV của tôi"
                Vì trang này thuộc luồng CV, không phải luồng Việc làm.
            */
            header a[href$="/cv"],
            nav a[href$="/cv"],
            .navbar a[href$="/cv"] {
                background: #eef4ff !important;
                color: #0d6efd !important;
                font-weight: 700 !important;
                border-radius: 10px;
            }

            @media (max-width: 768px) {
                .page-title {
                    font-size: 28px;
                }

                .job-main-row {
                    flex-direction: column;
                    gap: 18px;
                }

                .match-box {
                    width: 100%;
                }
            }

            .skill-section {
                background: #f8fafc;
                border-radius: 16px;
                padding: 16px;
                border: 1px solid #e2e8f0;
            }

            .skill-title {
                font-size: 14px;
                font-weight: 800;
                margin-bottom: 8px;
                display: flex;
                align-items: center;
                gap: 7px;
            }

            .skill-badge-list {
                display: flex;
                flex-wrap: wrap;
                gap: 8px;
            }

            .skill-badge {
                display: inline-flex;
                align-items: center;
                padding: 7px 12px;
                border-radius: 999px;
                font-size: 13px;
                font-weight: 700;
            }

            .skill-badge.matched {
                background: #ecfdf5;
                color: #15803d;
                border: 1px solid #bbf7d0;
            }

            .skill-badge.missing {
                background: #fff1f2;
                color: #be123c;
                border: 1px solid #fecdd3;
            }

            .skill-badge.perfect {
                background: #eff6ff;
                color: #2563eb;
                border: 1px solid #bfdbfe;
            }
        </style>
    </head>

    <body>

        <c:set var="activeMenu" value="cv" scope="request"/>
        <jsp:include page="/view/public/header.jsp"/>

        <div class="container recommend-page">

            <div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mb-3">
                <div>
                    <h1 class="page-title">
                        <i class="bi bi-stars text-primary"></i>
                        Gợi ý công việc từ CV
                    </h1>
                    <p class="page-subtitle">
                        Hệ thống phân tích kỹ năng trong CV của bạn và gợi ý các công việc phù hợp nhất.
                    </p>
                </div>

                <a href="${pageContext.request.contextPath}/cv" class="btn-back-cv">
                    <i class="bi bi-arrow-left"></i>
                    Quay lại CV của tôi
                </a>
            </div>

            <div class="card ai-summary-card">
                <div class="card-body p-4">
                    <div class="d-flex align-items-center gap-3 mb-4">
                        <div class="ai-summary-icon">
                            <i class="bi bi-cpu"></i>
                        </div>

                        <div>
                            <h5 class="fw-bold mb-1">
                                Phân tích CV để tìm việc phù hợp
                            </h5>
                            <div class="text-muted">
                                Điểm phù hợp dùng cùng tiêu chí và công thức với AI Matching CV của nhà tuyển dụng.
                            </div>
                        </div>
                    </div>

                    <div class="row g-3">
                        <div class="col-md-4">
                            <div class="usage-box">
                                <div class="usage-label">Gói hiện tại</div>
                                <div class="usage-value">
                                    ${empty packageName ? 'FREE' : packageName}
                                </div>
                            </div>
                        </div>

                        <div class="col-md-4">
                            <div class="usage-box">
                                <div class="usage-label">Lượt dùng hôm nay</div>
                                <div class="usage-value">
                                    <c:choose>
                                        <c:when test="${isUnlimited}">
                                            Không giới hạn
                                        </c:when>
                                        <c:otherwise>
                                            ${usedToday} / ${dailyLimit}
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>

                        <div class="col-md-4">
                            <div class="usage-box">
                                <div class="usage-label">Số việc làm hiển thị</div>
                                <div class="usage-value">
                                    <c:choose>
                                        <c:when test="${isUnlimited}">
                                            Tất cả phù hợp
                                        </c:when>
                                        <c:otherwise>
                                            Top ${recommendLimit}
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger shadow-sm">
                    <i class="bi bi-exclamation-triangle-fill me-2"></i>
                    ${error}
                </div>

                <div class="d-flex gap-2 flex-wrap">
                    <a href="${pageContext.request.contextPath}/packages"
                       class="btn btn-primary btn-view-job">
                        <i class="bi bi-lightning-charge-fill"></i>
                        Nâng cấp gói
                    </a>

                    <a href="${pageContext.request.contextPath}/cv"
                       class="btn btn-outline-secondary btn-view-job">
                        Quay lại CV của tôi
                    </a>
                </div>
            </c:if>

            <c:if test="${not empty results}">
                <div class="d-flex align-items-center justify-content-between flex-wrap gap-2 mb-3 mt-4">
                    <h5 class="fw-bold mb-0">
                        Top việc làm phù hợp nhất với CV của bạn
                    </h5>

                    <span class="badge rounded-pill text-bg-primary px-3 py-2">
                        ${fn:length(results)} kết quả
                    </span>
                </div>
            </c:if>

            <c:if test="${empty results and empty error}">
                <div class="empty-state">
                    <i class="bi bi-search"></i>
                    <h5 class="fw-bold">Chưa tìm thấy công việc phù hợp</h5>
                    <p class="text-muted mb-0">
                        CV của bạn có thể chưa được thêm kỹ năng, hoặc hiện chưa có công việc nào có kỹ năng tương ứng.
                    </p>
                </div>
            </c:if>

            <c:forEach var="item" items="${results}" varStatus="loop">

                <div class="card job-card mb-3">
                    <div class="card-body p-4">

                        <div class="d-flex justify-content-between align-items-start job-main-row">

                            <div class="d-flex gap-3">
                                <div class="rank-badge">
                                    ${loop.index + 1}
                                </div>

                                <div>
                                    <div class="job-title">
                                        ${item.title}
                                    </div>

                                    <div class="company-name">
                                        <i class="bi bi-building"></i>
                                        ${item.companyName}
                                    </div>

                                    <div class="job-info">
                                        <i class="bi bi-geo-alt"></i>
                                        ${item.location}
                                    </div>

                                    <div class="job-info">
                                        <i class="bi bi-cash-stack"></i>
                                        ${item.salary}
                                    </div>

                                    <div class="job-info">
                                        <i class="bi bi-briefcase"></i>
                                        ${item.experience}
                                    </div>
                                </div>
                            </div>

                            <div class="match-box">
                                <div class="score-octagon" style="--score:${item.matchScore};">
                                    <div class="score-content">
                                        <div class="score-percent">
                                            <fmt:formatNumber value="${item.matchScore}" maxFractionDigits="1"/> / 100
                                        </div>
                                        <div class="score-label">
                                            ${item.matchLevel}
                                        </div>
                                    </div>
                                </div>
                            </div>

                        </div>

                        <hr class="my-4">

                        <div class="mb-3">
                            <div class="d-flex justify-content-between mb-2">
                                <strong>
                                    Mức độ phù hợp tổng thể
                                </strong>

                                <span class="text-muted">
                                    ${item.matchLevel}
                                </span>
                            </div>

                            <div class="skill-progress">
                                <div class="skill-progress-bar"
                                     style="--progress-score: ${item.matchScore};">
                                </div>
                            </div>
                        </div>

                        <div class="skill-section mt-3">

                            <div class="mb-3">
                                <div class="skill-title text-success">
                                    <i class="bi bi-check-circle-fill"></i>
                                    Kỹ năng phù hợp
                                </div>

                                <div class="skill-badge-list" style="white-space: pre-line;">
                                    <c:choose>
                                        <c:when test="${not empty item.matchResult.matchedSkills}">
                                            <span class="skill-badge matched">${item.matchResult.matchedSkills}</span>
                                        </c:when>
                                        <c:otherwise>
                                        <span class="text-muted">
                                            Chưa có kỹ năng nào khớp.
                                        </span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <div>
                                <div class="skill-title text-danger">
                                    <i class="bi bi-exclamation-circle-fill"></i>
                                    Kỹ năng còn thiếu
                                </div>

                                <div class="skill-badge-list" style="white-space: pre-line;">
                                    <c:choose>
                                        <c:when test="${not empty item.matchResult.missingSkills}">
                                            <span class="skill-badge missing">${item.matchResult.missingSkills}</span>
                                        </c:when>
                                        <c:otherwise>
                                        <span class="skill-badge perfect">
                                            Đã đáp ứng đủ kỹ năng yêu cầu
                                        </span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                        </div>

                        <div class="d-flex gap-2 flex-wrap">
                            <a href="${pageContext.request.contextPath}/job-detail?id=${item.jobId}"
                               class="btn btn-outline-primary btn-view-job">
                                <i class="bi bi-eye"></i>
                                Xem chi tiết công việc
                            </a>

                            <button type="button"
            class="btn btn-primary btn-view-job"
            data-bs-toggle="modal"
            data-bs-target="#aiAnalysisModal-${item.jobId}">
        <i class="bi bi-stars"></i>
        Xem phân tích AI
    </button>
                        </div>

                    </div>
                                </div>

                <div class="modal fade"
                     id="aiAnalysisModal-${item.jobId}"
                     tabindex="-1"
                     aria-labelledby="aiAnalysisModalLabel-${item.jobId}"
                     aria-hidden="true">

                    <div class="modal-dialog modal-xl modal-dialog-centered modal-dialog-scrollable">
                        <div class="modal-content">

                            <div class="modal-header">
                                <div>
                                    <h4 class="modal-title fw-bold"
                                        id="aiAnalysisModalLabel-${item.jobId}">
                                        Phân tích mức độ phù hợp
                                    </h4>

                                    <div class="text-muted">
                                        ${item.level} - ${item.companyName}
                                    </div>
                                </div>

                                <button type="button"
                                        class="btn-close"
                                        data-bs-dismiss="modal"
                                        aria-label="Đóng">
                                </button>
                            </div>

                            <div class="modal-body">

                                <div class="row g-3 mb-4 ai-matching-criteria-grid">
                                    <c:if test="${not empty item.matchResult and item.matchResult.technicalVisible}">
                                        <div class="col-md">
                                            <div class="border rounded-3 p-3 h-100">
                                                <div class="text-muted mb-1">Kỹ năng</div>
                                                <strong>
                                                    <fmt:formatNumber value="${item.matchResult.skillScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                                    /
                                                    <fmt:formatNumber value="${item.matchResult.technicalWeight}" minFractionDigits="2" maxFractionDigits="2"/>
                                                </strong>
                                                <div class="small text-muted">
                                                    ${item.matchResult.technicalActive ? (item.matchResult.technicalImportant ? 'Quan trọng' : 'Đang áp dụng') : 'Không áp dụng'}
                                                </div>
                                            </div>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty item.matchResult and item.matchResult.experienceVisible}">
                                        <div class="col-md">
                                            <div class="border rounded-3 p-3 h-100">
                                                <div class="text-muted mb-1">Kinh nghiệm</div>
                                                <strong>
                                                    <fmt:formatNumber value="${item.matchResult.experienceScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                                    /
                                                    <fmt:formatNumber value="${item.matchResult.experienceWeight}" minFractionDigits="2" maxFractionDigits="2"/>
                                                </strong>
                                                <div class="small text-muted">
                                                    ${item.matchResult.experienceActive ? (item.matchResult.experienceImportant ? 'Quan trọng' : 'Đang áp dụng') : 'Không áp dụng'}
                                                </div>
                                            </div>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty item.matchResult and item.matchResult.projectVisible}">
                                        <div class="col-md">
                                            <div class="border rounded-3 p-3 h-100">
                                                <div class="text-muted mb-1">Dự án</div>
                                                <strong>
                                                    <fmt:formatNumber value="${item.matchResult.projectScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                                    /
                                                    <fmt:formatNumber value="${item.matchResult.projectWeight}" minFractionDigits="2" maxFractionDigits="2"/>
                                                </strong>
                                                <div class="small text-muted">
                                                    ${item.matchResult.projectActive ? (item.matchResult.projectImportant ? 'Quan trọng' : 'Đang áp dụng') : 'Không áp dụng'}
                                                </div>
                                            </div>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty item.matchResult and item.matchResult.educationVisible}">
                                        <div class="col-md">
                                            <div class="border rounded-3 p-3 h-100">
                                                <div class="text-muted mb-1">Học vấn</div>
                                                <strong>
                                                    <fmt:formatNumber value="${item.matchResult.educationScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                                    /
                                                    <fmt:formatNumber value="${item.matchResult.educationWeight}" minFractionDigits="2" maxFractionDigits="2"/>
                                                </strong>
                                                <div class="small text-muted">
                                                    ${item.matchResult.educationActive ? (item.matchResult.educationImportant ? 'Quan trọng' : 'Đang áp dụng') : 'Không áp dụng'}
                                                </div>
                                            </div>
                                        </div>
                                    </c:if>

                                    <c:if test="${not empty item.matchResult and item.matchResult.languageVisible}">
                                        <div class="col-md">
                                            <div class="border rounded-3 p-3 h-100">
                                                <div class="text-muted mb-1">Ngoại ngữ</div>
                                                <strong>
                                                    <fmt:formatNumber value="${item.matchResult.languageScore}" minFractionDigits="2" maxFractionDigits="2"/>
                                                    /
                                                    <fmt:formatNumber value="${item.matchResult.languageWeight}" minFractionDigits="2" maxFractionDigits="2"/>
                                                </strong>
                                                <div class="small text-muted">
                                                    ${item.matchResult.languageActive ? (item.matchResult.languageImportant ? 'Quan trọng' : 'Đang áp dụng') : 'Không áp dụng'}
                                                </div>
                                            </div>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="border rounded-3 p-3 mb-3">
                                    <h5 class="fw-bold">Kỹ năng liên quan</h5>

                                    <ul class="mb-0">
                                        <c:forEach var="content"
                                                   items="${item.matchResult.relatedSkills}">
                                            <li class="mb-2">
                                                ${content.requiredSkill}: ${content.relationLevel}
                                                <c:if test="${not empty content.directRelatedSkills}">
                                                    — ${content.directRelatedSkills}
                                                </c:if>
                                            </li>
                                        </c:forEach>
                                    </ul>

                                    <c:if test="${empty item.matchResult.relatedSkills}">
                                        <div class="text-muted">
                                            Chưa tìm thấy kỹ năng liên quan.
                                        </div>
                                    </c:if>
                                </div>

                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <div class="border rounded-3 p-3 h-100">
                                            <h5 class="fw-bold">Điểm mạnh</h5>
                                            <div style="white-space: pre-line;">${item.matchResult.strengths}</div>
                                        </div>
                                    </div>

                                    <div class="col-md-6">
                                        <div class="border rounded-3 p-3 h-100">
                                            <h5 class="fw-bold">Điểm cần cải thiện</h5>
                                            <div style="white-space: pre-line;">${item.matchResult.weaknesses}</div>
                                        </div>
                                    </div>
                                </div>

                                <div class="border rounded-3 p-3">
                                    <h5 class="fw-bold">Nhận xét</h5>

                                    <p class="mb-0">
                                        ${item.matchResult.aiSummary}
                                    </p>
                                </div>

                            </div>

                            <div class="modal-footer">
                                <a href="${pageContext.request.contextPath}/job-detail?id=${item.jobId}"
                                   class="btn btn-outline-primary">
                                    <i class="bi bi-eye"></i>
                                    Xem chi tiết công việc
                                </a>

                                <button type="button"
                                        class="btn btn-secondary"
                                        data-bs-dismiss="modal">
                                    Đóng
                                </button>
                            </div>

                        </div>
                    </div>
                </div>

            </c:forEach>

        </div>

        <jsp:include page="/view/public/notify.jsp"/>

    </body>
</html>
