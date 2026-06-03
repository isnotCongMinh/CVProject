<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Recruiter Register</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recruiterRegister.css">


      

    </head>

    <body>


<main class="register-page">

    <a class="home-link"
       href="${pageContext.request.contextPath}/home">
        ← Trang chủ
    </a>

    <section class="register-shell">

        <div class="register-intro">

            <div class="brand-mark">
                <span>🏢</span>
                <strong>CV Project</strong>
            </div>

            <div class="intro-copy">

                <span class="intro-kicker">
                    Đăng ký Nhà tuyển dụng
                </span>

                <h1>
                    Tiếp cận ứng viên phù hợp nhanh chóng.
                </h1>

                <p>
                    Tạo tài khoản nhà tuyển dụng, đăng và quản lý tin tuyển dụng, đồng thời kết nối với những ứng viên phù hợp thông qua nền tảng tuyển dụng hiện đại.
                </p>

            </div>

        </div>

        <div class="register-card-wrap">

            <div class="register-card">

                <div class="register-card-head">

                    <div class="form-icon">
                        🏢
                    </div>

                    <h2>Đăng ký Nhà tuyển dụng</h2>

                    <p>Tạo tài khoản nhà tuyển dụng</p>

                </div>

                <p class="error">
                    ${error}
                </p>

                <form action="${pageContext.request.contextPath}/register"
                      method="post"
                      class="register-form">

                    <div class="form-field">

                        <label>Đại diện công ty</label>

                        <input type="text"
                               name="fullName"
                               placeholder="Nhập tên người đại diện công ty"
                               required>

                    </div>

                    <div class="form-field">

                        <label>Tên người dùng</label>

                        <input type="text"
                               name="username"
                               placeholder="Nhập tên người dùng"
                               required>

                    </div>

                    <div class="form-field">

                        <label>Email</label>

                        <input type="email"
                               name="email"
                               placeholder="Nhập email"
                               required>

                    </div>

                    <div class="form-field">

                        <label>Mật khẩu</label>

                        <input type="password"
                               name="password"
                               placeholder="Tạo mật khẩu của bạn"
                               minlength="8"
                               required>

                    </div>

                    <input type="hidden"
                           name="role"
                           value="RECRUITER">

                    <button class="register-btn"
                            type="submit">
                        Đăng kí
                    </button>

                </form>

                <div class="divider">
                    <span>Hoặc</span>
                </div>

                <button class="google-btn">

                    <img
                        src="https://developers.google.com/identity/images/g-logo.png"
                        alt="Google logo">

                    <span>Đăng nhập với Google</span>

                </button>

                <div class="bottom">

                    Đã có tài khoản?

                    <a href="${pageContext.request.contextPath}/login">
                        Đăng nhập
                    </a>

                </div>

            </div>

        </div>

    </section>

</main>


</body>

</html>

