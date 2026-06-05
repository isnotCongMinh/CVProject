<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="sidebarUser" value="${not empty requestScope.currentUser ? requestScope.currentUser : sessionScope.user}" />
<c:set var="sidebarAvatarUrl" value="${sidebarUser.avatarUrl}" />
<c:set var="isRecruiterProfilePage" value="${pageContext.request.requestURI.contains('/recruiter/profile')}" />
<c:set var="isRecruiterJobPage" value="${pageContext.request.requestURI.contains('/recruiter/job-list') || pageContext.request.requestURI.contains('/recruiter/detail-job') || pageContext.request.requestURI.contains('/createjob')}" />
<c:set var="isRecruiterCompanyPage" value="${pageContext.request.requestURI.contains('/recruiter/detail-companies')}" />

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
    .avatar-admin {
        flex-shrink: 0;
        overflow: hidden;
    }

    .avatar-admin-img {
        display: block;
        width: 100%;
        height: 100%;
        object-fit: cover;
    }

    .sidebar-footer .account-trigger.active {
        background: #eff6ff;
        color: #2563eb;
    }

    .sidebar-footer .dropdown-item.active {
        background: #eff6ff;
        color: #2563eb;
        font-weight: 600;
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
