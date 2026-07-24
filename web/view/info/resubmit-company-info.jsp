<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Resubmit Company Information</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/recruiterRegister.css">
    </head>

    <body>

        <div class="container py-5">
            <a href="${pageContext.request.contextPath}/logout"
                   class="logout-btn">

                    <i class="fa-solid fa-right-from-bracket"></i>

                    Quay lại

                </a>
            <form action="${pageContext.request.contextPath}/resubmit-company"
                  method="post"
                  enctype="multipart/form-data"
                  class="register-form">

                <h2 class="mb-4">
                    Cập nhật thông tin công ty
                </h2>

                <!-- ERROR -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger">
                        ${error}
                    </div>
                </c:if>

                <!-- REJECT REASON -->
                <c:if test="${not empty company.rejectReason}">

                    <div class="alert alert-danger">

                        <strong>
                            Lý do từ chối:
                        </strong>

                        <br>

                        ${company.rejectReason}

                    </div>

                </c:if>

                <h5 class="section-heading">
                    Thông tin công ty
                </h5>

                <div class="form-grid">

                    <div class="form-field">

                        <label>Tên công ty*</label>

                        <input type="text"
                               name="companyName"
                               value="${company.companyName}"
                               required>

                        <c:if test="${not empty companyNameError}">
                            <div class="text-danger mt-1">
                                <c:out value="${companyNameError}"/>
                            </div>
                        </c:if>

                    </div>

                    <div class="form-field">

                        <label>Mã số thuế*</label>

                        <input type="text"
                               name="taxCode"
                               value="${company.taxCode}"
                               required>

                        <c:if test="${not empty taxCodeError}">
                            <div class="text-danger mt-1">
                                <c:out value="${taxCodeError}"/>
                            </div>
                        </c:if>

                    </div>

                    <div class="form-field">

                        <label>Email công ty*</label>

                        <input type="email"
                               name="companyEmail"
                               value="${company.email}"
                               required>

                        <c:if test="${not empty companyEmailError}">
                            <div class="text-danger mt-1">
                                <c:out value="${companyEmailError}"/>
                            </div>
                        </c:if>

                    </div>

                    <div class="form-field">

                        <label>Số điện thoại*</label>

                        <input type="text"
                               name="phoneNumber"
                               value="${company.phoneNumber}">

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
                               value="${company.companySize}">

                    </div>

                    <div class="form-field">

                        <label>Website</label>

                        <input type="text"
                               name="websiteUrl"
                               value="${company.websiteUrl}">

                    </div>

                    <div class="form-field full-width">

                        <label>Địa chỉ công ty*</label>

                        <input type="text"
                               name="address"
                               value="${company.address}"
                               required>

                        <c:if test="${not empty addressError}">
                            <div class="text-danger mt-1">
                                <c:out value="${addressError}"/>
                            </div>
                        </c:if>

                    </div>

                    <div class="form-field full-width">

                        <label>Mô tả công ty</label>

                        <textarea name="description"
                                  rows="5">${company.description}</textarea>

                    </div>

                    <!-- REGISTRATION CERTIFICATE -->
                    <div class="form-field full-width">

                        <label>Giấy chứng nhận đăng ký doanh nghiệp*</label>

                        <div class="certificate-upload">

                            <input type="file"
                                   id="registrationCertificate"
                                   name="registrationCertificate"
                                   accept=".jpg,.jpeg,.png,.pdf">

                            <label for="registrationCertificate"
                                   class="upload-box">

                                <i class="bi bi-cloud-arrow-up"></i>

                                <span class="upload-title">
                                    Chọn file chứng nhận mới
                                </span>

                            </label>

                            <small class="upload-note">
                                Bỏ trống nếu muốn giữ file hiện tại. Hỗ trợ JPG, PNG hoặc PDF. Tối đa 5MB.
                            </small>

                        </div>

                        <c:if test="${not empty company.registrationCertificate}">
                            <div class="current-certificate">

                                <span>
                                    File hiện tại:
                                </span>

                                <a href="${pageContext.request.contextPath}${company.registrationCertificate}"
                                   target="_blank">
                                    Xem giấy chứng nhận đã upload
                                </a>

                            </div>
                        </c:if>

                    </div>

                </div>

                <!-- COMPANY ID -->
                <input type="hidden"
                       name="companyId"
                       value="${company.companyId}">

                <button type="submit"
                        class="register-btn">

                    Gửi lại để xét duyệt

                </button>
                

                

            </div>
            </form>
            
        </div>

        <script>
            const fileInput = document.getElementById("registrationCertificate");
            const uploadTitle = document.querySelector(".upload-title");

            fileInput.addEventListener("change", function () {
                if (this.files.length > 0) {
                    uploadTitle.textContent = this.files[0].name;
                } else {
                    uploadTitle.textContent = "Chọn file chứng nhận mới";
                }
            });
        </script>

    </body>
</html>
