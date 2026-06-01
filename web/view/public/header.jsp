<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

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
                       ${pageContext.request.requestURI.contains('home') ? 'active-nav' : ''}"
                       href="home">

                        Trang chủ

                    </a>

                </li>

                <li class="nav-item">

                    <a class="nav-link
                       ${pageContext.request.requestURI.contains('job') ? 'active-nav' : ''}"
                       href="jobs">

                        Việc làm

                    </a>

                </li>

                <li class="nav-item">

                    <a class="nav-link
                       ${pageContext.request.requestURI.contains('companies') ? 'active-nav' : ''}"
                       href="companies">

                        Công ty

                    </a>

                </li>

                <li class="nav-item">

                    <a class="nav-link
                       ${pageContext.request.requestURI.contains('blog') ? 'active-nav' : ''}"
                       href="blog">

                        Cộng đồng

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
                            onclick="location.href='${pageContext.request.contextPath}/view/authentication/login.jsp'"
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

                        <c:choose>
                            <c:when test="${sessionScope.user.role.value == 'recruiter'}">
                                <a href="${pageContext.request.contextPath}/recruiter/profile"
                                   class="btn btn-outline-primary rounded-pill px-3 d-flex align-items-center gap-2">

                                    <i class="bi bi-person-circle"></i>

                                    ${sessionScope.user.username}

                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/candidate/profile"
                                   class="btn btn-outline-primary rounded-pill px-3 d-flex align-items-center gap-2">

                                    <i class="bi bi-person-circle"></i>

                                    ${sessionScope.user.username}

                                </a>
                            </c:otherwise>
                        </c:choose>

                        <a href="${pageContext.request.contextPath}/logout"
                           class="btn btn-danger rounded-pill px-3">

                            Logout

                        </a>

                    </c:otherwise>

                </c:choose>

            </div>

        </div>

    </div>

</nav>

<jsp:include page="/view/public/modal.jsp"/>

