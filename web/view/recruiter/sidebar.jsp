<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="sidebarUser" value="${not empty requestScope.currentUser ? requestScope.currentUser : sessionScope.user}" />
<c:set var="sidebarAvatarUrl" value="${sidebarUser.avatarUrl}" />
<c:set var="isRecruiterDashboardPage" value="${activeMenu eq 'recruiter-dashboard' or pageContext.request.requestURI.contains('/recruiter/dashboard')}" />
<c:set var="isRecruiterProfilePage" value="${pageContext.request.requestURI.contains('/recruiter/profile')}" />
<c:set var="isRecruiterJobPage" value="${pageContext.request.requestURI.contains('job') || pageContext.request.requestURI.contains('/recruiter/detail-job') || pageContext.request.requestURI.contains('/createjob')}" />
<c:set var="isRecruiterCompanyPage" value="${pageContext.request.requestURI.contains('company')}" />
<c:set var="isRecruiterCvPage" value="${pageContext.request.requestURI.contains('cv/find')}" />
<c:set var="isRecruiterPackagePage" value="${activeMenu eq 'recruiter-packages' or pageContext.request.requestURI.contains('/packagesRecruiter')}" />
<c:set var="isRecruiterNotificationPage" value="${activeMenu eq 'notifications' or pageContext.request.requestURI.contains('/recruiter/noti-list')}" />
<c:choose>
    <c:when test="${not empty sidebarAvatarUrl and (fn:startsWith(sidebarAvatarUrl, 'http://') or fn:startsWith(sidebarAvatarUrl, 'https://'))}">
        <c:set var="sidebarAvatarSrc" value="${sidebarAvatarUrl}" />
    </c:when>
    <c:when test="${not empty sidebarAvatarUrl and fn:startsWith(sidebarAvatarUrl, '/')}">
        <c:set var="sidebarAvatarSrc" value="${pageContext.request.contextPath}${sidebarAvatarUrl}" />
    </c:when>
    <c:when test="${not empty sidebarAvatarUrl}">
        <c:set var="sidebarAvatarSrc" value="${pageContext.request.contextPath}/${sidebarAvatarUrl}" />
    </c:when>
</c:choose>

