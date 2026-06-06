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
                    Admin Panel
                </div>

                <small class="text-muted">
                    Quản trị viên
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
        <a href="${pageContext.request.contextPath}/admin/list-job"
           class="nav-link ${pageContext.request.requestURI.contains('job') ? 'active' : ''}">
            <i class="bi bi-briefcase"></i>
            <span class="menu-text">
                Quản lý tin tuyển dụng
            </span>
        </a>

        <a href="${pageContext.request.contextPath}/account"
           class="nav-link ${pageContext.request.requestURI.contains('view-list-account') ? 'active' : ''}">

            <i class="bi bi-people"></i>

            <span class="menu-text">
                Quản lý người dùng
            </span>
        </a>

        <a href="${pageContext.request.contextPath}/admin/company-management"
           class="nav-link ${pageContext.request.requestURI.contains('company') ? 'active' : ''}">

            <i class="bi bi-buildings"></i>

            <span class="menu-text">
                Quản lý công ty
            </span>
        </a>
           
        
       
        <a href="${pageContext.request.contextPath}/"
            class="nav-link ${pageContext.request.requestURI.contains('1') ? 'active' : ''}">
             <i class="bi bi-people"></i>
             <span class="menu-text">
                 Quản lý cộng đồng
             </span>
         </a>
         <a href="${pageContext.request.contextPath}/"
            class="nav-link ${pageContext.request.requestURI.contains('1') ? 'active' : ''}">
             <i class="bi bi-box-seam"></i>
             <span class="menu-text">
                 Quản lý gói đăng ký
             </span>
         </a>
         <a href="${pageContext.request.contextPath}/"
            class="nav-link ${pageContext.request.requestURI.contains('1') ? 'active' : ''}">
             <i class="bi bi-clock-history"></i>
             <span class="menu-text">
                 Lịch sử mua gói
             </span>
         </a>
         <a href="${pageContext.request.contextPath}/"
            class="nav-link ${pageContext.request.requestURI.contains('1') ? 'active' : ''}">
             <i class="bi bi-grid"></i>
             <span class="menu-text">
                 Quản lý danh mục
             </span>
         </a>
        

    </div>

    <!-- FOOTER -->
    <div class="sidebar-footer border-top p-3">

        <div class="dropdown dropup w-100">

            <!-- Trigger -->
            <div class="d-flex align-items-center gap-3 p-2 rounded-3"
                 role="button"
                 data-bs-toggle="dropdown"
                 aria-expanded="false"
                 style="cursor: pointer;">

                <!-- Avatar -->
                <div class="avatar-admin">
                    A
                </div>

                <!-- User Info -->
                <div class="user-info flex-grow-1">

                    <div class="fw-semibold small">
                        Admin User
                    </div>

                    <small class="text-muted">
                        admin@system.vn
                    </small>

                </div>

                <!-- Arrow -->
                <i class="bi bi-chevron-up text-muted"></i>

            </div>

            <!-- Dropdown -->
            <ul class="dropdown-menu dropdown-menu-end shadow border-0 rounded-4 w-100 p-2">

                <!-- Account Info -->
                <li class="px-3 py-2 border-bottom">

                    <div class="fw-semibold">
                        Admin User
                    </div>

                    <small class="text-muted">
                        admin@system.vn
                    </small>

                </li>

                <!-- Profile -->
                <li>

                    <a class="dropdown-item rounded-3 py-2"
                       href="${pageContext.request.contextPath}/admin/profile">

                        <i class="bi bi-person-circle me-2"></i>
                        Thông tin cá nhân

                    </a>

                </li>

                <li>
                    <hr class="dropdown-divider">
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
                       
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>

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
