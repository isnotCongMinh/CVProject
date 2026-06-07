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
              href="${pageContext.request.contextPath}/css/recruiterRegister.css">
    </head>

    <body>

        <div class="container py-5">

            <form action="${pageContext.request.contextPath}/resubmit-company"
                  method="post"
                  class="register-form">

                <h2 class="mb-4">
                    Cập nhật thông tin công ty
                </h2>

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

                        <label>Tên công ty</label>

                        <input type="text"
                               name="companyName"
                               value="${company.companyName}"
                               required>

                    </div>

                    <div class="form-field">

                        <label>Mã số thuế</label>

                        <input type="text"
                               name="taxCode"
                               value="${company.taxCode}"
                               required>

                    </div>

                    <div class="form-field">

                        <label>Email công ty</label>

                        <input type="email"
                               name="companyEmail"
                               value="${company.email}"
                               required>

                    </div>

                    <div class="form-field">

                        <label>Số điện thoại</label>

                        <input type="text"
                               name="phoneNumber"
                               value="${company.phoneNumber}">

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

                        <label>Địa chỉ công ty</label>

                        <input type="text"
                               name="address"
                               value="${company.address}"
                               required>

                    </div>

                    <div class="form-field full-width">

                        <label>Mô tả công ty</label>

                        <textarea name="description"
                                  rows="5">${company.description}</textarea>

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

            </form>

        </div>

    </body>
</html>