<style>
    .sidebar {
        background: #ffffff;
        border-right: 1px solid #e2e8f0;
        box-shadow: 10px 0 30px rgba(15, 23, 42, 0.035);
    }

    .sidebar-header {
        height: 76px;
        padding: 0 18px !important;
        border-bottom: 1px solid #eef2f7;
    }

    .sidebar-header .d-flex {
        min-width: 0;
    }

    .logo-box {
        width: 42px;
        height: 42px;
        border-radius: 14px;
        background: #eff6ff;
        color: #2563eb;
        box-shadow: inset 0 0 0 1px #dbeafe;
    }

    .brand-text {
        min-width: 0;
    }

    .brand-text .fw-bold {
        color: #0f172a;
        font-size: 15px;
        line-height: 1.25;
        letter-spacing: 0;
    }

    .brand-text small {
        color: #64748b !important;
        font-size: 12px;
        font-weight: 500;
    }

    .sidebar-header .btn {
        width: 34px;
        height: 34px;
        border: 1px solid #e2e8f0;
        border-radius: 11px;
        background: #ffffff;
        color: #64748b;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        padding: 0;
        transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease, transform 0.18s ease;
    }

    .sidebar-header .btn:hover {
        background: #f8fafc;
        border-color: #cbd5e1;
        color: #2563eb;
        transform: translateY(-1px);
    }

    .sidebar-menu {
        display: flex;
        flex: 1;
        flex-direction: column;
        padding: 18px 14px;
    }

    .sidebar .nav-link {
        min-height: 48px;
        border: 1px solid transparent;
        border-radius: 12px;
        color: #475569;
        display: flex;
        align-items: center;
        gap: 12px;
        font-size: 14px;
        font-weight: 600;
        line-height: 1.25;
        margin-bottom: 8px;
        padding: 12px 14px;
        transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease, transform 0.18s ease, box-shadow 0.18s ease;
    }

    .sidebar .nav-link:hover {
        background: #f8fafc;
        border-color: #e2e8f0;
        color: #0f172a;
        transform: translateX(2px);
    }

    .sidebar .nav-link.active,
    .sidebar-menu .nav-link.active {
        background: #eff6ff;
        border-color: #bfdbfe;
        color: #2563eb;
        box-shadow: 0 8px 18px rgba(37, 99, 235, 0.08);
    }

    .sidebar .nav-link i {
        color: inherit;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-size: 18px;
        min-width: 22px;
        width: 22px;
    }

    .menu-text {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .avatar-admin {
        width: 42px;
        height: 42px;
        border: 1px solid #dbeafe;
        border-radius: 50%;
        background: #eff6ff;
        color: #2563eb;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        font-size: 15px;
        font-weight: 700;
        overflow: hidden;
        box-shadow: 0 8px 18px rgba(37, 99, 235, 0.08);
    }

    .avatar-admin-img {
        display: block;
        width: 100%;
        height: 100%;
        object-fit: cover;
    }

    .sidebar-footer {
        background: linear-gradient(180deg, #ffffff 0%, #f8fafc 100%);
        border-top: 1px solid #eef2f7 !important;
        overflow: visible;
        padding: 16px !important;
        position: relative;
    }

    .sidebar-footer .account-trigger {
        border: 1px solid transparent;
        border-radius: 14px !important;
        min-height: 62px;
        padding: 10px !important;
        transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease, box-shadow 0.18s ease !important;
    }

    .sidebar-footer .account-trigger:hover {
        background: #f8fafc;
        border-color: #e2e8f0;
        box-shadow: 0 8px 18px rgba(15, 23, 42, 0.05);
    }

    .sidebar-footer .account-trigger.active {
        background: #eff6ff;
        border-color: #bfdbfe;
        color: #2563eb;
        box-shadow: 0 8px 18px rgba(37, 99, 235, 0.08);
    }

    .user-info {
        min-width: 0;
    }

    .user-info .fw-semibold.small {
        color: #0f172a;
        font-size: 13px;
        line-height: 1.25;
        max-width: 150px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .user-info small {
        color: #64748b !important;
        display: block;
        font-size: 12px;
        line-height: 1.3;
        max-width: 150px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .sidebar-footer .dropdown-menu {
        border: 1px solid #e2e8f0 !important;
        border-radius: 16px !important;
        max-width: 100%;
        overflow: hidden;
        z-index: 2000;
        box-shadow: 0 18px 45px rgba(15, 23, 42, 0.14) !important;
    }

    .sidebar-footer .dropdown-menu > li:first-child .fw-semibold {
        color: #0f172a;
        line-height: 1.3;
        overflow-wrap: anywhere;
        white-space: normal;
    }

    .sidebar-footer .dropdown-menu > li:first-child small {
        color: #64748b !important;
        display: block;
        max-width: 100%;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .sidebar-footer .dropdown-item {
        color: #334155;
        font-size: 14px;
        font-weight: 500;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        transition: background 0.18s ease, color 0.18s ease;
    }

    .sidebar-footer .dropdown-item:hover {
        background: #f8fafc;
        color: #0f172a;
    }

    .sidebar-footer .dropdown-item.active {
        background: #eff6ff;
        color: #2563eb;
        font-weight: 600;
    }

    .sidebar.collapsed .sidebar-header {
        padding: 0 10px !important;
    }

    .sidebar.collapsed .logo-box {
        width: 36px;
        height: 36px;
        border-radius: 12px;
    }

    .sidebar.collapsed .sidebar-header .btn {
        width: 32px;
        height: 32px;
    }

    .sidebar.collapsed .sidebar-menu {
        align-items: center;
        padding: 18px 12px;
    }

    .sidebar.collapsed .nav-link {
        height: 48px;
        justify-content: center;
        margin-left: auto;
        margin-right: auto;
        padding: 0;
        width: 48px;
    }

    .sidebar.collapsed .sidebar-footer {
        padding: 16px 12px !important;
    }

    .sidebar.collapsed .account-trigger {
        justify-content: center;
        min-height: 50px;
        padding: 4px !important;
    }

    .sidebar.collapsed .account-trigger > .bi {
        display: none;
    }

    .sidebar.collapsed .sidebar-footer .dropdown {
        position: relative;
        width: 100%;
    }

    .sidebar.collapsed .sidebar-footer .dropdown-menu {
        box-sizing: border-box;
        max-width: 220px;
        min-width: 200px;
        overflow: hidden;
        padding: 10px !important;
        width: 220px !important;
        z-index: 1080;
    }

    .sidebar.collapsed .sidebar-footer .dropdown-menu * {
        box-sizing: border-box;
    }

    .sidebar.collapsed .sidebar-footer .dropdown-menu > li:first-child {
        overflow: hidden;
        padding-left: 10px !important;
        padding-right: 10px !important;
    }

    .sidebar.collapsed .sidebar-footer .dropdown-menu > li:first-child .fw-semibold {
        max-width: 178px;
        overflow-wrap: anywhere;
        white-space: normal;
    }

    .sidebar.collapsed .sidebar-footer .dropdown-menu > li:first-child small {
        max-width: 178px;
    }

    .sidebar.collapsed .sidebar-footer .dropdown-item {
        max-width: 100%;
        padding-left: 10px !important;
        padding-right: 10px !important;
    }

    @media (max-width: 991px) {
        .sidebar {
            box-shadow: 16px 0 45px rgba(15, 23, 42, 0.14);
        }
    }
</style>
<style>

            body {
                background: #f8fafc;
                overflow-x: hidden;
            }

            /* WRAPPER */
            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            /* SIDEBAR */
            .sidebar {
                width: 280px;
                background: #fff;
                border-right: 1px solid #e5e7eb;
                display: flex;
                flex-direction: column;
                transition: .25s ease;
                position: sticky;
                top: 0;
                height: 100vh;
                z-index: 1000;
            }

            .sidebar.collapsed {
                width: 90px;
            }

            .sidebar-header {
                height: 72px;
                border-bottom: 1px solid #f1f5f9;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }

            .logo-box {
                width: 42px;
                height: 42px;
                border-radius: 14px;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 18px;
            }

            .sidebar-menu {
                flex: 1;
                padding: 20px 16px;
            }

            .sidebar .nav-link {
                display: flex;
                align-items: center;
                gap: 14px;
                padding: 13px 14px;
                border-radius: 14px;
                color: #475569;
                font-weight: 500;
                margin-bottom: 10px;
                transition: .2s ease;
            }

            .sidebar .nav-link:hover {
                background: #f8fafc;
                color: #111827;
            }

            .sidebar .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

            .sidebar .nav-link i {
                font-size: 18px;
                min-width: 20px;
            }

            .sidebar-footer {
                padding: 20px;
                border-top: 1px solid #f1f5f9;
            }

            .avatar-admin {
                width: 44px;
                height: 44px;
                border-radius: 50%;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 700;
            }

            /* COLLAPSE */
            .sidebar.collapsed .menu-text,
            .sidebar.collapsed .brand-text,
            .sidebar.collapsed .user-info {
                display: none;
            }

            .sidebar.collapsed .nav-link {
                justify-content: center;
            }

            .sidebar.collapsed .sidebar-footer {
                display: flex;
                justify-content: center;
            }

            /* MAIN CONTENT */
            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            /* CARD */
            .stat-card {
                cursor: pointer;
                transition: .2s ease;
                border: 2px solid transparent;
                border-radius: 18px;
            }

            .stat-card:hover {
                transform: translateY(-3px);
            }

            .stat-card.active {
                border-color: #0d6efd;
            }

            /* TABLE */
            .company-logo {
                width: 42px;
                height: 42px;
                object-fit: cover;
                border-radius: 10px;
            }

            .table td {
                vertical-align: middle;
            }

            .table th {
                white-space: nowrap;
            }

            /* MOBILE */
            @media(max-width: 991px) {

                .sidebar {
                    position: fixed;
                    left: -100%;
                }

                .sidebar.show {
                    left: 0;
                }

                .main-content {
                    width: 100%;
                }

            }

            .sidebar-menu .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

        </style>

<aside id="sidebar" class="sidebar">

    <!-- HEADER -->
    <div class="sidebar-header px-3">

        <div class="d-flex align-items-center gap-3">

            <div class="logo-box">
                <i class="bi bi-shield-lock-fill"></i>
            </div>

            <div class="brand-text">
                <div class="fw-bold">
                    Recruiter Panel
                </div>

                <small class="text-muted">
                    Nhà tuyển dụng
                </small>
            </div>

        </div>

        <button class="btn btn-light btn-sm"
                onclick="toggleSidebar()">

            <i id="collapseIcon"
               class="bi bi-chevron-left"></i>

        </button>
    </div>

    <!-- MENU -->
    <div class="sidebar-menu">
        <a href="${pageContext.request.contextPath}/recruiter/dashboard"
           class="nav-link ${isRecruiterDashboardPage ? 'active' : ''}">
            <i class="bi bi-speedometer2"></i>
            <span class="menu-text">
                Dashboard
            </span>
        </a>

        <a href="${pageContext.request.contextPath}/recruiter/job-list"
           class="nav-link ${isRecruiterJobPage ? 'active' : ''}">
            <i class="bi bi-briefcase"></i>
            <span class="menu-text">
                Quản lý tin tuyển dụng
            </span>
        </a>

        <a href="${pageContext.request.contextPath}/recruiter/detail-companies"
           class="nav-link ${isRecruiterCompanyPage ? 'active' : ''}">

            <i class="bi bi-buildings"></i>

            <span class="menu-text">
                Quản lý công ty
            </span>
        </a>

        <a href="${pageContext.request.contextPath}/recruiter/blog"
           class="nav-link ${pageContext.request.requestURI.contains('/recruiter/blog') ? 'active' : ''}">
            <i class="bi bi-people"></i>
            <span class="menu-text">
                Quản lý cộng đồng
            </span>
        </a>
        <a href="${pageContext.request.contextPath}/recruiter/find-cv"
           class="nav-link ${isRecruiterCvPage ? 'active' : ''}">
            <i class="bi bi-box-seam"></i>
            <span class="menu-text">
                Tìm CV
            </span>
        </a>
        <a href="${pageContext.request.contextPath}/recruiter/packagesRecruiter"
           class="nav-link ${isRecruiterPackagePage ? 'active' : ''}">
            <i class="bi bi-clock-history"></i>
            <span class="menu-text">
                Danh sách gói dịch vụ
            </span>
        </a>


        <a href="${pageContext.request.contextPath}/recruiter/noti-list"
           class="nav-link ${isRecruiterNotificationPage ? 'active' : ''}">
            <i class="bi bi-bell"></i>
            <span class="menu-text">
                Thông Báo
            </span>
            <c:if test="${sidebarUnreadNotifications > 0}">
                <span class="badge rounded-pill bg-danger ms-auto menu-text">
                    ${sidebarUnreadNotifications > 99 ? '99+' : sidebarUnreadNotifications}
                </span>
            </c:if>
        </a>
    </div>
    <!-- FOOTER -->
    <div class="sidebar-footer border-top p-3">

        <div class="dropdown dropup w-100">

            <!-- Button trigger dropdown -->
            <div class="account-trigger d-flex align-items-center gap-3 p-2 rounded-3 ${isRecruiterProfilePage ? 'active' : ''}"
                 role="button"
                 data-bs-toggle="dropdown"
                 aria-expanded="false"
                 style="cursor: pointer; transition: 0.2s;">

                <!-- Avatar -->
                <div class="avatar-admin">
                    <c:choose>
                        <c:when test="${not empty sidebarAvatarSrc}">
                            <img src="<c:out value='${sidebarAvatarSrc}'/>"
                                 alt="Recruiter avatar"
                                 class="avatar-admin-img">
                        </c:when>
                        <c:when test="${not empty sidebarUser.fullName}">
                            <c:out value="${fn:toUpperCase(fn:substring(sidebarUser.fullName, 0, 1))}"/>
                        </c:when>
                        <c:when test="${not empty sidebarUser.username}">
                            <c:out value="${fn:toUpperCase(fn:substring(sidebarUser.username, 0, 1))}"/>
                        </c:when>
                        <c:otherwise>R</c:otherwise>
                    </c:choose>
                </div>

                <!-- User info -->
                <div class="user-info flex-grow-1">

                    <div class="fw-semibold small">
                        <c:choose>
                            <c:when test="${not empty sidebarUser.fullName}">
                                <c:out value="${sidebarUser.fullName}"/>
                            </c:when>
                            <c:when test="${not empty sidebarUser.username}">
                                <c:out value="${sidebarUser.username}"/>
                            </c:when>
                            <c:otherwise>Nhà tuyển dụng</c:otherwise>
                        </c:choose>
                    </div>

                    <small class="text-muted">
                        <c:choose>
                            <c:when test="${not empty sidebarUser.email}">
                                <c:out value="${sidebarUser.email}"/>
                            </c:when>
                            <c:otherwise>Chưa cập nhật</c:otherwise>
                        </c:choose>
                    </small>

                </div>

                <!-- Icon -->
                <i class="bi bi-chevron-up text-muted"></i>

            </div>

            <!-- Dropdown menu -->
            <ul class="dropdown-menu shadow border-0 rounded-4 w-100 p-2">

                <!-- User info -->
                <li class="px-3 py-2 border-bottom">

                    <div class="fw-semibold">
                        <c:choose>
                            <c:when test="${not empty sidebarUser.fullName}">
                                <c:out value="${sidebarUser.fullName}"/>
                            </c:when>
                            <c:when test="${not empty sidebarUser.username}">
                                <c:out value="${sidebarUser.username}"/>
                            </c:when>
                            <c:otherwise>Nhà tuyển dụng</c:otherwise>
                        </c:choose>
                    </div>

                    <small class="text-muted">
                        <c:choose>
                            <c:when test="${not empty sidebarUser.email}">
                                <c:out value="${sidebarUser.email}"/>
                            </c:when>
                            <c:otherwise>Chưa cập nhật</c:otherwise>
                        </c:choose>
                    </small>

                </li>

                <!-- Profile -->
                <li>

                    <a class="dropdown-item rounded-3 py-2 ${isRecruiterProfilePage ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/recruiter/profile">

                        <i class="bi bi-person-circle me-2"></i>
                        Thông tin cá nhân

                    </a>

                </li>

                <!-- Logout -->
                <li>

                    <a class="dropdown-item rounded-3 text-danger py-2"
                       href="${pageContext.request.contextPath}/logout">

                        <i class="bi bi-box-arrow-right me-2"></i>
                        Đăng xuất

                    </a>

                </li>

            </ul>

        </div>

    </div>


</aside>

<script>
    function toggleSidebar() {
        const sidebar = document.getElementById("sidebar");
        const icon = document.getElementById("collapseIcon");
        sidebar.classList.toggle("collapsed");
        if (sidebar.classList.contains("collapsed")) {
            icon.classList.remove("bi-chevron-left");
            icon.classList.add("bi-chevron-right");
        } else {
            icon.classList.remove("bi-chevron-right");
            icon.classList.add("bi-chevron-left");
        }
    }
</script>
