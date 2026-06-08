<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Verify OTP</title>

        <style>
            body{
                font-family: Arial, sans-serif;
                background: #f5f5f5;
                display: flex;
                justify-content: center;
                align-items: center;
                height: 100vh;
            }

            .container{
                background: white;
                padding: 30px;
                border-radius: 10px;
                width: 400px;
                box-shadow: 0 0 10px rgba(0,0,0,0.1);
            }

            h2{
                text-align: center;
                margin-bottom: 20px;
            }

            input{
                width: 100%;
                padding: 10px;
                margin-top: 10px;
                margin-bottom: 15px;
                box-sizing: border-box;
            }

            button{
                width: 100%;
                padding: 10px;
                border: none;
                background: #2563eb;
                color: white;
                cursor: pointer;
                border-radius: 5px;
            }

            button:hover{
                background: #1d4ed8;
            }

            .error{
                color: red;
                text-align: center;
                margin-bottom: 10px;
            }

            .success{
                color: green;
                text-align: center;
                margin-bottom: 10px;
            }
        </style>
    </head>

    <body>

        <div class="container">

            <h2>Xác minh mã OTP</h2>

            <p>
                Hãy nhập mã xác minh đã được gửi tới gmail của bạn!
            </p>

            <c:if test="${not empty error}">
                <div class="error">
                    ${error}
                </div>
            </c:if>

            <c:if test="${not empty success}">
                <div class="success">
                    ${success}
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/VerifyOTPServlet"
                  method="post">

                <input type="text"
                       name="otp"
                       placeholder="Enter OTP"
                       required>

                <button type="submit">
                    Xác thực
                </button>

            </form>
                  <br>

            <form action="${pageContext.request.contextPath}/resend-otp"
                  method="post">

                <button type="submit">
                    Không nhận được email? Gửi lại mã
                </button>

            </form>

        </div>

    </body>
</html>