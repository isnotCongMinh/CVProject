<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<style>

    @import url("https://netdna.bootstrapcdn.com/font-awesome/4.0.3/css/font-awesome.css");
    @import url('https://fonts.googleapis.com/css2?family=Rubik:wght@300;400;500;700&display=swap');

    *{
        font-family:'Rubik',sans-serif;
    }

    .navbar .nav-link {
        color: #6b7280;
        transition: all .2s ease;
        font-size: 15px;
        border-radius: 8px;
        padding: 8px 14px !important;
    }

    .navbar .nav-link:hover {
        background: #f3f4f6;
        color: #111827;
    }

    .active-nav {
        background: #eff6ff;
        color: #2563eb !important;
        font-weight: 500;
    }

    .navbar-toggler:focus {
        box-shadow: none;
    }

</style>

<nav class="navbar navbar-expand-lg bg-white border-bottom shadow-sm sticky-top py-2">

    <div class="container">

        <!-- Logo -->
        <a class="navbar-brand d-flex align-items-center gap-2 fw-semibold"
           href="home">

            <div class="bg-primary rounded d-flex justify-content-center align-items-center"
                 style="width:32px;height:32px;">

                <i class="bi bi-briefcase-fill text-white"></i>

            </div>

            <span class="text-dark fs-5">
                CV Project
            </span>

        </a>

        <!-- Mobile Toggle -->
        <button class="navbar-toggler border-0"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target="#mainNavbar">

            <i class="bi bi-list fs-3"></i>

        </button>

        <div class="collapse navbar-collapse" id="mainNavbar">

            <!-- Menu -->
            <ul class="navbar-nav mx-auto">

                <li class="nav-item">
                    <a class="nav-link
                       ${(not empty requestScope.activeMenu and requestScope.activeMenu == 'home')
                         or (empty requestScope.activeMenu and pageContext.request.requestURI.contains('home'))
                         ? 'active-nav' : ''}"
                       href="${pageContext.request.contextPath}/home">
                        Trang chủ
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link
                       ${(not empty requestScope.activeMenu and requestScope.activeMenu == 'job')
                         or (empty requestScope.activeMenu and pageContext.request.requestURI.contains('job'))
                         ? 'active-nav' : ''}"
                       href="${pageContext.request.contextPath}/jobs">
                        Việc làm
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link
                       ${(not empty requestScope.activeMenu and requestScope.activeMenu == 'company')
                         or (empty requestScope.activeMenu and pageContext.request.requestURI.contains('companies'))
                         ? 'active-nav' : ''}"
                       href="${pageContext.request.contextPath}/companies">
                        Công ty
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link
                       ${(not empty requestScope.activeMenu and requestScope.activeMenu == 'blog')
                         or (empty requestScope.activeMenu and (fn:contains(pageContext.request.requestURI, 'blog') or fn:contains(pageContext.request.requestURI, 'Blog')))
                         ? 'active-nav' : ''}"
                       href="${pageContext.request.contextPath}/blog">
                        Cộng đồng
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link
                       ${(not empty requestScope.activeMenu and requestScope.activeMenu == 'cv')
                         or (empty requestScope.activeMenu and pageContext.request.requestURI.contains('cv'))
                         ? 'active-nav' : ''}"
                       href="${pageContext.request.contextPath}/cv">
                        CV của tôi
                    </a>
                </li>

            </ul>

            <!-- Right buttons -->
            <div class="d-flex align-items-center gap-2 mt-3 mt-lg-0">

                <c:choose>

                    <c:when test="${sessionScope.user == null}">

                        <button class="btn btn-light rounded-circle border-0 p-2">

                            <i class="bi bi-bell fs-5 text-secondary"></i>

                        </button>

                        <button
                            onclick="location.href = '${pageContext.request.contextPath}/login'"
                            class="btn btn-outline-secondary rounded-pill px-3 d-flex align-items-center gap-2">

                            <i class="bi bi-person"></i>

                            Đăng nhập

                        </button>

                        <button onclick="openModal()"
                                class="btn btn-primary rounded-pill px-3">

                            Đăng ký

                        </button>

                    </c:when>

                    <c:otherwise>

                        <div class="dropdown">

                            <!-- Nút user -->
                            <button class="btn btn-outline-primary rounded-pill px-3 d-flex align-items-center gap-2 dropdown-toggle"
                                    type="button"
                                    data-bs-toggle="dropdown"
                                    data-bs-auto-close="outside">

                                <i class="bi bi-person-circle"></i>
                                ${sessionScope.user.username}

                            </button>

                            <!-- Dropdown -->
                            <ul class="dropdown-menu dropdown-menu-end shadow border-0 p-2"
                                style="min-width:260px; border-radius:16px;">

                                <!-- Hồ sơ -->
                                <li>
                                    <a class="dropdown-item rounded-3"
                                       href="${pageContext.request.contextPath}${sessionScope.user.role.value == 'recruiter' ? '/recruiter/profile' : '/candidate/profile'}">

                                        <i class="bi bi-person me-2"></i>
                                        Hồ sơ cá nhân

                                    </a>
                                </li>

                                <li><hr class="dropdown-divider"></li>

                                <!-- Quản lý tìm việc -->
                                <li>

                                    <button class="dropdown-item d-flex justify-content-between align-items-center rounded-3 parent-menu"
                                            type="button"
                                            data-bs-toggle="collapse"
                                            data-bs-target="#jobManagement">

                                        <span>
                                            <i class="bi bi-briefcase me-2"></i>
                                            Quản lý tìm việc
                                        </span>

                                        <i class="bi bi-chevron-down"></i>

                                    </button>

                                    <div class="collapse ps-3" id="jobManagement">

                                        <a class="dropdown-item rounded-3"
                                           href="${pageContext.request.contextPath}/saved-jobs">

                                            <i class="bi bi-bookmark-heart me-2"></i>
                                            Việc làm đã lưu

                                        </a>

                                    </div>

                                </li>

                                <!-- Quản lý CV -->
                                <li>

                                    <button class="dropdown-item d-flex justify-content-between align-items-center rounded-3 parent-menu"
                                            type="button"
                                            data-bs-toggle="collapse"
                                            data-bs-target="#cvManagement">

                                        <span>
                                            <i class="bi bi-file-earmark-text me-2"></i>
                                            Quản lý CV
                                        </span>

                                        <i class="bi bi-chevron-down"></i>

                                    </button>

                                    <div class="collapse ps-3" id="cvManagement">

                                        <a class="dropdown-item rounded-3"
                                           href="${pageContext.request.contextPath}/cv">

                                            <i class="bi bi-file-person me-2"></i>
                                            CV của tôi

                                        </a>

                                        <a class="dropdown-item rounded-3"
                                           href="${pageContext.request.contextPath}/candidate/applied-cv">

                                            <i class="bi bi-send-check me-2"></i>
                                            CV đã ứng tuyển

                                        </a>

                                    </div>

                                </li>

                                <li>
                                    <a class="dropdown-item rounded-3"
                                       href="${pageContext.request.contextPath}/packages">

                                        <i class="bi bi-boxes me-2"></i>
                                        Danh sách gói dịch vụ

                                    </a>
                                </li>

                                <li><hr class="dropdown-divider"></li>

                                <!-- Logout -->
                                <li>
                                    <a class="dropdown-item text-danger rounded-3"
                                       href="${pageContext.request.contextPath}/logout">

                                        <i class="bi bi-box-arrow-right me-2"></i>
                                        Logout

                                    </a>
                                </li>

                            </ul>

                        </div>

                    </c:otherwise>

                </c:choose>

            </div>

        </div>

    </div>

</nav>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
<script>
                            // Không đóng dropdown khi click menu cha
                            document.querySelectorAll('.parent-menu').forEach(item => {
                                item.addEventListener('click', function (e) {
                                    e.stopPropagation();
                                });
                            });
</script>
<jsp:include page="/view/public/modal.jsp"/>

