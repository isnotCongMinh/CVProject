<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Quên mật khẩu</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        body {
            min-height: 100vh;
            background: linear-gradient(135deg, #4f46e5, #7c3aed);
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: "Segoe UI", sans-serif;
        }

        .forgot-card {
            border: none;
            border-radius: 24px;
            overflow: hidden;
            box-shadow: 0 20px 50px rgba(0,0,0,0.15);
        }

        .card-body {
            padding: 40px;
        }

        .icon-wrapper {
            width: 80px;
            height: 80px;
            background: rgba(79,70,229,0.1);
            color: #4f46e5;
            border-radius: 50%;
            margin: 0 auto 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 36px;
        }

        .title {
            font-weight: 700;
            color: #1f2937;
        }

        .subtitle {
            color: #6b7280;
            font-size: 14px;
            margin-bottom: 25px;
        }

        .form-label {
            font-weight: 600;
            color: #374151;
        }

        .form-control {
            height: 50px;
            border-radius: 12px;
            border: 1px solid #d1d5db;
        }

        .form-control:focus {
            border-color: #4f46e5;
            box-shadow: 0 0 0 0.2rem rgba(79,70,229,0.15);
        }

        .btn-reset {
            height: 50px;
            border-radius: 12px;
            font-weight: 600;
            background: linear-gradient(135deg, #4f46e5, #7c3aed);
            border: none;
            transition: all 0.3s ease;
        }

        .btn-reset:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 20px rgba(79,70,229,0.3);
        }

        .back-link {
            text-decoration: none;
            font-weight: 500;
            color: #4f46e5;
        }

        .back-link:hover {
            text-decoration: underline;
        }

        .alert {
            border-radius: 12px;
        }
    </style>
</head>

<body>

<div class="container">

    <div class="row justify-content-center">

        <div class="col-md-5 col-lg-4">

            <div class="card forgot-card">

                <div class="card-body">

                    <div class="icon-wrapper">
                        <i class="bi bi-shield-lock"></i>
                    </div>

                    <h3 class="text-center title mb-2">
                        Quên mật khẩu
                    </h3>

                    <p class="text-center subtitle">
                        Nhập email đã đăng ký để nhận hướng dẫn đặt lại mật khẩu
                    </p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">
                            ${error}
                        </div>
                    </c:if>

                    <c:if test="${not empty success}">
                        <div class="alert alert-success">
                            ${success}
                        </div>
                    </c:if>

                    <form action="${pageContext.request.contextPath}/forgot"
                          method="post">

                        <div class="mb-4">

                            <label class="form-label">
                                Email
                            </label>

                            <input type="email"
                                   class="form-control"
                                   name="email"
                                   placeholder="Nhập email của bạn"
                                   required>

                        </div>

                        <button type="submit"
                                class="btn btn-primary btn-reset w-100">

                            <i class="bi bi-envelope-paper me-2"></i>
                            Gửi yêu cầu

                        </button>

                    </form>

                    <div class="text-center mt-4">

                        <a class="back-link"
                           href="${pageContext.request.contextPath}/view/authentication/login.jsp">

                            <i class="bi bi-arrow-left"></i>
                            Quay lại đăng nhập

                        </a>

                    </div>

                </div>

            </div>

        </div>

    </div>

</div>

</body>
</html>