<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Đăng nhập | CV Project</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
    </head> 

    <body>
        <main class="login-page">
            <a class="home-link" href="${pageContext.request.contextPath}/home">
                <i class="bi bi-arrow-left"></i>
                Trang chủ
            </a>

            <section class="login-shell">
                <div class="login-intro" aria-label="Giới thiệu CV Project">
                    <div class="brand-mark">
                        <i class="bi bi-briefcase-fill"></i>
                        <span>CV Project</span>
                    </div>

                    <div class="intro-copy">
                        <span class="intro-kicker">Nền tảng tuyển dụng thông minh</span>
                        <h1>Kết nối ứng viên phù hợp với cơ hội nghề nghiệp tốt hơn.</h1>
                        <p>
                            Quản lý hồ sơ, tìm việc và theo dõi quy trình ứng tuyển trong một trải nghiệm gọn gàng,
                            chuyên nghiệp.
                        </p>
                    </div>

                    <div class="intro-visual" aria-hidden="true">
                        <div class="visual-card visual-card-main">
                            <div class="visual-icon">
                                <i class="bi bi-person-check"></i>
                            </div>
                            <div>
                                <strong>Hồ sơ nổi bật</strong>
                                <span>Cập nhật kỹ năng và kinh nghiệm</span>
                            </div>
                        </div>

                        <div class="visual-grid">
                            <div>
                                <i class="bi bi-search"></i>
                                <span>Tìm việc nhanh</span>
                            </div>
                            <div>
                                <i class="bi bi-shield-check"></i>
                                <span>Bảo mật tài khoản</span>
                            </div>
                        </div>
                    </div>
                </div>


                <div class="login-card-wrap">
                    <section class="login-card" aria-labelledby="loginTitle">
                        <div class="login-card-head">
                            <span class="form-icon">
                                <i class="bi bi-box-arrow-in-right"></i>
                            </span>
                            <h2 id="loginTitle">Đăng nhập</h2>
                            <p>Chào mừng bạn quay trở lại</p>
                        </div>

                        <c:if test="${not empty error}">
                            <div class="login-alert" role="alert">
                                <i class="bi bi-exclamation-circle"></i>
                                <span><c:out value="${error}"/></span>
                            </div>
                        </c:if>

                        

                        <c:if test="${not empty success}">
                            <div class="alert alert-success">
                                ${success}
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/login"
                              method="post"
                              class="login-form">
                            <div class="form-field">
                                <label for="email">Email</label>
                                <div class="input-shell">
                                    <i class="bi bi-envelope"></i>
                                    <input type="email"
                                           id="email"
                                           name="email"
                                           value="<c:out value='${param.email}'/>"
                                           placeholder="Nhập email của bạn"
                                           autocomplete="email"
                                           required>
                                    <span class="input-placeholder-icon"></span>
                                </div>
                            </div>

                            <div class="form-field">
                                <div class="label-row">
                                    <label for="password">Mật khẩu</label>
                                    <a href="${pageContext.request.contextPath}/forgot" class="forgot-link">Quên mật khẩu?</a>
                                </div>

                                <div class="input-shell">
                                    <i class="bi bi-lock"></i>
                                    <input type="password"
                                           id="password"
                                           name="password"
                                           placeholder="Nhập mật khẩu"
                                           autocomplete="current-password"
                                           minlength="8"
                                           required>
                                    <button type="button"
                                            class="toggle-password"
                                            data-toggle-password
                                            aria-label="Hiện mật khẩu"
                                            aria-pressed="false">
                                        <i class="bi bi-eye"></i>
                                    </button>
                                </div>
                            </div>

                            <button class="login-button" type="submit">
                                Đăng nhập
                                <i class="bi bi-arrow-right"></i>
                            </button>
<!--                            <div class="divider">
                                <span>Hoặc</span>
                            </div>

                            <a href="${pageContext.request.contextPath}/google-login"
                               class="google-login-btn">

                                <img src="https://developers.google.com/identity/images/g-logo.png"
                                     alt="Google">

                                <span>Đăng nhập với Google</span>
                            </a>-->
                        </form>

                        <div class="register-row">
                            <span>Chưa có tài khoản?</span>
                            <button onclick="openModal()" class="register-link" type="button">
                                Đăng ký ngay
                            </button>
                        </div>
                    </section>
                </div>
            </section>
        </main>

        <jsp:include page="/view/public/modal.jsp"/>
        <jsp:include page="/view/public/notify.jsp"/>
        <script src="${pageContext.request.contextPath}/js/login.js"></script>
    </body>
</html>
