<%@page contentType="text/html" pageEncoding="UTF-8"%>
<jsp:include page="/view/public/modal.jsp"/>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Candidate Login</title>

        <style>

            *{
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: Arial, sans-serif;
            }

            body{
                min-height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
                background: #f5f5f5;
                padding: 20px;
            }

            .home-btn{
                position: absolute;
                top: 25px;
                left: 25px;

                padding: 12px 22px;

                background: white;
                border-radius: 14px;

                text-decoration: none;
                color: #111827;

                font-weight: bold;

                box-shadow: 0 5px 15px rgba(0,0,0,0.08);

                transition: 0.3s;
            }

            .home-btn:hover{
                background: #111827;
                color: white;
            }

            .card{
                width: 100%;
                max-width: 520px;

                background: white;

                padding: 50px 35px;

                border-radius: 24px;

                box-shadow: 0 10px 35px rgba(0,0,0,0.08);
            }

            .title{
                text-align: center;
                font-size: 48px;
                font-weight: 700;
                color: #111827;
                margin-bottom: 12px;
            }

            .description{
                text-align: center;
                color: #6b7280;
                font-size: 18px;
                margin-bottom: 45px;
            }

            .error{
                color: red;
                text-align: center;
                margin-bottom: 20px;
                font-size: 15px;
            }

            .form-group{
                margin-bottom: 28px;
            }

            label{
                display: block;
                margin-bottom: 12px;
                font-size: 16px;
                font-weight: 700;
                color: #111827;
            }

            input{
                width: 100%;
                height: 58px;

                border: none;
                border-radius: 18px;

                background: #f3f4f6;

                padding: 0 18px;

                font-size: 17px;
                color: #111827;

                transition: 0.3s;
            }

            input::placeholder{
                color: #9ca3af;
            }

            input:focus{
                outline: none;
                background: #eef2ff;
                border: 2px solid #4f46e5;
            }

            .btn{
                width: 100%;
                height: 58px;

                border: none;
                border-radius: 18px;

                background: #020617;
                color: white;

                font-size: 24px;
                font-weight: bold;

                cursor: pointer;

                transition: 0.3s;
            }

            .btn:hover{
                opacity: 0.9;
                transform: translateY(-1px);
            }

            .divider{
                display: flex;
                align-items: center;
                gap: 16px;

                margin: 35px 0;
            }

            .divider::before,
            .divider::after{
                content: "";
                flex: 1;
                height: 1px;
                background: #d1d5db;
            }

            .divider span{
                color: #6b7280;
                font-size: 18px;
            }

            .google-btn{
                width: 100%;
                height: 58px;

                border: 2px solid #e5e7eb;
                border-radius: 18px;

                background: white;

                display: flex;
                justify-content: center;
                align-items: center;
                gap: 14px;

                font-size: 18px;
                font-weight: 600;

                cursor: pointer;

                transition: 0.3s;
            }

            .google-btn:hover{
                background: #f9fafb;
            }

            .google-icon{
                font-size: 22px;
            }

            .bottom{
                margin-top: 40px;
                text-align: center;
            }

            .register-text{
                color: #6b7280;
                font-size: 18px;
                margin-bottom: 18px;
            }

            .register-btn{
                background: none;
                border: none;

                color: #111827;
                font-size: 18px;
                font-weight: bold;

                cursor: pointer;
            }

            .register-btn:hover{
                text-decoration: underline;
            }

            .forgot-password{
                display: inline-block;
                margin-top: 18px;

                text-decoration: none;

                color: #111827;
                font-size: 18px;
                font-weight: bold;
            }

            .forgot-password:hover{
                text-decoration: underline;
            }

            .google-btn{
                display: flex;
                align-items: center;
                gap: 10px;

                padding: 10px 16px;
                border: 1px solid #ccc;
                border-radius: 8px;
                background: white;
                cursor: pointer;
            }

            .google-icon{
                width: 20px;
                height: 20px;
            }

        </style>

    </head>

    <body>

        <a class="home-btn"
           href="${pageContext.request.contextPath}/home">
            ← Home
        </a>

        <div class="card">

            <h1 class="title">Login</h1>

            <p class="description">
                Welcome back to your recruitment platform
            </p>

            <p class="error">
                ${error}
            </p>

            <form action="${pageContext.request.contextPath}/login"
                  method="post">

                <div class="form-group">

                    <label>Email</label>

                    <input type="email"
                           name="email"
                           placeholder="Enter your email"
                           required>

                </div>

                <div class="form-group">

                    <label>Password</label>

                    <input type="password"
                           name="password"
                           placeholder="Enter your password"
                           required>

                </div>

                <button class="btn" type="submit">
                    Login
                </button>

            </form>

            <div class="divider">
                <span>or</span>
            </div>

            <button class="google-btn">
                <img 
                    src="https://developers.google.com/identity/images/g-logo.png" 
                    alt="Google logo"
                    class="google-icon"
                    >

                <span>Login with Google</span>
            </button>

            <div class="bottom">

                <div class="register-text">

                    Don't have an account?

                    <button onclick="openModal()"
                            class="register-btn"
                            type="button">

                        Register

                    </button>

                </div>

                <a href="#"
                   class="forgot-password">

                    Forgot Password

                </a>

            </div>

        </div>

    </body>
</html>