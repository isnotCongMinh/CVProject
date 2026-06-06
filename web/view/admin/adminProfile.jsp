<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="contextPath" value="${pageContext.request.contextPath}" />
<c:set var="displayUser" value="${adminUser}" />
<c:if test="${empty displayUser}">
    <c:set var="displayUser" value="${profileUser}" />
</c:if>
<c:if test="${empty displayUser}">
    <c:set var="displayUser" value="${user}" />
</c:if>
<c:if test="${empty displayUser}">
    <c:set var="displayUser" value="${sessionScope.user}" />
</c:if>

<c:set var="displayName" value="${displayUser.fullName}" />
<c:if test="${empty displayName}">
    <c:set var="displayName" value="${displayUser.username}" />
</c:if>
<c:if test="${empty displayName}">
    <c:set var="displayName" value="Quản trị viên" />
</c:if>

<c:set var="initialSource" value="${displayUser.fullName}" />
<c:if test="${empty initialSource}">
    <c:set var="initialSource" value="${displayUser.username}" />
</c:if>
<c:if test="${empty initialSource}">
    <c:set var="initialSource" value="A" />
</c:if>

<c:if test="${not empty displayUser.avatarUrl}">
    <c:choose>
        <c:when test="${fn:startsWith(displayUser.avatarUrl, 'http://') or fn:startsWith(displayUser.avatarUrl, 'https://')}">
            <c:set var="avatarSrc" value="${displayUser.avatarUrl}" />
        </c:when>
        <c:when test="${fn:startsWith(displayUser.avatarUrl, '/')}">
            <c:set var="avatarSrc" value="${contextPath}${displayUser.avatarUrl}" />
        </c:when>
        <c:otherwise>
            <c:set var="avatarSrc" value="${contextPath}/${displayUser.avatarUrl}" />
        </c:otherwise>
    </c:choose>
</c:if>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Profile</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${contextPath}/css/sidebar.css" rel="stylesheet">
    <link href="${contextPath}/css/adminProfile.css" rel="stylesheet">

</head>

<body>
    <div class="admin-wrapper">
        <%@ include file="./sidebar.jsp" %>

        <main class="main-content">
            <div class="admin-profile-page">
                <div class="admin-profile-shell">
                    <div class="admin-profile-head">
                        <div>
                            <h1 class="admin-profile-title">Hồ sơ của tôi</h1>
                            <p class="admin-profile-subtitle">
                                Xem thông tin tài khoản.
                            </p>
                        </div>

                        <div class="admin-profile-actions">
                            <a href="${contextPath}/admin/change-password"
                               class="admin-change-password-btn">
                                <i class="bi bi-shield-lock"></i>
                                Thay đổi mật khẩu
                            </a>

                            <a href="${contextPath}/admin/update-profile"
                               class="admin-edit-profile-btn">
                                <i class="bi bi-pencil-square"></i>
                                Chỉnh sửa hồ sơ
                            </a>
                        </div>
                    </div>

                    <div class="admin-profile-grid">
                        <section class="admin-profile-card">
                            <div class="admin-profile-hero"></div>

                            <div class="admin-profile-summary">
                                <div class="admin-avatar-wrap">
                                    <c:choose>
                                        <c:when test="${not empty avatarSrc}">
                                            <img class="admin-avatar-img"
                                                 src="${fn:escapeXml(avatarSrc)}"
                                                 alt="Admin avatar">
                                        </c:when>
                                        <c:otherwise>
                                            <div class="admin-avatar-fallback">
                                                <c:out value="${fn:substring(initialSource, 0, 1)}" />
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="admin-summary-content">
                                    <div class="admin-name-row">
                                        <h2 class="admin-name">
                                            <c:out value="${displayName}" />
                                        </h2>

                                    </div>

                                    <div class="admin-role-line">
                                        <span class="admin-badge admin-role-badge">
                                            <i class="bi bi-shield-check"></i>
                                            <c:choose>
                                                <c:when test="${not empty roleText}">
                                                    <c:out value="${roleText}" />
                                                </c:when>
                                                <c:when test="${not empty displayUser.role}">
                                                    <c:out value="${displayUser.role}" />
                                                </c:when>
                                                <c:otherwise>Chưa cập nhật</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </div>

                                    <div class="admin-metric-grid">
                                        <div class="admin-metric-box">
                                            <span class="admin-metric-value">
                                                <c:choose>
                                                    <c:when test="${not empty updatedAtText}">
                                                        <c:out value="${updatedAtText}" />
                                                    </c:when>
                                                    <c:when test="${not empty displayUser.updatedAt}">
                                                        <c:out value="${displayUser.updatedAt}" />
                                                    </c:when>
                                                    <c:otherwise>Chưa cập nhật</c:otherwise>
                                                </c:choose>
                                            </span>
                                            <span class="admin-metric-label">Ngày cập nhật</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </section>

                        <section class="admin-info-card">
                            <div class="admin-section-head">
                                <div class="admin-section-icon">
                                    <i class="bi bi-card-checklist"></i>
                                </div>
                                <div>
                                    <h3 class="admin-section-title">Thông tin tài khoản</h3>
                                    <p class="admin-section-subtitle">Dữ liệu lấy từ bảng người dùng.</p>
                                </div>
                            </div>

                            <div class="admin-detail-list">
                                <div class="admin-detail-row">
                                    <div class="admin-detail-label">Tên đăng nhập</div>
                                    <div class="admin-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty displayUser.username}">
                                                <c:out value="${displayUser.username}" />
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="admin-detail-row">
                                    <div class="admin-detail-label">Email</div>
                                    <div class="admin-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty displayUser.email}">
                                                <c:out value="${displayUser.email}" />
                                            </c:when>
                                            <c:otherwise>Chưa cập nhật</c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <div class="admin-detail-row">
                                    <div class="admin-detail-label">Số điện thoại</div>
                                    <div class="admin-detail-value">
                                        <c:choose>
                                            <c:when test="${not empty displayUser.phoneNumber}">
                                                <c:out value="${displayUser.phoneNumber}" />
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
        </main>
    </div>
</body>
</html>
