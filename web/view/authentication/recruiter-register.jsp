<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Recruiter Registration</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/recruiterRegister.css">
    </head>

    <body>
        <main class="register-page">

            <a class="home-link"
               href="${pageContext.request.contextPath}/home">
                <i class="bi bi-arrow-left"></i>
                Trang chủ
            </a>

            <section class="register-shell">

                <div class="register-intro">
                    <div class="brand-mark">
                        <span>🏢</span>
                        <strong>CV Project</strong>
                    </div>

                    <div class="intro-copy">
                        <span class="intro-kicker">
                            Nhà tuyển dụng
                        </span>

                        <h1>
                            Tuyển dụng nhanh hơn với nền tảng CV Project.
                        </h1>

                        <p>
                            Tạo tài khoản nhà tuyển dụng, đăng tin tuyển dụng,
                            quản lý hồ sơ ứng viên và tìm kiếm nhân tài phù hợp
                            cho doanh nghiệp của bạn.
                        </p>
                    </div>

                    <div class="intro-features">
                        <div class="feature-item">
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Duyệt hồ sơ ứng viên nhanh chóng</span>
                        </div>

                        <div class="feature-item">
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Quản lý tin tuyển dụng dễ dàng</span>
                        </div>

                        <div class="feature-item">
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Hệ thống thông báo thông minh</span>
                        </div>

                        <div class="feature-item">
                            <i class="bi bi-check-circle-fill"></i>
                            <span>Hỗ trợ doanh nghiệp tìm đúng nhân sự</span>
                        </div>
                    </div>
                </div>

                <div class="register-card-wrap">
                    <div class="register-card">

                        <div class="register-card-head">
                            <div class="form-icon">🏢</div>

                            <h2>Đăng ký Nhà tuyển dụng</h2>

                            <p>
                                Hoàn tất thông tin bên dưới để gửi yêu cầu xét duyệt
                            </p>
                        </div>

                        <c:if test="${not empty registerError}">
                            <div class="error-box">
                                <c:out value="${registerError}"/>
                            </div>
                        </c:if>

                        <form action="${pageContext.request.contextPath}/recruiterRegister"
                              method="post"
                              enctype="multipart/form-data"
                              class="register-form"
                              novalidate>

                            <h5 class="section-heading">
                                Thông tin tài khoản
                            </h5>

                            <div class="form-grid">

                                <div class="form-field">
                                    <label>Tên tài khoản *</label>
                                    <input type="text"
                                           name="username"
                                           value="<c:out value='${param.username}'/>"
                                           placeholder="Nhập tên tài khoản">

                                    <c:if test="${not empty usernameError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${usernameError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Email đăng nhập *</label>
                                    <input type="email"
                                           name="email"
                                           value="<c:out value='${param.email}'/>"
                                           placeholder="Nhập email">

                                    <c:if test="${not empty emailError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${emailError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Số điện thoại *</label>
                                    <input type="text"
                                           name="phoneNumberRe"
                                           value="<c:out value='${param.phoneNumberRe}'/>"
                                           placeholder="0901234567">

                                    <c:if test="${not empty phoneNumberReError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${phoneNumberReError}"/>
                                        </div>
                                    </c:if>
                                </div>
                                           
                                <div class="form-field">
                                    <label>Ngày sinh *</label>
                                    <input type="date"
                                           name="dateOfBirth"
                                           value="<c:out value='${param.dateOfBirth}'/>">

                                    <c:if test="${not empty dateOfBirthError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${dateOfBirthError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Mật khẩu *</label>

                                    <div class="input-shell">
                                        <input type="password"
                                               name="password"
                                               class="password-input"
                                               value="${param.password}"
                                               placeholder="Tạo mật khẩu">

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

                                    <c:if test="${not empty passwordError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${passwordError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Xác nhận mật khẩu *</label>

                                    <div class="input-shell">
                                        <input type="password"
                                               name="confirmPassword"
                                               class="password-input"
                                               value="${param.confirmPassword}"
                                               placeholder="Nhập lại mật khẩu">

                                        <button type="button"
                                                class="toggle-password">
                                            <i class="bi bi-eye"></i>
                                        </button>
                                    </div>

                                    <c:if test="${not empty confirmPasswordError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${confirmPasswordError}"/>
                                        </div>
                                    </c:if>
                                </div>
                            </div>

                            <hr>

                            <h5 class="section-heading">
                                Thông tin công ty
                            </h5>

                            <div class="form-grid">

                                <div class="form-field">
                                    <label>Đại diện công ty *</label>
                                    <input type="text"
                                           name="fullName"
                                           value="<c:out value='${param.fullName}'/>"
                                           placeholder="Nguyễn Văn A">

                                    <c:if test="${not empty fullNameError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${fullNameError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Tên công ty *</label>
                                    <input type="text"
                                           name="companyName"
                                           value="<c:out value='${param.companyName}'/>"
                                           placeholder="Công ty TNHH ABC">

                                    <c:if test="${not empty companyNameError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${companyNameError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Mã số thuế *</label>
                                    <input type="text"
                                           name="taxCode"
                                           value="<c:out value='${param.taxCode}'/>"
                                           placeholder="0102575014">

                                    <c:if test="${not empty taxCodeError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${taxCodeError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Email công ty *</label>
                                    <input type="email"
                                           name="companyEmail"
                                           value="<c:out value='${param.companyEmail}'/>"
                                           placeholder="hr@company.com">

                                    <c:if test="${not empty companyEmailError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${companyEmailError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Số điện thoại *</label>
                                    <input type="text"
                                           name="phoneNumber"
                                           value="<c:out value='${param.phoneNumber}'/>"
                                           placeholder="0901234567">

                                    <c:if test="${not empty phoneNumberError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${phoneNumberError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field">
                                    <label>Quy mô công ty</label>
                                    <input type="text"
                                           name="companySize"
                                           value="<c:out value='${param.companySize}'/>"
                                           placeholder="Ví dụ: 50 nhân viên hoặc 200+ nhân viên">
                                </div>

                                <div class="form-field full-width">
                                    <label>Website</label>
                                    <input type="text"
                                           name="websiteUrl"
                                           value="<c:out value='${param.websiteUrl}'/>"
                                           placeholder="https://company.com">
                                </div>

                                <div class="form-field full-width">
                                    <label>Giấy chứng nhận đăng ký doanh nghiệp *</label>

                                    <div class="certificate-upload">
                                        <input type="file"
                                               id="registrationCertificate"
                                               name="registrationCertificate"
                                               accept=".jpg,.jpeg,.png,.pdf">

                                        <label for="registrationCertificate"
                                               class="upload-box">
                                            <i class="bi bi-cloud-arrow-up"></i>

                                            <span class="upload-title">
                                                Chọn file chứng nhận
                                            </span>
                                        </label>

                                        <small class="upload-note">
                                            Hỗ trợ JPG, PNG hoặc PDF. Tối đa 5MB.
                                        </small>
                                    </div>

                                    <c:if test="${not empty certificateError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${certificateError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field full-width">
                                    <label>Địa chỉ công ty *</label>
                                    <input type="text"
                                           name="address"
                                           value="<c:out value='${param.address}'/>"
                                           placeholder="Số nhà, đường, quận, thành phố">

                                    <c:if test="${not empty addressError}">
                                        <div class="text-danger mt-1">
                                            <c:out value="${addressError}"/>
                                        </div>
                                    </c:if>
                                </div>

                                <div class="form-field full-width">
                                    <label>Mô tả công ty</label>
                                    <textarea name="description"
                                              rows="5"
                                              placeholder="Giới thiệu về doanh nghiệp của bạn..."><c:out value="${param.description}"/></textarea>
                                </div>
                            </div>

                            <!-- GIỮ NGUYÊN ROLE -->
                            <input type="hidden"
                                   name="role"
                                   value="RECRUITER">

                            <button class="register-btn"
                                    type="submit">

                                <i class="bi bi-send-fill"></i>
                                Gửi đăng ký
                            </button>
                        </form>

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

        <script src="${pageContext.request.contextPath}/js/register.js"></script>

        <script>
            const fileInput = document.getElementById(
                    "registrationCertificate"
                    );
            const uploadTitle = document.querySelector(".upload-title");

            fileInput.addEventListener("change", function () {
                if (this.files.length > 0) {
                    uploadTitle.textContent = this.files[0].name;
                } else {
                    uploadTitle.textContent
                            = "Chọn file giấy chứng nhận";
                }
            });
        </script>
    </body>
</html>