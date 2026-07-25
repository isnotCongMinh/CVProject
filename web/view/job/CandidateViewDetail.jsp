<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:url var="candidatePackagesUrl" value="/packages" />

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>${not empty job ? job.title : 'Không tìm thấy việc làm'} - CV Project</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/candidate-view-job.css"/>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/user-content.css"/>
        <style>
            .skills-container {
                display: flex;
                flex-wrap: wrap;
                gap: 14px;
            }

            .skill-item {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 12px 18px;
                background: #ffffff;
                border: 1px solid #e9ecef;
                border-radius: 18px;
                transition: all 0.25s ease;
                cursor: pointer;
                box-shadow: 0 2px 10px rgba(0,0,0,0.04);
            }

            .skill-item:hover {
                transform: translateY(-3px);
                box-shadow: 0 8px 20px rgba(0,0,0,0.08);
                border-color: #0d6efd;
            }

            .skill-icon {
                width: 36px;
                height: 36px;
                object-fit: contain;
                border-radius: 10px;
                background: #f8f9fa;
                padding: 5px;
            }

            .skill-name {
                font-size: 14px;
                font-weight: 600;
                color: #212529;
                white-space: nowrap;
            }

            .cv-option {
                border: 1px solid #e9ecef;
                border-radius: 14px;
                padding: 14px 16px;
                transition: all 0.2s ease;
                cursor: pointer;
            }

            .cv-option:hover {
                border-color: #0d6efd;
                background: #f8fbff;
            }

            input:checked + .cv-option {
                border-color: #0d6efd;
                background: #eff6ff;
                box-shadow: 0 0 0 3px rgba(13, 110, 253, 0.08);
            }

            .applied-cv-note {
                margin-top: 8px;
                color: #64748b;
                font-size: 13px;
                line-height: 1.45;
            }

            .applied-cv-note strong {
                color: #1e293b;
                font-weight: 700;
            }

            .submitted-cv-link {
                color: #00b14f;
                font-weight: 700;
                text-decoration: none;
            }

            .submitted-cv-link:hover {
                text-decoration: underline;
            }

            .applied-cv-note-light {
                color: rgba(255, 255, 255, 0.82);
            }

            .applied-cv-note-light strong {
                color: #ffffff;
            }

            .applied-cv-note-light .submitted-cv-link {
                color: #bbf7d0;
            }
        </style>
    </head>
    <body class="bg-light">
        <%@ include file="./../public/header.jsp" %>


        <div class="container py-4" style="max-width: 1200px;">
            <c:choose>
                <%-- TRƯỜNG HỢP KHÔNG TÌM THẤY JOB (404) --%>
                <c:when test="${empty job}">
                    <div class="py-5 text-center">
                        <i class="bi bi-exclamation-circle text-secondary opacity-50 mb-3" style="font-size: 4rem;"></i>
                        <h2 class="text-secondary mb-2 h4">Không tìm thấy tin tuyển dụng</h2>
                        <p class="text-muted mb-4 text-sm">Tin tuyển dụng này có thể đã bị gỡ hoặc hết hạn.</p>
                        <a href="jobs" class="btn btn-primary px-4">Xem tất cả việc làm</a>
                    </div>
                </c:when>

                <%-- TRƯỜNG HỢP TÌM THẤY JOB --%>
                <c:otherwise>
                    <nav class="d-flex align-items-center gap-2 mb-4 text-muted text-sm">
                        <a href="home" class="text-decoration-none text-muted hover-dark">Trang chủ</a>
                        <i class="bi bi-chevron-right" style="font-size: 0.7rem;"></i>
                        <a href="jobs" class="text-decoration-none text-muted hover-dark">Việc làm</a>
                        <i class="bi bi-chevron-right" style="font-size: 0.7rem;"></i>
                        <span class="text-dark text-truncate" style="max-width: 200px;">${job.title}</span>
                    </nav>

                    <div class="row g-4">
                        <div class="col-lg-8">
                            <div class="card border-0 shadow-sm rounded-4 p-4 p-md-5 mb-4">

                                <div class="d-flex align-items-start gap-3 mb-4">
                                    <div class="flex-grow-1 min-w-0">
                                        <h1 class="h3 fw-bold text-dark mb-1" style="line-height: 1.3;">${job.title}</h1>

                                    </div>
                                </div>

                                <div class="d-flex flex-wrap gap-2 mb-4">
                                </div>

                                <div class="row row-cols-2 row-cols-md-3 g-4 p-4 bg-light rounded-4 mb-4">
                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-currency-dollar fs-5 text-success mt-1"></i>
                                        <div>
                                            <p class="text-muted mb-0" style="font-size: 0.75rem;">Mức lương</p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">${job.salary.getValue()}</p>
                                        </div>
                                    </div>
                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-geo-alt fs-5 text-danger mt-1"></i>
                                        <div>
                                            <p class="text-muted mb-0" style="font-size: 0.75rem;">Địa điểm</p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">${job.location}</p>
                                        </div>
                                    </div>
                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-clock fs-5 text-primary mt-1"></i>
                                        <div>
                                            <p class="text-muted mb-0" style="font-size: 0.75rem;">Kinh nghiệm</p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">${job.experience.getValue()}</p>
                                        </div>
                                    </div>
                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-people fs-5 text-purple mt-1" style="color: #a855f7;"></i>
                                        <div>
                                            <p class="text-muted mb-0" style="font-size: 0.75rem;">Số lượng</p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">${job.quantity} vị trí</p>
                                        </div>
                                    </div>
                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-calendar-event fs-5 text-warning mt-1"></i>
                                        <div>
                                            <p class="text-muted mb-0" style="font-size: 0.75rem;">Hạn nộp hồ sơ</p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">
                                                ${expiredAtFormatted}
                                            </p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">
                                                (Còn ${daysLeft} ngày)
                                            </p>
                                        </div>
                                    </div>
                                    <div class="col d-flex gap-3">
                                        <i class="bi bi-briefcase fs-5 text-info mt-1"></i>
                                        <div>
                                            <p class="text-muted mb-0" style="font-size: 0.75rem;">Cấp độ</p>
                                            <p class="text-dark fw-semibold mb-0 text-sm">
                                                ${job.level.getValue()}
                                            </p>
                                        </div>
                                    </div>
                                </div>

                                <div class="d-flex gap-2">
                                    <button id="btnApply" 
                                            type="button" 
                                            class="btn ${applied ? 'btn-success' : 'btn-primary'} flex-grow-1 d-flex justify-content-center align-items-center gap-2"
                                            ${applied || expired ? 'disabled' : ''}
                                            onclick="checkLoginAndApply()">


                                        <i class="bi bi-send"></i>
                                        <span>${applied ? 'Đã ứng tuyển' : 'Ứng tuyển ngay'}</span>
                                    </button>





                                    <!--icon heat-->
                                    <form action="${pageContext.request.contextPath}/saved-jobs" method="post"
                                          onsubmit="this.currentUrl.value = window.location.href">
                                        <input type="hidden" name="currentUrl"/>
                                        <input type="hidden" name="jobId" value="${job.jobId}"/>
                                        <input type="hidden" name="added" value="${added}"/>

                                        <button id="btnSave" 
                                                type="submit" 
                                                class="btn btn-outline-secondary border d-flex
                                                justify-content-center align-items-center
                                                ${added == true ? " btn-saved" : "" }" 
                                                style="width: 44px; height: 44px;">
                                            <i class="bi ${added == true ? "bi-heart-fill" : "bi-heart" }  fs-5"></i>
                                        </button>
                                    </form>

                                    <button type="button" class="btn btn-outline-secondary border d-flex justify-content-center align-items-center bg-light hover-bg-white" 
                                            style="width: 44px; height: 44px;">
                                        <i class="bi bi-share fs-5"></i>
                                    </button>
                                </div>
                                <c:if test="${candidateLoggedIn}">
                                    <div class="candidate-ai-preview-entry">
                                        <button id="candidateAiPreviewButton"
                                                type="button"
                                                class="candidate-ai-preview-button"
                                                data-can-use-preview="${candidateHasAiPreviewAccess}"
                                                onclick="handleCandidateAiPreviewClick()">
                                            <i class="bi bi-stars" aria-hidden="true"></i>
                                            <span>AI Matching Preview</span>
                                        </button>
                                    </div>
                                </c:if>
                                <c:if test="${applied and not empty appliedCvInfo and not empty submittedCvUrl}">
                                    <div class="applied-cv-note">
                                        Bạn đã gửi CV vào ngày:
                                        <strong><c:out value="${appliedCvDateFormatted}"/></strong>.
                                        <c:choose>
                                            <c:when test="${submittedCvOpenInNewTab}">
                                                <a href="${fn:escapeXml(submittedCvUrl)}"
                                                   class="submitted-cv-link"
                                                   target="_blank"
                                                   rel="noopener noreferrer">Xem CV đã nộp</a>
                                            </c:when>
                                            <c:otherwise>
                                                <a href="${fn:escapeXml(submittedCvUrl)}" class="submitted-cv-link">Xem CV đã nộp</a>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </c:if>

                                <hr class="my-5 border-light">
                                        
                                <section class="mb-5">
                                    <div class="d-flex align-items-center gap-3 mb-4">
                                        <div class="rounded-3 bg-primary bg-opacity-10 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                                            <i class="bi bi-mortarboard fs-5 text-primary"></i>
                                        </div>
                                        <div>
                                            <h2 class="h5 fw-bold mb-0">Học vấn</h2>
                                        </div>
                                    </div>
                                    <div class="job-content text-secondary user-content" style="font-size: 0.975rem; line-height: 1.8;"><c:out value="${job.education.getValue()}"/></div>
                                </section>

                                <section class="mb-5">
                                    <div class="d-flex align-items-center gap-3 mb-4">
                                        <div class="rounded-3 bg-primary bg-opacity-10 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                                            <i class="bi bi-book fs-5 text-primary"></i>
                                        </div>
                                        <div>
                                            <h2 class="h5 fw-bold mb-0">Mô tả công việc</h2>
                                            <p class="text-muted mb-0 text-sm">Chi tiết công việc và trách nhiệm</p>
                                        </div>
                                    </div>
                                    <div class="job-content text-secondary user-content" style="font-size: 0.975rem; line-height: 1.8;"><c:out value="${job.description}"/></div>
                                </section>

                                <section class="mb-5 border-top pt-5">
                                    <div class="d-flex align-items-center gap-3 mb-4">
                                        <div class="rounded-3 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px; background-color: #f3e8ff;">
                                            <i class="bi bi-check2-square fs-5" style="color: #7c3aed;"></i>
                                        </div>
                                        <div>
                                            <h2 class="h5 fw-bold mb-0">Yêu cầu ứng viên</h2>
                                            <p class="text-muted mb-0 text-sm">Kỹ năng và kinh nghiệm cần có</p>
                                        </div>
                                    </div>
                                    <div class="job-content text-secondary user-content" style="font-size: 0.975rem; line-height: 1.8;"><c:out value="${job.requirements}"/></div>
                                </section>

                                <section class="mb-5 border-top pt-5">
                                    <div class="d-flex align-items-center gap-3 mb-4">
                                        <div class="rounded-3 bg-success bg-opacity-10 d-flex align-items-center justify-content-center" style="width: 40px; height: 40px;">
                                            <i class="bi bi-gift fs-5 text-success"></i>
                                        </div>
                                        <div>
                                            <h2 class="h5 fw-bold mb-0">Quyền lợi</h2>
                                            <p class="text-muted mb-0 text-sm">Chế độ đãi ngộ và phúc lợi</p>
                                        </div>
                                    </div>
                                    <div class="job-content text-secondary user-content" style="font-size: 0.975rem; line-height: 1.8;"><c:out value="${job.benefits}"/></div>
                                </section>



                            </div>
                        </div>

                        <div class="col-lg-4 d-flex flex-column gap-4">

                            <div class="card border-0 shadow-sm rounded-4 overflow-hidden">

                                <!-- Header -->
                                <div class="bg-light px-4 py-3 border-bottom">
                                    <h3 class="h6 fw-bold mb-0">
                                        Về công ty
                                    </h3>
                                </div>

                                <div class="p-4">

                                    <!-- Company Info -->
                                    <div class="d-flex align-items-start gap-3 mb-4">

                                        <!-- Logo -->
                                        <div class="rounded-4 bg-white border shadow-sm d-flex align-items-center justify-content-center flex-shrink-0"
                                             style="width: 72px; height: 72px; overflow: hidden;">

                                            <img src="${company.logoUrl}"
                                                 alt="${company.companyName}"
                                                 class="img-fluid object-fit-contain p-2"
                                                 onerror="this.style.display='none';
                                                 this.nextElementSibling.style.display='flex';">

                                            <!-- fallback -->
                                            <div class="d-none w-100 h-100 align-items-center justify-content-center text-primary fw-bold fs-4">
                                                ${fn:substring(company.companyName,0,1)}
                                            </div>

                                        </div>

                                        <!-- Detail -->
                                        <div class="flex-grow-1 min-w-0">

                                            <h4 class="fw-bold text-dark mb-1 text-truncate">
                                                ${company.companyName}
                                            </h4>

                                            <div class="small text-muted d-flex flex-column gap-2">

                                                <div class="d-flex align-items-center gap-2">
                                                    <i class="bi bi-people text-secondary"></i>
                                                    <span>
                                                        Quy mô:
                                                        ${company.companySize}
                                                    </span>
                                                </div>

                                                <div class="d-flex align-items-start gap-2">
                                                    <i class="bi bi-geo-alt text-secondary mt-1"></i>
                                                    <span>
                                                        ${company.address}
                                                    </span>
                                                </div>

                                                <div class="d-flex align-items-center gap-2">
                                                    <i class="bi bi-globe text-secondary"></i>

                                                    <a href="${company.websiteUrl}"
                                                       target="_blank"
                                                       class="text-decoration-none text-primary text-truncate">

                                                        ${company.websiteUrl}

                                                    </a>
                                                </div>

                                            </div>
                                        </div>
                                    </div>

                                    <!-- Button -->
                                    <a href="company-detail?id=${company.companyId}"
                                       target="_blank"
                                       class="btn btn-primary w-100 rounded-3 d-flex align-items-center justify-content-center gap-2">

                                        <i class="bi bi-building"></i>
                                        Xem website công ty

                                    </a>

                                </div>
                            </div>

                            <div class="card border-0 shadow-sm rounded-4 overflow-hidden mb-4">

                                <!-- Header -->
                                <div class="bg-light px-4 py-3 border-bottom">
                                    <h3 class="h6 fw-bold mb-0">
                                        <i class="bi bi-stars text-primary me-2"></i>
                                        Kỹ năng cần có
                                    </h3>
                                </div>

                                <div class="p-4">

                                    <div class="skills-container">

                                        <c:forEach var="s" items="${skillList}">
                                            <div class="skill-item">

                                                <img src="${s.iconUrl}" 
                                                     alt="${s.name}" 
                                                     class="skill-icon"
                                                     onerror="this.style.display='none'"/>

                                                <span class="skill-name">
                                                    ${s.name}
                                                </span>

                                            </div>
                                        </c:forEach>

                                    </div>

                                </div>
                            </div>

                            <c:if test="${not expired}">
                                <div class="card border-0 shadow-sm rounded-4 p-4 bg-gradient-primary text-white text-center">
                                    <h3 class="h5 fw-semibold mb-2">Sẵn sàng ứng tuyển?</h3>
                                    <p class="text-white-50 text-sm mb-4">Còn ${daysLeft} ngày để nộp hồ sơ. Đừng bỏ lỡ cơ hội này!</p>

                                    <button id="btnApplySidebar" 
                                            type="button" 
                                            class="btn ${applied ? 'btn-success text-white' : 'btn-light text-primary'} fw-medium w-100"
                                            onclick="checkLoginAndApply()"
                                            ${applied || expired ? 'disabled' : ''}>
                                        ${applied ? 'Đã ứng tuyển' : 'Ứng tuyển ngay'}
                                    </button>
                                    <c:if test="${applied and not empty appliedCvInfo and not empty submittedCvUrl}">
                                        <div class="applied-cv-note applied-cv-note-light">
                                            Bạn đã gửi CV vào ngày:
                                            <strong><c:out value="${appliedCvDateFormatted}"/></strong>.
                                            <c:choose>
                                                <c:when test="${submittedCvOpenInNewTab}">
                                                    <a href="${fn:escapeXml(submittedCvUrl)}"
                                                       class="submitted-cv-link"
                                                       target="_blank"
                                                       rel="noopener noreferrer">Xem CV đã nộp</a>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${fn:escapeXml(submittedCvUrl)}" class="submitted-cv-link">Xem CV đã nộp</a>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:if>
                                </div>
                            </c:if>

                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <c:if test="${not empty job}">
            <div class="modal fade" id="applyCvModal" tabindex="-1" aria-labelledby="applyCvModalLabel" aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered modal-lg">
                    <div class="modal-content border-0 rounded-4 shadow">
                        <form action="${pageContext.request.contextPath}/job-detail?id=${job.jobId}" method="post" enctype="multipart/form-data">
                            <div class="modal-header border-0 pb-0">
                                <div>
                                    <h5 class="modal-title fw-bold" id="applyCvModalLabel">Chọn CV ứng tuyển</h5>
                                    <p class="text-muted small mb-0">Chọn một CV đã tạo hoặc CV đã upload để gửi cho nhà tuyển dụng.</p>
                                </div>
                                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                            </div>

                            <div class="modal-body">
                                <h6 class="fw-bold mb-3">CV đã tạo</h6>
                                <c:choose>
                                    <c:when test="${not empty systemCvList}">
                                        <div class="d-flex flex-column gap-3 mb-4">
                                            <c:forEach var="cv" items="${systemCvList}" varStatus="loop">
                                                <label class="cv-option d-flex align-items-start gap-3">
                                                    <input class="form-check-input mt-1" type="radio" name="selectedCvId" value="${cv.cvId}|system" ${loop.first ? 'checked' : ''}>
                                                    <input type="hidden" class="cv-apply-type" value="system_cv">
                                                    <span class="flex-grow-1">
                                                        <span class="d-flex align-items-center gap-2 fw-semibold">
                                                            <i class="bi bi-file-earmark-text text-primary"></i>
                                                            ${cv.fullName}
                                                        </span>
                                                        <span class="d-block text-muted small mt-1">${cv.expectedJobTitle}</span>
                                                        <span class="d-block text-muted small">${cv.email} - ${cv.phoneNumber}</span>
                                                    </span>
                                                    <a href="${pageContext.request.contextPath}/detail-cv?id=${cv.cvId}" target="_blank" class="btn btn-sm btn-outline-primary rounded-pill" onclick="event.stopPropagation();">Xem</a>
                                                </label>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="text-muted small border rounded-3 p-3 mb-4">Không có CV đã tạo.</div>
                                    </c:otherwise>
                                </c:choose>

                                <h6 class="fw-bold mb-3">CV đã upload</h6>
                                <c:choose>
                                    <c:when test="${not empty attachedCvList}">
                                        <div class="d-flex flex-column gap-3 mb-4">
                                            <c:forEach var="attachedCv" items="${attachedCvList}" varStatus="loop">
                                                <label class="cv-option d-flex align-items-start gap-3">
                                                    <input class="form-check-input mt-1" type="radio" name="selectedCvId" value="${attachedCv.cvAttachmentsId}|upload" ${empty systemCvList && loop.first ? 'checked' : ''}>
                                                    <input type="hidden" class="cv-apply-type" value="attached_cv">
                                                    <span class="flex-grow-1">
                                                        <c:set var="parts" value="${fn:split(attachedCv.url, '/')}" />
                                                        <span class="d-flex align-items-center gap-2 fw-semibold">
                                                            <i class="bi bi-paperclip text-primary"></i>
                                                            ${parts[fn:length(parts)-1]}
                                                        </span>
                                                    </span>
                                                    <a href="${pageContext.request.contextPath}/${attachedCv.url}" target="_blank" class="btn btn-sm btn-outline-primary rounded-pill" onclick="event.stopPropagation();">Xem </a>
                                                </label>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="text-muted small border rounded-3 p-3 mb-4">Không có CV upload.</div>
                                    </c:otherwise>
                                </c:choose>

                                <h6 class="fw-bold mb-3">Upload CV mới</h6>
                                <label class="cv-option d-flex align-items-start gap-3">
                                    <input id="uploadNewCvRadio" class="form-check-input mt-1" type="radio" name="selectedCvId" value="__upload_new__|uploadNew" ${empty systemCvList and empty attachedCvList ? 'checked' : ''}>
                                    <input type="hidden" class="cv-apply-type" value="attached_cv">
                                    <span class="flex-grow-1">
                                        <span class="d-flex align-items-center gap-2 fw-semibold">
                                            <i class="bi bi-upload text-primary"></i>
                                            Tải lên CV từ máy
                                        </span>
                                        <input id="uploadedCvInput" class="form-control form-control-sm mt-3" type="file" name="uploadedCv" accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document">
                                        <span class="d-block text-muted small mt-2">Hỗ trợ PDF, DOC, DOCX. Tối đa 10MB.</span>
                                    </span>
                                </label>

                                <input type="hidden" name="applyType" id="applyTypeInput" value="${empty systemCvList ? 'attached_cv' : 'system_cv'}">
                            </div>

                            <div class="modal-footer border-0 pt-0">
                                <button type="button" class="btn btn-outline-secondary rounded-pill px-4" data-bs-dismiss="modal">Hủy</button>
                                <button type="submit" class="btn btn-primary rounded-pill px-4">
                                    Gửi ứng tuyển
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </c:if>

        <c:if test="${candidateLoggedIn and not candidateHasAiPreviewAccess and not empty job}">
            <div class="modal fade candidate-ai-upgrade-modal"
                 id="candidateAiPreviewUpgradeModal"
                 tabindex="-1"
                 aria-labelledby="candidateAiPreviewUpgradeModalLabel"
                 aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered">
                    <div class="modal-content candidate-ai-upgrade-content">
                        <div class="candidate-ai-upgrade-inner">
                            <div class="candidate-ai-upgrade-top">
                                <span class="candidate-ai-upgrade-icon" aria-hidden="true">
                                    <i class="bi bi-gem"></i>
                                </span>
                                <button type="button"
                                        class="btn-close candidate-ai-upgrade-close"
                                        data-bs-dismiss="modal"
                                        aria-label="Đóng"></button>
                            </div>
                            <h2 class="candidate-ai-upgrade-title"
                                id="candidateAiPreviewUpgradeModalLabel">
                                Nâng cấp gói
                            </h2>
                            <p class="candidate-ai-upgrade-description">
                                AI Matching Preview yêu cầu Candidate sử dụng một gói nâng cấp còn hiệu lực. Hãy nâng cấp gói để sử dụng tính năng này.
                            </p>
                            <a href="${candidatePackagesUrl}"
                               class="candidate-ai-upgrade-action">
                                <span>Nâng cấp gói</span>
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <c:if test="${candidateHasAiPreviewAccess and not empty job}">
            <div class="modal fade candidate-ai-modal"
                 id="candidateAiPreviewModal"
                 tabindex="-1"
                 aria-labelledby="candidateAiPreviewModalLabel"
                 aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered modal-lg">
                    <div class="modal-content border-0 rounded-4 shadow">
                        <form id="candidateAiPreviewForm"
                              data-endpoint="${pageContext.request.contextPath}/candidate/ai-matching-preview"
                              data-job-id="<c:out value='${job.jobId}' />"
                              data-job-name="<c:out value='${job.title}' />"
                              onsubmit="return handleCandidateAiPreviewSubmit(event)">
                            <div class="modal-header border-0">
                                <div>
                                    <h5 class="modal-title candidate-ai-modal-title" id="candidateAiPreviewModalLabel">
                                        Chọn CV để phân tích AI Matching
                                    </h5>
                                    <p class="candidate-ai-modal-description">
                                        Xem trước mức độ phù hợp của CV với tin tuyển dụng trước khi ứng tuyển.
                                    </p>
                                </div>
                                <button type="button"
                                        class="btn-close"
                                        aria-label="Đóng"
                                        onclick="closeCandidateAiPreviewModal()"></button>
                            </div>

                            <div class="modal-body candidate-ai-cv-list">
                                <div id="candidateAiPreviewFeedback"
                                     class="candidate-ai-preview-feedback d-none"
                                     role="alert"
                                     aria-live="polite"></div>

                                <h6 class="candidate-ai-section-title">CV đã tạo</h6>
                                <c:choose>
                                    <c:when test="${not empty systemCvList}">
                                        <div class="d-flex flex-column gap-3 mb-4">
                                            <c:forEach var="cv" items="${systemCvList}" varStatus="previewLoop">
                                                <label class="cv-option candidate-ai-cv-option d-flex align-items-start gap-3"
                                                       for="candidatePreviewSystemCv-${previewLoop.index}">
                                                    <input id="candidatePreviewSystemCv-${previewLoop.index}"
                                                           class="form-check-input mt-1"
                                                           type="radio"
                                                           name="candidatePreviewCv"
                                                           value="${cv.cvId}"
                                                           data-cv-source-type="system_cv"
                                                           data-cv-id="${cv.cvId}"
                                                           data-cv-name="<c:out value='${cv.fullName}' />">
                                                    <span class="flex-grow-1 min-w-0">
                                                        <span class="d-flex align-items-center gap-2 fw-semibold">
                                                            <i class="bi bi-file-earmark-text text-primary"></i>
                                                            <c:out value="${empty cv.fullName ? 'CV đã tạo' : cv.fullName}" />
                                                        </span>
                                                        <span class="d-block text-muted small mt-1">
                                                            <c:out value="${empty cv.expectedJobTitle ? 'Chưa cập nhật vị trí mong muốn' : cv.expectedJobTitle}" />
                                                        </span>
                                                        <span class="d-block text-muted small">
                                                            <c:out value="${cv.email}" />
                                                            <c:if test="${not empty cv.email and not empty cv.phoneNumber}"> - </c:if>
                                                            <c:out value="${cv.phoneNumber}" />
                                                        </span>
                                                    </span>
                                                    <a href="${pageContext.request.contextPath}/detail-cv?id=${cv.cvId}"
                                                       target="_blank"
                                                       rel="noopener noreferrer"
                                                       class="btn btn-sm btn-outline-primary rounded-pill candidate-ai-view-cv"
                                                       onclick="event.stopPropagation();">Xem</a>
                                                </label>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="candidate-ai-empty-cv">Không có CV đã tạo.</div>
                                    </c:otherwise>
                                </c:choose>

                                <h6 class="candidate-ai-section-title">CV đã upload</h6>
                                <c:choose>
                                    <c:when test="${not empty attachedCvList}">
                                        <div class="d-flex flex-column gap-3">
                                            <c:forEach var="attachedCv" items="${attachedCvList}" varStatus="attachedPreviewLoop">
                                                <label class="cv-option candidate-ai-cv-option d-flex align-items-start gap-3"
                                                       for="candidatePreviewAttachedCv-${attachedPreviewLoop.index}">
                                                    <input id="candidatePreviewAttachedCv-${attachedPreviewLoop.index}"
                                                           class="form-check-input mt-1"
                                                           type="radio"
                                                           name="candidatePreviewCv"
                                                           value="${attachedCv.cvAttachmentsId}"
                                                           data-cv-source-type="existing_uploaded_cv"
                                                           data-cv-id="${attachedCv.cvAttachmentsId}"
                                                           data-cv-name="CV upload">
                                                    <span class="flex-grow-1 min-w-0">
                                                        <span class="d-flex align-items-center gap-2 fw-semibold">
                                                            <i class="bi bi-paperclip text-primary"></i>
                                                            CV upload
                                                        </span>
                                                        <span class="d-block text-muted small mt-1 text-break">
                                                            <c:out value="${attachedCv.url}" />
                                                        </span>
                                                    </span>
                                                    <c:url var="candidateUploadedCvViewUrl"
                                                           value="/candidate/view-uploaded-cv-file">
                                                        <c:param name="attachmentId"
                                                                 value="${attachedCv.cvAttachmentsId}" />
                                                    </c:url>
                                                    <a href="${candidateUploadedCvViewUrl}"
                                                       target="_blank"
                                                       rel="noopener noreferrer"
                                                       class="btn btn-sm btn-outline-primary rounded-pill candidate-ai-view-cv"
                                                       onclick="event.stopPropagation();">Xem</a>
                                                </label>
                                            </c:forEach>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="candidate-ai-empty-cv mb-0">Không có CV upload.</div>
                                    </c:otherwise>
                                </c:choose>

                                <div class="candidate-ai-new-upload-section">
                                    <h6 class="candidate-ai-section-title">Upload CV mới để phân tích</h6>
                                    <div class="cv-option candidate-ai-cv-option candidate-ai-new-upload-option d-flex align-items-start gap-3">
                                        <input id="candidatePreviewNewUploadRadio"
                                               class="form-check-input mt-1"
                                               type="radio"
                                               name="candidatePreviewCv"
                                               value="__upload_new__"
                                               data-cv-source-type="new_uploaded_file"
                                               data-cv-name="CV upload mới">
                                        <span class="candidate-ai-upload-icon" aria-hidden="true">
                                            <i class="bi bi-cloud-arrow-up"></i>
                                        </span>
                                        <div class="candidate-ai-new-upload-content flex-grow-1 min-w-0">
                                            <div class="candidate-ai-new-upload-heading">
                                                <span>
                                                    Tải lên CV từ máy
                                                </span>
                                            </div>
                                            <label for="candidatePreviewNewCvInput"
                                                   class="candidate-ai-custom-file-control">
                                                <span class="candidate-ai-file-picker">
                                                    <i class="bi bi-folder2-open" aria-hidden="true"></i>
                                                    Chọn file CV
                                                </span>
                                                <span id="candidateAiFilePlaceholder"
                                                      class="candidate-ai-file-placeholder">Chưa chọn file</span>
                                            </label>
                                            <input id="candidatePreviewNewCvInput"
                                                   class="candidate-ai-new-upload-input"
                                                   type="file"
                                                   name="candidatePreviewNewCv"
                                                   accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document">
                                            <p class="candidate-ai-upload-hint">Hỗ trợ PDF, DOCX. Tối đa 10MB.</p>
                                            <div id="candidateAiSelectedFileInfo"
                                                 class="candidate-ai-selected-file d-none"
                                                 aria-live="polite">
                                                <i class="bi bi-file-earmark-check" aria-hidden="true"></i>
                                                <span id="candidateAiSelectedFileName"></span>
                                                <span id="candidateAiSelectedFileType"></span>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div class="modal-footer border-0">
                                <button type="button"
                                        class="btn btn-outline-secondary rounded-pill px-4"
                                        onclick="closeCandidateAiPreviewModal()">Hủy</button>
                                <button type="submit"
                                        class="btn btn-primary rounded-pill px-4 candidate-ai-matching-submit">
                                    <i class="bi bi-stars me-1" aria-hidden="true"></i>
                                    AI Matching
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="modal fade candidate-ai-modal"
                 id="candidateAiMatchingResultModal"
                 tabindex="-1"
                 aria-labelledby="candidateAiMatchingResultModalLabel"
                 aria-hidden="true">
                <div class="modal-dialog modal-dialog-centered modal-xl">
                    <div class="modal-content border-0 rounded-4 shadow">
                        <div class="modal-header border-0">
                            <div>
                                <h5 class="modal-title candidate-ai-modal-title" id="candidateAiMatchingResultModalLabel">
                                    Hướng dẫn tối ưu CV theo tin tuyển dụng
                                </h5>
                                <p class="candidate-ai-modal-description">Xem điểm hiện tại và thứ tự nên chỉnh CV để tăng độ phù hợp. Chỉ bổ sung thông tin và bằng chứng đúng với kinh nghiệm thực tế của bạn.</p>
                            </div>
                            <button type="button"
                                    class="btn-close"
                                    aria-label="Đóng"
                                    onclick="closeCandidateMatchingResultModal()"></button>
                        </div>

                        <div class="modal-body candidate-ai-result-body">
                            <div class="candidate-ai-result-summary">
                                <div>
                                    <span>Tên CV</span>
                                    <strong id="candidateAiResultCvName">—</strong>
                                </div>
                                <div>
                                    <span>Tin tuyển dụng</span>
                                    <strong id="candidateAiResultJobName">—</strong>
                                </div>
                                <div class="candidate-ai-result-total">
                                    <span>Điểm phù hợp</span>
                                    <strong id="candidateAiResultTotalScore">—</strong>
                                </div>
                            </div>

                            <div class="candidate-ai-score-grid">
                                <div><span>Kỹ năng kỹ thuật</span><strong id="candidateAiTechnicalScore">—</strong></div>
                                <div><span>Kinh nghiệm</span><strong id="candidateAiExperienceScore">—</strong></div>
                                <div><span>Dự án</span><strong id="candidateAiProjectScore">—</strong></div>
                                <div><span>Học vấn</span><strong id="candidateAiEducationScore">—</strong></div>
                                <div><span>Ngôn ngữ</span><strong id="candidateAiLanguageScore">—</strong></div>
                            </div>

                            <div class="candidate-ai-result-sections">
                                <section class="candidate-ai-optimization-plan" data-candidate-result-row="optimization"><h6>Tư vấn chỉnh CV – làm theo thứ tự ưu tiên</h6><ul id="candidateAiOptimizationSteps" class="candidate-ai-result-list"></ul><p class="candidate-ai-optimization-note">Điểm được tính từ nội dung CV hiện tại và trọng số của tin tuyển dụng. Chỉ bổ sung thông tin có thật; thay đổi cách trình bày không bảo đảm đạt điểm tối đa.</p></section>
                                <section data-candidate-result-row="skills"><h6>Kỹ năng phù hợp</h6><ul id="candidateAiMatchedSkills" class="candidate-ai-result-list"></ul></section>
                                <section data-candidate-result-row="skills"><h6>Kỹ năng liên quan</h6><ul id="candidateAiRelatedSkills" class="candidate-ai-result-list"></ul></section>
                                <section data-candidate-result-row="skills"><h6>Kỹ năng còn thiếu</h6><ul id="candidateAiMissingSkills" class="candidate-ai-result-list"></ul></section>
                                <section class="candidate-ai-result-card-full" data-candidate-result-row="scoring-evidence"><h6>Bằng chứng chấm điểm</h6><ul id="candidateAiScoringEvidence" class="candidate-ai-result-list"></ul></section>
                                <section data-candidate-result-row="evidence"><h6>Điểm mạnh</h6><ul id="candidateAiStrengths" class="candidate-ai-result-list"></ul></section>
                                <section data-candidate-result-row="evidence"><h6>Điểm cần cải thiện</h6><ul id="candidateAiWeaknesses" class="candidate-ai-result-list"></ul></section>
                                <section class="candidate-ai-result-comment" data-candidate-result-row="comment"><h6>Nhận xét</h6><p id="candidateAiComment"></p></section>
                            </div>
                        </div>

                        <div class="modal-footer border-0">
                            <button type="button"
                                    class="btn btn-outline-primary rounded-pill px-4"
                                    onclick="backToCandidateCvSelection()">
                                <i class="bi bi-arrow-left me-1"></i>
                                Quay lại chọn CV
                            </button>
                            <button type="button"
                                    class="btn btn-secondary rounded-pill px-4"
                                    onclick="closeCandidateMatchingResultModal()">Đóng</button>
                        </div>
                    </div>
                </div>
            </div>

            <div id="candidateAiMatchingLoadingOverlay"
                 class="candidate-ai-matching-overlay"
                 aria-hidden="true">
                <div class="candidate-ai-loading-card" role="status" aria-live="polite">
                    <div class="candidate-ai-loading-spinner" aria-hidden="true"></div>
                    <h3>Đang phân tích độ phù hợp của CV...</h3>
                    <p>Vui lòng chờ trong giây lát.</p>
                </div>
            </div>
        </c:if>

        <script>
            function checkLoginAndApply() {

                fetch('${pageContext.request.contextPath}/analytics/job-event', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                    body: 'jobId=${job.jobId}&eventType=apply_click',
                    keepalive: true
                }).catch(function () {
                    // Thống kê không được phép làm gián đoạn luồng ứng tuyển.
                });

                const isLoggedIn = ${sessionScope.user != null};

                if (!isLoggedIn) {
                    window.location.href =
                            '${pageContext.request.contextPath}/login?required=apply';
                    return;
                }

                // login rồi thì mở modal
                const modal = new bootstrap.Modal(
                        document.getElementById('applyCvModal')
                        );
                modal.show();
            }
        </script>

        <script>


            document.querySelectorAll('#applyCvModal input[name="selectedCvId"]').forEach(function (radio) {
                radio.addEventListener('change', function () {
                    const wrapper = radio.closest('.cv-option');
                    const typeInput = wrapper ? wrapper.querySelector('.cv-apply-type') : null;
                    const applyTypeInput = document.getElementById('applyTypeInput');
                    if (typeInput && applyTypeInput) {
                        applyTypeInput.value = typeInput.value;
                    }
                });
            });

            const uploadedCvInput = document.getElementById('uploadedCvInput');
            if (uploadedCvInput) {
                uploadedCvInput.addEventListener('change', function () {
                    const uploadRadio = document.getElementById('uploadNewCvRadio');
                    const applyTypeInput = document.getElementById('applyTypeInput');
                    if (uploadRadio) {
                        uploadRadio.checked = true;
                    }
                    if (applyTypeInput) {
                        applyTypeInput.value = 'attached_cv';
                    }
                });
            }
        </script>

        <script>
            let isCandidatePreviewMatching = false;

            function getCandidateBootstrapModal(modalId) {
                const element = document.getElementById(modalId);
                return element ? bootstrap.Modal.getOrCreateInstance(element) : null;
            }

            function handleCandidateAiPreviewClick() {
                const button = document.getElementById(
                        'candidateAiPreviewButton');
                if (!button) {
                    return;
                }

                if (button.dataset.canUsePreview === 'true') {
                    openCandidateAiPreviewModal();
                    return;
                }

                const upgradeModal = getCandidateBootstrapModal(
                        'candidateAiPreviewUpgradeModal');
                if (upgradeModal) {
                    upgradeModal.show();
                }
            }

            function openCandidateAiPreviewModal() {
                const modal = getCandidateBootstrapModal('candidateAiPreviewModal');
                if (modal) {
                    modal.show();
                }
            }

            function closeCandidateAiPreviewModal() {
                const element = document.getElementById('candidateAiPreviewModal');
                const modal = element ? bootstrap.Modal.getInstance(element) : null;
                if (modal) {
                    modal.hide();
                }
            }

            function getSelectedPreviewCv() {
                return document.querySelector(
                        '#candidateAiPreviewForm input[name="candidatePreviewCv"]:checked');
            }

            function getCandidatePreviewFileExtension(file) {
                if (!file || !file.name || file.name.indexOf('.') < 0) {
                    return '';
                }
                return file.name.substring(file.name.lastIndexOf('.') + 1)
                        .toLowerCase();
            }

            function isCandidatePreviewFileSupported(file) {
                const extension = getCandidatePreviewFileExtension(file);
                return extension === 'pdf' || extension === 'docx';
            }

            function isCandidatePreviewFileWithinSizeLimit(file) {
                return file && file.size <= 10 * 1024 * 1024;
            }

            function getCandidatePreviewSource() {
                const selectedCv = getSelectedPreviewCv();
                if (!selectedCv) {
                    return null;
                }

                const sourceType = selectedCv.dataset.cvSourceType || '';
                if (sourceType === 'system_cv') {
                    return {
                        source: 'system_cv',
                        cvId: selectedCv.dataset.cvId || '',
                        file: null,
                        radio: selectedCv
                    };
                }
                if (sourceType === 'existing_uploaded_cv') {
                    return {
                        source: 'existing_uploaded_cv',
                        cvId: selectedCv.dataset.cvId || '',
                        file: null,
                        radio: selectedCv
                    };
                }
                if (sourceType === 'new_uploaded_file') {
                    const fileInput = document.getElementById(
                            'candidatePreviewNewCvInput');
                    return {
                        source: 'new_uploaded_file',
                        cvId: null,
                        file: fileInput && fileInput.files.length > 0
                                ? fileInput.files[0] : null,
                        radio: selectedCv
                    };
                }
                return null;
            }

            function showCandidateMatchingLoading() {
                const overlay = document.getElementById('candidateAiMatchingLoadingOverlay');
                if (overlay) {
                    overlay.classList.add('show');
                    overlay.setAttribute('aria-hidden', 'false');
                }
            }

            function hideCandidateMatchingLoading() {
                const overlay = document.getElementById('candidateAiMatchingLoadingOverlay');
                if (overlay) {
                    overlay.classList.remove('show');
                    overlay.setAttribute('aria-hidden', 'true');
                }
            }

            function setCandidatePreviewFeedback(message, type) {
                const feedback = document.getElementById('candidateAiPreviewFeedback');
                if (!feedback) {
                    return;
                }
                feedback.textContent = message || '';
                feedback.className = 'candidate-ai-preview-feedback alert '
                        + (type === 'error' ? 'alert-danger' : 'alert-info');
                feedback.classList.toggle('d-none', !message);
            }

            function setCandidateResultText(elementId, value, fallback) {
                const element = document.getElementById(elementId);
                if (element) {
                    element.textContent = value !== null
                            && value !== undefined && value !== '' ? value : fallback;
                }
            }

            function formatCandidateResultScore(value, maximum) {
                const formatScoreNumber = number => {
                    if (number === null || number === undefined
                            || (typeof number === 'string'
                            && number.trim() === '')) {
                        return '—';
                    }
                    const parsed = Number(number);
                    return Number.isFinite(parsed)
                            ? parsed.toFixed(2).replace(/0$/, '') : '—';
                };
                return formatScoreNumber(value) + ' / '
                        + formatScoreNumber(maximum);
            }

            function formatCandidateTotalScore(value) {
                if (value === null || value === undefined
                        || (typeof value === 'string' && value.trim() === '')) {
                    return null;
                }
                const parsed = Number(value);
                return Number.isFinite(parsed)
                        ? parsed.toFixed(1).replace(/\.0$/, '') + ' / 100'
                        : null;
            }

            function setCandidateCriterionScore(elementId, value, weight,
                    active) {
                const element = document.getElementById(elementId);
                if (!element) {
                    return;
                }
                const visible = active !== false && Number(weight) > 0;
                if (element.parentElement) {
                    element.parentElement.hidden = !visible;
                }
                element.textContent = visible
                        ? formatCandidateResultScore(value, weight) : '';
            }

            function getCandidateMatchScoreClass(value) {
                const score = Number(value);
                if (!Number.isFinite(score)) {
                    return null;
                }
                if (score < 50) {
                    return 'match-score-low';
                }
                if (score <= 75) {
                    return 'match-score-medium';
                }
                return 'match-score-high';
            }

            function applyCandidateMatchScoreClass(value) {
                const scoreElement = document.getElementById(
                        'candidateAiResultTotalScore');
                if (!scoreElement) {
                    return;
                }
                scoreElement.classList.remove('match-score-low',
                        'match-score-medium', 'match-score-high');
                const scoreClass = getCandidateMatchScoreClass(value);
                if (scoreClass) {
                    scoreElement.classList.add(scoreClass);
                }
            }

            function isCandidateResultValuePresent(value) {
                if (value === null || value === undefined) {
                    return false;
                }
                if (Array.isArray(value)) {
                    return value.some(isCandidateResultValuePresent);
                }
                const normalized = String(value).trim();
                return normalized !== '' && normalized !== '-'
                        && normalized !== '—' && normalized !== '--'
                        && normalized.toUpperCase() !== 'N/A';
            }

            function getCandidateResultItems(values) {
                const source = Array.isArray(values) ? values : [values];
                return source.filter(isCandidateResultValuePresent)
                        .map(function (value) {
                            return String(value).trim();
                        });
            }

            function setCandidateResultCardVisible(contentElement, visible) {
                const card = contentElement
                        ? contentElement.closest('section') : null;
                if (card) {
                    card.hidden = !visible;
                }
            }

            function updateCandidateResultGridLayout() {
                const container = document.querySelector(
                        '#candidateAiMatchingResultModal .candidate-ai-result-sections');
                if (!container) {
                    return;
                }
                const cards = Array.from(container.querySelectorAll(
                        'section[data-candidate-result-row]'));
                const rowNames = new Set(cards.map(function (card) {
                    return card.dataset.candidateResultRow;
                }));

                rowNames.forEach(function (rowName) {
                    const rowCards = cards.filter(function (card) {
                        return card.dataset.candidateResultRow === rowName;
                    });
                    const visibleCards = rowCards.filter(function (card) {
                        return !card.hidden;
                    });
                    rowCards.forEach(function (card) {
                        card.classList.toggle('candidate-ai-result-card-full',
                                visibleCards.length === 1 && !card.hidden);
                    });
                });

                container.hidden = !cards.some(function (card) {
                    return !card.hidden;
                });
            }

            function renderCandidateResultList(elementId, values) {
                const list = document.getElementById(elementId);
                if (!list) {
                    return false;
                }
                list.textContent = '';
                const items = getCandidateResultItems(values);
                items.forEach(function (value) {
                    const item = document.createElement('li');
                    item.textContent = value;
                    list.appendChild(item);
                });
                setCandidateResultCardVisible(list, items.length > 0);
                return items.length > 0;
            }

            function renderCandidateSkillGroups(elementId, technicalSkills,
                    languageSkills, technicalLabel, languageLabel,
                    emptyMessage) {
                const list = document.getElementById(elementId);
                if (!list) {
                    return false;
                }
                list.textContent = '';

                function appendGroup(label, values) {
                    const items = getCandidateResultItems(values);
                    if (items.length === 0) {
                        return;
                    }
                    const item = document.createElement('li');
                    const heading = document.createElement('strong');
                    heading.textContent = label + ': ';
                    const content = document.createElement('span');
                    content.textContent = items.join(', ');
                    item.appendChild(heading);
                    item.appendChild(content);
                    list.appendChild(item);
                }

                appendGroup(technicalLabel, technicalSkills);
                appendGroup(languageLabel, languageSkills);
                if (list.childElementCount === 0
                        && isCandidateResultValuePresent(emptyMessage)) {
                    const emptyItem = document.createElement('li');
                    emptyItem.textContent = String(emptyMessage).trim();
                    list.appendChild(emptyItem);
                }
                const visible = list.childElementCount > 0;
                setCandidateResultCardVisible(list, visible);
                return visible;
            }

            function renderCandidateResultTextBlock(elementId, value) {
                const element = document.getElementById(elementId);
                if (!element) {
                    return false;
                }
                const visible = isCandidateResultValuePresent(value);
                element.textContent = visible ? String(value).trim() : '';
                setCandidateResultCardVisible(element, visible);
                return visible;
            }

            function openCandidateMatchingResultModal(result) {
                const data = result || {};
                const selectedCv = getSelectedPreviewCv();
                const form = document.getElementById('candidateAiPreviewForm');

                setCandidateResultText('candidateAiResultCvName',
                        data.cvName || (selectedCv ? selectedCv.dataset.cvName : null), '—');
                setCandidateResultText('candidateAiResultJobName',
                        data.jobTitle || (form ? form.dataset.jobName : null), '—');
                setCandidateResultText('candidateAiResultTotalScore',
                        formatCandidateTotalScore(data.totalScore), '—');
                applyCandidateMatchScoreClass(data.totalScore);
                setCandidateCriterionScore('candidateAiTechnicalScore',
                        data.skillScore, data.technicalWeight,
                        data.technicalActive);
                setCandidateCriterionScore('candidateAiExperienceScore',
                        data.experienceScore, data.experienceWeight,
                        data.experienceActive);
                setCandidateCriterionScore('candidateAiProjectScore',
                        data.projectScore, data.projectWeight,
                        data.projectActive);
                setCandidateCriterionScore('candidateAiEducationScore',
                        data.educationScore, data.educationWeight,
                        data.educationActive);
                setCandidateCriterionScore('candidateAiLanguageScore',
                        data.languageScore, data.languageWeight,
                        data.languageActive);

                renderCandidateSkillGroups('candidateAiMatchedSkills',
                        data.matchedTechnicalSkills, data.matchedLanguageSkills,
                        'Kỹ năng kỹ thuật phù hợp', 'Ngôn ngữ phù hợp',
                        'Chưa phát hiện kỹ năng phù hợp.');
                renderCandidateResultList('candidateAiRelatedSkills',
                        data.relatedSkillItems);
                renderCandidateResultList('candidateAiScoringEvidence',
                        data.evidenceItems);
                renderCandidateResultList('candidateAiOptimizationSteps',
                        data.optimizationSteps);
                if (Array.isArray(data.missingSkillItems)) {
                    renderCandidateResultList('candidateAiMissingSkills',
                            data.missingSkillItems);
                } else {
                    renderCandidateSkillGroups('candidateAiMissingSkills',
                            data.missingTechnicalSkills,
                            data.missingLanguageSkills,
                            'Kỹ năng kỹ thuật còn thiếu',
                            'Ngôn ngữ còn thiếu');
                }
                renderCandidateResultList('candidateAiStrengths', data.strengths);
                renderCandidateResultList('candidateAiWeaknesses',
                        data.weaknesses);
                renderCandidateResultTextBlock('candidateAiComment', data.comment);
                updateCandidateResultGridLayout();

                closeCandidateAiPreviewModal();
                window.setTimeout(function () {
                    const modal = getCandidateBootstrapModal(
                            'candidateAiMatchingResultModal');
                    if (modal) {
                        modal.show();
                    }
                }, 180);
            }

            function closeCandidateMatchingResultModal() {
                const element = document.getElementById(
                        'candidateAiMatchingResultModal');
                const modal = element ? bootstrap.Modal.getInstance(element) : null;
                if (modal) {
                    modal.hide();
                }
            }

            function backToCandidateCvSelection() {
                closeCandidateMatchingResultModal();
                window.setTimeout(openCandidateAiPreviewModal, 180);
            }

            async function handleCandidateAiPreviewSubmit(event) {
                event.preventDefault();
                if (isCandidatePreviewMatching) {
                    return false;
                }

                const selectedSource = getCandidatePreviewSource();
                if (!selectedSource) {
                    setCandidatePreviewFeedback(
                            'Vui lòng chọn hoặc upload một CV để phân tích.', 'error');
                    return false;
                }
                if (selectedSource.source === 'new_uploaded_file'
                        && !selectedSource.file) {
                    setCandidatePreviewFeedback(
                            'File CV không được để trống.', 'error');
                    return false;
                }
                if (selectedSource.source === 'new_uploaded_file'
                        && !isCandidatePreviewFileSupported(selectedSource.file)) {
                    setCandidatePreviewFeedback(
                            'Hiện tại hệ thống chỉ hỗ trợ AI Matching cho file PDF và DOCX.',
                            'error');
                    return false;
                }
                if (selectedSource.source === 'new_uploaded_file'
                        && !isCandidatePreviewFileWithinSizeLimit(selectedSource.file)) {
                    setCandidatePreviewFeedback(
                            'Dung lượng file CV không được vượt quá 10MB.', 'error');
                    return false;
                }

                const form = document.getElementById('candidateAiPreviewForm');
                if (!form) {
                    return false;
                }

                isCandidatePreviewMatching = true;
                setCandidatePreviewFeedback('', 'info');
                showCandidateMatchingLoading();

                const requestController = new AbortController();
                const requestTimeout = window.setTimeout(function () {
                    requestController.abort();
                }, 125000);

                try {
                    let requestBody;
                    let requestHeaders = {};
                    if (selectedSource.source === 'new_uploaded_file') {
                        requestBody = new FormData();
                        requestBody.set('jobId', form.dataset.jobId || '');
                        requestBody.set('cvSourceType', selectedSource.source);
                        requestBody.set('previewCvFile', selectedSource.file,
                                selectedSource.file.name);
                    } else {
                        requestBody = new URLSearchParams();
                        requestBody.set('jobId', form.dataset.jobId || '');
                        requestBody.set('cvSourceType', selectedSource.source);
                        if (selectedSource.source === 'system_cv') {
                            requestBody.set('cvId', selectedSource.cvId || '');
                        } else {
                            requestBody.set('uploadedCvId', selectedSource.cvId || '');
                        }
                        requestHeaders['Content-Type']
                                = 'application/x-www-form-urlencoded;charset=UTF-8';
                        requestBody = requestBody.toString();
                    }

                    const response = await fetch(form.dataset.endpoint, {
                        method: 'POST',
                        headers: requestHeaders,
                        body: requestBody,
                        signal: requestController.signal
                    });
                    const payload = await response.json();
                    if (!response.ok) {
                        throw new Error(payload.message || 'Không thể phân tích CV lúc này.');
                    }
                    if (!payload.success) {
                        throw new Error(payload.message || 'Không thể phân tích CV lúc này.');
                    }
                    openCandidateMatchingResultModal(payload);
                } catch (error) {
                    const errorMessage = error && error.name === 'AbortError'
                            ? 'Phân tích CV mất quá nhiều thời gian. Vui lòng thử lại sau.'
                            : error && error.message
                            ? error.message
                            : 'Không thể phân tích CV lúc này.';
                    setCandidatePreviewFeedback(errorMessage, 'error');
                } finally {
                    window.clearTimeout(requestTimeout);
                    isCandidatePreviewMatching = false;
                    hideCandidateMatchingLoading();
                }
                return false;
            }

            document.querySelectorAll(
                    '#candidateAiPreviewForm input[name="candidatePreviewCv"]')
                    .forEach(function (radio) {
                        radio.addEventListener('change', function () {
                            document.querySelectorAll('.candidate-ai-cv-option')
                                    .forEach(function (option) {
                                        option.classList.remove('is-selected');
                                    });
                            const option = radio.closest('.candidate-ai-cv-option');
                            if (option) {
                                option.classList.add('is-selected');
                            }
                            if (radio.dataset.cvSourceType
                                    !== 'new_uploaded_file') {
                                resetCandidatePreviewNewUploadFile();
                            }
                            setCandidatePreviewFeedback('', 'info');
                        });
                    });

            function resetCandidatePreviewNewUploadFile() {
                const fileInput = document.getElementById(
                        'candidatePreviewNewCvInput');
                const fileInfo = document.getElementById(
                        'candidateAiSelectedFileInfo');
                const fileName = document.getElementById(
                        'candidateAiSelectedFileName');
                const fileType = document.getElementById(
                        'candidateAiSelectedFileType');
                const filePlaceholder = document.getElementById(
                        'candidateAiFilePlaceholder');
                const uploadRadio = document.getElementById(
                        'candidatePreviewNewUploadRadio');
                if (fileInput) {
                    fileInput.value = '';
                }
                if (fileInfo) {
                    fileInfo.classList.add('d-none');
                }
                if (fileName) {
                    fileName.textContent = '';
                }
                if (fileType) {
                    fileType.textContent = '';
                }
                if (filePlaceholder) {
                    filePlaceholder.textContent = 'Chưa chọn file';
                }
                if (uploadRadio) {
                    uploadRadio.dataset.cvName = 'CV upload mới';
                }
            }

            function selectCandidatePreviewNewUploadSource() {
                const uploadRadio = document.getElementById(
                        'candidatePreviewNewUploadRadio');
                if (uploadRadio && !uploadRadio.checked) {
                    uploadRadio.checked = true;
                    uploadRadio.dispatchEvent(new Event('change', {
                        bubbles: true
                    }));
                }
            }

            const candidatePreviewNewUploadOption = document.querySelector(
                    '.candidate-ai-new-upload-option');
            if (candidatePreviewNewUploadOption) {
                candidatePreviewNewUploadOption.addEventListener('click', function () {
                    selectCandidatePreviewNewUploadSource();
                });
            }

            const candidatePreviewFileInput = document.getElementById(
                    'candidatePreviewNewCvInput');
            if (candidatePreviewFileInput) {
                candidatePreviewFileInput.addEventListener('change', function () {
                    const file = candidatePreviewFileInput.files.length > 0
                            ? candidatePreviewFileInput.files[0] : null;
                    const uploadRadio = document.getElementById(
                            'candidatePreviewNewUploadRadio');
                    const fileInfo = document.getElementById(
                            'candidateAiSelectedFileInfo');
                    const fileName = document.getElementById(
                            'candidateAiSelectedFileName');
                    const fileType = document.getElementById(
                            'candidateAiSelectedFileType');
                    const filePlaceholder = document.getElementById(
                            'candidateAiFilePlaceholder');

                    if (!file) {
                        return;
                    }
                    document.querySelectorAll(
                            '#candidateAiPreviewForm input[name="candidatePreviewCv"]')
                            .forEach(function (radio) {
                                radio.checked = false;
                            });
                    document.querySelectorAll('.candidate-ai-cv-option')
                            .forEach(function (option) {
                                option.classList.remove('is-selected');
                            });
                    if (!isCandidatePreviewFileSupported(file)) {
                        candidatePreviewFileInput.value = '';
                        if (uploadRadio) {
                            uploadRadio.checked = false;
                            uploadRadio.closest('.candidate-ai-cv-option')
                                    .classList.remove('is-selected');
                        }
                        if (fileInfo) {
                            fileInfo.classList.add('d-none');
                        }
                        if (filePlaceholder) {
                            filePlaceholder.textContent = 'Chưa chọn file';
                        }
                        setCandidatePreviewFeedback(
                                'Hiện tại hệ thống chỉ hỗ trợ AI Matching cho file PDF và DOCX.',
                                'error');
                        return;
                    }
                    if (!isCandidatePreviewFileWithinSizeLimit(file)) {
                        candidatePreviewFileInput.value = '';
                        if (uploadRadio) {
                            uploadRadio.checked = false;
                            uploadRadio.closest('.candidate-ai-cv-option')
                                    .classList.remove('is-selected');
                        }
                        if (fileInfo) {
                            fileInfo.classList.add('d-none');
                        }
                        if (filePlaceholder) {
                            filePlaceholder.textContent = 'Chưa chọn file';
                        }
                        setCandidatePreviewFeedback(
                                'Dung lượng file CV không được vượt quá 10MB.',
                                'error');
                        return;
                    }

                    if (uploadRadio) {
                        uploadRadio.dataset.cvName = file.name;
                    }
                    selectCandidatePreviewNewUploadSource();
                    if (fileName) {
                        fileName.textContent = file.name;
                    }
                    if (fileType) {
                        fileType.textContent = getCandidatePreviewFileExtension(file)
                                .toUpperCase();
                    }
                    if (fileInfo) {
                        fileInfo.classList.remove('d-none');
                    }
                    if (filePlaceholder) {
                        filePlaceholder.textContent = file.name;
                    }
                });
            }
        </script>
        <jsp:include page="/view/public/notify.jsp"/>

    </body>
</html>
