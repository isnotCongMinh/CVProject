<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>

        <meta charset="UTF-8">
        <title>Create Package</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">

        <style>

            body{
                background:#f8fafc;
            }

            .page-content{
                padding:30px;
            }

            .form-card{
                max-width:900px;
                margin:auto;
            }

            textarea{
                resize:none;
            }

        </style>

    </head>

    <body>

        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">

                <div class="page-content">
                    <a href="${pageContext.request.contextPath}/admin/package-levels?feature=${feature}"
                       class="btn btn-light border">

                        <i class="bi bi-arrow-left"></i>
                        Quay lại danh sách gói

                    </a>
                    <div class="d-flex align-items-center gap-3 mb-4">



                        <div>

                            <h2 class="fw-bold mb-0">
                                Chỉnh sửa gói đăng ký
                            </h2>

                            <small class="text-muted">
                                Chỉnh sửa gói thành viên cho hệ thống
                            </small>

                        </div>

                    </div>

                    <div class="card border-0 shadow-sm form-card">

                        <div class="card-body p-4">

                            <form action="${pageContext.request.contextPath}/admin/package/edit"
                                  method="post">
                                <input type="hidden"
                                       name="packageId"
                                       value="${formSubmitted ? packageIdValue : AIPackage.packageId}">

                                <!-- NAME -->

                                <input type="hidden"
                                       name="feature"
                                       value="${feature}">

                                <div class="mb-3">
                                    <label class="form-label fw-semibold">
                                        Gói AI
                                    </label>

                                    <div class="form-control bg-light">
                                        <c:choose>
                                            <c:when test="${feature == 'candidate'}">
                                                AI Matching JD cho ứng viên
                                            </c:when>
                                            <c:otherwise>
                                                AI Screening CV cho nhà tuyển dụng
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>



                                <!-- PRICE -->

                                <div class="mb-3">

                                    <label class="form-label fw-semibold"
                                           >

                                        Giá (VNĐ)

                                    </label>

                                    <input type="number"
                                           name="price"
                                           min="10000"
                                           max="10000000"
                                           class="form-control ${not empty priceError ? 'is-invalid' : ''}"
                                           placeholder="Ví dụ: 199000"
                                           value="${formSubmitted ? priceValue : AIPackage.price}"
                                           required>

                                    <c:if test="${not empty priceError}">
                                        <div class="invalid-feedback">
                                            ${priceError}
                                        </div>
                                    </c:if>

                                </div>

                                <!-- DURATION -->

                                <div class="mb-3">

                                    <label class="form-label fw-semibold"
                                           >

                                        Thời hạn (tháng)

                                    </label>

                                    <input type="number"
                                           name="durationMonths"
                                           min="1"
                                           max="120"
                                           step="1"
                                           class="form-control ${not empty durationError ? 'is-invalid' : ''}"
                                           placeholder="Ví dụ: 1, 3, 6, 12"
                                           value="${formSubmitted ? durationValue : AIPackage.durationMonths}"
                                           required>

                                    <c:if test="${not empty durationError}">
                                        <div class="invalid-feedback">
                                            ${durationError}
                                        </div>
                                    </c:if>

                                </div>

                                <!-- FEATURE -->

                                <div class="mb-3">

                                    <label class="form-label fw-semibold">

                                        Mức gói

                                    </label>

                                    <input type="text"
                                           name="name"
                                           maxlength="255"
                                           class="form-control ${not empty nameError ? 'is-invalid' : ''}"
                                           placeholder="Nhập mức gói..."
                                           value="${formSubmitted ? nameValue : AIPackage.name}"
                                           required>

                                    <c:if test="${not empty nameError}">
                                        <div class="invalid-feedback">
                                            ${nameError}
                                        </div>
                                    </c:if>

                                </div>

                                <!-- DESCRIPTION -->

                                <div class="mb-3">

                                    <label class="form-label fw-semibold">

                                        Mô tả

                                    </label>

                                    <textarea
                                        name="description"
                                        rows="5"
                                        maxlength="5000"
                                        class="form-control ${not empty descriptionError ? 'is-invalid' : ''}"
                                        placeholder="Mô tả quyền lợi của gói...">${formSubmitted ? descriptionValue : AIPackage.description}</textarea>

                                    <c:if test="${not empty descriptionError}">
                                        <div class="invalid-feedback">
                                            ${descriptionError}
                                        </div>
                                    </c:if>

                                </div>

                                <!-- STATUS -->

                                <div class="mb-4">

                                    <label class="form-label fw-semibold">

                                        Trạng thái

                                    </label>

                                    <select name="status"
                                            class="form-select">

                                        <option value="active"
                                                ${(formSubmitted && statusValue == 'active')
                                                    || (!formSubmitted && AIPackage.status == 'ACTIVE')
                                                    ? 'selected' : ''}>

                                            Active

                                        </option>

                                        <option value="inactive"
                                                ${(formSubmitted && statusValue == 'inactive')
                                                    || (!formSubmitted && AIPackage.status == 'INACTIVE')
                                                    ? 'selected' : ''}>

                                            Inactive

                                        </option>

                                    </select>

                                </div>

                                <!-- BUTTON -->

                                <div class="d-flex justify-content-end gap-2">

                                    <a href="${pageContext.request.contextPath}/admin/package-levels?feature=${feature}"
                                       class="btn btn-secondary">

                                        Hủy

                                    </a>

                                    <button type="submit"
                                            class="btn btn-primary">

                                        <i class="bi bi-check-circle"></i>

                                        Cập nhật

                                    </button>

                                </div>

                            </form>

                        </div>

                    </div>

                </div>

            </main>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>

    </body>
</html>
