<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Admin Dashboard</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">

        <link href="${pageContext.request.contextPath}/css/admindashboard.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
    </head>

    <body>

        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <div class="main-content">

                <main class="page-content">

                    <div class="admin-content">

                        <!-- DEFAULT VALUE ĐỂ JSP KHÔNG BỊ TRỐNG KHI CONTROLLER CHƯA TRUYỀN DATA -->
                        <c:set var="todayValue" value="${empty today ? '28/06/2026' : today}" />

                        <c:set var="totalUsersValue" value="${empty totalUsers ? 0 : totalUsers}" />
                        <c:set var="totalRecruitersValue" value="${empty totalRecruiters ? 0 : totalRecruiters}" />
                        <c:set var="totalCandidatesValue" value="${empty totalCandidates ? 0 : totalCandidates}" />
                        <c:set var="totalBannedUsersValue" value="${empty totalBannedUsers ? 0 : totalBannedUsers}" />

                        <c:set var="totalCompaniesValue" value="${empty totalCompanies ? 0 : totalCompanies}" />
                        <c:set var="pendingCompaniesValue" value="${empty pendingCompanies ? 0 : pendingCompanies}" />

                        <c:set var="totalJobsValue" value="${empty totalJobs ? 0 : totalJobs}" />
                        <c:set var="pendingJobsValue" value="${empty pendingJobs ? 0 : pendingJobs}" />
                        <c:set var="approvedJobsValue" value="${empty approvedJobs ? 0 : approvedJobs}" />
                        <c:set var="rejectedJobsValue" value="${empty rejectedJobs ? 0 : rejectedJobs}" />
                        <c:set var="expiredJobsValue" value="${empty expiredJobs ? 0 : expiredJobs}" />
                        <c:set var="deletedJobsValue" value="${empty deletedJobs ? 0 : deletedJobs}" />

                        <c:set var="pendingPostsValue" value="${empty pendingPosts ? 0 : pendingPosts}" />
                        <c:set var="expiringJobsValue" value="${empty expiringJobs ? 0 : expiringJobs}" />

                        <c:set var="totalPackagesValue" value="${empty totalPackages ? 0 : totalPackages}" />
                        <c:set var="totalPurchasesValue" value="${empty totalPurchases ? 0 : totalPurchases}" />
                        <c:set var="totalRevenueValue" value="${empty totalRevenue ? 0 : totalRevenue}" />

                        <!-- HEADER -->
                        <div class="dashboard-header">
                            <div>
                                <h1 class="dashboard-title">Dashboard</h1>
                                <div class="dashboard-subtitle">Tổng quan hoạt động hệ thống tuyển dụng</div>
                            </div>

                            <div class="header-right">
                                <span>${todayValue}</span>

                                <a href="${pageContext.request.contextPath}/admin/dashboard"
                                   class="refresh-btn text-decoration-none">
                                    <i class="bi bi-arrow-clockwise"></i>
                                    Làm mới
                                </a>

                                <div class="notification-wrapper">

                                    <button type="button"
                                            class="bell-wrap"
                                            onclick="toggleLoginHistoryPanel()">
                                        <i class="bi bi-bell"></i>

                                        <c:if test="${not empty latestLoginHistories}">
                                            <span class="bell-dot"></span>
                                        </c:if>
                                    </button>

                                    <div id="loginHistoryPanel" class="login-history-panel">

                                        <div class="login-history-header">
                                            <div>
                                                <div class="login-history-title">Lịch sử đăng nhập</div>
                                                <div class="login-history-subtitle">Các lần đăng nhập gần nhất</div>
                                            </div>

                                            <button type="button"
                                                    class="login-history-close"
                                                    onclick="toggleLoginHistoryPanel()">
                                                <i class="bi bi-x-lg"></i>
                                            </button>
                                        </div>

                                        <div class="login-history-list">

                                            <c:choose>
                                                <c:when test="${not empty latestLoginHistories}">

                                                    <c:forEach var="h" items="${latestLoginHistories}">

                                                        <div class="login-history-item">

                                                            <div class="login-history-avatar">
                                                                <i class="bi bi-person"></i>
                                                            </div>

                                                            <div class="login-history-content">
                                                                <div class="login-history-email">
                                                                    <c:out value="${h.email}" />
                                                                </div>

                                                                <div class="login-history-meta">
                                                                    <c:out value="${h.role}" />
                                                                    ·
                                                                    <c:out value="${h.ipAddress}" />
                                                                </div>

                                                                <div class="login-history-time">
                                                                    <c:out value="${h.loginTime}" />
                                                                </div>
                                                            </div>

                                                            <c:choose>
                                                                <c:when test="${h.status == 'SUCCESS'}">
                                                                    <span class="login-badge success">Success</span>
                                                                </c:when>

                                                                <c:otherwise>
                                                                    <span class="login-badge failed">Failed</span>
                                                                </c:otherwise>
                                                            </c:choose>

                                                        </div>

                                                    </c:forEach>

                                                </c:when>

                                                <c:otherwise>
                                                    <div class="login-history-empty">
                                                        Chưa có lịch sử đăng nhập
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>

                                        </div>

                                    </div>

                                </div>
                            </div>
                        </div>

                        <div class="dashboard-body">

                            <!-- STAT CARDS -->
                            <div class="stat-grid">

                                <div class="stat-card">
                                    <div class="stat-change up">↗ +3.2%</div>

                                    <div class="stat-icon bg-blue">
                                        <i class="bi bi-people"></i>
                                    </div>

                                    <div class="stat-value">${totalUsersValue}</div>
                                    <div class="stat-label">Tổng tài khoản</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change up">↗ +1.8%</div>

                                    <div class="stat-icon bg-purple">
                                        <i class="bi bi-building"></i>
                                    </div>

                                    <div class="stat-value">${totalRecruitersValue}</div>
                                    <div class="stat-label">Nhà tuyển dụng</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change up">↗ +4.1%</div>

                                    <div class="stat-icon bg-green">
                                        <i class="bi bi-person-check"></i>
                                    </div>

                                    <div class="stat-value">${totalCandidatesValue}</div>
                                    <div class="stat-label">Ứng viên</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change down">- 2.4%</div>

                                    <div class="stat-icon bg-red">
                                        <i class="bi bi-x-circle"></i>
                                    </div>

                                    <div class="stat-value">${totalBannedUsersValue}</div>
                                    <div class="stat-label">Tài khoản bị cấm</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change up">↗ +0.9%</div>

                                    <div class="stat-icon bg-purple">
                                        <i class="bi bi-buildings"></i>
                                    </div>

                                    <div class="stat-value">${totalCompaniesValue}</div>
                                    <div class="stat-label">Tổng công ty</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change warning-text">Mới hôm nay</div>

                                    <div class="stat-icon bg-orange">
                                        <i class="bi bi-clock"></i>
                                    </div>

                                    <div class="stat-value">${pendingCompaniesValue}</div>
                                    <div class="stat-label">Công ty chờ duyệt</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change up">↗ +5.7%</div>

                                    <div class="stat-icon bg-cyan">
                                        <i class="bi bi-layout-text-sidebar"></i>
                                    </div>

                                    <div class="stat-value">${totalJobsValue}</div>
                                    <div class="stat-label">Tổng tin tuyển dụng</div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-change warning-text">Cần xử lý</div>

                                    <div class="stat-icon bg-orange">
                                        <i class="bi bi-exclamation-circle"></i>
                                    </div>

                                    <div class="stat-value">${pendingJobsValue}</div>
                                    <div class="stat-label">Tin chờ duyệt</div>
                                </div>

                            </div>

                            <!-- CHART + TODO -->
                            <div class="dashboard-row">

                                <!-- USER GROWTH CHART -->
                                <div class="panel-card">
                                    <div class="d-flex justify-content-between align-items-center">
                                        <div class="panel-title">Tăng trưởng người dùng</div>

                                        <a href="${pageContext.request.contextPath}/admin/account"
                                           class="panel-link">
                                            Chi tiết <i class="bi bi-chevron-right"></i>
                                        </a>
                                    </div>

                                    <!-- TẠM THỜI LÀ SVG TĨNH, SAU CÓ THỂ THAY BẰNG CHART.JS -->
                                    <div class="fake-chart">
                                        <div class="chart-line">
                                            <svg viewBox="0 0 700 140" preserveAspectRatio="none">
                                            <polyline
                                                points="0,110 110,85 220,65 340,45 470,20 600,-5 700,-20"
                                                fill="none"
                                                stroke="#0891b2"
                                                stroke-width="4"
                                                stroke-linecap="round"
                                                />
                                            <circle cx="220" cy="65" r="5" fill="#2563eb"/>
                                            </svg>
                                        </div>
                                    </div>

                                    <div class="chart-months">
                                        <span>T1</span>
                                        <span>T2</span>
                                        <span>T3</span>
                                        <span>T4</span>
                                        <span>T5</span>
                                        <span>T6</span>
                                        <span>T7</span>
                                    </div>

                                    <div class="chart-legend">
                                        <span>
                                            <i class="legend-dot" style="background:#2563eb"></i>
                                            Ứng viên
                                        </span>

                                        <span>
                                            <i class="legend-dot" style="background:#0891b2"></i>
                                            Nhà tuyển dụng
                                        </span>
                                    </div>
                                </div>

                                <!-- TODO LIST -->
                                <div class="panel-card">
                                    <div class="panel-title">Việc cần xử lý</div>

                                    <div class="todo-list">

                                        <a href="${pageContext.request.contextPath}/admin/company-management?status=PENDING"
                                           class="todo-item text-decoration-none text-dark">

                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#fff7ed; color:#ea580c;">
                                                    <i class="bi bi-building"></i>
                                                </div>

                                                <div class="todo-title">Công ty chờ duyệt</div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${pendingCompaniesValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                        <a href="${pageContext.request.contextPath}/admin/list-job"
                                           class="todo-item text-decoration-none text-dark">
                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#eff6ff; color:#2563eb;">
                                                    <i class="bi bi-briefcase"></i>
                                                </div>

                                                <div class="todo-title">Tin tuyển dụng chờ duyệt</div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${pendingJobsValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                        <a href="${pageContext.request.contextPath}/admin/blog"
                                           class="todo-item text-decoration-none text-dark">
                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#f5f3ff; color:#7c3aed;">
                                                    <i class="bi bi-file-earmark-text"></i>
                                                </div>

                                                <div class="todo-title">Bài đăng chờ duyệt</div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${pendingPostsValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                        <a href="${pageContext.request.contextPath}/admin/list-job?statusFilter=EXPIRED"
                                           class="todo-item text-decoration-none text-dark">
                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#fef2f2; color:#ef4444;">
                                                    <i class="bi bi-exclamation-circle"></i>
                                                </div>

                                                <div class="todo-title">Tin sắp hết hạn</div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${expiringJobsValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                    </div>
                                </div>

                            </div>

                            <!-- DONUT + PACKAGE -->
                            <div class="dashboard-row-2">

                                <!-- JOB STATUS -->
                                <div class="panel-card">
                                    <div class="panel-title">Trạng thái tin tuyển dụng</div>
                                    <c:set var="approvedEndValue" value="${empty approvedEnd ? 0 : approvedEnd}" />
                                    <c:set var="pendingEndValue" value="${empty pendingEnd ? 0 : pendingEnd}" />
                                    <c:set var="expiredEndValue" value="${empty expiredEnd ? 0 : expiredEnd}" />
                                    <c:set var="rejectedEndValue" value="${empty rejectedEnd ? 0 : rejectedEnd}" />
                                    <c:set var="totalJobsRawValue" value="${empty totalJobsRaw ? 0 : totalJobsRaw}" />
                                    <div class="donut-wrap">
                                        <div id="jobStatusDonut" class="donut"></div>

                                        <div class="status-list">

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#2563eb"></span>
                                                    Đang hoạt động
                                                </div>

                                                <div class="status-value">${empty approvedJobs ? 0 : approvedJobs}</div>
                                                <div class="status-percent">${empty approvedJobPercent ? 0 : approvedJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#f59e0b"></span>
                                                    Chờ duyệt
                                                </div>

                                                <div class="status-value">${empty pendingJobs ? 0 : pendingJobs}</div>
                                                <div class="status-percent">${empty pendingJobPercent ? 0 : pendingJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#94a3b8"></span>
                                                    Hết hạn
                                                </div>

                                                <div class="status-value">${empty expiredJobs ? 0 : expiredJobs}</div>
                                                <div class="status-percent">${empty expiredJobPercent ? 0 : expiredJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#ef4444"></span>
                                                    Bị từ chối
                                                </div>

                                                <div class="status-value">${empty rejectedJobs ? 0 : rejectedJobs}</div>
                                                <div class="status-percent">${empty rejectedJobPercent ? 0 : rejectedJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#6b7280"></span>
                                                    Đã xóa
                                                </div>

                                                <div class="status-value">${empty deletedJobs ? 0 : deletedJobs}</div>
                                                <div class="status-percent">${empty deletedJobPercent ? 0 : deletedJobPercent}%</div>
                                            </div>

                                            <div class="status-total">
                                                <span>Tổng cộng</span>
                                                <span>${empty totalJobs ? 0 : totalJobs}</span>
                                            </div>

                                        </div>
                                    </div>
                                </div>

                                <!-- PACKAGE -->
                                <div class="panel-card">
                                    <div class="d-flex justify-content-between align-items-center mb-3">
                                        <div class="panel-title mb-0">Gói đăng ký & lượt mua</div>

                                        <a href="${pageContext.request.contextPath}/admin/package-history"
                                           class="panel-link">
                                            Xem thêm <i class="bi bi-chevron-right"></i>
                                        </a>
                                    </div>

                                    <div class="package-tabs">
                                        <div class="package-box">
                                            <div class="package-value">${totalPackagesValue}</div>
                                            <div class="package-label">Tổng gói</div>
                                        </div>

                                        <div class="package-box blue">
                                            <div class="package-value">${totalPurchasesValue}</div>
                                            <div class="package-label">Lượt mua</div>
                                        </div>

                                        <div class="package-box green">
                                            <div class="package-value">${totalRevenueValue}</div>
                                            <div class="package-label">Doanh thu</div>
                                        </div>
                                    </div>

                                    <c:choose>
                                        <c:when test="${not empty packageStats}">
                                            <c:forEach var="pack" items="${packageStats}">
                                                <div class="package-row">
                                                    <span class="package-money">${pack.revenue}</span>
                                                    <strong>${pack.packageName}</strong>
                                                    <span>${pack.purchaseCount} lượt mua</span>
                                                </div>
                                            </c:forEach>
                                        </c:when>

                                        <c:otherwise>
                                            <div class="text-center text-muted py-4">
                                                Chưa có dữ liệu mua gói
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                            </div>

                            <!-- LATEST JOB TABLE -->
                            <div class="table-card">
                                <div class="table-header">
                                    <div class="panel-title mb-0">Tin tuyển dụng mới nhất</div>

                                    <a href="${pageContext.request.contextPath}/admin/list-job"
                                       class="panel-link">
                                        Xem tất cả <i class="bi bi-chevron-right"></i>
                                    </a>
                                </div>

                                <table class="dashboard-table">
                                    <thead>
                                        <tr>
                                            <th>Tên công việc</th>
                                            <th>Công ty</th>
                                            <th>Số lượng</th>
                                            <th>Ngày tạo</th>
                                            <th>Trạng thái</th>
                                            <th>Thao tác</th>
                                        </tr>
                                    </thead>

                                    <tbody>
                                        <c:choose>
                                            <c:when test="${not empty latestJobs}">
                                                <c:forEach var="job" items="${latestJobs}">
                                                    <tr>
                                                        <td class="job-title">
                                                            ${job.title}
                                                        </td>

                                                        <td class="muted">
                                                            ${job.companyName}
                                                        </td>

                                                        <td>
                                                            ${job.quantity}
                                                        </td>

                                                        <td class="muted">
                                                            ${job.createdAtFormatted}
                                                        </td>

                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${job.status == 'APPROVE' || job.status == 'APPROVED'}">
                                                                    <span class="badge-soft badge-active">Hoạt động</span>
                                                                </c:when>

                                                                <c:when test="${job.status == 'PENDING'}">
                                                                    <span class="badge-soft badge-pending">Chờ duyệt</span>
                                                                </c:when>

                                                                <c:when test="${job.status == 'EXPIRED'}">
                                                                    <span class="badge-soft badge-expired">Hết hạn</span>
                                                                </c:when>

                                                                <c:when test="${job.status == 'REJECT' || job.status == 'REJECTED'}">
                                                                    <span class="badge-soft badge-rejected">Từ chối</span>
                                                                </c:when>

                                                                <c:when test="${job.status == 'DELETED'}">
                                                                    <span class="badge-soft badge-expired">Đã xóa</span>
                                                                </c:when>

                                                                <c:otherwise>
                                                                    <span class="badge-soft badge-expired">
                                                                        ${job.status}
                                                                    </span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>

                                                        <td>
                                                            <div class="action-icons">

                                                                <a href="${pageContext.request.contextPath}/admin/jobs-detail?id=${job.jobId}"
                                                                   class="text-decoration-none text-secondary">
                                                                    <i class="bi bi-eye"></i>
                                                                </a>

                                                                <c:if test="${job.status == 'PENDING'}">
                                                                    <a href="${pageContext.request.contextPath}/admin/approve-job?id=${job.jobId}"
                                                                       class="text-decoration-none text-secondary">
                                                                        <i class="bi bi-check-circle"></i>
                                                                    </a>

                                                                    <a href="${pageContext.request.contextPath}/admin/reject-job?id=${job.jobId}"
                                                                       class="text-decoration-none text-secondary">
                                                                        <i class="bi bi-x-circle"></i>
                                                                    </a>
                                                                </c:if>

                                                                <i class="bi bi-three-dots"></i>

                                                            </div>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </c:when>

                                            <c:otherwise>
                                                <tr>
                                                    <td colspan="6" class="text-center text-muted py-4">
                                                        Chưa có tin tuyển dụng mới
                                                    </td>
                                                </tr>
                                            </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>

                            <!-- COMPANY + POST -->
                            <div class="two-tables">

                                <!-- LATEST COMPANY -->
                                <div class="table-card mt-0">
                                    <div class="table-header">
                                        <div class="panel-title mb-0">Công ty mới đăng ký</div>

                                        <a href="${pageContext.request.contextPath}/admin/company-management"
                                           class="panel-link">
                                            Xem tất cả <i class="bi bi-chevron-right"></i>
                                        </a>
                                    </div>

                                    <table class="dashboard-table">
                                        <thead>
                                            <tr>
                                                <th>Tên công ty</th>
                                                <th>Email</th>
                                                <th>Trạng thái</th>
                                                <th>Hành động</th>
                                            </tr>
                                        </thead>

                                        <tbody>
                                            <c:choose>
                                                <c:when test="${not empty latestCompanies}">
                                                    <c:forEach var="company" items="${latestCompanies}">
                                                        <tr>
                                                            <td class="job-title">
                                                                ${company.companyName}
                                                            </td>

                                                            <td class="muted">
                                                                ${company.email}
                                                            </td>

                                                            <td>
                                                                <c:choose>
                                                                    <c:when test="${company.status == 'APPROVE' || company.status == 'APPROVED'}">
                                                                        <span class="badge-soft badge-active">Đã duyệt</span>
                                                                    </c:when>

                                                                    <c:when test="${company.status == 'PENDING'}">
                                                                        <span class="badge-soft badge-pending">Chờ duyệt</span>
                                                                    </c:when>

                                                                    <c:when test="${company.status == 'REJECT' || company.status == 'REJECTED'}">
                                                                        <span class="badge-soft badge-rejected">Từ chối</span>
                                                                    </c:when>

                                                                    <c:when test="${company.status == 'LOCKED' || company.status == 'BANNED'}">
                                                                        <span class="badge-soft badge-expired">Bị cấm</span>
                                                                    </c:when>

                                                                    <c:otherwise>
                                                                        <span class="badge-soft badge-expired">
                                                                            ${company.status}
                                                                        </span>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </td>

                                                            <td>
                                                                <div class="action-icons">

                                                                    <a href="${pageContext.request.contextPath}/admin/company?id=${company.companyId}"
                                                                       class="text-decoration-none text-secondary">
                                                                        <i class="bi bi-eye"></i>
                                                                    </a>

                                                                    <c:if test="${company.status == 'PENDING'}">

                                                                        <form action="${pageContext.request.contextPath}/admin/company-management"
                                                                              method="post"
                                                                              class="d-inline">

                                                                            <input type="hidden"
                                                                                   name="companyId"
                                                                                   value="${company.companyId}">

                                                                            <input type="hidden"
                                                                                   name="action"
                                                                                   value="approve">

                                                                            <button type="submit"
                                                                                    class="icon-action-btn"
                                                                                    title="Chấp nhận">
                                                                                <i class="bi bi-check-circle"></i>
                                                                            </button>

                                                                        </form>

                                                                        <button type="button"
                                                                                class="icon-action-btn"
                                                                                title="Từ chối"
                                                                                onclick="rejectDashboardCompany('${company.companyId}')">
                                                                            <i class="bi bi-x-circle"></i>
                                                                        </button>

                                                                    </c:if>

                                                                </div>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </c:when>

                                                <c:otherwise>
                                                    <tr>
                                                        <td colspan="4" class="text-center text-muted py-4">
                                                            Chưa có công ty mới đăng ký
                                                        </td>
                                                    </tr>
                                                </c:otherwise>
                                            </c:choose>
                                        </tbody>
                                    </table>
                                </div>

                                <!-- LATEST POST -->
                                <div class="table-card mt-0">
                                    <div class="table-header">
                                        <div class="panel-title mb-0">Bài đăng cộng đồng mới</div>

                                        <a href="${pageContext.request.contextPath}/admin/blog"
                                           class="panel-link">
                                            Xem tất cả <i class="bi bi-chevron-right"></i>
                                        </a>
                                    </div>

                                    <table class="dashboard-table">
                                        <thead>
                                            <tr>
                                                <th>Tiêu đề</th>
                                                <th>Tác giả</th>
                                                <th>Trạng thái</th>
                                            </tr>
                                        </thead>

                                        <tbody>
                                            <c:choose>
                                                <c:when test="${not empty latestPosts}">
                                                    <c:forEach var="post" items="${latestPosts}">
                                                        <tr>
                                                            <td class="job-title">
                                                                <a href="${pageContext.request.contextPath}/admin/blog-detail?id=${post.postId}"
                                                                   class="text-decoration-none text-dark">
                                                                    ${post.title}
                                                                </a>
                                                            </td>

                                                            <td class="muted">
                                                                ${post.authorName}
                                                            </td>

                                                            <td>
                                                                <c:choose>
                                                                    <c:when test="${post.status == 'APPROVE' || post.status == 'APPROVED'}">
                                                                        <span class="badge-soft badge-active">Đã duyệt</span>
                                                                    </c:when>

                                                                    <c:when test="${post.status == 'PENDING'}">
                                                                        <span class="badge-soft badge-pending">Chờ duyệt</span>
                                                                    </c:when>

                                                                    <c:when test="${post.status == 'REJECT' || post.status == 'REJECTED'}">
                                                                        <span class="badge-soft badge-rejected">Từ chối</span>
                                                                    </c:when>

                                                                    <c:otherwise>
                                                                        <span class="badge-soft badge-expired">
                                                                            ${post.status}
                                                                        </span>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </c:when>

                                                <c:otherwise>
                                                    <tr>
                                                        <td colspan="3" class="text-center text-muted py-4">
                                                            Chưa có bài đăng cộng đồng mới
                                                        </td>
                                                    </tr>
                                                </c:otherwise>
                                            </c:choose>
                                        </tbody>                                    
                                    </table>
                                </div>

                            </div>

                        </div>
                    </div>

                </main>
            </div>
        </div>

        <%@ include file="./../public/notify.jsp" %>
        <form id="dashboardRejectCompanyForm"
              action="${pageContext.request.contextPath}/admin/company-management"
              method="post"
              style="display:none;">

            <input type="hidden"
                   name="companyId"
                   id="dashboardRejectCompanyId">

            <input type="hidden"
                   name="action"
                   value="reject">

            <input type="hidden"
                   name="reason"
                   id="dashboardRejectReason">
        </form>

        <script>
            function rejectDashboardCompany(companyId) {
                const reason = prompt("Nhập lý do từ chối công ty:");

                if (reason === null) {
                    return;
                }

                if (reason.trim() === "") {
                    alert("Vui lòng nhập lý do từ chối.");
                    return;
                }

                document.getElementById("dashboardRejectCompanyId").value = companyId;
                document.getElementById("dashboardRejectReason").value = reason.trim();
                document.getElementById("dashboardRejectCompanyForm").submit();
            }
        </script>
    </body>
    <script>
        document.addEventListener("DOMContentLoaded", function () {
            const donut = document.getElementById("jobStatusDonut");

            if (!donut) {
                return;
            }

            const approvedEnd = Number("${approvedEndValue}");
            const pendingEnd = Number("${pendingEndValue}");
            const expiredEnd = Number("${expiredEndValue}");
            const rejectedEnd = Number("${rejectedEndValue}");
            const totalJobsRaw = Number("${totalJobsRawValue}");

            if (totalJobsRaw <= 0) {
                donut.style.background = "#e5e7eb";
                return;
            }

            donut.style.background =
                    "conic-gradient(" +
                    "#2563eb 0 " + approvedEnd + "%, " +
                    "#f59e0b " + approvedEnd + "% " + pendingEnd + "%, " +
                    "#94a3b8 " + pendingEnd + "% " + expiredEnd + "%, " +
                    "#ef4444 " + expiredEnd + "% " + rejectedEnd + "%, " +
                    "#6b7280 " + rejectedEnd + "% 100%" +
                    ")";
        });
    </script>
    <script>
    function toggleLoginHistoryPanel(event) {
        if (event) {
            event.stopPropagation();
        }

        const panel = document.getElementById("loginHistoryPanel");

        if (panel) {
            panel.classList.toggle("show");
        }
    }

    document.addEventListener("click", function (event) {
        const wrapper = document.querySelector(".notification-wrapper");

        if (!wrapper) {
            return;
        }

        if (!wrapper.contains(event.target)) {
            const panel = document.getElementById("loginHistoryPanel");

            if (panel) {
                panel.classList.remove("show");
            }
        }
    });
</script>
</html>