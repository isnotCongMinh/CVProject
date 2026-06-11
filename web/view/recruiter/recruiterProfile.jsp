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

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recruiterProfile.css">
    </head>
    <body>
        <div class="admin-wrapper recruiter-layout">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content recruiter-page">
                    <div class="recruiter-shell recruiter-profile-content">
                <div class="page-head">
                    <div>
                        <h1 class="page-title">Hồ sơ của tôi</h1>
                        <p class="page-subtitle">Xem thông tin tài khoản và thông tin cá nhân.</p>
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

                <div class="profile-layout recruiter-profile-layout-single">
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

                                            <p class="candidate-title">Nhà tuyển dụng</p>

                                            <div class="summary-status-row">
                                                <span class="status-pill account-status-pill ${profileUser.status.value == 'active' ? 'is-active' : (profileUser.status.value == 'inactive' ? 'is-inactive' : 'is-pending')}">
                                                    <c:out value="${accountStatusText}"/>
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

                        <section class="info-card recruiter-personal-card">
                            <div class="section-heading">
                                <div class="section-icon">
                                    <i class="bi bi-person-vcard"></i>
                                </div>
                                <div>
                                    <h2 class="section-title">Thông tin cá nhân</h2>
                                    <p class="section-subtitle">Thông tin hồ sơ và tài khoản của nhà tuyển dụng.</p>
                                </div>
                            </div>

                            <div class="personal-detail-list">
                                <div class="personal-detail-row">
                                    <div class="personal-detail-label">Họ và tên</div>
                                    <div class="personal-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.fullName}">
                                                <c:out value="${profileUser.fullName}"/>
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="personal-detail-row">
                                    <div class="personal-detail-label">Tên đăng nhập</div>
                                    <div class="personal-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.username}">
                                                <c:out value="${profileUser.username}"/>
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="personal-detail-row">
                                    <div class="personal-detail-label">Email đăng nhập</div>
                                    <div class="personal-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.email}">
                                                <c:out value="${profileUser.email}"/>
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="personal-detail-row">
                                    <div class="personal-detail-label">Số điện thoại cá nhân</div>
                                    <div class="personal-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.phoneNumber}">
                                                <c:out value="${profileUser.phoneNumber}"/>
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="personal-detail-row">
                                    <div class="personal-detail-label">Ngày sinh</div>
                                    <div class="personal-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty profileUser.dateOfBirth}">
                                                <c:out value="${fn:substring(profileUser.dateOfBirth, 8, 10)}/${fn:substring(profileUser.dateOfBirth, 5, 7)}/${fn:substring(profileUser.dateOfBirth, 0, 4)}"/>
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="personal-detail-row">
                                    <div class="personal-detail-label">Giới tính</div>
                                    <div class="personal-detail-value">
                                        <c:choose>
                                            <c:when test="${profileUser.gender == 'Male'}">Nam</c:when>
                                            <c:when test="${profileUser.gender == 'Female'}">Nữ</c:when>
                                            <c:when test="${profileUser.gender == 'Other'}">Khác</c:when>
                                            <c:when test="${profileUser.gender == 'PreferNotToSay'}">Không muốn tiết lộ</c:when>
                                            <c:when test="${not empty profileUser.gender}">
                                                <c:out value="${profileUser.gender}"/>
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                            </div>
                        </section>
                    </div>
                </div>
                    </div>
                </div>
            </main>
        </div>

        <%@ include file="./../public/notify.jsp" %>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
