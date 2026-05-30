<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

            <!DOCTYPE html>
            <html lang="vi">

            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Tìm việc làm IT</title>
                <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
                <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css"
                    rel="stylesheet">
                <style>
                    /* ===== LAYOUT ===== */
                    body {
                        background: #f4f6fb !important;
                    }

                    .jobs-layout {
                        display: flex;
                        gap: 24px;
                        max-width: 1380px;
                        margin: 0 auto;
                        padding: 28px 20px 40px;
                        align-items: flex-start;
                    }

                    /* ===== SIDEBAR ===== */
                    .filter-sidebar {
                        width: 272px;
                        flex-shrink: 0;
                        background: #ffffff;
                        border-radius: 16px;
                        border: 1px solid #e4e8f0;
                        box-shadow: 0 2px 16px rgba(30, 40, 90, 0.07);
                        position: sticky;
                        top: 76px;
                        max-height: calc(100vh - 96px);
                        display: flex;
                        flex-direction: column;
                        overflow: hidden;
                    }

                    .sidebar-top {
                        padding: 18px 20px 14px;
                        border-bottom: 1px solid #f0f2f8;
                        display: flex;
                        align-items: center;
                        justify-content: space-between;
                        background: linear-gradient(135deg, #f0f4ff 0%, #fff 100%);
                        flex-shrink: 0;
                    }

                    .sidebar-title {
                        font-size: 14px;
                        font-weight: 700;
                        color: #1e2a4a;
                        display: flex;
                        align-items: center;
                        gap: 8px;
                        margin: 0;
                    }

                    .sidebar-title .icon-wrap {
                        width: 30px;
                        height: 30px;
                        background: linear-gradient(135deg, #2563eb, #4f46e5);
                        border-radius: 8px;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        color: white;
                        font-size: 14px;
                    }

                    .btn-reset {
                        font-size: 12px;
                        color: #6b7280;
                        background: none;
                        border: none;
                        cursor: pointer;
                        padding: 4px 10px;
                        border-radius: 6px;
                        transition: all 0.2s;
                        font-weight: 500;
                    }

                    .btn-reset:hover {
                        color: #ef4444;
                        background: #fef2f2;
                    }

                    /* Scrollable body */
                    .sidebar-scroll {
                        flex: 1;
                        overflow-y: auto;
                        overflow-x: hidden;
                        scrollbar-width: thin;
                        scrollbar-color: #d1d5db transparent;
                    }

                    .sidebar-scroll::-webkit-scrollbar {
                        width: 3px;
                    }

                    .sidebar-scroll::-webkit-scrollbar-thumb {
                        background: #d1d5db;
                        border-radius: 4px;
                    }

                    .sidebar-scroll::-webkit-scrollbar-thumb:hover {
                        background: #9ca3af;
                    }

                    .filter-group {
                        padding: 16px 20px;
                        border-bottom: 1px solid #f0f2f8;
                    }

                    .filter-group:last-child {
                        border-bottom: none;
                    }

                    .filter-group-label {
                        font-size: 11px;
                        font-weight: 700;
                        text-transform: uppercase;
                        letter-spacing: 0.06em;
                        color: #9ca3af;
                        margin-bottom: 10px;
                        display: flex;
                        align-items: center;
                        gap: 6px;
                    }

                    .filter-group-label i {
                        font-size: 13px;
                        color: #4f46e5;
                    }

                    .filter-input-box {
                        position: relative;
                    }

                    .filter-input-box input,
                    .filter-input-box select {
                        width: 100%;
                        padding: 9px 34px 9px 12px;
                        font-size: 13.5px;
                        border: 1.5px solid #e4e8f0;
                        border-radius: 10px;
                        background: #f8fafc;
                        color: #374151;
                        outline: none;
                        transition: all 0.2s;
                        font-family: 'Rubik', sans-serif;
                        -webkit-appearance: auto;
                        appearance: auto;
                    }

                    .filter-input-box input:focus,
                    .filter-input-box select:focus {
                        border-color: #2563eb;
                        background: #fff;
                        box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
                    }

                    .filter-input-box .clear-btn {
                        position: absolute;
                        right: 8px;
                        top: 50%;
                        transform: translateY(-50%);
                        background: none;
                        border: none;
                        color: #9ca3af;
                        cursor: pointer;
                        font-size: 12px;
                        padding: 4px;
                        border-radius: 4px;
                        line-height: 1;
                        transition: color 0.2s;
                    }

                    .filter-input-box .clear-btn:hover {
                        color: #374151;
                    }

                    .sidebar-bottom {
                        padding: 16px 20px;
                        border-top: 1px solid #f0f2f8;
                        flex-shrink: 0;
                        background: #fff;
                    }

                    .btn-apply {
                        width: 100%;
                        padding: 11px;
                        background: linear-gradient(135deg, #2563eb 0%, #4f46e5 100%);
                        color: #fff;
                        border: none;
                        border-radius: 12px;
                        font-size: 14px;
                        font-weight: 700;
                        cursor: pointer;
                        letter-spacing: 0.01em;
                        box-shadow: 0 4px 14px rgba(37, 99, 235, 0.3);
                        transition: all 0.2s;
                    }

                    .btn-apply:hover {
                        transform: translateY(-1px);
                        box-shadow: 0 6px 18px rgba(37, 99, 235, 0.4);
                    }

                    .btn-apply:active {
                        transform: translateY(0);
                    }

                    /* ===== MAIN CONTENT ===== */
                    .jobs-content {
                        flex: 1;
                        min-width: 0;
                    }

                    .page-hero {
                        background: linear-gradient(135deg, #1e3a8a 0%, #2563eb 50%, #4f46e5 100%);
                        border-radius: 16px;
                        padding: 28px 32px;
                        margin-bottom: 20px;
                        color: #fff;
                        position: relative;
                        overflow: hidden;
                    }

                    .page-hero::before {
                        content: '';
                        position: absolute;
                        top: -30px;
                        right: -30px;
                        width: 200px;
                        height: 200px;
                        background: rgba(255, 255, 255, 0.06);
                        border-radius: 50%;
                    }

                    .page-hero::after {
                        content: '';
                        position: absolute;
                        bottom: -40px;
                        right: 80px;
                        width: 120px;
                        height: 120px;
                        background: rgba(255, 255, 255, 0.04);
                        border-radius: 50%;
                    }

                    .page-hero h1 {
                        font-size: 24px;
                        font-weight: 800;
                        margin: 0 0 6px;
                        letter-spacing: -0.02em;
                    }

                    .page-hero p {
                        margin: 0;
                        font-size: 14px;
                        opacity: 0.85;
                    }

                    .hero-badge {
                        display: inline-flex;
                        align-items: center;
                        gap: 6px;
                        background: rgba(255, 255, 255, 0.15);
                        backdrop-filter: blur(6px);
                        border: 1px solid rgba(255, 255, 255, 0.25);
                        border-radius: 20px;
                        padding: 5px 14px;
                        font-size: 13px;
                        font-weight: 600;
                        margin-bottom: 12px;
                    }

                    /* Active Filter Chips */
                    .chips-bar {
                        display: flex;
                        flex-wrap: wrap;
                        gap: 8px;
                        align-items: center;
                        margin-bottom: 16px;
                        padding: 12px 16px;
                        background: #fff;
                        border-radius: 12px;
                        border: 1px solid #e4e8f0;
                    }

                    .chip-label {
                        font-size: 12px;
                        color: #9ca3af;
                        font-weight: 500;
                    }

                    .chip {
                        display: inline-flex;
                        align-items: center;
                        gap: 4px;
                        padding: 5px 10px 5px 12px;
                        border-radius: 20px;
                        font-size: 12.5px;
                        font-weight: 500;
                        border: 1.5px solid;
                        cursor: default;
                    }

                    .chip-blue {
                        background: #eff6ff;
                        border-color: #bfdbfe;
                        color: #1d4ed8;
                    }

                    .chip-gray {
                        background: #f8fafc;
                        border-color: #e2e8f0;
                        color: #475569;
                    }

                    .chip button {
                        background: none;
                        border: none;
                        cursor: pointer;
                        color: inherit;
                        padding: 0;
                        opacity: 0.5;
                        display: flex;
                        align-items: center;
                        font-size: 13px;
                        transition: opacity 0.15s;
                        line-height: 1;
                    }

                    .chip button:hover {
                        opacity: 1;
                    }

                    /* Results bar */
                    .results-bar {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-bottom: 16px;
                    }

                    .results-count {
                        font-size: 13.5px;
                        color: #6b7280;
                    }

                    .results-count strong {
                        color: #1e2a4a;
                    }

                    /* View toggle */
                    .view-toggle {
                        display: flex;
                        gap: 4px;
                    }

                    .view-btn {
                        width: 34px;
                        height: 34px;
                        border: 1.5px solid #e4e8f0;
                        background: #fff;
                        border-radius: 8px;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        cursor: pointer;
                        color: #9ca3af;
                        font-size: 16px;
                        transition: all 0.2s;
                    }

                    .view-btn.active,
                    .view-btn:hover {
                        background: #eff6ff;
                        border-color: #bfdbfe;
                        color: #2563eb;
                    }

                    /* ===== JOB CARDS ===== */
                    .job-card {
                        background: #fff;
                        border-radius: 14px;
                        border: 1.5px solid #e8ecf4;
                        padding: 20px;
                        display: flex;
                        flex-direction: column;
                        gap: 14px;
                        cursor: pointer;
                        transition: all 0.22s ease;
                        height: 100%;
                        position: relative;
                        overflow: hidden;
                    }

                    .job-card::before {
                        content: '';
                        position: absolute;
                        top: 0;
                        left: 0;
                        right: 0;
                        height: 3px;
                        background: linear-gradient(90deg, #2563eb, #4f46e5);
                        opacity: 0;
                        transition: opacity 0.22s;
                    }

                    .job-card:hover {
                        border-color: #bfdbfe;
                        box-shadow: 0 8px 30px rgba(37, 99, 235, 0.12);
                        transform: translateY(-3px);
                    }

                    .job-card:hover::before {
                        opacity: 1;
                    }

                    .job-card-top {
                        display: flex;
                        align-items: flex-start;
                        gap: 14px;
                    }

                    .company-logo {
                        width: 52px;
                        height: 52px;
                        border-radius: 12px;
                        border: 1.5px solid #e4e8f0;
                        background: #f8fafc;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        overflow: hidden;
                        flex-shrink: 0;
                    }

                    .company-logo img {
                        width: 44px;
                        height: 44px;
                        object-fit: contain;
                    }

                    .job-info {
                        flex: 1;
                        min-width: 0;
                    }

                    .job-title {
                        font-size: 15px;
                        font-weight: 700;
                        color: #111827;
                        margin: 0 0 4px;
                        white-space: nowrap;
                        overflow: hidden;
                        text-overflow: ellipsis;
                    }

                    .company-name {
                        font-size: 13px;
                        color: #6b7280;
                        margin: 0;
                        white-space: nowrap;
                        overflow: hidden;
                        text-overflow: ellipsis;
                    }

                    .job-tags {
                        display: flex;
                        flex-wrap: wrap;
                        gap: 6px;
                    }

                    .job-tag {
                        display: inline-flex;
                        align-items: center;
                        gap: 4px;
                        padding: 4px 10px;
                        background: #f4f6fb;
                        border-radius: 6px;
                        font-size: 12px;
                        color: #475569;
                        font-weight: 500;
                        border: 1px solid #e8ecf4;
                    }

                    .job-tag i {
                        font-size: 11px;
                        color: #94a3b8;
                    }

                    .btn-view-detail {
                        display: block;
                        text-align: center;
                        padding: 9px;
                        background: linear-gradient(135deg, #eff6ff, #f0f0ff);
                        color: #2563eb;
                        border-radius: 10px;
                        font-size: 13.5px;
                        font-weight: 600;
                        text-decoration: none;
                        border: 1.5px solid #bfdbfe;
                        transition: all 0.2s;
                        margin-top: auto;
                    }

                    .btn-view-detail:hover {
                        background: linear-gradient(135deg, #2563eb, #4f46e5);
                        color: #fff;
                        border-color: transparent;
                        box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
                    }

                    /* Empty state */
                    .empty-state {
                        text-align: center;
                        padding: 60px 24px;
                        background: #fff;
                        border-radius: 16px;
                        border: 1.5px dashed #e4e8f0;
                    }

                    .empty-icon {
                        width: 72px;
                        height: 72px;
                        background: #f4f6fb;
                        border-radius: 50%;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        margin: 0 auto 16px;
                        font-size: 32px;
                        color: #9ca3af;
                    }

                    /* Pagination */
                    .pagination .page-link {
                        border-radius: 8px !important;
                        margin: 0 2px;
                        border: 1.5px solid #e4e8f0;
                        color: #374151;
                        font-weight: 500;
                        font-size: 13.5px;
                        padding: 7px 14px;
                        transition: all 0.18s;
                    }

                    .pagination .page-item.active .page-link {
                        background: linear-gradient(135deg, #2563eb, #4f46e5);
                        border-color: transparent;
                        box-shadow: 0 3px 10px rgba(37, 99, 235, 0.3);
                    }

                    .pagination .page-link:hover:not(.active) {
                        background: #eff6ff;
                        border-color: #bfdbfe;
                        color: #2563eb;
                    }

                    /* Mobile toggle */
                    .mobile-sidebar-btn {
                        display: none;
                        position: fixed;
                        bottom: 20px;
                        left: 50%;
                        transform: translateX(-50%);
                        z-index: 1040;
                        background: linear-gradient(135deg, #2563eb, #4f46e5);
                        color: #fff;
                        border: none;
                        border-radius: 28px;
                        padding: 12px 24px;
                        font-size: 14px;
                        font-weight: 700;
                        box-shadow: 0 6px 20px rgba(37, 99, 235, 0.4);
                        cursor: pointer;
                        align-items: center;
                        gap: 8px;
                        white-space: nowrap;
                    }

                    .sidebar-overlay {
                        display: none;
                        position: fixed;
                        inset: 0;
                        background: rgba(15, 23, 42, 0.5);
                        z-index: 1045;
                        backdrop-filter: blur(3px);
                    }

                    .sidebar-overlay.show {
                        display: block;
                    }

                    @media (max-width: 991.98px) {
                        .jobs-layout {
                            flex-direction: column;
                            padding: 16px;
                        }

                        .filter-sidebar {
                            position: fixed;
                            top: 0;
                            left: 0;
                            bottom: 0;
                            width: 290px;
                            max-height: 100vh;
                            border-radius: 0 20px 20px 0;
                            z-index: 1050;
                            transform: translateX(-100%);
                            transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
                            box-shadow: 6px 0 24px rgba(0, 0, 0, 0.15);
                        }

                        .filter-sidebar.open {
                            transform: translateX(0);
                        }

                        .mobile-sidebar-btn {
                            display: inline-flex;
                        }

                        .jobs-content {
                            width: 100%;
                        }
                    }

                    @media (min-width: 992px) {
                        .mobile-sidebar-btn {
                            display: none !important;
                        }
                    }
                </style>
            </head>

            <body>
                <%@ include file="./../public/header.jsp" %>

                    <div class="jobs-layout">

                        <!-- ========== SIDEBAR ========== -->
                        <aside class="filter-sidebar" id="filterSidebar">
                            <form id="searchForm" action="jobs" method="GET">

                                <!-- Header -->
                                <div class="sidebar-top">
                                    <div class="sidebar-title">
                                        <div class="icon-wrap"><i class="bi bi-sliders2"></i></div>
                                        Bộ lọc
                                    </div>
                                    <button type="button" class="btn-reset" onclick="clearAllFilters()">
                                        <i class="bi bi-arrow-counterclockwise me-1"></i>Xóa tất cả
                                    </button>
                                </div>

                                <!-- Scrollable body -->
                                <div class="sidebar-scroll">

                                    <!-- Keyword -->
                                    <div class="filter-group">
                                        <div class="filter-group-label">
                                            <i class="bi bi-search"></i>Từ khóa tìm kiếm
                                        </div>
                                        <div class="filter-input-box">
                                            <input type="text" name="keyword" id="keywordInput"
                                                placeholder="Tên công việc, kỹ năng..." value="${param.keyword}">
                                            <c:if test="${not empty param.keyword}">
                                                <button type="button" class="clear-btn"
                                                    onclick="clearInput('keywordInput')">
                                                    <i class="bi bi-x-lg"></i>
                                                </button>
                                            </c:if>
                                        </div>
                                    </div>

                                    <!-- Location -->
                                    <div class="filter-group">
                                        <div class="filter-group-label">
                                            <i class="bi bi-geo-alt-fill"></i>Địa điểm làm việc
                                        </div>
                                        <div class="filter-input-box">
                                            <select name="location" id="locationSelect">
                                                <option value="">Tất cả địa điểm</option>
                                                <c:forEach items="${locationOptions}" var="loc">
                                                    <option value="${loc}" ${param.location==loc ? 'selected' : '' }>
                                                        ${loc}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </div>

                                    <!-- Experience -->
                                    <div class="filter-group">
                                        <div class="filter-group-label">
                                            <i class="bi bi-briefcase-fill"></i>Kinh nghiệm
                                        </div>
                                        <div class="filter-input-box">
                                            <select name="experience" id="experienceSelect">
                                                <option value="">Tất cả kinh nghiệm</option>
                                                <c:forEach items="${jobExperience}" var="exp">
                                                    <option value="${exp}" ${param.experience==exp ? 'selected' : '' }>
                                                        ${exp.getValue()}
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </div>

                                    <!-- Level -->
                                    <div class="filter-group">
                                        <div class="filter-group-label">
                                            <i class="bi bi-bar-chart-fill"></i>Cấp bậc
                                        </div>
                                        <div class="filter-input-box">
                                            <select name="level" id="levelSelect">
                                                <option value="">Tất cả cấp bậc</option>
                                                <c:forEach items="${jobLevel}" var="lvl">
                                                    <option value="${lvl}" ${param.level==lvl ? 'selected' : '' }>
                                                        ${lvl.getValue()}
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </div>

                                    <!-- Salary -->
                                    <div class="filter-group">
                                        <div class="filter-group-label">
                                            <i class="bi bi-cash-stack"></i>Mức lương
                                        </div>
                                        <div class="filter-input-box">
                                            <select name="salary" id="salarySelect">
                                                <option value="">Tất cả mức lương</option>
                                                <c:forEach items="${jobSalary}" var="sal">
                                                    <option value="${sal}" ${param.salary==sal ? 'selected' : '' }>
                                                        ${sal.getValue()}</option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                    </div>

                                </div><!-- /sidebar-scroll -->

                                <!-- Footer -->
                                <div class="sidebar-bottom">
                                    <button type="submit" class="btn-apply">
                                        <i class="bi bi-search me-2"></i>Tìm kiếm việc làm
                                    </button>
                                </div>

                            </form>
                        </aside>

                        <!-- Mobile Overlay -->
                        <div class="sidebar-overlay" id="sidebarOverlay" onclick="closeMobileSidebar()"></div>

                        <!-- ========== MAIN CONTENT ========== -->
                        <main class="jobs-content">

                            <!-- Hero -->
                            <div class="page-hero">
                                <div class="hero-badge">
                                    <i class="bi bi-lightning-charge-fill"></i>
                                    IT Jobs
                                </div>
                                <h1>Tìm việc làm IT</h1>
                                <p>${fn:length(totalJobs)} cơ hội việc làm IT đang chờ bạn khám phá</p>
                            </div>

                            <!-- Active Chips -->
                            <c:if
                                test="${not empty param.keyword or not empty param.location or not empty param.experience or not empty param.level or not empty param.salary}">
                                <div class="chips-bar">
                                    <span class="chip-label me-1">Đang lọc:</span>
                                    <c:if test="${not empty param.keyword}">
                                        <span class="chip chip-blue">
                                            <i class="bi bi-search" style="font-size:11px;"></i>${param.keyword}
                                            <button type="button" onclick="removeFilter('keywordInput')" title="Xóa"><i
                                                    class="bi bi-x"></i></button>
                                        </span>
                                    </c:if>
                                    <c:if test="${not empty param.location}">
                                        <span class="chip chip-gray">
                                            <i class="bi bi-geo-alt" style="font-size:11px;"></i>${param.location}
                                            <button type="button" onclick="removeFilter('locationSelect')"
                                                title="Xóa"><i class="bi bi-x"></i></button>
                                        </span>
                                    </c:if>
                                    <c:if test="${not empty param.experience}">
                                        <span class="chip chip-gray">
                                            <i class="bi bi-briefcase" style="font-size:11px;"></i>${param.experience}
                                            <button type="button" onclick="removeFilter('experienceSelect')"
                                                title="Xóa"><i class="bi bi-x"></i></button>
                                        </span>
                                    </c:if>
                                    <c:if test="${not empty param.level}">
                                        <span class="chip chip-gray">
                                            <i class="bi bi-bar-chart" style="font-size:11px;"></i>${param.level}
                                            <button type="button" onclick="removeFilter('levelSelect')" title="Xóa"><i
                                                    class="bi bi-x"></i></button>
                                        </span>
                                    </c:if>
                                    <c:if test="${not empty param.salary}">
                                        <span class="chip chip-gray">
                                            <i class="bi bi-cash" style="font-size:11px;"></i>${param.salary}
                                            <button type="button" onclick="removeFilter('salarySelect')" title="Xóa"><i
                                                    class="bi bi-x"></i></button>
                                        </span>
                                    </c:if>
                                </div>
                            </c:if>

                            <!-- Results bar -->
                            <div class="results-bar">
                                <p class="results-count mb-0">
                                    Hiển thị <strong>${fn:length(pagedJobs)}</strong> /
                                    <strong>${fn:length(totalJobs)}</strong> việc làm
                                </p>
                                <div class="view-toggle">
                                    <button type="button" class="view-btn active" id="btnGrid"
                                        onclick="setViewMode('grid')" title="Lưới">
                                        <i class="bi bi-grid-3x3-gap-fill"></i>
                                    </button>
                                    <button type="button" class="view-btn" id="btnList" onclick="setViewMode('list')"
                                        title="Danh sách">
                                        <i class="bi bi-list-ul"></i>
                                    </button>
                                </div>
                            </div>

                            <!-- Job Cards -->
                            <c:choose>
                                <c:when test="${not empty pagedJobs}">
                                    <div class="row row-cols-1 row-cols-md-2 row-cols-xl-3 g-3" id="jobContainer">
                                        <c:forEach items="${pagedJobs}" var="job">
                                            <div class="col">
                                                <div class="job-card">

                                                    <div class="job-card-top">
                                                        <div class="company-logo">
                                                            <img src="${companyDAO.getDetailCompany(job.companyId).getLogoUrl()}"
                                                                alt="logo"
                                                                onerror="this.parentElement.innerHTML='<i class=\'bi bi-building\' style=\'font-size:22px;color:#9ca3af;\'></i>'">
                                                        </div>
                                                        <div class="job-info">
                                                            <p class="job-title">${job.title}</p>
                                                            <p class="company-name">
                                                                <i class="bi bi-building me-1"
                                                                    style="font-size:11px;"></i>
                                                                ${companyDAO.getDetailCompany(job.companyId).getCompanyName()}
                                                            </p>
                                                        </div>
                                                    </div>

                                                    <div class="job-tags">
                                                        <span class="job-tag">
                                                            <i class="bi bi-geo-alt-fill"></i>${job.location}
                                                        </span>
                                                        <span class="job-tag">
                                                            <i
                                                                class="bi bi-briefcase-fill"></i>${job.experience.getValue()}
                                                        </span>
                                                        <span class="job-tag">
                                                            <i class="bi bi-cash-stack"></i>${job.salary.getValue()}
                                                        </span>
                                                    </div>

                                                    <a class="btn-view-detail" href="job-detail?id=${job.jobId}">
                                                        Xem chi tiết <i class="bi bi-arrow-right ms-1"></i>
                                                    </a>

                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="empty-state">
                                        <div class="empty-icon">
                                            <i class="bi bi-search"></i>
                                        </div>
                                        <h5 style="color:#374151;font-weight:700;margin-bottom:8px;">Không tìm thấy việc
                                            làm</h5>
                                        <p style="color:#9ca3af;font-size:14px;margin-bottom:20px;">Hãy thử thay đổi từ
                                            khóa hoặc điều chỉnh bộ lọc</p>
                                        <button type="button" onclick="clearAllFilters()"
                                            style="padding:9px 24px;background:linear-gradient(135deg,#2563eb,#4f46e5);color:#fff;border:none;border-radius:10px;font-weight:600;cursor:pointer;font-size:14px;">
                                            <i class="bi bi-arrow-counterclockwise me-2"></i>Xóa bộ lọc
                                        </button>
                                    </div>
                                </c:otherwise>
                            </c:choose>

                            <!-- Pagination -->
                            <c:if test="${totalPages > 0}">
                                <div class="d-flex justify-content-center mt-4">
                                    <nav>
                                        <ul class="pagination gap-1">
                                            <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                                <a class="page-link"
                                                    href="${pageContext.request.contextPath}/jobs?page=${currentPage - 1}&keyword=${searchQuery}&location=${param.location}&experience=${param.experience}&level=${param.level}&salary=${param.salary}">
                                                    <i class="bi bi-chevron-left" style="font-size:12px;"></i>
                                                </a>
                                            </li>
                                            <c:forEach begin="1" end="${totalPages}" var="i">
                                                <li class="page-item ${currentPage == i ? 'active' : ''}">
                                                    <a class="page-link"
                                                        href="${pageContext.request.contextPath}/jobs?page=${i}&keyword=${searchQuery}&location=${param.location}&experience=${param.experience}&level=${param.level}&salary=${param.salary}">
                                                        ${i}
                                                    </a>
                                                </li>
                                            </c:forEach>
                                            <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                                <a class="page-link"
                                                    href="${pageContext.request.contextPath}/jobs?page=${currentPage + 1}&keyword=${searchQuery}&location=${param.location}&experience=${param.experience}&level=${param.level}&salary=${param.salary}">
                                                    <i class="bi bi-chevron-right" style="font-size:12px;"></i>
                                                </a>
                                            </li>
                                        </ul>
                                    </nav>
                                </div>
                            </c:if>

                        </main><!-- /jobs-content -->
                    </div><!-- /jobs-layout -->

                    <!-- Mobile filter button -->
                    <button class="mobile-sidebar-btn" id="mobileFilterBtn" onclick="openMobileSidebar()">
                        <i class="bi bi-sliders2"></i> Bộ lọc
                    </button>

                    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
                    <script>
                        function removeFilter(id) {
                            document.getElementById(id).value = '';
                            document.getElementById('searchForm').submit();
                        }

                        function clearInput(id) {
                            document.getElementById(id).value = '';
                            document.getElementById('searchForm').submit();
                        }

                        function clearAllFilters() {
                            ['keywordInput', 'locationSelect', 'experienceSelect', 'levelSelect', 'salarySelect']
                                .forEach(id => { document.getElementById(id).value = ''; });
                            window.location.href = window.location.pathname;
                        }

                        function setViewMode(mode) {
                            const container = document.getElementById('jobContainer');
                            const btnGrid = document.getElementById('btnGrid');
                            const btnList = document.getElementById('btnList');
                            if (!container) return;
                            if (mode === 'grid') {
                                container.className = 'row row-cols-1 row-cols-md-2 row-cols-xl-3 g-3';
                                btnGrid.classList.add('active');
                                btnList.classList.remove('active');
                            } else {
                                container.className = 'row row-cols-1 g-3';
                                btnList.classList.add('active');
                                btnGrid.classList.remove('active');
                            }
                        }

                        function openMobileSidebar() {
                            document.getElementById('filterSidebar').classList.add('open');
                            document.getElementById('sidebarOverlay').classList.add('show');
                            document.body.style.overflow = 'hidden';
                        }

                        function closeMobileSidebar() {
                            document.getElementById('filterSidebar').classList.remove('open');
                            document.getElementById('sidebarOverlay').classList.remove('show');
                            document.body.style.overflow = '';
                        }
                    </script>
                    <%@ include file="./../public/notify.jsp" %>
            </body>

            </html>