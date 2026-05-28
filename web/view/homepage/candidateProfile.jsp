<%@ page contentType="text/html;charset=UTF-8" language="java" %>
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

    <style>
        :root {
            --profile-bg: #f8fafc;
            --profile-card: #ffffff;
            --profile-border: #e5e7eb;
            --profile-text: #0f172a;
            --profile-muted: #667085;
            --profile-soft: #f3f4f6;
            --profile-accent: #008575;
        }

        body {
            background: var(--profile-bg);
            color: var(--profile-text);
        }

        .candidate-page {
            padding: 30px 0 48px;
        }

        .candidate-shell {
            max-width: 1200px;
        }

        .page-head {
            display: flex;
            align-items: flex-end;
            justify-content: space-between;
            gap: 18px;
            margin-bottom: 24px;
        }

        .breadcrumb-text {
            color: var(--profile-muted);
            font-size: 14px;
            margin-bottom: 12px;
        }

        .page-title {
            font-size: 28px;
            font-weight: 700;
            margin: 0 0 4px;
            letter-spacing: 0;
        }

        .page-subtitle {
            color: #334155;
            margin: 0;
        }

        .edit-btn {
            background:#0d6efd;
            border: 0;
            border-radius: 10px;
            color: #ffffff;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            font-weight: 700;
            padding: 11px 16px;
            text-decoration: none;
            white-space: nowrap;
        }

        .profile-layout {
            display: grid;
            grid-template-columns: minmax(0, 1fr) 320px;
            gap: 28px;
            align-items: start;
        }

        .main-column {
            display: grid;
            gap: 26px;
        }

        .profile-card,
        .info-card {
            background: var(--profile-card);
            border: 1px solid var(--profile-border);
            border-radius: 16px;
            padding: 28px;
        }

        .summary-card {
            display: grid;
            grid-template-columns: auto minmax(0, 1fr) auto;
            gap: 28px;
            align-items: center;
        }

        .avatar-img,
        .avatar-fallback {
            width: 108px;
            height: 108px;
            border-radius: 60px;
        }

        .avatar-img {
            object-fit: cover;
        }

        .avatar-fallback {
            background: #0d6efd;
            color: #ffffff;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
            font-weight: 800;
        }

        .candidate-name {
            font-size: 24px;
            font-weight: 700;
            margin: 0 0 6px;
            letter-spacing: 0;
        }

        .candidate-title {
            color: #344054;
            margin-bottom: 16px;
        }

        .quick-contact {
            display: flex;
            flex-wrap: wrap;
            gap: 16px 24px;
            color: #344054;
            font-size: 15px;
        }

        .quick-contact span {
            display: inline-flex;
            align-items: center;
            gap: 8px;
        }

        .quick-contact i {
            color: #98a2b3;
        }

        .metric-group {
            display: grid;
            grid-template-columns: repeat(2, 128px);
            gap: 14px;
        }

        .metric-box {
            min-height: 114px;
            border-radius: 10px;
            background: var(--profile-soft);
            padding: 18px 16px;
            text-align: center;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
        }

        .metric-value {
            font-size: 28px;
            font-weight: 800;
            line-height: 1;
            margin-bottom: 8px;
        }

        .metric-time {
            font-size: 14px;
            line-height: 1.35;
            word-break: break-word;
        }

        .metric-label {
            color: #475467;
            font-size: 14px;
            line-height: 1.35;
        }

        .section-title {
            font-size: 18px;
            font-weight: 700;
            margin: 0 0 6px;
        }

        .section-subtitle {
            color: var(--profile-muted);
            margin: 0 0 28px;
        }

        .about-text {
            color: #1f2937;
            line-height: 1.8;
            margin: 0;
            white-space: pre-line;
        }

        .link-list {
            display: grid;
            gap: 14px;
        }

        .link-row,
        .link-row-empty {
            display: grid;
            grid-template-columns: 20px auto minmax(0, 1fr);
            gap: 12px;
            align-items: center;
            color: #344054;
        }

        .link-row i,
        .link-row-empty i {
            color: #98a2b3;
            font-size: 18px;
        }

        .link-label {
            font-weight: 500;
        }

        .link-row a {
            color: var(--profile-accent);
            text-decoration: none;
            overflow-wrap: anywhere;
        }

        .link-row a:hover {
            text-decoration: underline;
        }

        .link-row-empty {
            color: #98a2b3;
            font-style: italic;
        }

        .side-card {
            position: sticky;
            top: 98px;
        }

        .contact-list {
            display: grid;
            gap: 18px;
        }

        .contact-label {
            color: var(--profile-muted);
            font-size: 14px;
            margin-bottom: 4px;
        }

        .contact-value {
            color: #0f172a;
            font-size: 15px;
            overflow-wrap: anywhere;
        }

        .status-pill {
            display: inline-flex;
            align-items: center;
            border: 1px solid #86efac;
            border-radius: 999px;
            background: #dcfce7;
            color: #16a34a;
            font-size: 13px;
            font-weight: 700;
            padding: 3px 10px;
            width: fit-content;
        }

        .empty-value {
            color: #98a2b3;
            font-style: italic;
        }

        @media (max-width: 991px) {
            .page-head,
            .summary-card,
            .profile-layout {
                grid-template-columns: 1fr;
            }

            .page-head {
                align-items: flex-start;
            }

            .metric-group {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }

            .side-card {
                position: static;
            }
        }

        @media (max-width: 575px) {
            .candidate-page {
                padding: 22px 0 36px;
            }

            .profile-card,
            .info-card {
                padding: 22px;
            }

            .metric-group,
            .link-row,
            .link-row-empty {
                grid-template-columns: 1fr;
            }

            .avatar-img,
            .avatar-fallback {
                width: 92px;
                height: 92px;
            }
        }
    </style>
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

            <%-- TODO: Link to update profile route when that route is available. --%>
            <a href="javascript:void(0)" class="edit-btn">
                <i class="bi bi-clipboard2"></i>
                Chỉnh sửa hồ sơ
            </a>
        </div>

        <div class="profile-layout">
            <div class="main-column">
                <section class="profile-card summary-card">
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

                        <div class="candidate-title">
                            <c:choose>
                                <c:when test="${not empty candidate.jobTitle}">
                                    <c:out value="${candidate.jobTitle}"/>
                                </c:when>
                                <c:otherwise>Candidate</c:otherwise>
                            </c:choose>
                        </div>

                        <div class="quick-contact">
                            <span>
                                <i class="bi bi-telephone"></i>
                                <c:choose>
                                    <c:when test="${not empty profileUser.phoneNumber}">
                                        <c:out value="${profileUser.phoneNumber}"/>
                                    </c:when>
                                    <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                </c:choose>
                            </span>

                            <span>
                                <i class="bi bi-envelope"></i>
                                <c:choose>
                                    <c:when test="${not empty profileUser.email}">
                                        <c:out value="${profileUser.email}"/>
                                    </c:when>
                                    <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </div>

                    <div class="metric-group">
                        <div class="metric-box">
                            <div class="metric-value metric-time">
                                <c:choose>
                                    <c:when test="${candidate.yearsOfExperience != null}">
                                        <c:out value="${candidate.yearsOfExperience}"/>
                                    </c:when>
                                    <c:otherwise>0</c:otherwise>
                                </c:choose>
                            </div>
                            <div class="metric-label">năm kinh nghiệm</div>
                        </div>

                        <div class="metric-box">
                            <div class="metric-value">
                                <c:choose>
                                    <c:when test="${not empty profileUser.lastLoginAt}">
                                        <c:out value="${profileUser.lastLoginAt}"/>
                                    </c:when>
                                    <c:otherwise>--</c:otherwise>
                                </c:choose>
                            </div>
                            <div class="metric-label">hoạt động gần nhất</div>
                        </div>
                    </div>
                </section>

                <section class="info-card">
                    <h2 class="section-title">Giới thiệu</h2>
                    <p class="section-subtitle">Tóm tắt nghề nghiệp từ hồ sơ ứng viên.</p>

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
                    <h2 class="section-title">Liên kết</h2>

                    <div class="link-list mt-4">
                        <c:choose>
                            <c:when test="${not empty candidate.linkedinUrl}">
                                <div class="link-row">
                                    <i class="bi bi-linkedin"></i>
                                    <span class="link-label">LinkedIn:</span>
                                    <a href="${candidate.linkedinUrl}" target="_blank" rel="noopener noreferrer">
                                        <c:out value="${candidate.linkedinUrl}"/>
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="link-row-empty">
                                    <i class="bi bi-linkedin"></i>
                                    <span class="link-label">LinkedIn:</span>
                                    <span>Chưa cập nhật</span>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <c:choose>
                            <c:when test="${not empty candidate.githubUrl}">
                                <div class="link-row">
                                    <i class="bi bi-github"></i>
                                    <span class="link-label">GitHub:</span>
                                    <a href="${candidate.githubUrl}" target="_blank" rel="noopener noreferrer">
                                        <c:out value="${candidate.githubUrl}"/>
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="link-row-empty">
                                    <i class="bi bi-github"></i>
                                    <span class="link-label">GitHub:</span>
                                    <span>Chưa cập nhật</span>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <c:choose>
                            <c:when test="${not empty candidate.portfolioUrl}">
                                <div class="link-row">
                                    <i class="bi bi-globe2"></i>
                                    <span class="link-label">Portfolio:</span>
                                    <a href="${candidate.portfolioUrl}" target="_blank" rel="noopener noreferrer">
                                        <c:out value="${candidate.portfolioUrl}"/>
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="link-row-empty">
                                    <i class="bi bi-globe2"></i>
                                    <span class="link-label">Portfolio:</span>
                                    <span>Chưa cập nhật</span>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>
            </div>

            <aside class="info-card side-card">
                <h2 class="section-title mb-4">Thông tin liên hệ</h2>

                <div class="contact-list">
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

                    <div>
                        <div class="contact-label">Trạng thái</div>
                        <div class="contact-value">
                            <span class="status-pill">
                                <c:choose>
                                    <c:when test="${not empty profileUser.status}">
                                        <c:out value="${profileUser.status}"/>
                                    </c:when>
                                    <c:otherwise>ACTIVE</c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </div>

                    <div>
                        <div class="contact-label">Ngày tạo</div>
                        <div class="contact-value">
                            <c:choose>
                                <c:when test="${not empty candidate.createdAt}">
                                    <c:out value="${candidate.createdAt}"/>
                                </c:when>
                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div>
                        <div class="contact-label">Lần cuối cập nhật hồ sơ</div>
                        <div class="contact-value">
                            <c:choose>
                                <c:when test="${not empty candidate.updatedAt}">
                                    <c:out value="${candidate.updatedAt}"/>
                                </c:when>
                                <c:otherwise><span class="empty-value">Chưa cập nhật</span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </aside>
        </div>
    </div>
</main>

</body>
</html>
