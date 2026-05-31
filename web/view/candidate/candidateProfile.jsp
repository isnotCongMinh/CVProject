<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <title>Hồ sơ ứng viên</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/candidateProfile.css">
    </head>
    <body>
        <%@ include file="./../public/header.jsp" %>

        <main class="candidate-page">
            <div class="container candidate-shell">
                <div class="page-head">
                    <div>
                        <div class="breadcrumb-text">Trang chủ / Hồ sơ / Hồ sơ ứng viên</div>
                        <h1 class="page-title">Hồ sơ ứng viên</h1>
                        <p class="page-subtitle">Xem thông tin cá nhân, hồ sơ nghề nghiệp.</p>
                    </div>

                    <c:if test="${isOwnProfile}">
                        <div class="profile-actions">
                            <a href="${pageContext.request.contextPath}/candidate/change-password" class="change-password-btn">
                                <i class="bi bi-shield-lock"></i>
                                Thay đổi mật khẩu
                            </a>

                            <a href="${pageContext.request.contextPath}/candidate/update-profile" class="edit-btn">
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
                                            <img src="${profileUser.avatarUrl}" alt="Candidate avatar" class="avatar-img">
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
                                                    <c:when test="${not empty candidate.jobTitle}">
                                                        <c:out value="${candidate.jobTitle}"/>
                                                    </c:when>
                                                    <c:otherwise>Candidate</c:otherwise>
                                                </c:choose>
                                            </p>

                                            <span class="status-pill summary-status">
                                                <c:choose>
                                                    <c:when test="${not empty profileUser.status}">
                                                        <c:out value="${profileUser.status}"/>
                                                    </c:when>
                                                    <c:otherwise>ACTIVE</c:otherwise>
                                                </c:choose>
                                            </span>
                                        </div>

                                        <div class="metric-group">
                                            <div class="metric-box">
                                                <div class="metric-value experience-value">
                                                    <c:choose>
                                                        <c:when test="${candidate.yearsOfExperience == null}">--</c:when>
                                                        <c:when test="${candidate.yearsOfExperience == 0}">Chưa có kinh nghiệm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience > 0 and candidate.yearsOfExperience < 1}">Dưới 1 năm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience >= 6}">Trên 5 năm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience >= 5}">5 năm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience >= 4}">4 năm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience >= 3}">3 năm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience >= 2}">2 năm</c:when>
                                                        <c:when test="${candidate.yearsOfExperience >= 1}">1 năm</c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </div>
                                                <div class="metric-label">kinh nghiệm</div>
                                            </div>

                                            <div class="metric-box">
                                                <div class="metric-value metric-time">
                                                    <c:choose>
                                                        <c:when test="${not empty profileUser.lastLoginAt}">
                                                            <c:out value="${fn:substring(profileUser.lastLoginAt, 8, 10)}-${fn:substring(profileUser.lastLoginAt, 5, 7)}-${fn:substring(profileUser.lastLoginAt, 0, 4)}"/>
                                                        </c:when>
                                                        <c:otherwise>Chưa có hoạt động</c:otherwise>
                                                    </c:choose>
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
                                                <div class="summary-meta-label">Ngày tạo tài khoản</div>
                                                <div class="summary-meta-value">
                                                    <c:choose>
                                                        <c:when test="${not empty profileUser.createdAt}">
                                                            <c:out value="${fn:substring(profileUser.createdAt, 8, 10)}-${fn:substring(profileUser.createdAt, 5, 7)}-${fn:substring(profileUser.createdAt, 0, 4)}"/>
                                                        </c:when>
                                                        <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="summary-meta-card">
                                            <div class="summary-meta-icon">
                                                <i class="bi bi-clock-history"></i>
                                            </div>
                                            <div class="chip-text">
                                                <div class="summary-meta-label">Lần cuối cập nhật hồ sơ</div>
                                                <div class="summary-meta-value">
                                                    <c:choose>
                                                        <c:when test="${not empty candidate.updatedAt}">
                                                            <c:out value="${fn:substring(candidate.updatedAt, 8, 10)}-${fn:substring(candidate.updatedAt, 5, 7)}-${fn:substring(candidate.updatedAt, 0, 4)}"/>
                                                        </c:when>
                                                        <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </div>
                                        </div>

                                    </div>
                                </div>
                            </div>
                        </section>

                        <section class="info-card">
                            <div class="section-heading">
                                <div class="section-icon">
                                    <i class="bi bi-person-lines-fill"></i>
                                </div>
                                <div>
                                    <h2 class="section-title">Giới thiệu</h2>
                                    <p class="section-subtitle">Thông tin giới thiệu giúp nhà tuyển dụng hiểu nhanh hơn về ứng viên.</p>
                                </div>
                            </div>

                            <p class="about-text">
                                <c:choose>
                                    <c:when test="${not empty candidate.aboutMe}">
                                        <c:out value="${candidate.aboutMe}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="empty-value">Chưa cập nhật giới thiệu.</span>
                                    </c:otherwise>
                                </c:choose>
                            </p>
                        </section>

                        <section class="info-card">
                            <div class="section-heading">
                                <div class="section-icon">
                                    <i class="bi bi-link-45deg"></i>
                                </div>
                                <div>
                                    <h2 class="section-title">Liên kết</h2>
                                    <p class="section-subtitle">Các kênh của ứng viên trên môi trường số.</p>
                                </div>
                            </div>

                            <div class="link-list">
                                <c:choose>
                                    <c:when test="${not empty candidate.linkedinUrl}">
                                        <div class="link-row">
                                            <i class="bi bi-linkedin"></i>
                                            <span class="link-label">LinkedIn</span>
                                            <a href="${candidate.linkedinUrl}" target="_blank" rel="noopener noreferrer">
                                                <c:out value="${candidate.linkedinUrl}"/>
                                            </a>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="link-row-empty">
                                            <i class="bi bi-linkedin"></i>
                                            <span class="link-label">LinkedIn</span>
                                            <span>Chưa cập nhật</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>

                                <c:choose>
                                    <c:when test="${not empty candidate.githubUrl}">
                                        <div class="link-row">
                                            <i class="bi bi-github"></i>
                                            <span class="link-label">GitHub</span>
                                            <a href="${candidate.githubUrl}" target="_blank" rel="noopener noreferrer">
                                                <c:out value="${candidate.githubUrl}"/>
                                            </a>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="link-row-empty">
                                            <i class="bi bi-github"></i>
                                            <span class="link-label">GitHub</span>
                                            <span>Chưa cập nhật</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>

                                <c:choose>
                                    <c:when test="${not empty candidate.portfolioUrl}">
                                        <div class="link-row">
                                            <i class="bi bi-globe2"></i>
                                            <span class="link-label">Portfolio</span>
                                            <a href="${candidate.portfolioUrl}" target="_blank" rel="noopener noreferrer">
                                                <c:out value="${candidate.portfolioUrl}"/>
                                            </a>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="link-row-empty">
                                            <i class="bi bi-globe2"></i>
                                            <span class="link-label">Portfolio</span>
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
                                <div class="contact-icon">
                                    <i class="bi bi-person"></i>
                                </div>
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
                                <div class="contact-icon">
                                    <i class="bi bi-envelope"></i>
                                </div>
                                <div>
                                    <div class="contact-label">Email</div>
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
                                <div class="contact-icon">
                                    <i class="bi bi-telephone"></i>
                                </div>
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
                                <div class="contact-icon">
                                    <i class="bi bi-calendar-event"></i>
                                </div>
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
                                <div class="contact-icon">
                                    <i class="bi bi-gender-ambiguous"></i>
                                </div>
                                <div>
                                    <div class="contact-label">Giới tính</div>
                                    <div class="contact-value">
                                        <c:choose>
                                            <c:when test="${profileUser.gender == 'Male'}">Nam</c:when>
                                            <c:when test="${profileUser.gender == 'Female'}">Nữ</c:when>
                                            <c:when test="${profileUser.gender == 'Other'}">Khác</c:when>
                                            <c:when test="${profileUser.gender == 'PreferNotToSay'}">Không muốn tiết lộ</c:when>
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
