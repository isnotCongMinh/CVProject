
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="companyLogoSrc" value="" />
<c:set var="registrationCertificateSrc" value="" />

<c:if test="${not empty company.logoUrl}">
    <c:choose>
        <c:when test="${fn:startsWith(company.logoUrl, 'http://') or fn:startsWith(company.logoUrl, 'https://')}">
            <c:set var="companyLogoSrc" value="${company.logoUrl}" />
        </c:when>
        <c:when test="${fn:startsWith(company.logoUrl, '/')}">
            <c:set var="companyLogoSrc" value="${contextPath}${company.logoUrl}" />
        </c:when>
        <c:otherwise>
            <c:set var="companyLogoSrc" value="${contextPath}/${company.logoUrl}" />
        </c:otherwise>
    </c:choose>
</c:if>

<c:if test="${not empty company.registrationCertificate}">
    <c:choose>
        <c:when test="${fn:startsWith(company.registrationCertificate, 'http://') or fn:startsWith(company.registrationCertificate, 'https://')}">
            <c:set var="registrationCertificateSrc" value="${company.registrationCertificate}" />
        </c:when>
        <c:when test="${fn:startsWith(company.registrationCertificate, '/')}">
            <c:set var="registrationCertificateSrc" value="${contextPath}${company.registrationCertificate}" />
        </c:when>
        <c:otherwise>
            <c:set var="registrationCertificateSrc" value="${contextPath}/${company.registrationCertificate}" />
        </c:otherwise>
    </c:choose>
</c:if>

<c:set var="registrationCertificateFileTypeSource" value="${fn:toLowerCase(registrationCertificateSrc)}" />
<c:if test="${fn:contains(registrationCertificateFileTypeSource, '?')}">
    <c:set var="registrationCertificateFileTypeSource" value="${fn:substringBefore(registrationCertificateFileTypeSource, '?')}" />
</c:if>
<c:if test="${fn:contains(registrationCertificateFileTypeSource, '#')}">
    <c:set var="registrationCertificateFileTypeSource" value="${fn:substringBefore(registrationCertificateFileTypeSource, '#')}" />
</c:if>
<c:set var="registrationCertificateIsPdf" value="${fn:endsWith(registrationCertificateFileTypeSource, '.pdf')}" />
<c:set var="registrationCertificateIsImage"
       value="${fn:endsWith(registrationCertificateFileTypeSource, '.jpg')
                or fn:endsWith(registrationCertificateFileTypeSource, '.jpeg')
                or fn:endsWith(registrationCertificateFileTypeSource, '.png')
                or fn:endsWith(registrationCertificateFileTypeSource, '.webp')}" />

