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

                        <!-- DEFAULT VALUE -->
                        <c:set var="todayValue" value="${empty today ? '28/06/2026' : today}" />

                        <!-- Tổng quan -->
                        <c:set var="totalUsersValue" value="${empty totalUsers ? 0 : totalUsers}" />
                        <c:set var="totalCompaniesValue" value="${empty totalCompanies ? 0 : totalCompanies}" />
                        <c:set var="totalJobsValue" value="${empty totalJobs ? 0 : totalJobs}" />
                        <c:set var="totalPostsValue" value="${empty totalPosts ? 0 : totalPosts}" />

                        <c:set var="totalCandidatesValue" value="${empty totalCandidates ? 0 : totalCandidates}" />
                        <c:set var="totalRecruitersValue" value="${empty totalRecruiters ? 0 : totalRecruiters}" />
                        <c:set var="totalAdminsValue" value="${empty totalAdmins ? 0 : totalAdmins}" />

                        <!-- Company -->
                        <c:set var="pendingCompaniesValue" value="${empty pendingCompanies ? 0 : pendingCompanies}" />
                        <c:set var="approvedCompaniesValue" value="${empty approvedCompanies ? 0 : approvedCompanies}" />
                        <c:set var="rejectedCompaniesValue" value="${empty rejectedCompanies ? 0 : rejectedCompanies}" />
                        <c:set var="lockedCompaniesValue" value="${empty lockedCompanies ? 0 : lockedCompanies}" />

                        <!-- Job -->
                        <c:set var="pendingJobsValue" value="${empty pendingJobs ? 0 : pendingJobs}" />
                        <c:set var="approvedJobsValue" value="${empty approvedJobs ? 0 : approvedJobs}" />
                        <c:set var="rejectedJobsValue" value="${empty rejectedJobs ? 0 : rejectedJobs}" />
                        <c:set var="expiredJobsValue" value="${empty expiredJobs ? 0 : expiredJobs}" />
                        <c:set var="deletedJobsValue" value="${empty deletedJobs ? 0 : deletedJobs}" />

                        <!-- Post -->
                        <c:set var="pendingPostsValue" value="${empty pendingPosts ? 0 : pendingPosts}" />
                        <c:set var="approvedPostsValue" value="${empty approvedPosts ? 0 : approvedPosts}" />
                        <c:set var="rejectedPostsValue" value="${empty rejectedPosts ? 0 : rejectedPosts}" />

                        <!-- Package -->
                        <c:set var="totalPackagesValue" value="${empty totalPackages ? 0 : totalPackages}" />
                        <c:set var="totalPurchasesValue" value="${empty totalPurchases ? 0 : totalPurchases}" />
                        <c:set var="totalRevenueValue" value="${empty totalRevenue ? 0 : totalRevenue}" />

                        <c:set var="monthlyRevenueValue" value="${empty monthlyRevenue ? 0 : monthlyRevenue}" />
                        <c:set var="monthlyPurchasesValue" value="${empty monthlyPurchases ? 0 : monthlyPurchases}" />
                        <c:set var="totalPaymentsValue" value="${empty totalPayments ? 0 : totalPayments}" />
                        <c:set var="failedPaymentsValue" value="${empty failedPayments ? 0 : failedPayments}" />
                        <c:set var="pendingPaymentsValue" value="${empty pendingPayments ? 0 : pendingPayments}" />
                        <c:set var="paymentSuccessRateValue" value="${empty paymentSuccessRate ? 0 : paymentSuccessRate}" />

                        <!-- Pending oldest text -->
                        <c:set var="oldestPendingCompanyTextValue" value="${empty oldestPendingCompanyText ? 'Cũ nhất: hôm nay' : oldestPendingCompanyText}" />
                        <c:set var="oldestPendingJobTextValue" value="${empty oldestPendingJobText ? 'Cũ nhất: hôm nay' : oldestPendingJobText}" />
                        <c:set var="oldestPendingPostTextValue" value="${empty oldestPendingPostText ? 'Cũ nhất: hôm nay' : oldestPendingPostText}" />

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
                                            class="login-history-btn"
                                            onclick="toggleLoginHistoryPanel(event)">
                                        <i class="bi bi-clock-history"></i>
                                        <span>Lịch sử đăng nhập</span>

                                        <c:if test="${not empty latestLoginHistories}">
                                            <span class="login-history-dot"></span>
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
                                                    onclick="toggleLoginHistoryPanel(event)">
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
                            <div class="stat-grid stat-grid-4">

                                <div class="stat-card">
                                    <div class="stat-icon bg-blue">
                                        <i class="bi bi-people"></i>
                                    </div>

                                    <div class="stat-value">${totalUsersValue}</div>
                                    <div class="stat-label">Tổng tài khoản</div>

                                    <div class="stat-detail">
                                        Candidate: ${totalCandidatesValue} · Recruiter: ${totalRecruitersValue} · Admin: ${totalAdminsValue}
                                    </div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-icon bg-purple">
                                        <i class="bi bi-buildings"></i>
                                    </div>

                                    <div class="stat-value">${totalCompaniesValue}</div>
                                    <div class="stat-label">Tổng công ty</div>

                                    <div class="stat-detail">
                                        Đã duyệt: ${approvedCompaniesValue} · Chờ duyệt: ${pendingCompaniesValue}
                                    </div>

                                    <div class="stat-detail muted-small">
                                        Từ chối: ${rejectedCompaniesValue} · Bị khóa: ${lockedCompaniesValue}
                                    </div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-icon bg-cyan">
                                        <i class="bi bi-layout-text-sidebar"></i>
                                    </div>

                                    <div class="stat-value">${totalJobsValue}</div>
                                    <div class="stat-label">Tổng tin tuyển dụng</div>

                                    <div class="stat-detail">
                                        Hoạt động: ${approvedJobsValue} · Chờ duyệt: ${pendingJobsValue}
                                    </div>

                                    <div class="stat-detail muted-small">
                                        Hết hạn: ${expiredJobsValue} · Từ chối: ${rejectedJobsValue} · Đã xóa: ${deletedJobsValue}
                                    </div>
                                </div>

                                <div class="stat-card">
                                    <div class="stat-icon bg-green">
                                        <i class="bi bi-file-earmark-text"></i>
                                    </div>

                                    <div class="stat-value">${totalPostsValue}</div>
                                    <div class="stat-label">Tổng số bài đăng</div>

                                    <div class="stat-detail">
                                        Đã duyệt: ${approvedPostsValue} · Chờ duyệt: ${pendingPostsValue}
                                    </div>

                                    <div class="stat-detail muted-small">
                                        Từ chối: ${rejectedPostsValue}
                                    </div>
                                </div>

                            </div>

                            <!-- JOB STATUS + TODO -->
                            <div class="dashboard-row">

                                <!-- JOB STATUS -->
                                <div class="panel-card">
                                    <div>
                                        <div class="panel-title mb-1">Phân bố trạng thái tin tuyển dụng</div>
                                        <div class="panel-subtitle">Thống kê theo toàn bộ tin tuyển dụng trong hệ thống</div>
                                    </div>

                                    <c:set var="approvedEndValue" value="${empty approvedEnd ? 0 : approvedEnd}" />
                                    <c:set var="pendingEndValue" value="${empty pendingEnd ? 0 : pendingEnd}" />
                                    <c:set var="expiredEndValue" value="${empty expiredEnd ? 0 : expiredEnd}" />
                                    <c:set var="rejectedEndValue" value="${empty rejectedEnd ? 0 : rejectedEnd}" />
                                    <c:set var="totalJobsRawValue" value="${empty totalJobsRaw ? 0 : totalJobsRaw}" />

                                    <div class="donut-wrap mt-4">
                                        <div id="jobStatusDonut" class="donut"></div>

                                        <div class="status-list">

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#2563eb"></span>
                                                    Đang hoạt động
                                                </div>

                                                <div class="status-value">${approvedJobsValue}</div>
                                                <div class="status-percent">${empty approvedJobPercent ? 0 : approvedJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#f59e0b"></span>
                                                    Chờ duyệt
                                                </div>

                                                <div class="status-value">${pendingJobsValue}</div>
                                                <div class="status-percent">${empty pendingJobPercent ? 0 : pendingJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#94a3b8"></span>
                                                    Hết hạn
                                                </div>

                                                <div class="status-value">${expiredJobsValue}</div>
                                                <div class="status-percent">${empty expiredJobPercent ? 0 : expiredJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#ef4444"></span>
                                                    Bị từ chối
                                                </div>

                                                <div class="status-value">${rejectedJobsValue}</div>
                                                <div class="status-percent">${empty rejectedJobPercent ? 0 : rejectedJobPercent}%</div>
                                            </div>

                                            <div class="status-row">
                                                <div class="status-name">
                                                    <span class="legend-dot" style="background:#6b7280"></span>
                                                    Đã xóa
                                                </div>

                                                <div class="status-value">${deletedJobsValue}</div>
                                                <div class="status-percent">${empty deletedJobPercent ? 0 : deletedJobPercent}%</div>
                                            </div>

                                            <div class="status-total">
                                                <span>Tổng cộng</span>
                                                <span>${totalJobsValue}</span>
                                            </div>

                                        </div>
                                    </div>
                                </div>

                                <!-- TODO LIST -->
                                <div class="panel-card">
                                    <div>
                                        <div class="panel-title mb-1">Việc cần xử lý</div>
                                        <div class="panel-subtitle">Các mục đang chờ admin kiểm duyệt</div>
                                    </div>

                                    <div class="todo-list mt-4">

                                        <a href="${pageContext.request.contextPath}/admin/company-management?status=PENDING"
                                           class="todo-item text-decoration-none text-dark">

                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#fff7ed; color:#ea580c;">
                                                    <i class="bi bi-building"></i>
                                                </div>

                                                <div>
                                                    <div class="todo-title">Công ty chờ duyệt</div>
                                                    <div class="todo-meta">${oldestPendingCompanyTextValue}</div>
                                                </div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${pendingCompaniesValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                        <a href="${pageContext.request.contextPath}/admin/list-job?statusFilter=PENDING"
                                           class="todo-item text-decoration-none text-dark">

                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#eff6ff; color:#2563eb;">
                                                    <i class="bi bi-briefcase"></i>
                                                </div>

                                                <div>
                                                    <div class="todo-title">Tin tuyển dụng chờ duyệt</div>
                                                    <div class="todo-meta">${oldestPendingJobTextValue}</div>
                                                </div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${pendingJobsValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                        <a href="${pageContext.request.contextPath}/admin/blog?status=PENDING"
                                           class="todo-item text-decoration-none text-dark">

                                            <div class="todo-left">
                                                <div class="todo-icon" style="background:#f5f3ff; color:#7c3aed;">
                                                    <i class="bi bi-file-earmark-text"></i>
                                                </div>

                                                <div>
                                                    <div class="todo-title">Bài đăng chờ duyệt</div>
                                                    <div class="todo-meta">${oldestPendingPostTextValue}</div>
                                                </div>
                                            </div>

                                            <div>
                                                <span class="todo-number">${pendingPostsValue}</span>
                                                <i class="bi bi-chevron-right"></i>
                                            </div>
                                        </a>

                                    </div>
                                </div>

                            </div>

                            <!-- PACKAGE ANALYTICS -->
                            <div class="panel-card package-panel">
                                <div class="d-flex justify-content-between align-items-center mb-3">
                                    <div>
                                        <div class="panel-title mb-0">Gói đăng ký & lượt mua</div>
                                        <div class="package-subtitle">
                                            Thống kê doanh thu, lượt mua và tình trạng thanh toán gói AI
                                        </div>
                                    </div>

                                    <a href="${pageContext.request.contextPath}/admin/package-history"
                                       class="panel-link">
                                        Xem thêm <i class="bi bi-chevron-right"></i>
                                    </a>
                                </div>

                                <div class="package-summary-grid package-summary-grid-4">

                                    <div class="package-summary-card">
                                        <div class="package-summary-icon package-blue">
                                            <i class="bi bi-box-seam"></i>
                                        </div>

                                        <div>
                                            <div class="package-summary-value">${totalPackagesValue}</div>
                                            <div class="package-summary-label">Tổng gói</div>
                                        </div>
                                    </div>

                                    <div class="package-summary-card">
                                        <div class="package-summary-icon package-purple">
                                            <i class="bi bi-cart-check"></i>
                                        </div>

                                        <div>
                                            <div class="package-summary-value">${totalPurchasesValue}</div>
                                            <div class="package-summary-label">Lượt mua thành công</div>
                                            <div class="package-summary-sub">${monthlyPurchasesValue} lượt trong tháng này</div>
                                        </div>
                                    </div>

                                    <div class="package-summary-card">
                                        <div class="package-summary-icon package-green">
                                            <i class="bi bi-cash-stack"></i>
                                        </div>

                                        <div>
                                            <div class="package-summary-value">${totalRevenueValue}</div>
                                            <div class="package-summary-label">Tổng doanh thu</div>
                                            <div class="package-summary-sub">Tháng này: ${monthlyRevenueValue}</div>
                                        </div>
                                    </div>

                                    <div class="package-summary-card">
                                        <div class="package-summary-icon package-orange">
                                            <i class="bi bi-credit-card-2-front"></i>
                                        </div>

                                        <div>
                                            <div class="package-summary-value">${paymentSuccessRateValue}%</div>
                                            <div class="package-summary-label">Tỷ lệ thanh toán thành công</div>
                                            <div class="package-summary-sub">
                                                Tổng GD: ${totalPaymentsValue} · Failed: ${failedPaymentsValue} · Pending: ${pendingPaymentsValue}
                                            </div>
                                        </div>
                                    </div>

                                </div>

                                <div class="package-chart-layout">

                                    <div class="package-chart-card">
                                        <div class="package-chart-title">
                                            Doanh thu theo nhóm dịch vụ AI
                                        </div>

                                        <c:choose>
                                            <c:when test="${not empty packageGroupStats}">
                                                <div class="package-bars">
                                                    <c:forEach var="g" items="${packageGroupStats}">
                                                        <div class="package-bar-row">
                                                            <div class="package-bar-info">
                                                                <div class="package-bar-name">
                                                                    <c:choose>
                                                                        <c:when test="${g.groupName == 'JD_MATCHING'}">
                                                                            AI Matching JD - Candidate
                                                                        </c:when>

                                                                        <c:when test="${g.groupName == 'CV_SCREENING'}">
                                                                            AI Screening CV - Recruiter
                                                                        </c:when>

                                                                        <c:otherwise>
                                                                            ${g.groupName}
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </div>

                                                                <div class="package-bar-meta">
                                                                    ${g.purchaseCount} lượt mua · ${g.revenueFormatted}
                                                                </div>
                                                            </div>

                                                            <div class="package-bar-track">
                                                                <div class="package-bar-fill"
                                                                     style="width: ${g.barPercent}%;"></div>
                                                            </div>
                                                        </div>
                                                    </c:forEach>
                                                </div>
                                            </c:when>

                                            <c:otherwise>
                                                <div class="package-empty">
                                                    Chưa có dữ liệu doanh thu theo nhóm gói
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <div class="package-chart-card">
                                        <div class="package-chart-title">
                                            Top gói được mua nhiều
                                        </div>

                                        <c:choose>
                                            <c:when test="${not empty topPackageStats}">
                                                <div class="package-bars">
                                                    <c:forEach var="p" items="${topPackageStats}">
                                                        <div class="package-bar-row">
                                                            <div class="package-bar-info">
                                                                <div class="package-bar-name">
                                                                    ${p.packageName}
                                                                </div>

                                                                <div class="package-bar-meta">
                                                                    Giá: ${p.packagePriceFormatted} · ${p.purchaseCount} lượt mua · ${p.revenueFormatted}
                                                                </div>
                                                            </div>

                                                            <div class="package-bar-track">
                                                                <div class="package-bar-fill package-bar-fill-alt"
                                                                     style="width: ${p.barPercent}%;"></div>
                                                            </div>
                                                        </div>
                                                    </c:forEach>
                                                </div>
                                            </c:when>

                                            <c:otherwise>
                                                <div class="package-empty">
                                                    Chưa có dữ liệu lượt mua gói
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                </div>
                            </div>

                            <!-- COMPANY + POST -->
                            <div class="two-tables">

                                <!-- LATEST COMPANY -->
                                <div class="table-card mt-0">
                                    <div class="table-header">
                                        <div>
                                            <div class="panel-title mb-0">Công ty mới đăng ký</div>
                                            <div class="panel-subtitle">3 công ty được tạo gần nhất trong hệ thống</div>
                                        </div>

                                        <a href="${pageContext.request.contextPath}/admin/company-management"
                                           class="panel-link">
                                            Xem tất cả <i class="bi bi-chevron-right"></i>
                                        </a>
                                    </div>

                                    <table class="dashboard-table company-dashboard-table">
                                        <colgroup>
                                            <col class="company-col-name">
                                            <col class="company-col-email">
                                            <col class="company-col-date">
                                            <col class="company-col-status">
                                            <col class="company-col-action">
                                        </colgroup>
                                        <thead>
                                            <tr>
                                                <th>Tên công ty</th>
                                                <th>Email</th>
                                                <th>Ngày đăng ký</th>
                                                <th class="text-center">Trạng thái</th>
                                                <th class="text-center">Hành động</th>
                                            </tr>
                                        </thead>

                                        <tbody>
                                            <c:choose>
                                                <c:when test="${not empty latestCompanies}">
                                                    <c:forEach var="company" items="${latestCompanies}">
                                                        <tr>
                                                            <td class="job-title">${company.companyName}</td>
                                                            <td class="muted">${company.email}</td>
                                                            <td class="muted">${company.createdAtFormatted}</td>

                                                            <td class="text-center">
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
                                                                        <span class="badge-soft badge-expired">${company.status}</span>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </td>

                                                            <td class="text-center">
                                                                <div class="action-icons action-icons-center">
                                                                    <a href="${pageContext.request.contextPath}/admin/company?id=${company.companyId}"
                                                                       class="text-decoration-none text-secondary"
                                                                       title="Xem chi tiết">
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
                                                        <td colspan="5" class="text-center text-muted py-4">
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
                                        <div>
                                            <div class="panel-title mb-0">Bài đăng cộng đồng mới</div>
                                            <div class="panel-subtitle">3 bài đăng mới nhất từ cộng đồng</div>
                                        </div>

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
                                                <th>Ngày tạo</th>
                                                <th>Trạng thái</th>
                                                <th>Hành động</th>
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

                                                            <td class="muted">${post.authorName}</td>
                                                            <td class="muted">${post.createdAtFormatted}</td>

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
                                                                        <span class="badge-soft badge-expired">${post.status}</span>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </td>

                                                            <td>
                                                                <div class="action-icons">
                                                                    <a href="${pageContext.request.contextPath}/admin/blog-detail?id=${post.postId}"
                                                                       class="text-decoration-none text-secondary"
                                                                       title="Xem chi tiết">
                                                                        <i class="bi bi-eye"></i>
                                                                    </a>
                                                                </div>
                                                            </td>
                                                        </tr>
                                                    </c:forEach>
                                                </c:when>

                                                <c:otherwise>
                                                    <tr>
                                                        <td colspan="5" class="text-center text-muted py-4">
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

    </body>
</html>