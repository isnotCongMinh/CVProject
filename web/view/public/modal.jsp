
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<style>

    .modal{
        display:none;
        position:fixed;
        z-index:9999;
        inset:0;
        background:rgba(15,23,42,0.45);
        backdrop-filter:blur(10px);
        overflow-y:hidden;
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

<div id="roleModal" class="modal">

    <div class="modal-content">

        <span class="close-btn"
              onclick="closeModal()">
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
            <a href="${pageContext.request.contextPath}/view/authentication/candidate-register.jsp"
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

            </a>

            <!-- Recruiter -->
            <a href="${pageContext.request.contextPath}/view/authentication/recruiter-register.jsp"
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

            </a>

        </div>

        <p class="bottom-text">
            You can change your role anytime from settings
        </p>

    </div>

</div>

<script>

    function openModal() {
        document.getElementById("roleModal").style.display = "block";
    }

    function closeModal() {
        document.getElementById("roleModal").style.display = "none";
    }

</script>

