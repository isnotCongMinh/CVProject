<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="sidebarUser" value="${sessionScope.user}" />
<c:if test="${empty sidebarUser}">
    <c:set var="sidebarUser" value="${adminUser}" />
</c:if>
<c:if test="${empty sidebarUser}">
    <c:set var="sidebarUser" value="${profileUser}" />
</c:if>

<c:set var="sidebarName" value="${sidebarUser.fullName}" />
<c:if test="${empty sidebarName}">
    <c:set var="sidebarName" value="${sidebarUser.username}" />
</c:if>
<c:if test="${empty sidebarName}">
    <c:set var="sidebarName" value="Admin User" />
</c:if>

<c:set var="sidebarEmail" value="${sidebarUser.email}" />
<c:if test="${empty sidebarEmail}">
    <c:set var="sidebarEmail" value="Chưa cập nhật" />
</c:if>

<c:set var="sidebarInitialSource" value="${sidebarUser.fullName}" />
<c:if test="${empty sidebarInitialSource}">
    <c:set var="sidebarInitialSource" value="${sidebarUser.username}" />
</c:if>
<c:if test="${empty sidebarInitialSource}">
    <c:set var="sidebarInitialSource" value="A" />
</c:if>

<c:if test="${not empty sidebarUser.avatarUrl}">
    <c:choose>
        <c:when test="${fn:startsWith(sidebarUser.avatarUrl, 'http://') or fn:startsWith(sidebarUser.avatarUrl, 'https://')}">
            <c:set var="sidebarAvatarSrc" value="${sidebarUser.avatarUrl}" />
        </c:when>
        <c:when test="${fn:startsWith(sidebarUser.avatarUrl, '/')}">
            <c:set var="sidebarAvatarSrc" value="${contextPath}${sidebarUser.avatarUrl}" />
        </c:when>
        <c:otherwise>
            <c:set var="sidebarAvatarSrc" value="${contextPath}/${sidebarUser.avatarUrl}" />
        </c:otherwise>
    </c:choose>
</c:if>
<style>
    .account-trigger {
        min-width: 0;
    }

    .account-user-info {
        min-width: 0;
        overflow: hidden;
        display: flex;
        flex-direction: column;
    }

    .account-name {
        font-size: 14px;
        font-weight: 600;
        color: #0f172a;

        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .account-email {
        font-size: 12px;
        color: #64748b;

        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;

        display: block;
        max-width: 100%;
    }

    .account-caret {
        flex-shrink: 0;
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
        <a href="${pageContext.request.contextPath}/admin/dashboard"
           class="nav-link ${activeMenu eq 'dashboard' or pageContext.request.requestURI.contains('/admin/dashboard') ? 'active' : ''}">

            <i class="bi bi-grid-1x2"></i>

            <span class="menu-text">
                Dashboard
            </span>
        </a>
        <a href="${pageContext.request.contextPath}/admin/list-job"
           class="nav-link ${activeMenu ne 'job-category-management' and pageContext.request.requestURI.contains('job') ? 'active' : ''}">
            <i class="bi bi-briefcase"></i>
            <span class="menu-text">
                Quản lý tin tuyển dụng
            </span>
        </a>

        <a href="${pageContext.request.contextPath}/admin/account"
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



        <a href="${pageContext.request.contextPath}/admin/blog"
           class="nav-link ${pageContext.request.requestURI.contains('/admin/blog') ? 'active' : ''}">
            <i class="bi bi-people"></i>
            <span class="menu-text">
                Quản lý cộng đồng
            </span>
        </a>
        <a href="${pageContext.request.contextPath}/admin/job-category-management"
           class="nav-link ${activeMenu eq 'job-category-management' ? 'active' : ''}">
            <i class="bi bi-grid"></i>
            <span class="menu-text">
                Quản lý danh mục nghề nghiệp
            </span>
        </a>
        <a href="${pageContext.request.contextPath}/admin/packages"
           class="nav-link ${activeMenu eq 'packages' ? 'active' : ''}">
            <i class="bi bi-box-seam"></i>
            <span class="menu-text">
                Quản lý gói đăng ký
            </span>
        </a>
        <a href="${pageContext.request.contextPath}/admin/package-history"
           class="nav-link ${pageContext.request.requestURI.contains('/admin/package-history') ? 'active' : ''}">
            <i class="bi bi-clock-history"></i>
            <span class="menu-text">
                Lịch sử mua gói
            </span>
        </a>        
        <a href="${pageContext.request.contextPath}/admin/noti-list"
           class="nav-link ${activeMenu eq 'notifications' or pageContext.request.requestURI.contains('/admin/noti-list') ? 'active' : ''}">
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

        <div class="dropdown dropup account-dropdown w-100">

            <!-- Trigger -->
            <button class="account-trigger d-flex align-items-center gap-3 p-2 rounded-3 bg-transparent border-0 w-100 text-start"
                    type="button"
                    data-bs-toggle="dropdown"
                    aria-expanded="false">

                <!-- Avatar -->
                <span class="account-avatar-wrap">
                    <c:choose>
                        <c:when test="${not empty sidebarAvatarSrc}">
                            <img class="account-avatar avatar-admin"
                                 src="${fn:escapeXml(sidebarAvatarSrc)}"
                                 alt="Admin avatar"
                                 width="44"
                                 height="44"
                                 onerror="this.classList.add('d-none'); this.nextElementSibling.classList.remove('d-none');">
                            <span class="account-avatar-fallback avatar-admin d-none">
                                <c:out value="${fn:toUpperCase(fn:substring(sidebarInitialSource, 0, 1))}" />
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="account-avatar-fallback avatar-admin">
                                <c:out value="${fn:toUpperCase(fn:substring(sidebarInitialSource, 0, 1))}" />
                            </span>
                        </c:otherwise>
                    </c:choose>
                </span>

                <!-- User Info -->
                <span class="account-user-info user-info flex-grow-1">
                    <span class="account-name">
                        <c:out value="${sidebarName}" />
                    </span>

                    <span class="account-email"
                          title="${sidebarEmail}">
                        <c:out value="${sidebarEmail}" />
                    </span>
                </span>

                <!-- Arrow -->
                <i class="bi bi-chevron-up account-caret menu-text"></i>

            </button>

            <!-- Dropdown -->
            <ul class="dropdown-menu dropdown-menu-end admin-account-menu account-menu shadow border-0 rounded-4 p-2">

                <!-- Profile -->
                <li>

                    <a class="dropdown-item rounded-3 py-2"
                       href="${contextPath}/admin/profile">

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
