<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <title>Hồ sơ nhà tuyển dụng</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recruiterProfile.css">
    </head>
    <body>
        <%@ include file="./../public/header.jsp" %>

        <main class="recruiter-page">
            <div class="container recruiter-shell">
                <div class="page-head">
                    <div>
                        <div class="breadcrumb-text">Trang chủ / Hồ sơ / Hồ sơ nhà tuyển dụng</div>
                        <h1 class="page-title">Hồ sơ nhà tuyển dụng</h1>
                        <p class="page-subtitle">Xem thông tin tài khoản tuyển dụng và hồ sơ công ty.</p>
                    </div>

                    <c:if test="${isOwnProfile}">
                        <div class="profile-actions">
                            <a href="${pageContext.request.contextPath}/recruiter/change-password" class="change-password-btn">
                                <i class="bi bi-shield-lock"></i>
                                Thay đổi mật khẩu
                            </a>

                            <a href="${pageContext.request.contextPath}/recruiter/update-profile" class="edit-btn">
                                <i class="bi bi-pencil-square"></i>
                                Chỉnh sửa hồ sơ
                            </a>
                        </div>
                    </c:if>
                </div>

                <div class="profile-layout">
                    <div class="main-column">
                        <section class="profile-card">
                            <div class="profile-banner"></div>

                            <div class="summary-card">
                                <div class="avatar-wrap">
                                    <c:choose>
                                        <c:when test="${not empty profileUser.avatarUrl}">
                                            <img src="${profileUser.avatarUrl}" alt="Recruiter avatar" class="avatar-img">
                                        </c:when>
                                        <c:otherwise>
                                            <div class="avatar-fallback">
                                                <c:choose>
                                                    <c:when test="${not empty profileUser.fullName}">
                                                        <c:out value="${fn:toUpperCase(fn:substring(profileUser.fullName, 0, 1))}"/>
                                                    </c:when>
                                                    <c:when test="${not empty profileUser.username}">
                                                        <c:out value="${fn:toUpperCase(fn:substring(profileUser.username, 0, 1))}"/>
                                                    </c:when>
                                                    <c:otherwise>U</c:otherwise>
                                                </c:choose>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="summary-content">
                                    <div class="candidate-main-row">
                                        <div>
                                            <h2 class="candidate-name">
                                                <c:choose>
                                                    <c:when test="${not empty profileUser.fullName}">
                                                        <c:out value="${profileUser.fullName}"/>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:out value="${profileUser.username}"/>
                                                    </c:otherwise>
                                                </c:choose>
                                            </h2>

                                            <p class="candidate-title">
                                                <c:choose>
                                                    <c:when test="${not empty company.companyName}">
                                                        <c:out value="${company.companyName}"/>
                                                    </c:when>
                                                    <c:otherwise>Nhà tuyển dụng</c:otherwise>
                                                </c:choose>
                                            </p>

                                            <div class="summary-status-row">
                                                <span class="status-pill account-status-pill ${profileUser.status.value == 'active' ? 'is-active' : (profileUser.status.value == 'inactive' ? 'is-inactive' : 'is-pending')}">
                                                    <c:out value="${accountStatusText}"/>
                                                </span>

                                                <span class="status-pill company-status-pill">
                                                    <c:out value="${companyStatusText}"/>
                                                </span>
                                            </div>
                                        </div>

                                        <div class="metric-group">
                                            <div class="metric-box">
                                                <div class="metric-value metric-time">
                                                    <c:out value="${lastActiveText}"/>
                                                </div>
                                                <div class="metric-label">hoạt động gần nhất</div>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="summary-meta-grid">
                                        <div class="summary-meta-card">
                                            <div class="summary-meta-icon">
                                                <i class="bi bi-calendar-check"></i>
                                            </div>
                                            <div class="chip-text">
                                                <div class="summary-meta-label">ngày tạo tài khoản</div>
                                                <div class="summary-meta-value">
                                                    <c:out value="${accountCreatedText}"/>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="summary-meta-card">
                                            <div class="summary-meta-icon">
                                                <i class="bi bi-clock-history"></i>
                                            </div>
                                            <div class="chip-text">
                                                <div class="summary-meta-label">lần cuối cập nhật tài khoản</div>
                                                <div class="summary-meta-value">
                                                    <c:out value="${accountUpdatedText}"/>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section class="info-card company-about-card">
                            <div class="company-about-header">
                                <div class="company-logo-section">
                                    <c:choose>
                                        <c:when test="${not empty company.logoUrl}">
                                            <img src="${company.logoUrl}" alt="Company logo" class="company-logo-img">
                                        </c:when>
                                        <c:otherwise>
                                            <div class="company-logo-fallback">
                                                <c:choose>
                                                    <c:when test="${not empty company.companyName}">
                                                        <c:out value="${fn:toUpperCase(fn:substring(company.companyName, 0, 1))}"/>
                                                    </c:when>
                                                    <c:otherwise><i class="bi bi-building"></i></c:otherwise>
                                                </c:choose>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="company-about-title">
                                    <h2 class="section-title">Thông tin công ty</h2>
                                    <p class="section-subtitle">Thông tin tổng quan giúp ứng viên hiểu thêm về công ty.</p>
                                </div>
                            </div>

                            <div class="company-description-box">
                                <p class="company-description"><c:choose><c:when test="${not empty company.description}"><c:out value="${company.description}"/></c:when><c:otherwise><span class="empty-value">Chưa cập nhật thông tin công ty.</span></c:otherwise></c:choose></p>
                            </div>

                            <div class="company-detail-heading">
                                <h3>Thông tin chi tiết</h3>
                            </div>

                            <div class="company-detail-grid">
                                <div class="company-detail-item">
                                    <div class="company-detail-icon"><i class="bi bi-building"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Tên công ty</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty company.companyName}">
                                                    <c:out value="${company.companyName}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item">
                                    <div class="company-detail-icon"><i class="bi bi-receipt"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Mã số thuế</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty company.taxCode}">
                                                    <c:out value="${company.taxCode}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item">
                                    <div class="company-detail-icon"><i class="bi bi-people"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Quy mô công ty</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${empty companySizeText || companySizeText == 'Chưa cập nhật'}">
                                                    <span class="empty-value">Chưa cập nhật</span>
                                                </c:when>
                                                <c:otherwise><c:out value="${companySizeText}"/></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item">
                                    <div class="company-detail-icon"><i class="bi bi-geo-alt"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Địa chỉ</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty company.address}">
                                                    <c:out value="${company.address}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item">
                                    <div class="company-detail-icon"><i class="bi bi-envelope"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Email công ty</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty company.email}">
                                                    <c:out value="${company.email}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item">
                                    <div class="company-detail-icon"><i class="bi bi-telephone"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Số điện thoại công ty</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty company.phoneNumber}">
                                                    <c:out value="${company.phoneNumber}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item company-detail-item-wide">
                                    <div class="company-detail-icon"><i class="bi bi-calendar2-check"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Ngày duyệt</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty company.approveAt}">
                                                    <c:out value="${companyApproveText}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item company-detail-item-wide">
                                    <div class="company-detail-icon"><i class="bi bi-calendar-plus"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Ngày tạo thông tin công ty</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty companyCreatedText && companyCreatedText != '--'}">
                                                    <c:out value="${companyCreatedText}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>

                                <div class="company-detail-item company-detail-item-wide">
                                    <div class="company-detail-icon"><i class="bi bi-clock-history"></i></div>
                                    <div class="company-detail-content">
                                        <div class="company-detail-label">Lần cuối cập nhật thông tin công ty</div>
                                        <div class="company-detail-value">
                                            <c:choose>
                                                <c:when test="${not empty companyUpdatedText && companyUpdatedText != '--'}">
                                                    <c:out value="${companyUpdatedText}"/>
                                                </c:when>
                                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section class="info-card">
                            <div class="section-heading">
                                <div class="section-icon">
                                    <i class="bi bi-link-45deg"></i>
                                </div>
                                <div>
                                    <h2 class="section-title">Liên kết công ty</h2>
                                    <p class="section-subtitle">Website và tài liệu xác thực được công ty cung cấp.</p>
                                </div>
                            </div>

                            <div class="link-list">
                                <c:choose>
                                    <c:when test="${not empty company.websiteUrl}">
                                        <div class="link-row">
                                            <i class="bi bi-globe2"></i>
                                            <span class="link-label">Website</span>
                                            <a href="${company.websiteUrl}" target="_blank" rel="noopener noreferrer">
                                                <c:out value="${company.websiteUrl}"/>
                                            </a>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="link-row-empty">
                                            <i class="bi bi-globe2"></i>
                                            <span class="link-label">Website</span>
                                            <span>Chưa cập nhật</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>

                                <c:choose>
                                    <c:when test="${not empty company.registrationCertificateUrl}">
                                        <div class="link-row">
                                            <i class="bi bi-file-earmark-check"></i>
                                            <span class="link-label">Giấy phép</span>
                                            <a href="${company.registrationCertificateUrl}" target="_blank" rel="noopener noreferrer">
                                                <c:out value="${company.registrationCertificateUrl}"/>
                                            </a>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="link-row-empty">
                                            <i class="bi bi-file-earmark-check"></i>
                                            <span class="link-label">Giấy phép</span>
                                            <span>Chưa cập nhật</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </section>
                    </div>

                    <aside class="info-card side-card">
                        <div class="section-heading">
                            <div>
                                <h2 class="section-title">Thông tin cá nhân</h2>
                            </div>
                        </div>

                        <div class="contact-list">
                            <div class="contact-item">
                                <div class="contact-icon"><i class="bi bi-person"></i></div>
                                <div>
                                    <div class="contact-label">Tên người dùng</div>
                                    <div class="contact-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.username}">
                                                <c:out value="${profileUser.username}"/>
                                            </c:when>
                                            <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>

                            <div class="contact-item">
                                <div class="contact-icon"><i class="bi bi-envelope"></i></div>
                                <div>
                                    <div class="contact-label">Email đăng nhập</div>
                                    <div class="contact-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.email}">
                                                <c:out value="${profileUser.email}"/>
                                            </c:when>
                                            <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>

                            <div class="contact-item">
                                <div class="contact-icon"><i class="bi bi-telephone"></i></div>
                                <div>
                                    <div class="contact-label">Số điện thoại</div>
                                    <div class="contact-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.phoneNumber}">
                                                <c:out value="${profileUser.phoneNumber}"/>
                                            </c:when>
                                            <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>

                            <div class="contact-item">
                                <div class="contact-icon"><i class="bi bi-calendar-event"></i></div>
                                <div>
                                    <div class="contact-label">Ngày sinh</div>
                                    <div class="contact-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.dateOfBirth}">
                                                <c:out value="${fn:substring(profileUser.dateOfBirth, 8, 10)}-${fn:substring(profileUser.dateOfBirth, 5, 7)}-${fn:substring(profileUser.dateOfBirth, 0, 4)}"/>
                                            </c:when>
                                            <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>

                            <div class="contact-item">
                                <div class="contact-icon"><i class="bi bi-gender-ambiguous"></i></div>
                                <div>
                                    <div class="contact-label">Giới tính</div>
                                    <div class="contact-value">
                                        <c:choose>
                                            <c:when test="${profileUser.gender == 'Male'}">Nam</c:when>
                                            <c:when test="${profileUser.gender == 'Female'}">Nữ</c:when>
                                            <c:when test="${profileUser.gender == 'Other'}">Khác</c:when>
                                            <c:when test="${profileUser.gender == 'PreferNotToSay'}">Không muốn tiết lộ</c:when>
                                            <c:when test="${not empty profileUser.gender}">
                                                <c:out value="${profileUser.gender}"/>
                                            </c:when>
                                            <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </aside>
                </div>
            </div>
        </main>
    </body>
</html>