<!DOCTYPE html>
<html lang="vi">
    <head>

        <meta charset="UTF-8">
        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>
            ${not empty company ? company.companyName : 'Không tìm thấy công ty'}
        </title>

        <!-- Bootstrap -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <!-- Bootstrap Icons -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css"
              rel="stylesheet">

        <style>

            body {
                background: #f8fafc;
                overflow-x: hidden;
            }

            /* Layout */
            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            /* Company Logo */
            .company-logo {
                width: 120px;
                height: 120px;
                border-radius: 18px;
                object-fit: contain;
                background: #fff;
                border: 1px solid #e5e7eb;
                padding: 10px;
            }

            .company-logo-box {
                width: 70px;
                height: 70px;
                border-radius: 16px;
                background: #ffffff;
                border: 1px solid #e2e8f0;
                display: flex;
                align-items: center;
                justify-content: center;
                overflow: hidden;
                flex: 0 0 70px;
            }

            .company-logo-img {
                width: 100%;
                height: 100%;
                object-fit: contain;
                padding: 8px;
                background: #ffffff;
            }

            .company-logo-fallback {
                width: 100%;
                height: 100%;
                background: linear-gradient(135deg, #0f766e, #2563eb);
                color: #ffffff;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 24px;
                font-weight: 800;
                text-transform: uppercase;
            }

            .company-logo-fallback-hidden {
                display: none;
            }

            /* Card */
            .card {
                border: none;
                border-radius: 20px;
            }

            /* Info box */
            .info-item {
                display: flex;
                align-items: flex-start;
                gap: 14px;
                background: #f8fafc;
                border-radius: 16px;
                padding: 18px;
                height: 100%;
            }

            .info-item i {
                color: #0d6efd;
                font-size: 22px;
            }

            .info-label {
                font-size: 14px;
                color: #64748b;
                margin-bottom: 4px;
            }

            .info-value {
                font-weight: 600;
                color: #1e293b;
                word-break: break-word;
            }

            .description-box {
                line-height: 1.9;
                color: #475569;
                white-space: pre-line;
            }

            .certificate-info-card {
                align-items: center;
            }

            .certificate-info-card > i {
                width: 42px;
                height: 42px;
                border-radius: 14px;
                background: #eff6ff;
                color: #2563eb;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                flex: 0 0 42px;
                font-size: 21px;
            }

            .certificate-info-content {
                min-width: 0;
            }

            .certificate-info-value {
                display: flex;
                align-items: flex-start;
                flex-direction: column;
            }

            .certificate-action-link {
                display: inline-flex;
                align-items: center;
                gap: 6px;
                width: fit-content;
                margin-top: 6px;
                padding: 7px 12px;
                border: 1px solid #bfdbfe;
                border-radius: 999px;
                background: #eff6ff;
                color: #2563eb;
                font-family: inherit;
                font-size: 14px;
                font-weight: 700;
                line-height: 1.2;
                text-decoration: none;
                cursor: pointer;
                transition: all 0.18s ease;
            }

            .certificate-action-link:hover {
                background: #dbeafe;
                border-color: #93c5fd;
                color: #1d4ed8;
                transform: translateY(-1px);
                text-decoration: none;
            }

            .certificate-action-link i {
                color: currentColor;
                font-size: 14px;
            }

            .certificate-empty-text {
                margin-top: 6px;
                color: #94a3b8;
                font-size: 14px;
                font-weight: 600;
            }

            .certificate-modal-dialog {
                max-width: min(960px, calc(100vw - 32px));
            }

            .certificate-modal-content {
                border: none;
                border-radius: 22px;
                overflow: hidden;
                box-shadow: 0 24px 70px rgba(15, 23, 42, 0.28);
            }

            .certificate-modal-header {
                display: flex;
                align-items: flex-start;
                justify-content: space-between;
                gap: 18px;
                padding: 22px 26px;
                border-bottom: 1px solid #e5e7eb;
                background: #ffffff;
            }

            .certificate-modal-title {
                margin: 0;
                color: #0f172a;
                font-size: 22px;
                font-weight: 800;
            }

            .certificate-modal-subtitle {
                margin: 6px 0 0;
                color: #64748b;
                font-size: 14px;
            }

            .certificate-modal-close {
                width: 38px;
                height: 38px;
                border: none;
                border-radius: 12px;
                background: #f8fafc;
                color: #64748b;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                flex: 0 0 38px;
                cursor: pointer;
                transition: all 0.18s ease;
            }

            .certificate-modal-close:hover {
                background: #e2e8f0;
                color: #0f172a;
            }

            .certificate-modal-close i {
                font-size: 18px;
                line-height: 1;
            }

            .certificate-modal-actions {
                display: inline-flex;
                align-items: center;
                gap: 10px;
                flex: 0 0 auto;
            }

            .certificate-zoom-toolbar {
                display: inline-flex;
                align-items: center;
                gap: 8px;
                padding: 6px;
                border: 1px solid #e2e8f0;
                border-radius: 999px;
                background: #f8fafc;
            }

            .certificate-zoom-btn {
                height: 34px;
                min-width: 34px;
                border: none;
                border-radius: 999px;
                background: #ffffff;
                color: #334155;
                font-weight: 800;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                cursor: pointer;
                transition: all 0.18s ease;
            }

            .certificate-zoom-btn:hover {
                background: #eff6ff;
                color: #2563eb;
            }

            .certificate-zoom-btn:disabled {
                opacity: 0.45;
                cursor: not-allowed;
            }

            .certificate-zoom-btn:disabled:hover {
                background: #ffffff;
                color: #334155;
            }

            .certificate-zoom-btn i {
                font-size: 16px;
                line-height: 1;
            }

            .certificate-zoom-value {
                min-width: 52px;
                color: #2563eb;
                font-size: 13px;
                font-weight: 800;
                text-align: center;
            }

            .certificate-modal-body {
                padding: 22px;
                background: #f8fafc;
                max-height: 72vh;
                overflow: auto;
            }

            .certificate-preview-frame {
                width: 100%;
                min-height: 420px;
                border: 1px solid #e2e8f0;
                border-radius: 18px;
                background: #ffffff;
                display: flex;
                align-items: center;
                justify-content: center;
                padding: 18px;
                overflow: auto;
            }

            .certificate-preview-frame-image {
                display: block;
            }

            .certificate-preview-zoom-surface {
                min-width: 100%;
                min-height: 100%;
                display: flex;
                align-items: flex-start;
                justify-content: center;
            }

            .certificate-preview-image {
                display: block;
                max-width: 100%;
                max-height: 68vh;
                object-fit: contain;
                border-radius: 12px;
                box-shadow: 0 10px 28px rgba(15, 23, 42, 0.10);
                transition: width 0.18s ease, height 0.18s ease;
            }

            .certificate-preview-image.is-certificate-zoomed {
                max-width: none;
                max-height: none;
            }

            .certificate-preview-pdf {
                width: 100%;
                height: 68vh;
                border: none;
                border-radius: 12px;
                background: #ffffff;
            }

            .certificate-preview-fallback {
                max-width: 420px;
                margin: 0 auto;
                color: #64748b;
                font-size: 14px;
                font-weight: 600;
                line-height: 1.6;
                text-align: center;
            }

            .certificate-preview-fallback-icon {
                width: 56px;
                height: 56px;
                margin: 0 auto 12px;
                border-radius: 16px;
                background: #eff6ff;
                color: #2563eb;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 26px;
            }

            .certificate-preview-fallback-link {
                color: #2563eb;
                font-weight: 800;
                text-decoration: none;
            }

            .certificate-preview-fallback-link:hover {
                color: #1d4ed8;
                text-decoration: underline;
            }

            .certificate-modal-footer {
                display: flex;
                justify-content: flex-end;
                gap: 10px;
                padding: 16px 22px;
                border-top: 1px solid #e5e7eb;
                background: #ffffff;
            }

            .certificate-open-btn,
            .certificate-close-btn {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 7px;
                min-height: 42px;
                padding: 0 16px;
                border-radius: 12px;
                font-weight: 700;
                line-height: 1.2;
                text-decoration: none;
                transition: all 0.18s ease;
            }

            .certificate-open-btn {
                border: 1px solid #2563eb;
                background: #ffffff;
                color: #2563eb;
            }

            .certificate-open-btn:hover {
                background: #eff6ff;
                color: #1d4ed8;
                text-decoration: none;
            }

            .certificate-close-btn {
                border: 1px solid #64748b;
                background: #64748b;
                color: #ffffff;
            }

            .certificate-close-btn:hover {
                background: #475569;
                color: #ffffff;
            }

            .header-subtitle {
                color: #64748b;
            }

            @media(max-width: 768px){

                .page-content {
                    padding: 16px;
                }

                .company-logo {
                    width: 90px;
                    height: 90px;
                }

                .certificate-modal-header {
                    flex-direction: column;
                    align-items: stretch;
                    padding: 18px;
                }

                .certificate-modal-actions {
                    justify-content: space-between;
                }

                .certificate-zoom-toolbar {
                    flex: 1 1 auto;
                    justify-content: center;
                }

                .certificate-modal-title {
                    font-size: 18px;
                }

                .certificate-modal-body {
                    padding: 14px;
                    max-height: 70vh;
                }

                .certificate-preview-frame {
                    min-height: 300px;
                    border-radius: 14px;
                    padding: 12px;
                }

                .certificate-preview-image,
                .certificate-preview-pdf {
                    max-height: 62vh;
                }

                .certificate-preview-pdf {
                    height: 62vh;
                }

                .certificate-modal-footer {
                    flex-wrap: wrap;
                    padding: 14px;
                }

            }

            body {
                background: #f8fafc;
                overflow-x: hidden;
            }

            /* WRAPPER */
            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            /* SIDEBAR */
            .sidebar {
                width: 280px;
                background: #fff;
                border-right: 1px solid #e5e7eb;
                display: flex;
                flex-direction: column;
                transition: .25s ease;
                position: sticky;
                top: 0;
                height: 100vh;
                z-index: 1000;
            }

            .sidebar.collapsed {
                width: 90px;
            }

            .sidebar-header {
                height: 72px;
                border-bottom: 1px solid #f1f5f9;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }

            .logo-box {
                width: 42px;
                height: 42px;
                border-radius: 14px;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 18px;
            }

            .sidebar-menu {
                flex: 1;
                padding: 20px 16px;
            }

            .sidebar .nav-link {
                display: flex;
                align-items: center;
                gap: 14px;
                padding: 13px 14px;
                border-radius: 14px;
                color: #475569;
                font-weight: 500;
                margin-bottom: 10px;
                transition: .2s ease;
            }

            .sidebar .nav-link:hover {
                background: #f8fafc;
                color: #111827;
            }

            .sidebar .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

            .sidebar .nav-link i {
                font-size: 18px;
                min-width: 20px;
            }

            .sidebar-footer {
                padding: 20px;
                border-top: 1px solid #f1f5f9;
            }

            .avatar-admin {
                width: 44px;
                height: 44px;
                border-radius: 50%;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 700;
            }

            /* COLLAPSE */
            .sidebar.collapsed .menu-text,
            .sidebar.collapsed .brand-text,
            .sidebar.collapsed .user-info {
                display: none;
            }

            .sidebar.collapsed .nav-link {
                justify-content: center;
            }

            .sidebar.collapsed .sidebar-footer {
                display: flex;
                justify-content: center;
            }

            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            .card {
                border: none;
                border-radius: 18px;
                box-shadow: 0 2px 8px rgba(0,0,0,.05);
            }

            .company-logo {
                width: 70px;
                height: 70px;
                object-fit: cover;
                border-radius: 16px;
            }

            .info-icon {
                width: 42px;
                height: 42px;
                border-radius: 12px;
                background: #f1f5f9;
                display: flex;
                align-items: center;
                justify-content: center;
                color: #64748b;
            }

            .badge-status {
                font-size: .85rem;
                padding: 8px 14px;
                border-radius: 30px;
            }

            .job-content {
                line-height: 1.8;
            }

            .sidebar-menu .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

        </style>

    </head>

    <body>

        <div class="admin-wrapper">

            <!-- SIDEBAR -->
            <%@ include file="./../recruiter/sidebar.jsp" %>

            <!-- MAIN CONTENT -->
            <div class="main-content">

                <main class="page-content">

                    <c:choose>

                        <c:when test="${empty company}">

                            <div class="card shadow-sm">

                                <div class="card-body text-center py-5">

                                    <i class="bi bi-building text-secondary"
                                       style="font-size: 4rem;"></i>

                                    <h3 class="mt-3 fw-bold">
                                        Không tìm thấy công ty
                                    </h3>

                                    <p class="text-muted mb-4">
                                        Công ty không tồn tại hoặc đã bị xóa.
                                    </p>

                                    <a href="company-list"
                                       class="btn btn-primary">

                                        <i class="bi bi-arrow-left me-1"></i>
                                        Quay lại danh sách

                                    </a>

                                </div>

                            </div>

                        </c:when>

                        <c:otherwise>

                            <!-- HEADER -->
                            <div class="mb-4 d-flex justify-content-between align-items-center gap-3 flex-wrap">

                                <div>

                                    <h2 class="fw-bold mb-1">
                                        Thông tin công ty
                                    </h2>

                                    <p class="header-subtitle mb-0">
                                        Thông tin chi tiết doanh nghiệp
                                    </p>

                                </div>

                                <c:if test="${sessionScope.company.status != 'LOCKED'}">

                                    <a href="${contextPath}/recruiter/update-company"
                                       class="btn btn-primary d-inline-flex align-items-center gap-2">

                                        <i class="bi bi-pencil-square"></i>
                                        Chỉnh sửa thông tin

                                    </a>

                                </c:if>

                            </div>

                            <!-- COMPANY HEADER -->
                            <div class="card shadow-sm mb-4">

                                <div class="card-body p-4">

                                    <div class="row align-items-center g-4">

                                        <!-- LOGO -->
                                        <div class="col-auto">

                                            <div class="company-logo-box">
                                                <c:choose>
                                                    <c:when test="${not empty companyLogoSrc}">
                                                        <img src="${fn:escapeXml(companyLogoSrc)}"
                                                             alt=""
                                                             class="company-logo-img"
                                                             onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
                                                        <div class="company-logo-fallback company-logo-fallback-hidden">
                                                            <c:choose>
                                                                <c:when test="${not empty company.companyName}">
                                                                    <c:out value="${fn:toUpperCase(fn:substring(company.companyName, 0, 1))}" />
                                                                </c:when>
                                                                <c:otherwise>C</c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="company-logo-fallback">
                                                            <c:choose>
                                                                <c:when test="${not empty company.companyName}">
                                                                    <c:out value="${fn:toUpperCase(fn:substring(company.companyName, 0, 1))}" />
                                                                </c:when>
                                                                <c:otherwise>C</c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>

                                        </div>

                                        <!-- COMPANY INFO -->
                                        <div class="col">

                                            <h3 class="fw-bold mb-2">
                                                ${company.companyName}
                                            </h3>

                                            <div class="d-flex flex-wrap gap-4 text-muted">

                                                <span>
                                                    <i class="bi bi-people-fill me-1"></i>
                                                    ${company.companySize}
                                                </span>

                                                <span>
                                                    <i class="bi bi-geo-alt-fill me-1"></i>
                                                    ${company.address}
                                                </span>

                                                <span>
                                                    <i class="bi bi-envelope-fill me-1"></i>
                                                    ${company.email}
                                                </span>

                                            </div>

                                        </div>

                                    </div>

                                </div>

                            </div>

                            <!-- COMPANY INFORMATION -->
                            <div class="card shadow-sm mb-4">

                                <div class="card-body p-4">

                                    <h5 class="fw-bold mb-4">
                                        Thông tin công ty
                                    </h5>

                                    <div class="row g-3">

                                        <!-- Company Name -->
                                        <div class="col-md-6">

                                            <div class="info-item">

                                                <i class="bi bi-building"></i>

                                                <div>

                                                    <div class="info-label">
                                                        Tên công ty
                                                    </div>

                                                    <div class="info-value">
                                                        ${company.companyName}
                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                        <!-- Tax Code -->
                                        <div class="col-md-6">

                                            <div class="info-item">

                                                <i class="bi bi-receipt"></i>

                                                <div>

                                                    <div class="info-label">
                                                        Mã số thuế
                                                    </div>

                                                    <div class="info-value">
                                                        ${company.taxCode}
                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                        <!-- Phone -->
                                        <div class="col-md-6">

                                            <div class="info-item">

                                                <i class="bi bi-telephone-fill"></i>

                                                <div>

                                                    <div class="info-label">
                                                        Số điện thoại
                                                    </div>

                                                    <div class="info-value">
                                                        ${company.phoneNumber}
                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                        <!-- Email -->
                                        <div class="col-md-6">

                                            <div class="info-item">

                                                <i class="bi bi-envelope-fill"></i>

                                                <div>

                                                    <div class="info-label">
                                                        Email
                                                    </div>

                                                    <div class="info-value">
                                                        ${company.email}
                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                        <!-- Website -->
                                        <div class="col-md-6">

                                            <div class="info-item">

                                                <i class="bi bi-globe"></i>

                                                <div>

                                                    <div class="info-label">
                                                        Website
                                                    </div>

                                                    <div class="info-value">

                                                        <c:choose>

                                                            <c:when test="${not empty company.websiteUrl}">

                                                                <a href="${company.websiteUrl}"
                                                                   target="_blank"
                                                                   class="text-decoration-none">

                                                                    ${company.websiteUrl}

                                                                </a>

                                                            </c:when>

                                                            <c:otherwise>

                                                                <span class="text-muted">
                                                                    Chưa cập nhật
                                                                </span>

                                                            </c:otherwise>

                                                        </c:choose>

                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                        <!-- Address -->
                                        <div class="col-md-6">

                                            <div class="info-item">

                                                <i class="bi bi-geo-alt-fill"></i>

                                                <div>

                                                    <div class="info-label">
                                                        Địa chỉ
                                                    </div>

                                                    <div class="info-value">
                                                        ${company.address}
                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                        <!-- Registration Certificate -->
                                        <div class="col-md-6">

                                            <div class="info-item certificate-info-card">

                                                <i class="bi bi-file-earmark-check-fill"></i>

                                                <div class="certificate-info-content">

                                                    <div class="info-label">
                                                        Giấy chứng nhận công ty
                                                    </div>

                                                    <div class="info-value certificate-info-value">

                                                        <c:choose>
                                                            <c:when test="${not empty registrationCertificateSrc}">
                                                                <button type="button"
                                                                        class="certificate-action-link"
                                                                        data-bs-toggle="modal"
                                                                        data-bs-target="#registrationCertificateModal">
                                                                    <span>Xem giấy chứng nhận</span>
                                                                </button>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="certificate-empty-text">
                                                                    Chưa có giấy chứng nhận
                                                                </span>
                                                            </c:otherwise>
                                                        </c:choose>

                                                    </div>

                                                </div>

                                            </div>

                                        </div>

                                    </div>

                                </div>

                            </div>

                            <!-- DESCRIPTION -->
                            <div class="card shadow-sm">

                                <div class="card-body p-4">

                                    <h5 class="fw-bold mb-4">
                                        Giới thiệu công ty
                                    </h5>

                                    <div class="description-box">
                                        <c:choose>
                                            <c:when test="${not empty company.description}">
                                                <div style="white-space: pre-line;">
                                                    ${company.description}
                                                </div>
                                            </c:when>

                                            <c:otherwise>
                                                <span class="text-muted">
                                                    Chưa có mô tả công ty
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                </div>

                            </div>

                        </c:otherwise>

                    </c:choose>

                </main>

                <c:if test="${not empty registrationCertificateSrc}">
                    <div class="modal fade certificate-modal"
                         id="registrationCertificateModal"
                         tabindex="-1"
                         aria-labelledby="registrationCertificateModalLabel"
                         aria-hidden="true">
                        <div class="modal-dialog modal-dialog-centered certificate-modal-dialog">
                            <div class="modal-content certificate-modal-content">
                                <div class="certificate-modal-header">
                                    <div>
                                        <h5 class="certificate-modal-title"
                                            id="registrationCertificateModalLabel">
                                            Giấy chứng nhận đăng ký doanh nghiệp
                                        </h5>
                                        <p class="certificate-modal-subtitle">
                                            Tài liệu xác minh đăng ký doanh nghiệp của công ty.
                                        </p>
                                    </div>
                                    <div class="certificate-modal-actions">
                                        <c:if test="${registrationCertificateIsImage}">
                                            <div class="certificate-zoom-toolbar"
                                                 aria-label="Điều khiển zoom giấy chứng nhận">
                                                <button type="button"
                                                        class="certificate-zoom-btn"
                                                        id="certificateZoomOut"
                                                        aria-label="Thu nhỏ giấy chứng nhận">
                                                    <i class="bi bi-dash-lg"></i>
                                                </button>
                                                <span class="certificate-zoom-value"
                                                      id="certificateZoomValue">100%</span>
                                                <button type="button"
                                                        class="certificate-zoom-btn"
                                                        id="certificateZoomIn"
                                                        aria-label="Phóng to giấy chứng nhận">
                                                    <i class="bi bi-plus-lg"></i>
                                                </button>
                                            </div>
                                        </c:if>
                                        <button type="button"
                                                class="certificate-modal-close"
                                                data-bs-dismiss="modal"
                                                aria-label="Đóng">
                                            <i class="bi bi-x-lg"></i>
                                        </button>
                                    </div>
                                </div>
                                <div class="certificate-modal-body">
                                    <div class="certificate-preview-frame ${registrationCertificateIsImage ? 'certificate-preview-frame-image' : ''}">
                                        <c:choose>
                                            <c:when test="${registrationCertificateIsImage}">
                                                <div class="certificate-preview-zoom-surface">
                                                    <img src="${fn:escapeXml(registrationCertificateSrc)}"
                                                         alt="Giấy chứng nhận đăng ký doanh nghiệp"
                                                         class="certificate-preview-image">
                                                </div>
                                            </c:when>
                                            <c:when test="${registrationCertificateIsPdf}">
                                                <object data="${fn:escapeXml(registrationCertificateSrc)}"
                                                        type="application/pdf"
                                                        class="certificate-preview-pdf"
                                                        title="Giấy chứng nhận đăng ký doanh nghiệp">
                                                    <div class="certificate-preview-fallback">
                                                        <div class="certificate-preview-fallback-icon">
                                                            <i class="bi bi-file-earmark-pdf"></i>
                                                        </div>
                                                        Trình duyệt không thể xem trước PDF này.
                                                        <a href="${fn:escapeXml(registrationCertificateSrc)}"
                                                           target="_blank"
                                                           rel="noopener"
                                                           class="certificate-preview-fallback-link">
                                                            Mở file trong tab mới
                                                        </a>
                                                    </div>
                                                </object>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="certificate-preview-fallback">
                                                    <div class="certificate-preview-fallback-icon">
                                                        <i class="bi bi-file-earmark-text"></i>
                                                    </div>
                                                    Không thể xem trước định dạng file này.
                                                    <a href="${fn:escapeXml(registrationCertificateSrc)}"
                                                       target="_blank"
                                                       rel="noopener"
                                                       class="certificate-preview-fallback-link">
                                                        Mở file trong tab mới
                                                    </a>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                <div class="certificate-modal-footer">
                                    <a href="${fn:escapeXml(registrationCertificateSrc)}"
                                       target="_blank"
                                       rel="noopener"
                                       class="certificate-open-btn">
                                        <i class="bi bi-box-arrow-up-right"></i>
                                        Mở trong tab mới
                                    </a>
                                    <button type="button"
                                            class="certificate-close-btn"
                                            data-bs-dismiss="modal">
                                        <i class="bi bi-x-lg"></i>
                                        Đóng
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:if>

            </div>
            <%@ include file="./../public/notify.jsp" %>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>

        <script>
            document.addEventListener("DOMContentLoaded", function () {
                const modal = document.querySelector(".certificate-modal");
                const image = document.querySelector(".certificate-preview-image");
                const zoomIn = document.getElementById("certificateZoomIn");
                const zoomOut = document.getElementById("certificateZoomOut");
                const zoomValue = document.getElementById("certificateZoomValue");

                if (!modal || !image || !zoomIn || !zoomOut || !zoomValue) {
                    return;
                }

                let zoom = 1;
                let baseWidth = 0;
                let baseHeight = 0;
                const minZoom = 0.5;
                const maxZoom = 3;
                const step = 0.25;

                function clearImageSize() {
                    image.classList.remove("is-certificate-zoomed");
                    image.style.width = "";
                    image.style.height = "";
                }

                function measureBaseSize() {
                    clearImageSize();
                    const rect = image.getBoundingClientRect();
                    if (!rect.width || !rect.height) {
                        return false;
                    }
                    baseWidth = rect.width;
                    baseHeight = rect.height;
                    return true;
                }

                function updateZoomControls() {
                    zoomValue.textContent = Math.round(zoom * 100) + "%";
                    zoomOut.disabled = zoom <= minZoom;
                    zoomIn.disabled = zoom >= maxZoom;
                }

                function applyZoom() {
                    if (zoom === 1) {
                        clearImageSize();
                    } else {
                        if (!baseWidth || !baseHeight) {
                            if (!measureBaseSize()) {
                                updateZoomControls();
                                return;
                            }
                        }
                        image.classList.add("is-certificate-zoomed");
                        image.style.width = (baseWidth * zoom) + "px";
                        image.style.height = (baseHeight * zoom) + "px";
                    }

                    updateZoomControls();
                }

                function setZoom(nextZoom) {
                    zoom = Math.round(Math.min(maxZoom, Math.max(minZoom, nextZoom)) * 100) / 100;
                    applyZoom();
                }

                function resetZoom() {
                    zoom = 1;
                    baseWidth = 0;
                    baseHeight = 0;
                    clearImageSize();
                    updateZoomControls();
                }

                zoomIn.addEventListener("click", function () {
                    setZoom(zoom + step);
                });

                zoomOut.addEventListener("click", function () {
                    setZoom(zoom - step);
                });

                modal.addEventListener("shown.bs.modal", function () {
                    resetZoom();
                    if (image.complete) {
                        measureBaseSize();
                    } else {
                        image.addEventListener("load", measureBaseSize, {once: true});
                    }
                });

                modal.addEventListener("hidden.bs.modal", resetZoom);

                window.addEventListener("resize", function () {
                    if (!modal.classList.contains("show")) {
                        return;
                    }
                    resetZoom();
                    if (image.complete) {
                        measureBaseSize();
                    }
                });

                updateZoomControls();
            });
        </script>

    </body>
</html>

