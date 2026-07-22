<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Dashboard recruiter</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
              rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css"
              rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/user-content.css" rel="stylesheet">

        <style>
            body {
                background: #f8fafc;
                overflow-x: hidden;
            }

            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            .dashboard-shell {
                max-width: 1440px;
            }

            .dashboard-title {
                color: #0f172a;
                font-size: 28px;
                font-weight: 800;
                letter-spacing: 0;
                line-height: 1.2;
            }

            .dashboard-subtitle {
                color: #64748b;
                font-size: 14px;
                margin: 0;
            }

            .metric-grid {
                display: grid;
                gap: 16px;
                grid-template-columns: repeat(4, minmax(0, 1fr));
            }

            .metric-card,
            .dashboard-panel {
                background: #ffffff;
                border: 1px solid #e2e8f0;
                border-radius: 8px;
                box-shadow: 0 12px 28px rgba(15, 23, 42, 0.04);
            }

            .metric-card {
                min-height: 132px;
                padding: 18px;
            }

            .metric-head {
                align-items: center;
                display: flex;
                gap: 10px;
                justify-content: space-between;
            }

            .metric-label {
                color: #64748b;
                font-size: 13px;
                font-weight: 700;
                letter-spacing: 0;
                margin: 0;
            }

            .metric-icon {
                align-items: center;
                background: #eff6ff;
                border: 1px solid #dbeafe;
                border-radius: 8px;
                color: #2563eb;
                display: inline-flex;
                height: 36px;
                justify-content: center;
                width: 36px;
            }

            .metric-value {
                color: #0f172a;
                font-size: 32px;
                font-weight: 800;
                line-height: 1;
                margin: 18px 0 8px;
            }

            .metric-note {
                color: #64748b;
                font-size: 12px;
                margin: 0;
            }

            .dashboard-panel {
                padding: 20px;
            }

            .panel-title {
                color: #0f172a;
                font-size: 16px;
                font-weight: 800;
                margin: 0;
            }

            .panel-note {
                color: #64748b;
                font-size: 13px;
                margin: 4px 0 0;
            }

            .progress-track {
                background: #e2e8f0;
                border-radius: 999px;
                height: 10px;
                overflow: hidden;
            }

            .progress-fill {
                background: #2563eb;
                border-radius: inherit;
                height: 100%;
                min-width: 4px;
            }

            .job-row,
            .application-row {
                border-top: 1px solid #eef2f7;
                display: grid;
                gap: 14px;
                padding: 14px 0;
            }

            .job-row {
                align-items: center;
                grid-template-columns: minmax(0, 1fr) auto auto;
            }

            .application-row {
                grid-template-columns: minmax(0, 1fr) auto;
            }

            .performance-table {
                margin: 0;
                min-width: 780px;
            }

            .performance-table th {
                border-bottom-color: #e2e8f0;
                color: #64748b;
                font-size: 12px;
                font-weight: 700;
                padding: 12px 14px;
                white-space: nowrap;
            }

            .performance-table td {
                border-bottom-color: #eef2f7;
                color: #334155;
                font-size: 13px;
                padding: 14px;
                vertical-align: middle;
            }

            .conversion-value {
                color: #2563eb;
                font-weight: 800;
            }

            .row-title {
                color: #0f172a;
                font-size: 14px;
                font-weight: 700;
                margin: 0;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }

            .row-subtitle {
                color: #64748b;
                font-size: 12px;
                margin: 3px 0 0;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }

            .status-badge {
                border-radius: 999px;
                display: inline-flex;
                font-size: 12px;
                font-weight: 700;
                padding: 5px 10px;
            }

            .status-approve {
                background: #dcfce7;
                color: #166534;
            }

            .status-pending {
                background: #fef3c7;
                color: #92400e;
            }

            .status-reject {
                background: #fee2e2;
                color: #991b1b;
            }

            .status-muted {
                background: #f1f5f9;
                color: #475569;
            }

            .trend-bars {
                align-items: end;
                display: grid;
                gap: 10px;
                grid-template-columns: repeat(7, minmax(0, 1fr));
                min-height: 220px;
                padding-top: 18px;
            }

            .trend-item {
                align-items: center;
                display: flex;
                flex-direction: column;
                gap: 8px;
                justify-content: end;
                min-width: 0;
            }

            .trend-bar {
                background: #2563eb;
                border-radius: 8px 8px 2px 2px;
                min-height: 8px;
                width: 100%;
            }

            .trend-value {
                color: #0f172a;
                font-size: 12px;
                font-weight: 800;
            }

            .trend-label {
                color: #64748b;
                font-size: 11px;
                max-width: 100%;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }

            .empty-state {
                align-items: center;
                color: #64748b;
                display: flex;
                font-size: 14px;
                justify-content: center;
                min-height: 130px;
                text-align: center;
            }

            @media (max-width: 1200px) {
                .metric-grid {
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                }
            }

            @media (max-width: 768px) {
                .page-content {
                    padding: 20px;
                }

                .metric-grid,
                .job-row,
                .application-row {
                    grid-template-columns: 1fr;
                }
            }
        </style>
    </head>

    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <div class="main-content">
                <main class="page-content">
                    <div class="dashboard-shell mx-auto">
                        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
                            <div>
                                <h1 class="dashboard-title mb-1">Dashboard tuyển dụng</h1>
                                <p class="dashboard-subtitle">Tổng quan hiệu quả tin tuyển dụng và CV ứng tuyển.</p>
                            </div>

                            <c:if test="${not companyLocked}">
                                <a href="${pageContext.request.contextPath}/recruiter/createjob"
                                   class="btn btn-primary d-inline-flex align-items-center gap-2">
                                    <i class="bi bi-plus-lg"></i>
                                    Tạo tin mới
                                </a>
                            </c:if>
                        </div>

                        <c:if test="${not empty dashboardError}">
                            <div class="alert alert-danger" role="alert">
                                ${dashboardError}
                            </div>
                        </c:if>

                        <section class="metric-grid mb-4">
                            <article class="metric-card">
                                <div class="metric-head">
                                    <p class="metric-label">Tổng tin</p>
                                    <span class="metric-icon"><i class="bi bi-briefcase"></i></span>
                                </div>
                                <div class="metric-value">${totalJobs}</div>
                                <p class="metric-note">${activeJobs} đang hoạt động, ${pendingJobs} chờ duyệt</p>
                            </article>

                            
                                <article class="metric-card">
                                    <div class="metric-head">
                                        <p class="metric-label">Tổng CV</p>

                                        <span class="metric-icon">
                                            <i class="bi bi-file-earmark-person"></i>
                                        </span>
                                    </div>

                                    <div class="metric-value">${totalApplications}</div>

                                    <p class="metric-note">
                                        ${unreadApplications} CV mới/chưa đọc
                                    </p>
                                </article>
                            

                            <article class="metric-card">
                                <div class="metric-head">
                                    <p class="metric-label">Đã xử lý</p>
                                    <span class="metric-icon"><i class="bi bi-check2-circle"></i></span>
                                </div>
                                <div class="metric-value">${handleRate}%</div>
                                <p class="metric-note">${approvedApplications} duyệt, ${rejectedApplications} từ chối</p>
                            </article>

                            <article class="metric-card">
                                <div class="metric-head">
                                    <p class="metric-label">Điểm match TB</p>
                                    <span class="metric-icon"><i class="bi bi-stars"></i></span>
                                </div>
                                <div class="metric-value">${averageScore}%</div>
                                <p class="metric-note">${pendingApplications} CV đang chờ quyết định</p>
                            </article>
                        </section>

                        <section class="dashboard-panel mb-4">
                            <div class="d-flex flex-wrap align-items-start justify-content-between gap-3 mb-3">
                                <div>
                                    <h2 class="panel-title">Hiệu quả theo vị trí tuyển dụng</h2>
                                    <p class="panel-note">Tỷ lệ chuyển đổi = số người bấm ứng tuyển / lượt xem chi tiết.</p>
                                </div>
                            </div>

                            <c:choose>
                                <c:when test="${empty jobPerformance}">
                                    <div class="empty-state">Chưa có tin tuyển dụng để thống kê.</div>
                                </c:when>
                                <c:otherwise>
                                    <div class="table-responsive">
                                        <table class="table performance-table">
                                            <thead>
                                                <tr>
                                                    <th>Vị trí tuyển dụng</th>
                                                    <th>Trạng thái</th>
                                                    <th class="text-end">Lượt hiển thị</th>
                                                    <th class="text-end">Lượt xem</th>
                                                    <th class="text-end">Người bấm ứng tuyển</th>
                                                    <th class="text-end">Chuyển đổi</th>
                                                </tr>
                                            </thead>
                                            <tbody>
                                                <c:forEach items="${jobPerformance}" var="job">
                                                    <tr>
                                                        <td>
                                                            <a class="row-title text-decoration-none"
                                                               href="${pageContext.request.contextPath}/recruiter/detail-job?id=${job.jobId}">
                                                                <c:out value="${job.title}"/>
                                                            </a>
                                                        </td>
                                                        <td>
                                                            <span class="status-badge ${job.status eq 'approve' ? 'status-approve' : job.status eq 'pending' ? 'status-pending' : job.status eq 'reject' ? 'status-reject' : 'status-muted'}">
                                                                <c:out value="${job.status}"/>
                                                            </span>
                                                        </td>
                                                        <td class="text-end"><fmt:formatNumber value="${job.impressionCount}"/></td>
                                                        <td class="text-end"><fmt:formatNumber value="${job.viewCount}"/></td>
                                                        <td class="text-end"><fmt:formatNumber value="${job.applyClickCount}"/></td>
                                                        <td class="text-end conversion-value">
                                                            <fmt:formatNumber value="${job.conversionRate}" maxFractionDigits="1"/>%
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </section>
                        
                            <div class="row g-4 mb-4">
                                <div class="col-xl-8">
                                    <section class="dashboard-panel h-100">
                                        <div class="d-flex justify-content-between gap-3 mb-3">
                                            <div>
                                                <h2 class="panel-title">CV ứng tuyển 7 ngày gần nhất</h2>
                                                <p class="panel-note">Theo ngày nộp hồ sơ.</p>
                                            </div>
                                        </div>

                                        <c:choose>
                                            <c:when test="${empty applicationTrend}">
                                                <div class="empty-state">Chưa có CV ứng tuyển trong 7 ngày gần đây.</div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="trend-bars">
                                                    <c:forEach items="${applicationTrend}" var="item">
                                                        <div class="trend-item">
                                                            <span class="trend-value">${item.total}</span>
                                                            <div class="trend-bar"
                                                                 style="height: ${20 + (item.total * 180 / maxTrendCount)}px;"></div>
                                                            <span class="trend-label">${item.date}</span>
                                                        </div>
                                                    </c:forEach>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </section>
                                </div>

                                <div class="col-xl-4">
                                    <section class="dashboard-panel h-100">
                                        <h2 class="panel-title">Tỷ lệ duyệt CV</h2>
                                        <p class="panel-note mb-4">Tính trên toàn bộ CV đã nhận.</p>

                                        <div class="d-flex align-items-end justify-content-between mb-2">
                                            <span class="display-6 fw-bold text-dark">${approveRate}%</span>
                                            <span class="text-muted small">${approvedApplications}/${totalApplications} CV</span>
                                        </div>

                                        <div class="progress-track mb-4">
                                            <div class="progress-fill" style="width: ${approveRate}%;"></div>
                                        </div>

                                        <div class="d-grid gap-2">
                                            <div class="d-flex justify-content-between text-muted small">
                                                <span>Chờ xử lý</span>
                                                <strong class="text-dark">${pendingApplications}</strong>
                                            </div>
                                            <div class="d-flex justify-content-between text-muted small">
                                                <span>Tin bị từ chối</span>
                                                <strong class="text-dark">${rejectedJobs}</strong>
                                            </div>
                                            <div class="d-flex justify-content-between text-muted small">
                                                <span>Tin hết hạn</span>
                                                <strong class="text-dark">${expiredJobs}</strong>
                                            </div>
                                        </div>
                                    </section>
                                </div>
                            </div>
                        
                        
                            <div class="row g-4">
                                <div class="col-xl-6">
                                    <section class="dashboard-panel h-100">
                                        <h2 class="panel-title">Top tin nhiều ứng viên</h2>
                                        <p class="panel-note mb-2">5 tin có nhiều CV nhất.</p>

                                        <c:choose>
                                            <c:when test="${empty topJobs}">
                                                <div class="empty-state">Chưa có tin tuyển dụng nào.</div>
                                            </c:when>
                                            <c:otherwise>
                                                <c:forEach items="${topJobs}" var="job">
                                                    <div class="job-row">
                                                        <div>
                                                            <p class="row-title">
                                                                <c:out value="${job.title}"/>
                                                            </p>
                                                            <p class="row-subtitle">${job.unreadCount} CV chưa đọc</p>
                                                        </div>
                                                        <span class="status-badge ${job.status eq 'approve' ? 'status-approve' : job.status eq 'pending' ? 'status-pending' : job.status eq 'reject' ? 'status-reject' : 'status-muted'}">
                                                            <c:out value="${job.status}"/>
                                                        </span>
                                                        <c:if test="${not companyLocked}">
                                                        <a href="${pageContext.request.contextPath}/recruiter/job-applications?jobId=${job.jobId}"
                                                           class="btn btn-sm btn-outline-primary">
                                                            ${job.applicationCount} CV
                                                        </a>
                                                        </c:if>
                                                    </div>
                                                </c:forEach>
                                            </c:otherwise>
                                        </c:choose>
                                    </section>
                                </div>

                                <div class="col-xl-6">
                                    <section class="dashboard-panel h-100">
                                        <h2 class="panel-title">CV mới nhất</h2>
                                        <p class="panel-note mb-2">5 hồ sơ được gửi gần đây.</p>

                                        <c:choose>
                                            <c:when test="${empty recentApplications}">
                                                <div class="empty-state">Chưa có CV ứng tuyển.</div>
                                            </c:when>
                                            <c:otherwise>
                                                <c:forEach items="${recentApplications}" var="application">
                                                    <div class="application-row">
                                                        <div>
                                                            <p class="row-title">
                                                                <c:out value="${application.fullName}"/>
                                                            </p>
                                                            <p class="row-subtitle">
                                                                <c:out value="${application.jobTitle}"/>
                                                                <c:if test="${not empty application.applyAt}">
                                                                    · <fmt:formatDate value="${application.applyAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                                </c:if>
                                                            </p>
                                                        </div>
                                                        <div class="text-xl-end">
                                                            <span class="status-badge ${application.status eq 'approve' ? 'status-approve' : application.status eq 'pending' ? 'status-pending' : application.status eq 'reject' ? 'status-reject' : 'status-muted'}">
                                                                <c:out value="${application.status}"/>
                                                            </span>
                                                            <div class="row-subtitle mt-2">
                                                                <c:choose>
                                                                    <c:when test="${not empty application.score}">
                                                                        Match ${application.score}%
                                                                    </c:when>
                                                                    <c:otherwise>Chưa matching</c:otherwise>
                                                                </c:choose>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </c:forEach>
                                            </c:otherwise>
                                        </c:choose>
                                    </section>
                                </div>
                            </div>
                        
                    </div>
                </main>
            </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
