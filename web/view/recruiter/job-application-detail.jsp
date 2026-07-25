<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<% pageContext.setAttribute("lineBreak", "\n"); %>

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
                    <c:if test="${not empty displayAvatarUrl}">
                        <c:choose>
                            <c:when test="${fn:startsWith(displayAvatarUrl, 'http://') or fn:startsWith(displayAvatarUrl, 'https://')}">
                                <c:set var="candidateAvatarSrc" value="${displayAvatarUrl}" />
                            </c:when>
                            <c:when test="${fn:startsWith(displayAvatarUrl, '/')}">
                                <c:set var="candidateAvatarSrc" value="${pageContext.request.contextPath}${displayAvatarUrl}" />
                            </c:when>
                            <c:otherwise>
                                <c:set var="candidateAvatarSrc" value="${pageContext.request.contextPath}/${displayAvatarUrl}" />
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
                                            <span class="job-applications-badge is-pending">Chờ duyệt</span>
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
                                            <c:if test="${cvApply.status.value == 'pending'}">

    <div class="cv-action-group">

        <!-- Approve CV -->
        <form action="${pageContext.request.contextPath}/recruiter/approve-application"
              method="post"
              class="cv-action-form approve-cv-form">

            <input type="hidden"
                   name="cvId"
                   value="${cvApply.cvId}">

            <input type="hidden"
                   name="jobId"
                   value="${cvApply.jobId}">

            <button type="submit"
                    class="cv-action-btn cv-approve-btn"
                    title="Đồng ý CV">
                <i class="bi bi-check-circle-fill"></i>
                <span id="accept">Đồng ý</span>
            </button>

        </form>

        <!-- Reject CV -->
        <button type="button"
                class="cv-action-btn cv-reject-btn reject-cv-btn"
                title="Từ chối CV">
            <i class="bi bi-x-circle-fill"></i>
            <span id="reject">Từ chối</span>
        </button>

    </div>

