<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>CV đã nộp - CV Project</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/user-content.css">
        <style>
            body {
                background: #f8fafc;
                color: #1e293b;
            }

            .submitted-cv-card {
                border: 0;
                border-radius: 16px;
                box-shadow: 0 2px 14px rgba(15, 23, 42, 0.08);
            }

            .submitted-cv-avatar {
                width: 132px;
                height: 132px;
                object-fit: cover;
                border: 5px solid #fff;
            }

            .submitted-cv-profile-summary {
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                text-align: center;
                gap: 7px;
                width: 100%;
            }

            .submitted-cv-profile-name,
            .submitted-cv-profile-title {
                display: block;
                width: 100%;
                max-width: 100%;
                margin: 0 auto;
                text-align: center;
                white-space: normal;
                overflow-wrap: anywhere;
                word-break: break-word;
            }

            .submitted-cv-profile-title {
                line-height: 1.35;
            }

            .submitted-cv-badge {
                display: inline-flex !important;
                align-items: center;
                justify-content: center;
                width: fit-content;
                max-width: 100%;
                margin: 2px auto 0;
                align-self: center;
                white-space: normal;
                text-align: center;
            }

            .submitted-cv-website-link {
                color: #2563eb;
                font-weight: 500;
                text-decoration: none;
            }

            .submitted-cv-website-link:hover {
                color: #1d4ed8;
                text-decoration: underline;
            }

            .submitted-cv-section-title {
                display: flex;
                align-items: center;
                gap: 10px;
                padding-bottom: 10px;
                margin-bottom: 18px;
                border-bottom: 2px solid #2563eb;
                color: #111827;
                font-size: 18px;
                font-weight: 700;
            }

            .submitted-cv-card p.submitted-cv-indented-text {
                text-align: left !important;
                text-indent: 2em !important;
            }

            .submitted-cv-timeline-item {
                position: relative;
                padding-left: 22px;
                margin-bottom: 22px;
                border-left: 2px solid #e2e8f0;
            }

            .submitted-cv-timeline-item::before {
                content: "";
                position: absolute;
                left: -8px;
                top: 4px;
                width: 14px;
                height: 14px;
                border-radius: 50%;
                background: #2563eb;
                border: 3px solid #fff;
            }

            .submitted-cv-skill {
                display: inline-flex;
                align-items: center;
                gap: 8px;
                padding: 9px 13px;
                margin: 0 8px 8px 0;
                border: 1px solid #e5e7eb;
                border-radius: 999px;
                background: #fff;
                font-size: 14px;
                font-weight: 600;
            }

            .submitted-cv-skill img {
                width: 22px;
                height: 22px;
                object-fit: contain;
            }
        </style>
    </head>
    <body>
        <%@ include file="./../../public/header.jsp" %>

        <div class="container py-5">
            <c:choose>
                <c:when test="${empty cvApply}">
                    <div class="text-center bg-white border rounded-4 shadow-sm p-5">
                        <i class="bi bi-file-earmark-x text-secondary" style="font-size:72px;"></i>
                        <h4 class="fw-bold mt-3 mb-2">Không tìm thấy CV đã nộp</h4>
                        <p class="text-secondary mb-4">CV đã nộp không tồn tại hoặc bạn không có quyền xem CV này.</p>
                        <a href="${pageContext.request.contextPath}/jobs" class="btn btn-primary rounded-pill px-4">
                            <i class="bi bi-arrow-left me-1"></i> Quay lại danh sách việc làm
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <a href="${pageContext.request.contextPath}/job-detail?id=${cvApply.jobId}"
                           class="btn btn-outline-secondary rounded-pill">
                            <i class="bi bi-arrow-left me-1"></i> Quay lại tin tuyển dụng
                        </a>
                    </div>

                    <div class="row g-4">
                        <div class="col-lg-4">
                            <div class="card submitted-cv-card mb-4">
                                <div class="card-body text-center p-4">
                                    <img src="${empty displayAvatarUrl ? 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png' : displayAvatarUrl}"
                                         class="rounded-circle submitted-cv-avatar shadow-sm mb-3"
                                         alt="Avatar CV">
                                    <div class="submitted-cv-profile-summary">
                                        <h3 class="fw-bold submitted-cv-profile-name"><c:out value="${cvApply.fullName}"/></h3>
                                        <p class="text-primary fw-medium submitted-cv-profile-title"><c:out value="${cvApply.expectedJobTitle}"/></p>
                                        <span class="badge rounded-pill ${submittedCvStatusBadgeClass} px-3 py-2 submitted-cv-badge">
                                            <c:out value="${submittedCvStatusText}"/>
                                        </span>
                                    </div>
                                </div>
                                <hr class="m-0">
                                <div class="card-body p-4">
                                    <h6 class="fw-bold mb-3">Thông tin liên hệ</h6>
                                    <div class="mb-2">
                                        <i class="bi bi-envelope me-2 text-secondary"></i>
                                        <c:out value="${empty cvApply.email ? '--' : cvApply.email}"/>
                                    </div>
                                    <div class="mb-2">
                                        <i class="bi bi-telephone me-2 text-secondary"></i>
                                        <c:out value="${empty cvApply.phoneNumber ? '--' : cvApply.phoneNumber}"/>
                                    </div>
                                    <div class="mb-2">
                                        <i class="bi bi-calendar me-2 text-secondary"></i>
                                        <c:choose>
                                            <c:when test="${not empty cvApply.dateOfBirth}">
                                                ${cvApply.dateOfBirth.format(dateFormatter)}
                                            </c:when>
                                            <c:otherwise>--</c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="mb-2">
                                        <i class="bi bi-geo-alt me-2 text-secondary"></i>
                                        <c:out value="${empty cvApply.address ? '--' : cvApply.address}"/>
                                    </div>
                                    <div class="mb-2">
                                        <i class="bi bi-gender-ambiguous me-2 text-secondary"></i>
                                        <c:choose>
                                            <c:when test="${empty cvApply.gender}">--</c:when>
                                            <c:when test="${cvApply.gender}">Nam</c:when>
                                            <c:otherwise>Nữ</c:otherwise>
                                        </c:choose>
                                    </div>
                                    <c:if test="${not empty websiteHref}">
                                        <div class="mb-2 text-break">
                                            <i class="bi bi-globe me-2 text-secondary"></i>
                                            <a href="${fn:escapeXml(websiteHref)}"
                                               target="_blank"
                                               rel="noopener noreferrer"
                                               class="submitted-cv-website-link">
                                                <c:out value="${websiteDisplayText}"/>
                                            </a>
                                        </div>
                                    </c:if>
                                </div>
                            </div>

                            <div class="card submitted-cv-card mb-4">
                                <div class="card-body p-4">
                                    <h6 class="fw-bold mb-3 text-uppercase">
                                        <i class="bi bi-stars text-primary me-2"></i>Kỹ năng
                                    </h6>
                                    <c:choose>
                                        <c:when test="${not empty skills}">
                                            <c:forEach var="s" items="${skills}">
                                                <span class="submitted-cv-skill">
                                                    <c:if test="${not empty s.iconUrl}">
                                                        <img src="${s.iconUrl}" alt="${s.name}" onerror="this.style.display='none'">
                                                    </c:if>
                                                    <c:out value="${s.name}"/>
                                                </span>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <p class="text-secondary small mb-0">Chưa có kỹ năng.</p>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <div class="card submitted-cv-card">
                                <div class="card-body p-4">
                                    <h6 class="fw-bold mb-2 text-uppercase">
                                        <i class="bi bi-heart me-2 text-primary"></i>Sở thích
                                    </h6>
                                    <c:choose>
                                        <c:when test="${hasHobby}">
                                            <p class="mb-0 text-secondary small user-content submitted-cv-indented-text"><c:out value="${cvApply.hobby}"/></p>
                                        </c:when>
                                        <c:otherwise>
                                            <p class="mb-0 text-secondary small">Chưa có sở thích.</p>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>

                        <div class="col-lg-8">
                            <div class="card submitted-cv-card p-4 mb-4">
                                <div class="submitted-cv-section-title">
                                    <i class="bi bi-person-badge text-primary"></i> Mục tiêu nghề nghiệp
                                </div>
                                <c:choose>
                                    <c:when test="${hasCareerObjective}">
                                        <p class="mb-0 lh-lg user-content submitted-cv-indented-text"><c:out value="${cvApply.careerObjective}"/></p>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="mb-0 lh-lg text-secondary">Chưa có mục tiêu nghề nghiệp.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="card submitted-cv-card p-4 mb-4">
                                <div class="submitted-cv-section-title">
                                    <i class="bi bi-briefcase text-primary"></i> Kinh nghiệm làm việc
                                </div>
                                <c:choose>
                                    <c:when test="${not empty workExperiences}">
                                        <c:forEach var="exp" items="${workExperiences}">
                                            <div class="submitted-cv-timeline-item">
                                                <div class="d-flex justify-content-between align-items-start mb-1">
                                                    <h5 class="fw-bold mb-0"><c:out value="${exp.position}"/></h5>
                                                    <span class="badge bg-light text-dark border">
                                                        <c:if test="${not empty exp.dateStart}">${exp.dateStart.format(dateFormatter)}</c:if>
                                                        -
                                                        <c:choose>
                                                            <c:when test="${not empty exp.dateEnd}">${exp.dateEnd.format(dateFormatter)}</c:when>
                                                            <c:otherwise>Hiện tại</c:otherwise>
                                                        </c:choose>
                                                    </span>
                                                </div>
                                                <div class="text-primary fw-semibold mb-2"><c:out value="${exp.companyName}"/></div>
                                                <p class="text-secondary small mb-0 user-content"><c:out value="${exp.description}"/></p>
                                            </div>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-secondary small mb-0">Chưa có kinh nghiệm làm việc.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="card submitted-cv-card p-4 mb-4">
                                <div class="submitted-cv-section-title">
                                    <i class="bi bi-mortarboard text-primary"></i> Học vấn
                                </div>
                                <c:choose>
                                    <c:when test="${not empty educations}">
                                        <c:forEach var="edu" items="${educations}">
                                            <div class="submitted-cv-timeline-item">
                                                <div class="d-flex justify-content-between align-items-start mb-1">
                                                    <h5 class="fw-bold mb-0"><c:out value="${edu.major}"/></h5>
                                                    <span class="badge bg-light text-dark border">
                                                        <c:if test="${not empty edu.dateStart}">${edu.dateStart.format(dateFormatter)}</c:if>
                                                        -
                                                        <c:if test="${not empty edu.dateEnd}">${edu.dateEnd.format(dateFormatter)}</c:if>
                                                    </span>
                                                </div>
                                                <div class="text-primary fw-semibold mb-2"><c:out value="${edu.schoolName}"/></div>
                                                <p class="text-secondary small mb-0 user-content"><c:out value="${edu.description}"/></p>
                                            </div>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-secondary small mb-0">Chưa có học vấn.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="card submitted-cv-card p-4 mb-4">
                                <div class="submitted-cv-section-title">
                                    <i class="bi bi-kanban text-primary"></i> Dự án tiêu biểu
                                </div>
                                <c:choose>
                                    <c:when test="${not empty projects}">
                                        <c:forEach var="proj" items="${projects}">
                                            <div class="mb-4 border-bottom pb-3">
                                                <div class="d-flex justify-content-between align-items-center mb-2">
                                                    <h6 class="fw-bold mb-0 text-uppercase"><c:out value="${proj.projectName}"/></h6>
                                                    <small class="text-secondary">
                                                        <c:if test="${not empty proj.dateStart}">${proj.dateStart.format(dateFormatter)}</c:if>
                                                        -
                                                        <c:if test="${not empty proj.dateEnd}">${proj.dateEnd.format(dateFormatter)}</c:if>
                                                    </small>
                                                </div>
                                                <div class="mb-2">
                                                    <span class="badge bg-primary-subtle text-primary">
                                                        Vị trí: <c:out value="${proj.position}"/>
                                                    </span>
                                                </div>
                                                <p class="text-secondary small user-content"><c:out value="${proj.description}"/></p>
                                            </div>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-secondary small mb-0">Chưa có dự án.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="row g-4">
                                <div class="col-md-6">
                                    <div class="card submitted-cv-card p-4 h-100">
                                        <div class="submitted-cv-section-title">
                                            <i class="bi bi-patch-check text-primary"></i> Chứng chỉ
                                        </div>
                                        <c:choose>
                                            <c:when test="${not empty certificates}">
                                                <c:forEach var="cert" items="${certificates}">
                                                    <div class="mb-3">
                                                        <div class="fw-bold small"><c:out value="${cert.name}"/></div>
                                                        <small class="text-secondary">
                                                            <c:if test="${not empty cert.issueDate}">${cert.issueDate.format(dateFormatter)}</c:if>
                                                        </small>
                                                    </div>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <p class="text-secondary small mb-0">Chưa có chứng chỉ.</p>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="card submitted-cv-card p-4 h-100">
                                        <div class="submitted-cv-section-title">
                                            <i class="bi bi-trophy text-primary"></i> Giải thưởng
                                        </div>
                                        <c:choose>
                                            <c:when test="${not empty awards}">
                                                <c:forEach var="award" items="${awards}">
                                                    <div class="mb-3">
                                                        <div class="fw-bold small"><c:out value="${award.name}"/></div>
                                                        <small class="text-secondary">
                                                            <c:if test="${not empty award.issueDate}">${award.issueDate.format(dateFormatter)}</c:if>
                                                        </small>
                                                    </div>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <p class="text-secondary small mb-0">Chưa có giải thưởng.</p>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>

                            <div class="card submitted-cv-card p-4 mt-4">
                                <div class="submitted-cv-section-title">
                                    <i class="bi bi-people text-primary"></i> Người giới thiệu
                                </div>
                                <c:choose>
                                    <c:when test="${not empty references}">
                                        <div class="row">
                                            <c:forEach var="ref" items="${references}">
                                                <div class="col-md-6 mb-3">
                                                    <div class="p-3 border rounded-3 bg-light">
                                                        <div class="fw-bold user-content"><c:out value="${ref.name}"/></div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-secondary small mb-0">Chưa có người giới thiệu.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <%@ include file="./../../public/notify.jsp" %>
    </body>
</html>
