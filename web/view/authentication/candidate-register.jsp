<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Candidate Register</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/candidateRegister.css">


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
                        <span>💼</span>
                        <strong>CV Project</strong>
                    </div>

                    <div class="intro-copy">
                        <span class="intro-kicker">
                            Đăng ký Ứng viên
                        </span>

                        <h1>
                            Bắt đầu hành trình nghề nghiệp của bạn.
                        </h1>

                        <p>
                            Tạo hồ sơ ứng viên, tìm kiếm việc làm phù hợp
                            và kết nối với hàng trăm nhà tuyển dụng.
                        </p>
                    </div>

                </div>

                <div class="register-card-wrap">

                    <section class="register-card">

                        <div class="register-card-head">

                            <div class="form-icon">
                                👤
                            </div>

                            <h2>Đăng ký ứng viên</h2>

                            <p>Tạo tài khoản mới</p>

                        </div>

                        <p class="error">
                            ${error}
                        </p>

                        <form action="${pageContext.request.contextPath}/register"
                              method="post"
                              class="register-form">

                            <!-- ========================= -->
                            <!-- ACCOUNT INFO -->
                            <!-- ========================= -->

                            <h5 class="section-heading">
                                Thông tin tài khoản
                            </h5>

                            <div class="form-grid">

                                <div class="form-field">
                                    <label>Tên người dùng *</label>
                                    <input type="text"
                                           name="username"
                                           value="${param.username}"
                                           placeholder="Nhập tên người dùng"
                                           required>
                                </div>

                                <div class="form-field">
                                    <label>Email *</label>
                                    <input type="email"
                                           name="email"
                                           value="${param.email}"
                                           placeholder="Nhập email"
                                           required>
                                </div>

                                <div class="form-field">
                                    <label>Mật khẩu *</label>

                                    <div class="input-shell">
                                        <input type="password"
                                               name="password"
                                               value="${param.password}"
                                               class="password-input"
                                               placeholder="Tạo mật khẩu"
                                               required>

                                        <button type="button"
                                                class="toggle-password">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>
                                    <div class="password-guide">
                                        <small>
                                            • Tối thiểu 8 ký tự <br>
                                            • Chứa ít nhất 1 chữ cái in hoa và 1 chữ cái in thường <br>
                                            • Chứa ít nhất 1 chữ số
                                        </small>
                                    </div>
                                </div>

                                <div class="form-field">
                                    <label>Xác nhận mật khẩu *</label>

                                    <div class="input-shell">
                                        <input type="password"
                                               name="confirmPassword"
                                               value="${param.confirmPassword}"
                                               class="password-input"
                                               placeholder="Nhập lại mật khẩu"
                                               required>

                                        <button type="button"
                                                class="toggle-password">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>

                                    <c:if test="${not empty passwordError}">
                                        <div class="text-danger mt-1">
                                            ${passwordError}
                                        </div>
                                    </c:if>
                                </div>

                            </div>

                            <hr>

                            <!-- ========================= -->
                            <!-- PERSONAL INFO -->
                            <!-- ========================= -->

                            <h5 class="section-heading">
                                Thông tin cá nhân
                            </h5>

                            <div class="form-grid">

                                <div class="form-field">
                                    <label>Họ và tên *</label>
                                    <input type="text"
                                           name="fullName"
                                           value="${param.fullName}"
                                           placeholder="Nguyễn Văn A"
                                           required>
                                </div>

                                <div class="form-field">
                                    <label>Số điện thoại</label>
                                    <input type="text"
                                           name="phoneNumber"
                                           value="${param.phoneNumber}"
                                           placeholder="0901234567">
                                </div>

                                <div class="form-field">
                                    <label>Ngày sinh *</label>
                                    <input type="date"
                                           name="dateOfBirth"
                                           value="${param.dateOfBirth}">
                                </div>
                                <div class="form-field">
                                    <label>Giới tính</label>
                                    <select name="gender">
                                        <option value="">-- Chọn giới tính --</option>
                                        <option value="MALE">Nam</option>
                                        <option value="FEMALE">Nữ</option>
                                        <option value="OTHER">Khác</option>
                                    </select>
                                </div>


                                <div class="form-field full-width">
                                    <label>Địa chỉ</label>
                                    <input type="text"
                                           name="address"
                                           value="${param.address}"
                                           placeholder="Quận/Huyện, Tỉnh/Thành phố">
                                </div>

                                <div class="form-field full-width">
                                    <label>Giới thiệu bản thân</label>
                                    <textarea name="description"
                                              rows="4"
                                              placeholder="Giới thiệu ngắn gọn về bản thân">${param.description}</textarea>
                                </div>

                            </div>

                            <input type="hidden"
                                   name="role"
                                   value="CANDIDATE">

                            <button class="register-btn"
                                    type="submit">
                                Đăng ký
                            </button>

                        </form>

<!--                        <div class="divider">
                            <span>Hoặc</span>
                        </div>

                        <button class="google-btn">

                            <img
                                src="https://developers.google.com/identity/images/g-logo.png"
                                alt="Google">

                            <span>Đăng nhập với Google</span>

                        </button>-->

                        <div class="bottom">

                            Đã có tài khoản?

                            <a href="${pageContext.request.contextPath}/login">
                                Đăng nhập
                            </a>

                        </div>

                    </section>

                </div>

            </section>

        </main>
        <script src="${pageContext.request.contextPath}/js/register.js"></script>
    </body>
</html>

