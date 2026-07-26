<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="registrationCertificateSrc" value="" />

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

<!DOCTYPE html>
<html>
    <head>

        <meta charset="UTF-8">

        <title>
            Chi tiết công ty
        </title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css"
              rel="stylesheet">

        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css"
              rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/user-content.css" rel="stylesheet">

        <style>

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

            /* MAIN CONTENT */
            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            /* CARD */
            .stat-card {
                cursor: pointer;
                transition: .2s ease;
                border: 2px solid transparent;
                border-radius: 18px;
            }

            .stat-card:hover {
                transform: translateY(-3px);
            }

            .stat-card.active {
                border-color: #0d6efd;
            }

            /* TABLE */
            .company-logo {
                width: 42px;
                height: 42px;
                object-fit: cover;
                border-radius: 10px;
            }

            .table td {
                vertical-align: middle;
            }

            .table th {
                white-space: nowrap;
            }

            /* INFO ITEMS STYLING */
            .info-item {
                display: flex;
                align-items: flex-start;
                gap: 16px;
                padding: 16px;
                background: #f8fafc;
                border-radius: 12px;
                height: 100%;
                border: 1px solid #f1f5f9;
            }

            .info-item i {
                font-size: 22px;
                color: #0d6efd;
                background: #eff6ff;
                padding: 10px;
                border-radius: 10px;
                display: flex;
                align-items: center;
                justify-content: center;
                width: 45px;
                height: 45px;
            }

            .info-label {
                font-size: 13px;
                color: #64748b;
                margin-bottom: 4px;
                font-weight: 500;
            }

            .info-value {
                font-weight: 600;
                color: #0f172a;
                word-break: break-word;
            }

            .certificate-preview-button {
                border: 0;
                background: transparent;
                color: #0d6efd;
                padding: 0;
                font-weight: 600;
                text-align: left;
            }

            .certificate-preview-frame {
                width: 100%;
                min-height: 70vh;
                border: 0;
                background: #f8fafc;
            }

            /* MOBILE */
            @media(max-width: 991px) {
                .sidebar {
                    position: fixed;
                    left: -100%;
                }
                .sidebar.show {
                    left: 0;
                }
                .main-content {
                    width: 100%;
                }
            }

        </style>

    </head>

    <body>

        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <div class="main-content">

                <main class="page-content">
                    <a href="${pageContext.request.contextPath}/admin/company-management"
                       class="btn btn-light border mb-3">
                        <i class="fa-solid fa-arrow-left me-2"></i>
                        Quay lại danh sách
                    </a>

                    <c:choose>
                        <c:when test="${empty company}">
                            <div class="card shadow-sm border-0">
                                <div class="card-body text-center p-5">
                                    <i class="bi bi-building-x text-secondary" style="font-size:72px;"></i>
                                    <h4 class="fw-bold mt-3 mb-2">Khong tim thay cong ty</h4>
                                    <p class="text-muted mb-4">Cong ty khong ton tai hoac ban khong co quyen xem thong tin nay.</p>
                                    <a href="${pageContext.request.contextPath}/admin/company-management"
                                       class="btn btn-primary">
                                        Quay lai danh sach
                                    </a>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>

                            <div class="mb-4">
                                <h2 class="fw-bold">
                                    Chi tiết công ty
                                </h2>
                                <p class="text-muted mb-0">
                                    Quản lý và phê duyệt các công ty nhà tuyển dụng
                                </p>
                            </div>

                            <div class="card shadow-sm mb-4 border-0">
                                <div class="card-body p-4">
                                    <div class="row align-items-center g-4">
                                        <div class="col-auto">
                                            <c:choose>
                                                <c:when test="${not empty company.logoUrl}">
                                                    <img src="${pageContext.request.contextPath}/${company.logoUrl}"
                                                         alt="${company.companyName}"
                                                         class="company-logo"
                                                         style="width: 80px; height: 80px; border-radius: 16px;"
                                                         onerror="this.classList.add('d-none'); this.nextElementSibling.classList.remove('d-none');">
                                                    <div class="company-logo d-none bg-primary-subtle text-primary align-items-center justify-content-center"
                                                         style="width: 80px; height: 80px; border-radius: 16px; display: flex;">
                                                        <i class="bi bi-building fs-2"></i>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="company-logo bg-primary-subtle text-primary d-flex align-items-center justify-content-center"
                                                         style="width: 80px; height: 80px; border-radius: 16px;">
                                                        <i class="bi bi-building fs-2"></i>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>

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



                            <c:if test="${company.status == 'REJECTED'}">
                                <div class="card border-0 shadow-sm mb-4 reject-card">
                                    <div class="card-body p-4">
                                        <div class="d-flex align-items-start">
                                            <!-- Icon -->
                                            <div class="reject-icon me-3">
                                                <i class="bi bi-x-circle-fill"></i>
                                            </div>
                                            <!-- Content -->
                                            <div class="flex-grow-1">
                                                <h5 class="mb-2 text-danger fw-bold">
                                                    Lý do từ chối
                                                </h5>

                                                <div class="reject-reason-box">
                                                    <div class="text-secondary">
                                                        ${empty company.rejectReason
                                                          ? 'Chưa có lý do cụ thể'
                                                          : company.rejectReason}
                                                    </div>
                                                </div>
                                            </div>

                                        </div>

                                    </div>
                                </div>
                            </c:if>

                            <c:if test="${company.status == 'LOCKED'}">
                                <div class="card border-0 shadow-sm mb-4 reject-card">
                                    <div class="card-body p-4">
                                        <div class="d-flex align-items-start">
                                            <!-- Icon -->
                                            <div class="reject-icon me-3">
                                                <i class="bi bi-x-circle-fill"></i>
                                            </div>
                                            <!-- Content -->
                                            <div class="flex-grow-1">
                                                <h5 class="mb-2 text-danger fw-bold">
                                                    Lý do khóa công ty
                                                </h5>

                                                <div class="reject-reason-box">
                                                    <div class="text-secondary">
                                                        ${empty company.banReason
                                                          ? 'Chưa có lý do cụ thể'
                                                          : fn:escapeXml(company.banReason)}
                                                    </div>
                                                </div>
                                            </div>

                                        </div>

                                    </div>
                                </div>
                            </c:if>
                            <div class="card shadow-sm mb-4 border-0">
                                <div class="card-body p-4">
                                    <h5 class="fw-bold mb-4">
                                        Thông tin tài khoản
                                    </h5>
                                    <div class="row g-3">
                                        <div class="col-md">
                                            <div class="info-item">
                                                <i class="bi bi-person-badge"></i>
                                                <div>
                                                    <div class="info-label">Tên người dùng</div>
                                                    <div class="info-value">${user.username}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md">
                                            <div class="info-item">
                                                <i class="bi bi-envelope-at"></i>
                                                <div>
                                                    <div class="info-label">Email đăng nhập</div>
                                                    <div class="info-value">${user.email}</div>
                                                </div>
                                            </div>
                                        </div>


                                    </div>

                                    <div class="row g-3">
                                        <div class="col-md">
                                            <div class="info-item">
                                                <i class="bi bi-telephone"></i>
                                                <div>
                                                    <div class="info-label">Số điện thoại</div>
                                                    <div class="info-value">${user.phoneNumber}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md">
                                            <div class="info-item">
                                                <i class="bi bi-calendar-date"></i>
                                                <div>
                                                    <div class="info-label">Ngày sinh</div>
                                                    <div class="info-value">${user.dateOfBirth}</div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>


                            <div class="card shadow-sm mb-4 border-0">
                                <div class="card-body p-4">
                                    <h5 class="fw-bold mb-4">
                                        Thông tin công ty
                                    </h5>
                                    <div class="row g-3">

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-building"></i>
                                                <div>
                                                    <div class="info-label">Đại diện công ty</div>
                                                    <div class="info-value">${user.fullName}</div>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-building"></i>
                                                <div>
                                                    <div class="info-label">Tên công ty</div>
                                                    <div class="info-value">${company.companyName}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-receipt"></i>
                                                <div>
                                                    <div class="info-label">Mã số thuế</div>
                                                    <div class="info-value">${company.taxCode}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-telephone-fill"></i>
                                                <div>
                                                    <div class="info-label">Số điện thoại</div>
                                                    <div class="info-value">${company.phoneNumber}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-envelope-fill"></i>
                                                <div>
                                                    <div class="info-label">Email công ty</div>
                                                    <div class="info-value">${company.email}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-globe"></i>
                                                <div>
                                                    <div class="info-label">Website</div>
                                                    <div class="info-value">
                                                        <c:choose>
                                                            <c:when test="${not empty company.websiteUrl}">
                                                                <a href="${company.websiteUrl}" target="_blank" class="text-decoration-none">
                                                                    ${company.websiteUrl}
                                                                </a>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="text-muted">Chưa cập nhật</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-geo-alt-fill"></i>
                                                <div>
                                                    <div class="info-label">Địa chỉ công ty</div>
                                                    <div class="info-value">${company.address}</div>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="col-md-6">
                                            <div class="info-item">
                                                <i class="bi bi-file-earmark-check"></i>
                                                <div>
                                                    <div class="info-label">Giấy chứng nhận đăng ký</div>
                                                    <div class="info-value">
                                                        <c:choose>
                                                            <c:when test="${not empty registrationCertificateSrc}">
                                                                <button type="button"
                                                                        class="certificate-preview-button"
                                                                        data-bs-toggle="modal"
                                                                        data-bs-target="#registrationCertificateModal">
                                                                    Xem giấy chứng nhận
                                                                </button>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="text-muted">Chưa có file</span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>


                                    </div>
                                </div>
                            </div>




                            <div class="card shadow-sm border-0">
                                <div class="card-body p-4">
                                    <h5 class="fw-bold mb-4">
                                        Giới thiệu công ty
                                    </h5>
                                    <div>
                                        <c:choose>
                                            <c:when test="${not empty company.description}"><div class="user-content"><c:out value="${company.description}"/></div></c:when>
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
            </div>
        </div>

        <c:if test="${not empty registrationCertificateSrc}">
            <div class="modal fade"
                 id="registrationCertificateModal"
                 tabindex="-1"
                 aria-labelledby="registrationCertificateModalLabel"
                 aria-hidden="true">
                <div class="modal-dialog modal-xl modal-dialog-centered">
                    <div class="modal-content border-0 rounded-4 shadow">
                        <div class="modal-header">
                            <h5 class="modal-title fw-bold"
                                id="registrationCertificateModalLabel">
                                Giấy chứng nhận đăng ký doanh nghiệp
                            </h5>
                            <button type="button"
                                    class="btn-close"
                                    data-bs-dismiss="modal"
                                    aria-label="Close"></button>
                        </div>
                        <div class="modal-body p-0">
                            <iframe class="certificate-preview-frame"
                                    src="${fn:escapeXml(registrationCertificateSrc)}"
                                    title="Giấy chứng nhận đăng ký doanh nghiệp"></iframe>
                        </div>
                        <div class="modal-footer">
                            <a href="${fn:escapeXml(registrationCertificateSrc)}"
                               target="_blank"
                               class="btn btn-outline-primary">
                                Mở trong tab mới
                            </a>
                            <button type="button"
                                    class="btn btn-secondary"
                                    data-bs-dismiss="modal">
                                Đóng
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <%@ include file="./../public/notify.jsp" %>

    </body>
</html>