</c:if>
    
                                </div>
                                <p class="job-application-detail-position">
                                    <c:out value="${empty displayExpectedJobTitle ? 'Chưa cập nhật vị trí mong muốn' : displayExpectedJobTitle}" />
                                </p>
                            </div>
                        </div>

                        <c:url var="applicationListUrl" value="/recruiter/job-applications">
                            <c:param name="jobId" value="${cvApply.jobId}" />
                        </c:url>
                        <a href="${applicationListUrl}" class="job-applications-back">
                            <i class="bi bi-arrow-left"></i>
                            <span>Quay lại</span>
                        </a>
                    </header>

                    <c:choose>
                        <c:when test="${isUploadedCv}">
                            <div class="uploaded-cv-detail-layout">
                                <div class="uploaded-cv-primary-grid">
                                    <section class="job-application-side-card uploaded-cv-candidate-card">
                                        <h2>Thông tin ứng viên</h2>
                                        <dl class="job-application-info-list">
                                            <div>
                                                <dt class="uploaded-cv-info-label">Họ và tên</dt>
                                                <dd><c:out value="${empty cvApply.fullName ? '--' : cvApply.fullName}" /></dd>
                                            </div>
                                            <div>
                                                <dt class="uploaded-cv-info-label">Vị trí mong muốn</dt>
                                                <dd><c:out value="${empty displayExpectedJobTitle ? '--' : displayExpectedJobTitle}" /></dd>
                                            </div>
                                            <div>
                                                <dt class="uploaded-cv-info-label">Ngày sinh</dt>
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
                                                <dt class="uploaded-cv-info-label">Giới tính</dt>
                                                <dd>
                                                    <c:choose>
                                                        <c:when test="${empty cvApply.gender}">--</c:when>
                                                        <c:when test="${cvApply.gender}">Nam</c:when>
                                                        <c:otherwise>Nữ</c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>
                                            <div>
                                                <dt class="uploaded-cv-info-label">Số điện thoại</dt>
                                                <dd><c:out value="${empty cvApply.phoneNumber ? '--' : cvApply.phoneNumber}" /></dd>
                                            </div>
                                            <div>
                                                <dt class="uploaded-cv-info-label">Email</dt>
                                                <dd>
                                                    <c:choose>
                                                        <c:when test="${not empty cvApply.email}">
                                                            <span><c:out value="${cvApply.email}" /></span>
                                                        </c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </dd>
                                            </div>
                                        </dl>
                                        <div class="application-links-section">
                                            <h3>Liên kết cá nhân</h3>
                                            <div class="application-link-row">
                                                <span class="application-link-label">LinkedIn</span>
                                                <span class="application-link-value">
                                                    <c:choose>
                                                        <c:when test="${not empty linkedinHref}">
                                                            <a href="${fn:escapeXml(linkedinHref)}"
                                                               target="_blank"
                                                               rel="noopener noreferrer">
                                                                <c:out value="${displayLinkedinUrl}" />
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${not empty displayLinkedinUrl}">
                                                            <c:out value="${displayLinkedinUrl}" />
                                                        </c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </span>
                                            </div>
                                            <div class="application-link-row">
                                                <span class="application-link-label">GitHub</span>
                                                <span class="application-link-value">
                                                    <c:choose>
                                                        <c:when test="${not empty githubHref}">
                                                            <a href="${fn:escapeXml(githubHref)}"
                                                               target="_blank"
                                                               rel="noopener noreferrer">
                                                                <c:out value="${displayGithubUrl}" />
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${not empty displayGithubUrl}">
                                                            <c:out value="${displayGithubUrl}" />
                                                        </c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </span>
                                            </div>
                                            <div class="application-link-row">
                                                <span class="application-link-label">Portfolio</span>
                                                <span class="application-link-value">
                                                    <c:choose>
                                                        <c:when test="${not empty portfolioHref}">
                                                            <a href="${fn:escapeXml(portfolioHref)}"
                                                               target="_blank"
                                                               rel="noopener noreferrer">
                                                                <c:out value="${displayPortfolioUrl}" />
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${not empty displayPortfolioUrl}">
                                                            <c:out value="${displayPortfolioUrl}" />
                                                        </c:when>
                                                        <c:otherwise>--</c:otherwise>
                                                    </c:choose>
                                                </span>
                                            </div>
                                        </div>
                                    </section>

                                    <section class="job-application-side-card uploaded-cv-attachment-card">
                                        <h2>CV đính kèm</h2>
                                        <div class="uploaded-cv-attachment-content">
                                            <span class="uploaded-cv-file-icon" aria-hidden="true">
                                                <c:choose>
                                                    <c:when test="${attachmentFileType == 'pdf'}">
                                                        <i class="bi bi-file-earmark-pdf-fill"></i>
                                                    </c:when>
                                                    <c:when test="${attachmentFileType == 'docx'}">
                                                        <i class="bi bi-file-earmark-word-fill"></i>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <i class="bi bi-file-earmark-text"></i>
                                                    </c:otherwise>
                                                </c:choose>
                                            </span>
                                            <strong>
                                                CV ứng tuyển của
                                                <c:out value="${empty cvApply.fullName ? 'ứng viên' : cvApply.fullName}" />
                                            </strong>
                                            <c:choose>
                                                <c:when test="${not empty attachmentHref}">
                                                    <a href="${fn:escapeXml(attachmentHref)}"
                                                       class="job-application-attachment"
                                                       target="_blank"
                                                       rel="noopener noreferrer">
                                                        <i class="bi bi-box-arrow-up-right"></i>
                                                        <span>Xem CV đính kèm</span>
                                                    </a>
                                                </c:when>
                                                <c:otherwise>
                                                    <p class="job-application-attachment-missing">
                                                        Không tìm thấy tệp CV đính kèm.
                                                    </p>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </section>
                                </div>

                                <section class="job-application-section uploaded-cv-ai-card">
                                    <div class="uploaded-cv-ai-header">
                                        <div>
                                            <h2>
                                                <i class="bi bi-stars"></i>
                                                Phân tích AI CV Matching
                                            </h2>
                                            <p class="job-application-ai-description">
                                                Kết quả phân tích nội dung CV và mức độ phù hợp với tin tuyển dụng.
                                            </p>
                                        </div>
                                        <div class="uploaded-cv-ai-score">
                                            <span class="uploaded-cv-ai-score-label job-application-score-title">Điểm phù hợp</span>
                                            <c:choose>
                                                <c:when test="${hasMatchingScore}">
                                                    <c:choose>
                                                        <c:when test="${matchResult.totalScore < 50}">
                                                            <c:set var="uploadedScoreClass" value="match-score-low" />
                                                        </c:when>
                                                        <c:when test="${matchResult.totalScore <= 75}">
                                                            <c:set var="uploadedScoreClass" value="match-score-medium" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:set var="uploadedScoreClass" value="match-score-high" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                    <strong class="job-application-score ${uploadedScoreClass}">
                                                        <fmt:formatNumber value="${matchResult.totalScore}" maxFractionDigits="1" /> / 100
                                                    </strong>
                                                </c:when>
                                                <c:otherwise>
                                                    <strong class="job-application-score-empty">Chưa phân tích</strong>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>

                                    <c:choose>
                                        <c:when test="${matchResult == null or matchResult.totalScore == null}">
                                            <div class="job-application-ai-empty">
                                                <strong>Chưa có dữ liệu phân tích AI CV Matching.</strong>
                                                <p>Kết quả phân tích sẽ được hiển thị sau khi tính năng AI Matching được thực hiện.</p>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="job-application-ai-breakdown">
                                                <c:if test="${matchResult.technicalActive}"><div>
                                                    <span>Kỹ năng kỹ thuật</span>
                                                    <strong><fmt:formatNumber value="${matchResult.skillScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.technicalWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                                </div></c:if>
                                                <c:if test="${matchResult.experienceActive}"><div>
                                                    <span>Kinh nghiệm</span>
                                                    <strong><fmt:formatNumber value="${matchResult.experienceScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.experienceWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                                </div></c:if>
                                                <c:if test="${matchResult.projectActive}"><div>
                                                    <span>Dự án</span>
                                                    <strong><fmt:formatNumber value="${matchResult.projectScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.projectWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                                </div></c:if>
                                                <c:if test="${matchResult.educationActive}"><div>
                                                    <span>Học vấn</span>
                                                    <strong><fmt:formatNumber value="${matchResult.educationScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.educationWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                                </div></c:if>
                                                <c:if test="${matchResult.languageActive}"><div>
                                                    <span>Ngôn ngữ</span>
                                                    <strong><fmt:formatNumber value="${matchResult.languageScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.languageWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                                </div></c:if>
                                            </div>

                                            <div class="job-application-ai-details">
                                                <div>
                                                    <h3>Kỹ năng phù hợp</h3>
                                                    <ul class="job-application-ai-list">
                                                        <c:forEach items="${fn:split(displayMatchedSkills, lineBreak)}" var="matchedSkillItem">
                                                            <c:set var="matchedSkillText" value="${fn:trim(matchedSkillItem)}" />
                                                            <c:if test="${not empty matchedSkillText}">
                                                                <li><c:out value="${matchedSkillText}" /></li>
                                                            </c:if>
                                                        </c:forEach>
                                                    </ul>
                                                </div>
                                                <c:if test="${not empty displayRelatedSkillItems}">
                                                    <div>
                                                        <h3>Kỹ năng liên quan</h3>
                                                        <ul class="job-application-ai-list">
                                                            <c:forEach items="${displayRelatedSkillItems}" var="relatedSkillItem">
                                                                <li><c:out value="${relatedSkillItem}" /></li>
                                                            </c:forEach>
                                                        </ul>
                                                    </div>
                                                </c:if>
                                                <div>
                                                    <h3>Kỹ năng còn thiếu</h3>
                                                    <ul class="job-application-ai-list">
                                                        <c:forEach items="${fn:split(displayMissingSkills, lineBreak)}" var="missingSkillItem">
                                                            <c:set var="missingSkillText" value="${fn:trim(missingSkillItem)}" />
                                                            <c:if test="${not empty missingSkillText}">
                                                                <li><c:out value="${missingSkillText}" /></li>
                                                            </c:if>
                                                        </c:forEach>
                                                    </ul>
                                                </div>
                                                <c:if test="${not empty displayEvidenceItems}">
                                                    <div class="job-application-ai-detail-wide">
                                                        <h3>Bằng chứng chấm điểm</h3>
                                                        <ul class="job-application-ai-list">
                                                            <c:forEach items="${displayEvidenceItems}" var="evidenceItem">
                                                                <li><c:out value="${evidenceItem}" /></li>
                                                            </c:forEach>
                                                        </ul>
                                                    </div>
                                                </c:if>
                                                <div>
                                                    <h3>Điểm mạnh</h3>
                                                    <ul class="job-application-ai-list">
                                                        <c:forEach items="${displayStrengthItems}" var="strengthItem">
                                                            <li><c:out value="${strengthItem}" /></li>
                                                        </c:forEach>
                                                    </ul>
                                                </div>
                                                <div>
                                                    <h3>Điểm yếu</h3>
                                                    <ul class="job-application-ai-list">
                                                        <c:forEach items="${displayWeaknessItems}" var="weaknessItem">
                                                            <li><c:out value="${weaknessItem}" /></li>
                                                        </c:forEach>
                                                    </ul>
                                                </div>
                                                <div class="job-application-ai-detail-wide">
                                                    <h3>Nhận xét</h3>
                                                    <p><c:out value="${displayAiSummary}" /></p>
                                                </div>
                                                <div class="job-application-ai-detail-wide">
                                                    <c:choose>
                                                        <c:when test="${matchResult.totalScore < 50}">
                                                            <c:set var="uploadedOverviewScoreClass" value="match-score-low" />
                                                            <c:set var="uploadedOverviewText" value="Phù hợp thấp - Cần xem xét kĩ lưỡng" />
                                                        </c:when>
                                                        <c:when test="${matchResult.totalScore <= 75}">
                                                            <c:set var="uploadedOverviewScoreClass" value="match-score-medium" />
                                                            <c:set var="uploadedOverviewText" value="Phù hợp trung bình - Có thể xem xét" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:set var="uploadedOverviewScoreClass" value="match-score-high" />
                                                            <c:set var="uploadedOverviewText" value="Phù hợp cao - Ưu tiên xem xét" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                    <h3>Tổng quan</h3>
                                                    <p class="job-application-ai-overview ${uploadedOverviewScoreClass}">
                                                        <c:out value="${displayOverview}" />
                                                    </p>
                                                </div>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>

                                </section>
                            </div>
                        </c:when>
                        <c:otherwise>
                    <div class="job-application-detail-grid">
                        <div class="job-application-detail-main">
                            <section class="job-application-section job-application-ai-result-card">
                                <div class="job-application-ai-result-header">
                                    <div>
                                        <h2><i class="bi bi-stars"></i>Phân tích AI CV Matching</h2>
                                        <p class="job-application-ai-description">
                                            Kết quả phân tích dựa trên dữ liệu CV và yêu cầu của tin tuyển dụng.
                                        </p>
                                    </div>
                                </div>

                                <c:choose>
                                    <c:when test="${matchResult == null or matchResult.totalScore == null}">
                                        <div class="job-application-ai-empty">
                                            <strong>Chưa có dữ liệu phân tích AI CV Matching.</strong>
                                            <p>Hãy chạy AI Matching từ trang danh sách CV ứng tuyển của tin tuyển dụng.</p>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="job-application-ai-breakdown">
                                            <c:if test="${matchResult.technicalActive}"><div>
                                                <span>Kỹ năng kỹ thuật</span>
                                                <strong><fmt:formatNumber value="${matchResult.skillScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.technicalWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                            </div></c:if>
                                            <c:if test="${matchResult.experienceActive}"><div>
                                                <span>Kinh nghiệm</span>
                                                <strong><fmt:formatNumber value="${matchResult.experienceScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.experienceWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                            </div></c:if>
                                            <c:if test="${matchResult.projectActive}"><div>
                                                <span>Dự án</span>
                                                <strong><fmt:formatNumber value="${matchResult.projectScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.projectWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                            </div></c:if>
                                            <c:if test="${matchResult.educationActive}"><div>
                                                <span>Học vấn</span>
                                                <strong><fmt:formatNumber value="${matchResult.educationScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.educationWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                            </div></c:if>
                                            <c:if test="${matchResult.languageActive}"><div>
                                                <span>Ngôn ngữ</span>
                                                <strong><fmt:formatNumber value="${matchResult.languageScore}" minFractionDigits="1" maxFractionDigits="2" /> / <fmt:formatNumber value="${matchResult.languageWeight}" minFractionDigits="1" maxFractionDigits="2" /></strong>
                                            </div></c:if>
                                        </div>

                                        <div class="job-application-ai-details">
                                            <div>
                                                <h3>Kỹ năng phù hợp</h3>
                                                <ul class="job-application-ai-list">
                                                    <c:forEach items="${fn:split(displayMatchedSkills, lineBreak)}" var="matchedSkillItem">
                                                        <c:set var="matchedSkillText" value="${fn:trim(matchedSkillItem)}" />
                                                        <c:if test="${not empty matchedSkillText}">
                                                            <li><c:out value="${matchedSkillText}" /></li>
                                                        </c:if>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                            <c:if test="${not empty displayRelatedSkillItems}">
                                                <div>
                                                    <h3>Kỹ năng liên quan</h3>
                                                    <ul class="job-application-ai-list">
                                                        <c:forEach items="${displayRelatedSkillItems}" var="relatedSkillItem">
                                                            <li><c:out value="${relatedSkillItem}" /></li>
                                                        </c:forEach>
                                                    </ul>
                                                </div>
                                            </c:if>
                                            <div>
                                                <h3>Kỹ năng còn thiếu</h3>
                                                <ul class="job-application-ai-list">
                                                    <c:forEach items="${fn:split(displayMissingSkills, lineBreak)}" var="missingSkillItem">
                                                        <c:set var="missingSkillText" value="${fn:trim(missingSkillItem)}" />
                                                        <c:if test="${not empty missingSkillText}">
                                                            <li><c:out value="${missingSkillText}" /></li>
                                                        </c:if>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                            <c:if test="${not empty displayEvidenceItems}">
                                                <div class="job-application-ai-detail-wide">
                                                    <h3>Bằng chứng chấm điểm</h3>
                                                    <ul class="job-application-ai-list">
                                                        <c:forEach items="${displayEvidenceItems}" var="evidenceItem">
                                                            <li><c:out value="${evidenceItem}" /></li>
                                                        </c:forEach>
                                                    </ul>
                                                </div>
                                            </c:if>
                                            <div>
                                                <h3>Điểm mạnh</h3>
                                                <ul class="job-application-ai-list">
                                                    <c:forEach items="${displayStrengthItems}" var="strengthItem">
                                                        <li><c:out value="${strengthItem}" /></li>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                            <div>
                                                <h3>Điểm yếu</h3>
                                                <ul class="job-application-ai-list">
                                                    <c:forEach items="${displayWeaknessItems}" var="weaknessItem">
                                                        <li><c:out value="${weaknessItem}" /></li>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                            <div class="job-application-ai-detail-wide">
                                                <h3>Nhận xét</h3>
                                                <p><c:out value="${displayAiSummary}" /></p>
                                            </div>
                                            <div class="job-application-ai-detail-wide">
                                                <c:choose>
                                                    <c:when test="${matchResult.totalScore < 50}">
                                                        <c:set var="overviewScoreClass" value="match-score-low" />
                                                        <c:set var="overviewText" value="Phù hợp thấp - Cần xem xét kĩ lưỡng" />
                                                    </c:when>
                                                    <c:when test="${matchResult.totalScore <= 75}">
                                                        <c:set var="overviewScoreClass" value="match-score-medium" />
                                                        <c:set var="overviewText" value="Phù hợp trung bình - Có thể xem xét" />
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:set var="overviewScoreClass" value="match-score-high" />
                                                        <c:set var="overviewText" value="Phù hợp cao - Ưu tiên xem xét" />
                                                    </c:otherwise>
                                                </c:choose>
                                                <h3>Tổng quan</h3>
                                                <p class="job-application-ai-overview ${overviewScoreClass}">
                                                    <c:out value="${displayOverview}" />
                                                </p>
                                            </div>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </section>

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
                                        <dd><c:out value="${empty displayExpectedJobTitle ? '--' : displayExpectedJobTitle}" /></dd>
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
                                                    <span>
                                                        <c:out value="${cvApply.email}" />
                                                    </span>
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </dd>
                                    </div>
                                    <div>
                                        <dt>Địa chỉ</dt>
                                        <dd><c:out value="${empty displayAddress ? '--' : displayAddress}" /></dd>
                                    </div>
                                </dl>
                                <div class="application-links-section">
                                    <h3>Liên kết cá nhân</h3>
                                    <div class="application-link-row">
                                        <span class="application-link-label">LinkedIn</span>
                                        <span class="application-link-value">
                                            <c:choose>
                                                <c:when test="${not empty linkedinHref}">
                                                    <a href="${fn:escapeXml(linkedinHref)}"
                                                       target="_blank"
                                                       rel="noopener noreferrer">
                                                        <c:out value="${displayLinkedinUrl}" />
                                                    </a>
                                                </c:when>
                                                <c:when test="${not empty displayLinkedinUrl}">
                                                    <c:out value="${displayLinkedinUrl}" />
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </div>
                                    <div class="application-link-row">
                                        <span class="application-link-label">GitHub</span>
                                        <span class="application-link-value">
                                            <c:choose>
                                                <c:when test="${not empty githubHref}">
                                                    <a href="${fn:escapeXml(githubHref)}"
                                                       target="_blank"
                                                       rel="noopener noreferrer">
                                                        <c:out value="${displayGithubUrl}" />
                                                    </a>
                                                </c:when>
                                                <c:when test="${not empty displayGithubUrl}">
                                                    <c:out value="${displayGithubUrl}" />
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </div>
                                    <div class="application-link-row">
                                        <span class="application-link-label">Portfolio</span>
                                        <span class="application-link-value">
                                            <c:choose>
                                                <c:when test="${not empty portfolioHref}">
                                                    <a href="${fn:escapeXml(portfolioHref)}"
                                                       target="_blank"
                                                       rel="noopener noreferrer">
                                                        <c:out value="${displayPortfolioUrl}" />
                                                    </a>
                                                </c:when>
                                                <c:when test="${not empty displayPortfolioUrl}">
                                                    <c:out value="${displayPortfolioUrl}" />
                                                </c:when>
                                                <c:otherwise>--</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </div>
                                </div>
                            </section>

                            <section class="job-application-side-card">
                                <h2 class="job-application-score-title">Điểm phù hợp</h2>
                                <c:choose>
                                    <c:when test="${hasMatchingScore}">
                                        <c:choose>
                                            <c:when test="${matchResult.totalScore < 50}">
                                                <c:set var="detailScoreClass" value="match-score-low" />
                                            </c:when>
                                            <c:when test="${matchResult.totalScore <= 75}">
                                                <c:set var="detailScoreClass" value="match-score-medium" />
                                            </c:when>
                                            <c:otherwise>
                                                <c:set var="detailScoreClass" value="match-score-high" />
                                            </c:otherwise>
                                        </c:choose>
                                        <div class="job-application-score ${detailScoreClass}">
                                            <fmt:formatNumber value="${matchResult.totalScore}" maxFractionDigits="1" /> / 100
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="job-application-score-empty">Chưa phân tích</p>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                            <c:if test="${not empty attachmentHref}">
                                <section class="job-application-side-card">
                                    <h2>CV đính kèm</h2>
                                    <a href="${fn:escapeXml(attachmentHref)}"
                                       class="job-application-attachment"
                                       target="_blank"
                                       rel="noopener noreferrer">
                                        <c:choose>
                                            <c:when test="${attachmentFileType == 'pdf'}">
                                                <i class="bi bi-file-earmark-pdf-fill"></i>
                                            </c:when>
                                            <c:when test="${attachmentFileType == 'docx'}">
                                                <i class="bi bi-file-earmark-word-fill"></i>
                                            </c:when>
                                            <c:otherwise>
                                                <i class="bi bi-file-earmark-text"></i>
                                            </c:otherwise>
                                        </c:choose>
                                        <span>Xem CV đính kèm</span>
                                    </a>
                                </section>
                            </c:if>
                        </aside>
                    </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </main>
        </div>
   <div class="modal fade"
     id="rejectModal"
     tabindex="-1"
     aria-labelledby="rejectModalLabel"
     aria-hidden="true">

    <div class="modal-dialog">

        <form action="${pageContext.request.contextPath}/recruiter/reject-application"
              method="post"
              id="rejectCvForm">

            <div class="modal-content">

                <div class="modal-header">
                    <h5 class="modal-title" id="rejectModalLabel">
                        <i class="bi bi-x-circle-fill"></i>
                        Từ chối CV ứng tuyển
                    </h5>

                    <button type="button"
                            class="btn-close reject-modal-control"
                            data-bs-dismiss="modal"
                            aria-label="Close">
                    </button>
                </div>

                <div class="modal-body">

                    <input type="hidden"
                           name="cvId"
                           value="${cvApply.cvId}">

                    <input type="hidden"
                           name="jobId"
                           value="${cvApply.jobId}">

                    <label for="rejectReason" class="form-label">
                        Lý do từ chối
                    </label>

                    <textarea id="rejectReason"
                              name="reason"
                              class="form-control"
                              rows="4"
                              placeholder="Nhập lý do từ chối CV..."
                              required></textarea>

                </div>

                <div class="modal-footer">
                    <button type="button"
                            class="btn btn-light reject-modal-control"
                            data-bs-dismiss="modal">
                        Hủy
                    </button>

                    <button type="submit"
                            class="btn btn-danger reject-submit-btn">
                        <i class="bi bi-send-fill"></i>
                        Gửi từ chối
                    </button>
                </div>

            </div>

        </form>

    </div>

