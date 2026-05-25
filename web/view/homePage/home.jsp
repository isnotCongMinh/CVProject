<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Home</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
        <link rel="stylesheet"
              href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css">
    
</head>

<body>

    <div class="auth-buttons">

    <button class="auth-btn sign-in"
            onclick="openModal('login')">
        Sign In
    </button>

    <button class="auth-btn register"
            onclick="openModal('register')">
        Create an account
    </button>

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

    

    <script>

        function openModal(type) {

            document.getElementById("roleModal").style.display = "block";

            if(type === 'login') {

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

</body>
</html>