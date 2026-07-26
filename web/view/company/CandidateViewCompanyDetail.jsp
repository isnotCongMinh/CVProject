<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <title>
            ${not empty company ? company.companyName : 'Không tìm thấy công ty'}
        </title>

        <!-- Bootstrap -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <!-- Bootstrap Icons -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css"
              rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/user-content.css">

    </head>

    <body class="bg-light">

        <%@ include file="./../public/header.jsp" %>

        <div class="container py-4" style="max-width: 1200px;">

            <c:choose>

                <%-- Không tìm thấy công ty --%>
                <c:when test="${empty company}">

                    <div class="py-5 text-center">

                        <i class="bi bi-building text-secondary opacity-50 mb-3"
                           style="font-size: 4rem;"></i>

                        <h2 class="text-secondary mb-2 h4">
                            Không tìm thấy công ty
                        </h2>

                        <p class="text-muted mb-4">
                            Công ty này có thể đã bị gỡ hoặc không tồn tại.
                        </p>

                        <a href="jobs"
                           class="btn btn-primary px-4 rounded-3">
                            Xem việc làm
                        </a>

                    </div>

                </c:when>

                <%-- Có công ty --%>
                <c:otherwise>

                    <!-- Breadcrumb -->
                    <nav class="d-flex align-items-center gap-2 mb-4 text-muted small">

                        <a href="home"
                           class="text-decoration-none text-muted">
                            Trang chủ
                        </a>

                        <i class="bi bi-chevron-right"></i>

                        <a href="jobs"
                           class="text-decoration-none text-muted">
                            Việc làm
                        </a>

                        <i class="bi bi-chevron-right"></i>

                        <span class="text-dark fw-semibold">
                            ${company.companyName}
                        </span>

                    </nav>

                    <div class="row g-4">

                        <!-- LEFT CONTENT -->
                        <div class="col-lg-8">

                            <div class="card border-0 shadow-sm rounded-4 p-4 p-md-5">

                                <!-- HEADER -->
                                <div class="d-flex align-items-start gap-4 mb-4">

                                    <div class="rounded-4 bg-white border shadow-sm
                                         d-flex align-items-center
                                         justify-content-center flex-shrink-0"
                                         style="width: 110px;
                                         height: 110px;
                                         overflow: hidden;">

                                        <c:choose>
                                            <c:when test="${not empty company.logoUrl}">
                                                <img src="${pageContext.request.contextPath}/${company.logoUrl}"
                                                     alt="${company.companyName}"
                                                     class="img-fluid object-fit-contain p-2"
                                                     style="max-height: 100px;"
                                                     >

                                                <!-- Hiển thị khi ảnh lỗi -->
                                                <div class="w-100 h-100 d-none align-items-center justify-content-center">
                                                    <i class="bi bi-building fs-2 text-secondary"></i>
                                                </div>
                                            </c:when>

                                            <c:otherwise>
                                                <i class="bi bi-building fs-2 text-secondary"></i>
                                            </c:otherwise>
                                        </c:choose>

                                    </div>

                                    <!-- INFO -->
                                    <div class="flex-grow-1">

                                        <h1 class="fw-bold text-dark mb-2">
                                            ${company.companyName}
                                        </h1>

                                        <div class="d-flex flex-wrap gap-3 text-muted">

                                            <span>
                                                <i class="bi bi-people-fill"></i>
                                                ${company.companySize}
                                            </span>

                                            <span>
                                                <i class="bi bi-geo-alt-fill"></i>
                                                ${company.address}
                                            </span>
                                            <span>
                                                <i class="bi bi-envelope-fill"></i>
                                                ${company.email}
                                            </span>
                                        </div>

                                    </div>

                                </div>

                                <!-- COMPANY INFO -->
                                <div class="row row-cols-1 row-cols-md-2 g-4
                                     p-4 bg-light rounded-4 mb-5 mt-4">

                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-building fs-4 text-primary"></i>

                                        <div>
                                            <div class="text-muted small">
                                                Tên công ty
                                            </div>

                                            <div class="fw-semibold">
                                                ${company.companyName}
                                            </div>
                                        </div>
                                    </div>

                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-receipt fs-4 text-success"></i>

                                        <div>
                                            <div class="text-muted small">
                                                Mã số thuế
                                            </div>

                                            <div class="fw-semibold">
                                                ${company.taxCode}
                                            </div>
                                        </div>
                                    </div>

                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-telephone-fill fs-4 text-danger"></i>

                                        <div>
                                            <div class="text-muted small">
                                                Số điện thoại
                                            </div>

                                            <div class="fw-semibold">
                                                ${company.phoneNumber}
                                            </div>
                                        </div>
                                    </div>

                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-envelope-fill fs-4 text-warning"></i>

                                        <div>
                                            <div class="text-muted small">
                                                Email
                                            </div>

                                            <div class="fw-semibold">
                                                ${company.email}
                                            </div>
                                        </div>
                                    </div>

                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-globe fs-4 text-info"></i>

                                        <div>
                                            <div class="text-muted small">
                                                Website
                                            </div>

                                            <a href="${company.websiteUrl}"
                                               target="_blank"
                                               class="text-decoration-none">

                                                ${company.websiteUrl}

                                            </a>
                                        </div>
                                    </div>

                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-geo-alt-fill fs-4 text-secondary"></i>

                                        <div>
                                            <div class="text-muted small">
                                                Địa chỉ
                                            </div>

                                            <div class="fw-semibold">
                                                ${company.address}
                                            </div>
                                        </div>
                                    </div>

                                </div>

                                <!-- DESCRIPTION -->
                                <section>

                                    <div class="d-flex align-items-center gap-3 mb-4">

                                        <div class="rounded-3
                                             bg-primary bg-opacity-10
                                             d-flex align-items-center
                                             justify-content-center"
                                             style="width: 44px;
                                             height: 44px;">

                                            <i class="bi bi-file-text
                                               text-primary fs-5"></i>

                                        </div>

                                        <div>

                                            <h2 class="h5 fw-bold mb-0">
                                                Giới thiệu công ty
                                            </h2>

                                            <p class="text-muted mb-0 small">
                                                Thông tin chi tiết về doanh nghiệp
                                            </p>

                                        </div>

                                    </div>

                                    <div class="text-secondary user-content"
                                         style="line-height: 1.9;"><c:out value="${company.description}"/></div>

                                </section>

                            </div>
                        </div>

                        <!-- RIGHT SIDEBAR -->
                        <div class="col-lg-4">

                            <div class="card border-0 shadow-sm rounded-4 overflow-hidden">

                                <div class="bg-light border-bottom px-4 py-3">

                                    <h3 class="h6 fw-bold mb-0">
                                        Thông tin công ty
                                    </h3>

                                </div>

                                <div class="p-4 text-center">

                                    <c:choose>
                                        <c:when test="${not empty company.logoUrl}">
                                            <img src="${pageContext.request.contextPath}/${company.logoUrl}"
                                                 class="img-fluid rounded-4 border p-3 mb-3"
                                                 style="max-height: 120px;"
                                                 alt="${company.companyName}">
                                        </c:when>

                                        <c:otherwise>
                                            <div class="img-fluid rounded-4 border p-3 mb-3 d-flex align-items-center justify-content-center"
                                                 style="height: 120px;">
                                                <i class="bi bi-building fs-2 text-secondary"></i>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>

                                    <h4 class="fw-bold mb-2">
                                        ${company.companyName}
                                    </h4>

                                    <p class="text-muted small mb-3">
                                        ${company.address}
                                    </p>

                                    <a href="${company.websiteUrl}"
                                       target="_blank"
                                       class="btn btn-primary
                                       rounded-3
                                       w-100">

                                        <i class="bi bi-globe"></i>
                                        Xem website công ty

                                    </a>

                                </div>

                            </div>

                        </div>

                    </div>

                </c:otherwise>

            </c:choose>

        </div>


    </body>
</html>