</div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
        
<script>
    document.addEventListener("DOMContentLoaded", function () {

        const approveForm = document.querySelector(".approve-cv-form");
        const approveButton = document.querySelector(".cv-approve-btn");
        const rejectButton = document.querySelector(".reject-cv-btn");
        const rejectForm = document.getElementById("rejectCvForm");
        const rejectSubmitButton = document.querySelector(".reject-submit-btn");
        const actionGroup = document.querySelector(".cv-action-group");
        let isCvActionProcessing = false;

        function lockCvActions(action) {
            if (isCvActionProcessing) {
                return false;
            }

            isCvActionProcessing = true;

            if (actionGroup) {
                actionGroup.classList.add("is-processing");
                actionGroup.setAttribute("aria-busy", "true");
            }
            if (approveButton) {
                approveButton.disabled = true;
            }
            if (rejectButton) {
                rejectButton.disabled = true;
            }

            document.querySelectorAll(".reject-modal-control")
                    .forEach(function (button) {
                        button.disabled = true;
                    });

            if (action === "approve" && approveButton) {
                approveButton.innerHTML =
                        '<span class="spinner-border spinner-border-sm" '
                        + 'aria-hidden="true"></span>'
                        + '<span>Đang duyệt...</span>';
            }

            if (action === "reject" && rejectSubmitButton) {
                rejectSubmitButton.disabled = true;
                rejectSubmitButton.innerHTML =
                        '<span class="spinner-border spinner-border-sm me-1" '
                        + 'aria-hidden="true"></span>'
                        + 'Đang gửi...';
            }

            return true;
        }

        if (approveForm) {
            approveForm.addEventListener("submit", function (event) {
                event.preventDefault();

                if (isCvActionProcessing) {
                    return;
                }

                Swal.fire({
                    title: "Duyệt CV này?",
                    text: "Ứng viên sẽ được chuyển sang trạng thái đã duyệt.",
                    icon: "question",
                    showCancelButton: true,
                    confirmButtonText: "Đồng ý duyệt",
                    cancelButtonText: "Hủy",
                    confirmButtonColor: "#16a34a",
                    cancelButtonColor: "#6b7280",
                    reverseButtons: true
                }).then((result) => {
                    if (result.isConfirmed
                            && lockCvActions("approve")) {
                        approveForm.submit();
                    }
                });
            });
        }

        if (rejectButton) {
            rejectButton.addEventListener("click", function () {
                if (isCvActionProcessing) {
                    return;
                }

                Swal.fire({
                    title: "Từ chối CV này?",
                    text: "Bạn cần nhập lý do từ chối trước khi gửi cho ứng viên.",
                    icon: "warning",
                    showCancelButton: true,
                    confirmButtonText: "Tiếp tục từ chối",
                    cancelButtonText: "Hủy",
                    confirmButtonColor: "#dc2626",
                    cancelButtonColor: "#6b7280",
                    reverseButtons: true
                }).then((result) => {
                    if (result.isConfirmed) {
                        const rejectModalElement = document.getElementById("rejectModal");

                        if (rejectModalElement) {
                            const rejectModal = new bootstrap.Modal(rejectModalElement);
                            rejectModal.show();
                        }
                    }
                });
            });
        }

        if (rejectForm) {
            rejectForm.addEventListener("submit", function (event) {
                if (!lockCvActions("reject")) {
                    event.preventDefault();
                }
            });
        }

    });
</script>
    </body>
</html>
