<%@ page contentType="text/html;charset=UTF-8" language="java" %>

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
        <a href="job-list"
           class="nav-link ${pageContext.request.requestURI.contains('job') ? 'active' : ''}">
            <i class="bi bi-briefcase"></i>
            <span class="menu-text">
                Quản lý tin tuyển dụng
            </span>
        </a>

        <a href="admin-users"
           class="nav-link ${pageContext.request.requestURI.contains('admin-users') ? 'active' : ''}">

            <i class="bi bi-people"></i>

            <span class="menu-text">
                Quản lý người dùng
            </span>
        </a>

        <a href="detail-companies"
           class="nav-link ${pageContext.request.requestURI.contains('company') ? 'active' : ''}">

            <i class="bi bi-buildings"></i>

            <span class="menu-text">
                Quản lý công ty
            </span>
        </a>

        <a href="admin-reports"
           class="nav-link ${pageContext.request.requestURI.contains('admin-reports') ? 'active' : ''}">

            <i class="bi bi-flag"></i>

            <span class="menu-text">
                Báo cáo vi phạm
            </span>
        </a>

    </div>

    <!-- FOOTER -->
    <div class="sidebar-footer">

        <div class="d-flex align-items-center gap-3">

            <div class="avatar-admin">
                R
            </div>

            <div class="user-info">

                <div class="fw-semibold small">
                    Nhà tuyển dụng
                </div>

                <small class="text-muted">
                    recruiter@system.vn
                </small>

            </div>

        </div>

    </div>

</aside>