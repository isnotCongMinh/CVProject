<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi tiết CV ứng tuyển</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/recruiterJobApplications.css" rel="stylesheet">
    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="job-applications-page">
                    <c:set var="candidateAvatarSrc" value="" />
                    <c:if test="${not empty cvApply.avatarUrl}">
                        <c:choose>
                            <c:when test="${fn:startsWith(cvApply.avatarUrl, 'http://') or fn:startsWith(cvApply.avatarUrl, 'https://')}">
                                <c:set var="candidateAvatarSrc" value="${cvApply.avatarUrl}" />
                            </c:when>
                            <c:when test="${fn:startsWith(cvApply.avatarUrl, '/')}">
                                <c:set var="candidateAvatarSrc" value="${pageContext.request.contextPath}${cvApply.avatarUrl}" />
                            </c:when>
                            <c:otherwise>
                                <c:set var="candidateAvatarSrc" value="${pageContext.request.contextPath}/${cvApply.avatarUrl}" />
                            </c:otherwise>
                        </c:choose>
                    </c:if>

                    <header class="job-application-detail-header">
                        <div class="job-application-detail-person">
                            <c:choose>
                                <c:when test="${not empty candidateAvatarSrc}">
                                    <img class="job-application-detail-avatar"
                                         src="${fn:escapeXml(candidateAvatarSrc)}"
                                         alt="Avatar ứng viên"
                                         onerror="this.classList.add('d-none'); this.nextElementSibling.classList.remove('d-none');">
                                    <span class="job-application-detail-avatar-fallback d-none">
                                        <i class="bi bi-person"></i>
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="job-application-detail-avatar-fallback">
                                        <i class="bi bi-person"></i>
                                    </span>
                                </c:otherwise>
                            </c:choose>
                            <div>
                                <p class="job-application-detail-eyebrow">Chi tiết CV ứng tuyển</p>
                                <div class="job-application-detail-title-row">
                                    <h1>
                                        <c:out value="${empty cvApply.fullName ? 'Chưa cập nhật' : cvApply.fullName}" />
                                    </h1>
                                    <c:choose>
                                        <c:when test="${cvApply.status.value == 'pending'}">
                                            <span class="job-applications-badge is-pending">Đã ứng tuyển</span>
                                        </c:when>
                                        <c:when test="${cvApply.status.value == 'approve'}">
                                            <span class="job-applications-badge is-approved">Đã duyệt</span>
                                        </c:when>
                                        <c:when test="${cvApply.status.value == 'reject'}">
                                            <span class="job-applications-badge is-rejected">Từ chối</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="job-applications-badge is-read">Chưa xác định</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <p class="job-application-detail-position">
                                    <c:out value="${empty cvApply.expectedJobTitle ? 'Chưa cập nhật vị trí mong muốn' : cvApply.expectedJobTitle}" />
                                </p>
                                <p class="job-application-detail-job">
                                    Ứng tuyển vào: <c:out value="${job.title}" />
                                </p>
                            </div>
                        </div>

                        <c:url var="applicationListUrl" value="/recruiter/job-applications">
                            <c:param name="jobId" value="${cvApply.jobId}" />
                        </c:url>
                        <a href="${applicationListUrl}" class="job-applications-back">
                            <i class="bi bi-arrow-left"></i>
                            <span>Quay lại danh sách CV ứng tuyển</span>
                        </a>
                    </header>

                    <div class="job-application-detail-grid">
                        <div class="job-application-detail-main">
                            <section class="job-application-section">
                                <h2><i class="bi bi-bullseye"></i>Mục tiêu nghề nghiệp</h2>
                                <c:choose>
                                    <c:when test="${not empty cvApply.careerObjective}">
                                        <p class="job-application-preserved-text">
                                            <c:out value="${cvApply.careerObjective}" />
                                        </p>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp mục tiêu nghề nghiệp.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-stars"></i>Kỹ năng</h2>
                                <c:choose>
                                    <c:when test="${not empty skills}">
                                        <div class="job-application-skill-list">
                                            <c:forEach items="${skills}" var="skill">
                                                <span class="job-application-skill-chip">
                                                    <c:out value="${skill.name}" />
                                                </span>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp kỹ năng.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-briefcase"></i>Kinh nghiệm làm việc</h2>
                                <c:choose>
                                    <c:when test="${not empty workExperiences}">
                                        <div class="job-application-timeline">
                                            <c:forEach items="${workExperiences}" var="experience">
                                                <article class="job-application-timeline-item">
                                                    <div class="job-application-item-head">
                                                        <div>
                                                            <h3><c:out value="${empty experience.position ? '--' : experience.position}" /></h3>
                                                            <p><c:out value="${empty experience.companyName ? '--' : experience.companyName}" /></p>
                                                        </div>
                                                        <span class="job-application-period">
                                                            <c:choose>
                                                                <c:when test="${not empty experience.dateStart}">
                                                                    ${experience.dateStart.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>--</c:otherwise>
                                                            </c:choose>
                                                            –
                                                            <c:choose>
                                                                <c:when test="${not empty experience.dateEnd}">
                                                                    ${experience.dateEnd.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>Hiện tại</c:otherwise>
                                                            </c:choose>
                                                        </span>
                                                    </div>
                                                    <c:if test="${not empty experience.description}">
                                                        <p class="job-application-preserved-text">
                                                            <c:out value="${experience.description}" />
                                                        </p>
                                                    </c:if>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp kinh nghiệm làm việc.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-kanban"></i>Dự án tiêu biểu</h2>
                                <c:choose>
                                    <c:when test="${not empty projects}">
                                        <div class="job-application-timeline">
                                            <c:forEach items="${projects}" var="project">
                                                <article class="job-application-timeline-item">
                                                    <div class="job-application-item-head">
                                                        <div>
                                                            <h3><c:out value="${empty project.projectName ? '--' : project.projectName}" /></h3>
                                                            <p><c:out value="${empty project.position ? '--' : project.position}" /></p>
                                                        </div>
                                                        <span class="job-application-period">
                                                            <c:choose>
                                                                <c:when test="${not empty project.dateStart}">
                                                                    ${project.dateStart.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>--</c:otherwise>
                                                            </c:choose>
                                                            –
                                                            <c:choose>
                                                                <c:when test="${not empty project.dateEnd}">
                                                                    ${project.dateEnd.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>Hiện tại</c:otherwise>
                                                            </c:choose>
                                                        </span>
                                                    </div>
                                                    <c:if test="${not empty project.description}">
                                                        <p class="job-application-preserved-text">
                                                            <c:out value="${project.description}" />
                                                        </p>
                                                    </c:if>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp dự án tiêu biểu.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-mortarboard"></i>Học vấn</h2>
                                <c:choose>
                                    <c:when test="${not empty educations}">
                                        <div class="job-application-timeline">
                                            <c:forEach items="${educations}" var="education">
                                                <article class="job-application-timeline-item">
                                                    <div class="job-application-item-head">
                                                        <div>
                                                            <h3><c:out value="${empty education.schoolName ? '--' : education.schoolName}" /></h3>
                                                            <p><c:out value="${empty education.major ? '--' : education.major}" /></p>
                                                        </div>
                                                        <span class="job-application-period">
                                                            <c:choose>
                                                                <c:when test="${not empty education.dateStart}">
                                                                    ${education.dateStart.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>--</c:otherwise>
                                                            </c:choose>
                                                            –
                                                            <c:choose>
                                                                <c:when test="${not empty education.dateEnd}">
                                                                    ${education.dateEnd.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>Hiện tại</c:otherwise>
                                                            </c:choose>
                                                        </span>
                                                    </div>
                                                    <c:if test="${not empty education.description}">
                                                        <p class="job-application-preserved-text">
                                                            <c:out value="${education.description}" />
                                                        </p>
                                                    </c:if>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp thông tin học vấn.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-people"></i>Hoạt động</h2>
                                <c:choose>
                                    <c:when test="${not empty activities}">
                                        <div class="job-application-timeline">
                                            <c:forEach items="${activities}" var="activity">
                                                <article class="job-application-timeline-item">
                                                    <div class="job-application-item-head">
                                                        <div>
                                                            <h3><c:out value="${empty activity.organizationName ? '--' : activity.organizationName}" /></h3>
                                                            <p><c:out value="${empty activity.position ? '--' : activity.position}" /></p>
                                                        </div>
                                                        <span class="job-application-period">
                                                            <c:choose>
                                                                <c:when test="${not empty activity.dateStart}">
                                                                    ${activity.dateStart.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>--</c:otherwise>
                                                            </c:choose>
                                                            –
                                                            <c:choose>
                                                                <c:when test="${not empty activity.dateEnd}">
                                                                    ${activity.dateEnd.format(monthFormatter)}
                                                                </c:when>
                                                                <c:otherwise>Hiện tại</c:otherwise>
                                                            </c:choose>
                                                        </span>
                                                    </div>
                                                    <c:if test="${not empty activity.description}">
                                                        <p class="job-application-preserved-text">
                                                            <c:out value="${activity.description}" />
                                                        </p>
                                                    </c:if>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp thông tin hoạt động.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-patch-check"></i>Chứng chỉ</h2>
                                <c:choose>
                                    <c:when test="${not empty certificates}">
                                        <div class="job-application-compact-list">
                                            <c:forEach items="${certificates}" var="certificate">
                                                <article>
                                                    <strong><c:out value="${empty certificate.name ? '--' : certificate.name}" /></strong>
                                                    <span>
                                                        <c:choose>
                                                            <c:when test="${not empty certificate.issueDate}">
                                                                ${certificate.issueDate.format(dateFormatter)}
                                                            </c:when>
                                                            <c:otherwise>--</c:otherwise>
                                                        </c:choose>
                                                    </span>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp chứng chỉ.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-trophy"></i>Giải thưởng</h2>
                                <c:choose>
                                    <c:when test="${not empty awards}">
                                        <div class="job-application-compact-list">
                                            <c:forEach items="${awards}" var="award">
                                                <article>
                                                    <strong><c:out value="${empty award.name ? '--' : award.name}" /></strong>
                                                    <span>
                                                        <c:choose>
                                                            <c:when test="${not empty award.issueDate}">
                                                                ${award.issueDate.format(dateFormatter)}
                                                            </c:when>
                                                            <c:otherwise>--</c:otherwise>
                                                        </c:choose>
                                                    </span>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp giải thưởng.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-person-vcard"></i>Người giới thiệu</h2>
                                <c:choose>
                                    <c:when test="${not empty references}">
                                        <div class="job-application-reference-list">
                                            <c:forEach items="${references}" var="reference">
                                                <span><c:out value="${empty reference.name ? '--' : reference.name}" /></span>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp người giới thiệu.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <section class="job-application-section">
                                <h2><i class="bi bi-heart"></i>Sở thích</h2>
                                <c:choose>
                                    <c:when test="${not empty cvApply.hobby}">
                                        <p class="job-application-preserved-text"><c:out value="${cvApply.hobby}" /></p>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-empty-text">Ứng viên chưa cung cấp sở thích.</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>
                        </div>

                        <aside class="job-application-detail-sidebar">
                            <section class="job-application-side-card">
                                <h2>Thông tin ứng viên</h2>
                                <dl class="job-application-info-list">
                                    <div>
                                        <dt>Họ và tên</dt>
                                        <dd><c:out value="${empty cvApply.fullName ? '--' : cvApply.fullName}" /></dd>
                                    </div>
                                    <div>
                                        <dt>Vị trí mong muốn</dt>
                                        <dd><c:out value="${empty cvApply.expectedJobTitle ? '--' : cvApply.expectedJobTitle}" /></dd>
                                    </div>
                                    <div>
                                        <dt>Ngày sinh</dt>
                                        <dd>
                                            <c:choose>
                                                <c:when test="${not empty cvApply.dateOfBirth}">
                                                    ${cvApply.dateOfBirth.format(dateFormatter)}
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                    <div>
                                        <dt>Giới tính</dt>
                                        <dd>
                                            <c:choose>
                                                <c:when test="${empty cvApply.gender}">--</c:when>
                                                <c:when test="${cvApply.gender}">Nam</c:when>
                                                <c:otherwise>Nữ</c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                    <div>
                                        <dt>Số điện thoại</dt>
                                        <dd><c:out value="${empty cvApply.phoneNumber ? '--' : cvApply.phoneNumber}" /></dd>
                                    </div>
                                    <div>
                                        <dt>Email</dt>
                                        <dd>
                                            <c:choose>
                                                <c:when test="${not empty cvApply.email}">
                                                    <a href="mailto:${fn:escapeXml(cvApply.email)}">
                                                        <c:out value="${cvApply.email}" />
                                                    </a>
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                    <div>
                                        <dt>Địa chỉ</dt>
                                        <dd><c:out value="${empty cvApply.address ? '--' : cvApply.address}" /></dd>
                                    </div>
                                    <div>
                                        <dt>Website</dt>
                                        <dd>
                                            <c:choose>
                                                <c:when test="${not empty websiteHref}">
                                                    <a href="${fn:escapeXml(websiteHref)}"
                                                       target="_blank"
                                                       rel="noopener noreferrer">
                                                        <c:out value="${cvApply.website}" />
                                                    </a>
                                                </c:when>
                                                <c:when test="${not empty cvApply.website}">
                                                    <c:out value="${cvApply.website}" />
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                </dl>
                            </section>

                            <section class="job-application-side-card">
                                <h2>Thông tin ứng tuyển</h2>
                                <dl class="job-application-info-list">
                                    <div>
                                        <dt>Tin tuyển dụng</dt>
                                        <dd><c:out value="${job.title}" /></dd>
                                    </div>
                                    <div>
                                        <dt>Ngày ứng tuyển</dt>
                                        <dd>
                                            <c:choose>
                                                <c:when test="${not empty cvApply.applyAt}">
                                                    ${cvApply.applyAt.format(dateTimeFormatter)}
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                    <div>
                                        <dt>Trạng thái xem</dt>
                                        <dd><span class="job-applications-badge is-read">Đã xem</span></dd>
                                    </div>
                                    <div>
                                        <dt>Trạng thái hồ sơ</dt>
                                        <dd>
                                            <c:choose>
                                                <c:when test="${cvApply.status.value == 'pending'}">
                                                    <span class="job-applications-badge is-pending">Đã ứng tuyển</span>
                                                </c:when>
                                                <c:when test="${cvApply.status.value == 'approve'}">
                                                    <span class="job-applications-badge is-approved">Đã duyệt</span>
                                                </c:when>
                                                <c:when test="${cvApply.status.value == 'reject'}">
                                                    <span class="job-applications-badge is-rejected">Từ chối</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="job-applications-badge is-read">Chưa xác định</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                </dl>
                            </section>

                            <c:if test="${not empty attachmentHref}">
                                <section class="job-application-side-card">
                                    <h2>CV đính kèm</h2>
                                    <a href="${fn:escapeXml(attachmentHref)}"
                                       class="job-application-attachment"
                                       target="_blank"
                                       rel="noopener noreferrer">
                                        <i class="bi bi-file-earmark-pdf"></i>
                                        <span>Xem CV đính kèm</span>
                                    </a>
                                </section>
                            </c:if>

                            <section class="job-application-side-card">
                                <h2>Điểm phù hợp</h2>
                                <c:choose>
                                    <c:when test="${not empty cvApply.score}">
                                        <div class="job-application-score">
                                            <fmt:formatNumber value="${cvApply.score}" maxFractionDigits="0" />%
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-score-empty">Chưa phân tích</p>
                                        <button type="button"
                                                class="job-applications-ai-disabled"
                                                disabled
                                                aria-disabled="true"
                                                title="${isProRecruiter
                                                         ? 'Tính năng AI CV Matching chưa được triển khai trong màn hình này.'
                                                         : 'Nâng cấp tài khoản Pro để sử dụng tính năng AI CV Matching.'}">
                                            <i class="bi bi-lock-fill"></i>
                                            <span>AI Matching</span>
                                        </button>
                                    </c:otherwise>
                                </c:choose>
                            </section>
                        </aside>
                    </div>
                </div>
            </main>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
