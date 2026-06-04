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
        <a href="${pageContext.request.contextPath}/recruiter/job-list"
           class="nav-link ${pageContext.request.requestURI.contains('job') ? 'active' : ''}">
            <i class="bi bi-briefcase"></i>
            <span class="menu-text">
                Quản lý tin tuyển dụng
            </span>
        </a>

        

        <a href="${pageContext.request.contextPath}/recruiter/detail-companies"
           class="nav-link ${pageContext.request.requestURI.contains('company') ? 'active' : ''}">

            <i class="bi bi-buildings"></i>

            <span class="menu-text">
                Quản lý công ty
            </span>
        </a>

    </div>

    <!-- FOOTER -->
    <div class="sidebar-footer border-top p-3">

        <div class="dropdown dropup w-100">

            <!-- Button trigger dropdown -->
            <div class="d-flex align-items-center gap-3 p-2 rounded-3"
                 role="button"
                 data-bs-toggle="dropdown"
                 aria-expanded="false"
                 style="cursor: pointer; transition: 0.2s;">

                <!-- Avatar -->
                <div class="avatar-admin">
                    R
                </div>

                <!-- User info -->
                <div class="user-info flex-grow-1">

                    <div class="fw-semibold small">
                        Nhà tuyển dụng
                    </div>

                    <small class="text-muted">
                        recruiter@system.vn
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
                        Nhà tuyển dụng
                    </div>

                    <small class="text-muted">
                        recruiter@system.vn
                    </small>

                </li>

                <!-- Profile -->
                <li>

                    <a class="dropdown-item rounded-3 py-2"
                       href="profile">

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