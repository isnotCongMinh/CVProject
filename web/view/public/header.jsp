<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<style>


    @import url("https://netdna.bootstrapcdn.com/font-awesome/4.0.3/css/font-awesome.css");
    @import url('https://fonts.googleapis.com/css2?family=Rubik:wght@300;400;500;700&display=swap');

    *{
        font-family:'Rubik',sans-serif;
    }

    /* NAVBAR */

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

    /* MODAL */

    .modal{
        display:none;
        position:fixed;
        z-index:9999;
        inset:0;
        background:rgba(15,23,42,0.45);
        backdrop-filter:blur(10px);
        overflow-y: hidden;
    }

    .modal-content{
        width:85%;
        max-width:1000px;
        margin:40px auto;
        padding:50px;
        border-radius:32px;
        background:rgba(255,255,255,0.92);
        backdrop-filter:blur(20px);
        text-align:center;
        position:relative;
        box-shadow:0 20px 80px rgba(0,0,0,0.15);
    }

    .modal-title{
        font-size:48px;
        font-weight:700;
        color:#0f172a;
        margin-bottom:12px;
    }

    .modal-subtitle{
        font-size:20px;
        color:#64748b;
        margin-bottom:50px;
    }

    .role-container{
        display:flex;
        gap:30px;
        justify-content:center;
        flex-wrap:wrap;
    }

    .role-card{
        width:380px;
        background:white;
        border:2px solid #e2e8f0;
        border-radius:28px;
        padding:40px;
        text-decoration:none;
        color:black;
        transition:0.35s;
        box-shadow:0 10px 35px rgba(0,0,0,0.05);
    }

    .role-card:hover{
        transform:translateY(-10px) scale(1.02);
        border-color:#6366f1;
        box-shadow:0 25px 60px rgba(99,102,241,0.22);
    }

    .icon-circle{
        width:90px;
        height:90px;
        border-radius:50%;
        margin:0 auto 28px;
        display:flex;
        align-items:center;
        justify-content:center;
        font-size:38px;
    }

    .candidate-icon{
        background:#dbeafe;
        color:#2563eb;
    }

    .recruiter-icon{
        background:#ede9fe;
        color:#7c3aed;
    }

    .role-card h2{
        font-size:34px;
        margin-bottom:16px;
        color:#0f172a;
    }

    .role-main-text{
        font-size:20px;
        color:#334155;
        margin-bottom:10px;
    }

    .role-sub-text{
        display:block;
        font-size:16px;
        color:#64748b;
        margin-bottom:28px;
    }

    .role-card ul{
        text-align:left;
        padding-left:18px;
        color:#475569;
        line-height:2;
        font-size:15px;
    }

    .bottom-text{
        margin-top:40px;
        color:#94a3b8;
        font-size:14px;
    }

    .close-btn{
        position:absolute;
        top:20px;
        right:30px;
        font-size:38px;
        cursor:pointer;
        color:#64748b;
        transition:0.3s;
    }

    .close-btn:hover{
        color:#ef4444;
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
                       ${pageContext.request.requestURI.contains('blogs') ? 'active-nav' : ''}"
                       href="blogs">
<<<<<<< Updated upstream
                        Blog
=======

                        Cộng đồng

>>>>>>> Stashed changes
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

                        
                        <button  onclick="openModal('login')"
                                 class="btn btn-outline-secondary rounded-pill px-3 d-flex align-items-center gap-2">

                            <i class="bi bi-person"></i>
                            Đăng nhập
                        </button>

                        
                        <button onclick="openModal('register')"
                                class="btn btn-primary rounded-pill px-3">

                            Đăng ký
                        </button>
                    </c:when>

                    
                    <c:otherwise>

                        <a href="${pageContext.request.contextPath}/user-detail"
                           class="btn btn-outline-primary rounded-pill px-3 d-flex align-items-center gap-2">

                            <i class="bi bi-person-circle"></i>

                            ${sessionScope.user.username}

                        </a>

                        <a href="${pageContext.request.contextPath}/logout"
                           class="btn btn-danger rounded-pill px-3">
                            Logout
                        </a>

                    </c:otherwise>

                </c:choose>

            </div>
            <!-- Modal -->
            <div id="roleModal" class="modal">

                <div class="modal-content">

                    <span class="close-btn" onclick="closeModal()">
                        &times;
                    </span>

                    <h1 class="modal-title">
                        Choose your role
                    </h1>

                    <p class="modal-subtitle">
                        This helps us personalize your experience
                    </p>

                    <div class="role-container">

                        <!-- Candidate -->
                        <a id="candidateLink"
                           class="role-card">

                            <div class="icon-circle candidate-icon">
                                <i class="fa-regular fa-user"></i>
                            </div>

                            <h2>Candidate</h2>

                            <p class="role-main-text">
                                I am looking for jobs
                            </p>

                            <span class="role-sub-text">
                                Browse and apply for opportunities
                            </span>

                            <ul>
                                <li>Search thousands of jobs</li>
                                <li>Get AI-powered recommendations</li>
                                <li>Track your applications</li>
                            </ul>

                        </a>

                        <!-- Recruiter -->
                        <a id="recruiterLink"
                           class="role-card">

                            <div class="icon-circle recruiter-icon">
                                <i class="fa-regular fa-building"></i>
                            </div>

                            <h2>Recruiter</h2>

                            <p class="role-main-text">
                                I am hiring talent
                            </p>

                            <span class="role-sub-text">
                                Post jobs and manage candidates
                            </span>

                            <ul>
                                <li>Post unlimited job listings</li>
                                <li>Access top talent pool</li>
                                <li>Manage hiring pipeline</li>
                            </ul>

                        </a>

                    </div>

                    <p class="bottom-text">
                        You can change your role anytime from settings
                    </p>

                </div>
            </div>
        </div>
</nav>

<script>
    function openModal(type) {

        document.getElementById("roleModal").style.display = "block";

        if (type === 'login') {

            document.getElementById("candidateLink").href =
                    "/CVProject/view/authentication/candidate-login.jsp";

            document.getElementById("recruiterLink").href =
                    "/CVProject/view/authentication/recruiter-login.jsp";

        } else {

            document.getElementById("candidateLink").href =
                    "/CVProject/view/authentication/candidate-register.jsp";

            document.getElementById("recruiterLink").href =
                    "/CVProject/view/authentication/recruiter-register.jsp";

        }
    }

    function closeModal() {
        document.getElementById("roleModal").style.display = "none";
    }

</script>