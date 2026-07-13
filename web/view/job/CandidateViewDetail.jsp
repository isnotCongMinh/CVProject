<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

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
                                                        <span class="d-flex align-items-center gap-2 fw-semibold">
                                                            <i class="bi bi-paperclip text-primary"></i>
                                                            CV upload
                                                        </span>
                                                        <span class="d-block text-muted small mt-1 text-break">${attachedCv.url}</span>
                                                    </span>
                                                    <c:choose>
                                                        <c:when test="${fn:startsWith(attachedCv.url, 'http')}">
                                                            <a href="${attachedCv.url}" target="_blank" class="btn btn-sm btn-outline-primary rounded-pill" onclick="event.stopPropagation();">Xem</a>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a href="${pageContext.request.contextPath}${attachedCv.url}" target="_blank" class="btn btn-sm btn-outline-primary rounded-pill" onclick="event.stopPropagation();">Xem</a>
                                                        </c:otherwise>
                                                    </c:choose>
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

        <script>
            function checkLoginAndApply() {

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
        <jsp:include page="/view/public/notify.jsp"/>

    </body>
</html>
