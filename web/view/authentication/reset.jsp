<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Đặt lại mật khẩu</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <style>
            body{
                min-height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
                background: linear-gradient(135deg,#4f46e5,#7c3aed);
                font-family: "Segoe UI", sans-serif;
            }

            .reset-card{
                width: 450px;
                background: white;
                border-radius: 24px;
                padding: 40px;
                box-shadow: 0 20px 50px rgba(0,0,0,0.15);
            }

            .icon-box{
                width: 85px;
                height: 85px;
                border-radius: 50%;
                background: rgba(79,70,229,0.1);
                display: flex;
                justify-content: center;
                align-items: center;
                margin: 0 auto 20px;
                color: #4f46e5;
                font-size: 38px;
            }

            h3{
                text-align: center;
                font-weight: 700;
                margin-bottom: 10px;
                color: #1f2937;
            }

            .subtitle{
                text-align: center;
                color: #6b7280;
                margin-bottom: 25px;
                font-size: 14px;
            }

            .form-label{
                font-weight: 600;
                color: #374151;
            }

            .form-control{
                height: 50px;
                border-radius: 12px;
            }

            .form-control:focus{
                border-color: #4f46e5;
                box-shadow: 0 0 0 4px rgba(79,70,229,0.12);
            }

            .btn-update{
                width: 100%;
                height: 50px;
                border: none;
                border-radius: 12px;
                background: linear-gradient(135deg,#4f46e5,#7c3aed);
                color: white;
                font-weight: 600;
                transition: 0.3s;
            }

            .btn-update:hover{
                transform: translateY(-2px);
                box-shadow: 0 10px 20px rgba(79,70,229,0.25);
            }

            .error-message{
                color: #dc2626;
                font-size: 14px;
                margin-top: 8px;
                display: none;
            }

            .success-message{
                color: #16a34a;
                font-size: 14px;
                margin-top: 8px;
                display: none;
            }
        </style>
    </head>

    <body>

        <div class="reset-card">

            <div class="icon-box">
                <i class="bi bi-key"></i>
            </div>

            <h3>Đặt lại mật khẩu</h3>

            <p class="subtitle">
                Hãy tạo một mật khẩu mới cho tài khoản của bạn
            </p>

            <form id="resetForm"
                  action="${pageContext.request.contextPath}/reset"
                  method="post">

                <div class="mb-3">

                    <label class="form-label">
                        Mật khẩu mới
                    </label>

                    <input type="password"
                           class="form-control"
                           id="newPassword"
                           name="newPassword"
                           required>

                </div>

                <div class="mb-3">

                    <label class="form-label">
                        Xác nhận mật khẩu
                    </label>

                    <input type="password"
                           class="form-control"
                           id="confirmPassword"
                           required>

                    <div id="errorMessage"
                         class="error-message">
                        Mật khẩu xác nhận không khớp
                    </div>

                    <div id="successMessage"
                         class="success-message">
                        Mật khẩu khớp
                    </div>

                </div>

                <button type="submit"
                        class="btn-update">

                    <i class="bi bi-check-circle me-2"></i>
                    Cập nhật mật khẩu

                </button>

            </form>

        </div>

        <script>
            const form = document.getElementById("resetForm");
            const password = document.getElementById("newPassword");
            const confirmPassword = document.getElementById("confirmPassword");

            const errorMessage = document.getElementById("errorMessage");
            const successMessage = document.getElementById("successMessage");

            function validatePassword() {

                if (confirmPassword.value === "") {
                    errorMessage.style.display = "none";
                    successMessage.style.display = "none";
                    return;
                }

                if (password.value === confirmPassword.value) {
                    errorMessage.style.display = "none";
                    successMessage.style.display = "block";
                } else {
                    successMessage.style.display = "none";
                    errorMessage.style.display = "block";
                }
            }

            password.addEventListener("input", validatePassword);
            confirmPassword.addEventListener("input", validatePassword);

            form.addEventListener("submit", function (e) {

                if (password.value !== confirmPassword.value) {

                    e.preventDefault();

                    successMessage.style.display = "none";
                    errorMessage.style.display = "block";

                    confirmPassword.focus();
                }

            });
        </script>

    </body>
</html>