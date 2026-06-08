<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Verify OTP</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <style>
            body{
                min-height: 100vh;
                margin: 0;
                display: flex;
                justify-content: center;
                align-items: center;
                background: linear-gradient(135deg, #4f46e5, #7c3aed);
                font-family: "Segoe UI", sans-serif;
            }

            .otp-card{
                width: 430px;
                background: #fff;
                border-radius: 24px;
                padding: 40px;
                box-shadow: 0 20px 50px rgba(0,0,0,0.15);
            }

            .icon-box{
                width: 85px;
                height: 85px;
                margin: 0 auto 20px;
                border-radius: 50%;
                background: rgba(79,70,229,0.1);
                display: flex;
                justify-content: center;
                align-items: center;
                color: #4f46e5;
                font-size: 38px;
            }

            h2{
                text-align: center;
                font-weight: 700;
                color: #1f2937;
                margin-bottom: 10px;
            }

            .description{
                text-align: center;
                color: #6b7280;
                font-size: 14px;
                margin-bottom: 25px;
            }

            .otp-input{
                width: 100%;
                height: 55px;
                border: 1px solid #d1d5db;
                border-radius: 12px;
                padding: 0 15px;
                font-size: 18px;
                text-align: center;
                letter-spacing: 5px;
                transition: 0.3s;
            }

            .otp-input:focus{
                outline: none;
                border-color: #4f46e5;
                box-shadow: 0 0 0 4px rgba(79,70,229,0.12);
            }

            .btn-verify{
                width: 100%;
                height: 50px;
                border: none;
                border-radius: 12px;
                background: linear-gradient(135deg,#4f46e5,#7c3aed);
                color: white;
                font-weight: 600;
                transition: 0.3s;
            }

            .btn-verify:hover{
                transform: translateY(-2px);
                box-shadow: 0 10px 20px rgba(79,70,229,0.25);
            }

            .btn-resend{
                width: 100%;
                height: 50px;
                border-radius: 12px;
                border: 1px solid #d1d5db;
                background: white;
                color: #4f46e5;
                font-weight: 600;
                transition: 0.3s;
            }

            .btn-resend:hover{
                background: #f8f9ff;
                border-color: #4f46e5;
            }

            .error{
                background: #fee2e2;
                color: #dc2626;
                padding: 12px;
                border-radius: 10px;
                text-align: center;
                margin-bottom: 15px;
            }

            .success{
                background: #dcfce7;
                color: #16a34a;
                padding: 12px;
                border-radius: 10px;
                text-align: center;
                margin-bottom: 15px;
            }

            .divider{
                text-align: center;
                margin: 20px 0;
                color: #9ca3af;
                font-size: 14px;
            }

            .timer-note{
                text-align: center;
                font-size: 13px;
                color: #6b7280;
                margin-top: 15px;
            }
        </style>
    </head>

    <body>

        <div class="otp-card">

            <div class="icon-box">
                <i class="bi bi-envelope-check"></i>
            </div>

            <h2>Xác minh OTP</h2>

            <p class="description">
                Chúng tôi đã gửi mã xác minh đến email của bạn.
                Vui lòng nhập mã OTP để tiếp tục đặt lại mật khẩu.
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
                       class="otp-input"
                       placeholder="Nhập mã OTP"
                       required>

                <br><br>

                <button type="submit"
                        class="btn-verify">

                    <i class="bi bi-shield-check me-2"></i>
                    Xác thực

                </button>

            </form>

            <div class="divider">
                hoặc
            </div>

            <form action="${pageContext.request.contextPath}/resend-otp"
                  method="post">

                <button type="submit"
                        class="btn-resend">

                    <i class="bi bi-arrow-clockwise me-2"></i>
                    Gửi lại mã OTP

                </button>

            </form>

            <div class="timer-note">
                Không nhận được email? Hãy kiểm tra thư rác (Spam)
                hoặc yêu cầu gửi lại mã.
            </div>

        </div>

    </body>
</html>