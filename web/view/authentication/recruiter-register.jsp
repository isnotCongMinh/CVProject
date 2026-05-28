<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Recruiter Register</title>

        <style>

            *{
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: Arial, sans-serif;
            }

            body{
                height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
                background: linear-gradient(to right, #4f46e5, #7c3aed);
            }

            .home-btn{
                position: absolute;
                top: 30px;
                left: 30px;

                padding: 12px 20px;

                background: white;

                border-radius: 12px;

                text-decoration: none;

                color: #111827;

                font-weight: bold;

                box-shadow: 0 5px 15px rgba(0,0,0,0.15);

                transition: 0.3s;
            }

            .home-btn:hover{
                background: #111827;
                color: white;
            }

            .card{
                width: 400px;
                background: white;
                padding: 40px;
                border-radius: 20px;
                box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            }

            .title{
                text-align: center;
                font-size: 32px;
                margin-bottom: 10px;
            }

            .description{
                text-align: center;
                color: gray;
                margin-bottom: 30px;
            }

            .form-group{
                margin-bottom: 20px;
            }

            label{
                display: block;
                margin-bottom: 8px;
                font-weight: bold;
            }

            input{
                width: 100%;
                height: 45px;
                border: 1px solid #ddd;
                border-radius: 12px;
                padding: 0 15px;
                font-size: 16px;
            }

            input:focus{
                outline: none;
                border-color: #4f46e5;
            }

            .btn{
                width: 100%;
                height: 45px;
                border: none;
                border-radius: 12px;
                background: #111827;
                color: white;
                font-size: 16px;
                cursor: pointer;
                transition: 0.3s;
            }

            .btn:hover{
                opacity: 0.9;
            }

            .error{
                color: red;
                margin-bottom: 15px;
                text-align: center;
            }

            .bottom{
                text-align: center;
                margin-top: 20px;
            }

            .bottom a{
                color: #4f46e5;
                text-decoration: none;
                font-weight: bold;
            }

        </style>

    </head>

    <body>

        <a class="home-btn"
           href="${pageContext.request.contextPath}/home">
            ← Home
        </a>

        <div class="card">

            <h1 class="title">Register</h1>

            <p class="description">
                Create your recruiter account
            </p>

            <p class="error">
                ${error}
            </p>

            <form action="${pageContext.request.contextPath}/register"
                  method="post">

                <div class="form-group">
                    <label>Full Name</label>

                    <input type="text"
                           name="fullName"
                           placeholder="Enter your company name"
                           required>
                </div>

                <div class="form-group">
                    <label>User Name</label>

                    <input type="text"
                           name="username"
                           placeholder="Enter username"
                           required>
                </div>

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
                           placeholder="Create password"
                           required>
                </div>

                <input type="hidden"
                       name="role"
                       value="RECRUITER">

                <button class="btn" type="submit">
                    Register
                </button>

            </form>

            <div class="bottom">
                Already have an account?
                <a href="recruiter-login.jsp">
                    Login
                </a>
            </div>

        </div>

    </body>
</html>