<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Tìm CV</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/user-content.css" rel="stylesheet">

        <style>
            body {
                background: #f8fafc;
                color: #0f172a;
                overflow-x: hidden;
            }

            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            .sidebar {
                width: 280px;
                display: flex;
                flex-direction: column;
                height: 100vh;
                position: sticky;
                top: 0;
                transition: .25s ease;
                z-index: 1000;
            }

            .sidebar.collapsed {
                width: 90px;
            }

            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            .page-title {
                font-size: 28px;
                font-weight: 800;
                letter-spacing: 0;
                margin-bottom: 6px;
            }

            .filter-card,
            .cv-card {
                border: 1px solid #e2e8f0;
                border-radius: 16px;
                box-shadow: 0 10px 28px rgba(15, 23, 42, 0.04);
            }

            .filter-card .form-control,
            .filter-card .form-select {
                border-color: #e2e8f0;
                border-radius: 12px;
                min-height: 46px;
            }

            .filter-card .form-control:focus,
            .filter-card .form-select:focus {
                border-color: #2563eb;
                box-shadow: 0 0 0 0.2rem rgba(37, 99, 235, 0.12);
            }

            .cv-grid {
                display: grid;
                gap: 18px;
                grid-template-columns: repeat(3, minmax(0, 1fr));
            }

            .cv-card {
                background: #ffffff;
                display: flex;
                flex-direction: column;
                min-height: 100%;
                overflow: hidden;
                transition: transform .18s ease, box-shadow .18s ease, border-color .18s ease;
            }

            .cv-card:hover {
                border-color: #bfdbfe;
                box-shadow: 0 18px 42px rgba(37, 99, 235, 0.10);
                transform: translateY(-2px);
            }

            .cv-card-body {
                padding: 20px;
            }

            .candidate-avatar {
                width: 64px;
                height: 64px;
                border: 4px solid #ffffff;
                border-radius: 50%;
                box-shadow: 0 8px 20px rgba(15, 23, 42, 0.12);
                object-fit: cover;
            }

            .candidate-avatar-fallback {
                align-items: center;
                background: #eff6ff;
                color: #2563eb;
                display: inline-flex;
                font-size: 24px;
                font-weight: 800;
                justify-content: center;
            }

            .cv-name {
                color: #0f172a;
                font-size: 18px;
                font-weight: 800;
                line-height: 1.25;
                margin-bottom: 4px;
                overflow-wrap: anywhere;
            }

            .cv-title {
                color: #2563eb;
                font-size: 14px;
                font-weight: 700;
                margin-bottom: 0;
                overflow-wrap: anywhere;
            }

            .info-row {
                align-items: flex-start;
                color: #475569;
                display: flex;
                gap: 10px;
                font-size: 14px;
                line-height: 1.45;
                margin-bottom: 10px;
            }

            .info-row i {
                color: #2563eb;
                margin-top: 2px;
                width: 18px;
            }

            .skill-list {
                display: flex;
                flex-wrap: wrap;
                gap: 8px;
                min-height: 34px;
            }

            .skill-pill {
                background: #f1f5f9;
                border: 1px solid #e2e8f0;
                border-radius: 999px;
                color: #334155;
                font-size: 12px;
                font-weight: 700;
                padding: 6px 10px;
            }

            .cv-card-footer {
                align-items: center;
                border-top: 1px solid #eef2f7;
                display: flex;
                flex-wrap: wrap;
                gap: 10px;
                justify-content: space-between;
                margin-top: auto;
                padding: 14px 20px;
            }

            .cv-card-actions {
                display: flex;
                flex-wrap: wrap;
                gap: 8px;
                justify-content: flex-end;
                margin-left: auto;
            }

            .invite-candidate-summary {
                background: #f8fafc;
                border: 1px solid #e2e8f0;
                border-radius: 12px;
                padding: 14px;
            }

            .invite-candidate-summary .summary-label {
                color: #64748b;
                font-size: 12px;
                font-weight: 700;
                margin-bottom: 2px;
                text-transform: uppercase;
            }

            .public-badge {
                background: #dcfce7;
                border: 1px solid #bbf7d0;
                border-radius: 999px;
                color: #15803d;
                font-size: 12px;
                font-weight: 800;
                padding: 6px 10px;
            }

            .empty-state {
                background: #ffffff;
                border: 1px dashed #cbd5e1;
                border-radius: 18px;
                padding: 56px 24px;
                text-align: center;
            }

            .empty-state i {
                color: #94a3b8;
                font-size: 58px;
            }

            .pagination .page-link {
                border-color: #e2e8f0;
                color: #2563eb;
                font-weight: 700;
            }

            .pagination .page-item.active .page-link {
                background: #2563eb;
                border-color: #2563eb;
            }

            @media (max-width: 1200px) {
                .cv-grid {
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                }
            }

            @media (max-width: 768px) {
                .page-content {
                    padding: 18px;
                }

                .cv-grid {
                    grid-template-columns: 1fr;
                }

                .cv-card-footer {
                    align-items: flex-start;
                    flex-direction: column;
                }

                .cv-card-actions {
                    justify-content: stretch;
                    margin-left: 0;
                    width: 100%;
                }

                .cv-card-actions .btn {
                    flex: 1 1 auto;
                }
            }
        </style>
    </head>

    <body>
        <div class="admin-wrapper">
            <%@ include file="./../sidebar.jsp" %>

            <div class="main-content">
                <main class="page-content">
                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
                        <div>
                            <h1 class="page-title">Tìm CV</h1>
                            <p class="text-secondary mb-0">
                                Xem các CV đang công khai và lọc theo danh mục nghề nghiệp.
                            </p>
                        </div>
                        <div class="public-badge">
                            <i class="bi bi-eye me-1"></i>
                            ${totalCv} CV công khai
                        </div>
                    </div>

                    <div class="card filter-card mb-4">
                        <div class="card-body">
                            <form action="${pageContext.request.contextPath}/recruiter/find-cv" method="get">
                                <div class="row g-3 align-items-center">
                                    <div class="col-lg">
                                        <div class="input-group">
                                            <span class="input-group-text bg-white border-end-0">
                                                <i class="fa-solid fa-magnifying-glass text-secondary"></i>
                                            </span>
                                            <input type="text"
                                                   class="form-control border-start-0"
                                                   name="keyword"
                                                   placeholder="Tìm theo vị trí ứng tuyển"
                                                   value="${fn:escapeXml(keyword)}">
                                        </div>
                                    </div>
                                    <div class="col-lg-4">
                                        <select class="form-select" name="category">
                                            <option value="" ${empty category ? 'selected' : ''}>Tất cả danh mục</option>
                                            <c:forEach items="${categorys}" var="cat">
                                                <option value="${cat.jobCategoryId}" ${category == cat.jobCategoryId ? 'selected' : ''}>
                                                    ${cat.name}
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-lg-auto">
                                        <button type="submit" class="btn btn-primary rounded-3 px-4">
                                            <i class="bi bi-search me-1"></i> Tìm kiếm
                                        </button>
                                    </div>
                                    <c:if test="${not empty keyword || not empty category}">
                                        <div class="col-lg-auto">
                                            <a href="${pageContext.request.contextPath}/recruiter/find-cv"
                                               class="btn btn-outline-secondary rounded-3 px-4">
                                                Xóa lọc
                                            </a>
                                        </div>
                                    </c:if>
                                </div>
                            </form>
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${empty cvs}">
                            <div class="empty-state">
                                <i class="bi bi-file-earmark-person"></i>
                                <h4 class="fw-bold mt-3 mb-2">Không tìm thấy CV phù hợp</h4>
                                <p class="text-secondary mb-0">
                                    Thử đổi từ khóa tìm kiếm hoặc chọn danh mục khác.
                                </p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="cv-grid">
                                <c:forEach items="${cvs}" var="cv">
                                    <div class="cv-card">
                                        <div class="cv-card-body">
                                            <div class="d-flex gap-3 align-items-center mb-3">
                                                <!-- Avatar -->
                                                <img src="${empty cv.avatarUrl
                                                    ? 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png'
                                                    : pageContext.request.contextPath.concat('/').concat(cv.avatarUrl)}" class="rounded-circle border" style="width:90px;
                                                height:90px;
                                                object-fit:cover;">

                                                <div class="min-w-0">
                                                    <div class="cv-name user-content"><c:out value="${cv.fullName}"/></div>
                                                    <p class="cv-title user-content"><c:out value="${cv.expectedJobTitle}"/></p>
                                                </div>
                                            </div>

                                            <div class="info-row">
                                                <i class="bi bi-envelope"></i>
                                                <span><c:out value="${candidateEmailMap[cv.cvId]}"/></span>
                                            </div>
                                            <div class="info-row">
                                                <i class="bi bi-telephone"></i>
                                                <span>${cv.phoneNumber}</span>
                                            </div>
                                            <div class="info-row">
                                                <i class="bi bi-geo-alt"></i>
                                                <span>
                                                    <c:choose>
                                                        <c:when test="${not empty cv.address}"><span class="user-content-inline"><c:out value="${cv.address}"/></span></c:when>
                                                        <c:otherwise>Chưa cập nhật địa chỉ</c:otherwise>
                                                    </c:choose>
                                                </span>
                                            </div>

                                            <div class="mt-3">
                                                <div class="text-secondary small fw-semibold mb-2">Kỹ năng</div>
                                                <div class="skill-list">
                                                    <c:choose>
                                                        <c:when test="${not empty skillMap[cv.cvId]}">
                                                            <c:forEach items="${skillMap[cv.cvId]}" var="skill" varStatus="st">
                                                                <c:if test="${st.index < 5}">
                                                                    <span class="skill-pill">${skill.name}</span>
                                                                </c:if>
                                                            </c:forEach>
                                                            <c:if test="${fn:length(skillMap[cv.cvId]) > 5}">
                                                                <span class="skill-pill">+${fn:length(skillMap[cv.cvId]) - 5}</span>
                                                            </c:if>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="text-secondary small">Chưa có kỹ năng</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </div>
                                        </div>

                                        <div class="cv-card-footer">
                                            <small class="text-secondary">
                                                <i class="bi bi-clock-history me-1"></i>
                                                <c:choose>
                                                    <c:when test="${not empty cv.updatedAt}">
                                                        ${cv.updatedAt.format(formatter)}
                                                    </c:when>
                                                    <c:otherwise>Chưa cập nhật</c:otherwise>
                                                </c:choose>
                                            </small>

                                            <div class="cv-card-actions">
                                                <c:if test="${locked == true}">
                                                    <button type="button"
                                                            class="btn btn-sm btn-secondary rounded-pill px-3"
                                                            disabled>
                                                        <i class="bi bi-lock-fill me-1"></i> Bị khóa
                                                    </button>
                                                </c:if>

                                                <button type="button"
                                                        class="btn btn-sm btn-primary rounded-pill px-3 invite-candidate-btn"
                                                        data-bs-toggle="modal"
                                                        data-bs-target="#inviteCandidateModal"
                                                        data-candidate-id="${fn:escapeXml(cv.candidateId)}"
                                                        data-cv-id="${fn:escapeXml(cv.cvId)}"
                                                        data-candidate-name="${fn:escapeXml(cv.fullName)}"
                                                        data-candidate-title="${fn:escapeXml(cv.expectedJobTitle)}"
                                                        data-candidate-email="${fn:escapeXml(candidateEmailMap[cv.cvId])}">
                                                    <i class="bi bi-send me-1"></i> Mời ứng viên
                                                </button>

                                                <a href="${pageContext.request.contextPath}/find-cv-detail?id=${cv.cvId}"
                                                   class="btn btn-sm btn-outline-primary rounded-pill px-3">
                                                    <i class="bi bi-eye me-1"></i> Xem CV
                                                </a>
                                            </div>

                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <c:if test="${totalPages > 1}">
                        <nav aria-label="CV pagination" class="d-flex justify-content-center mt-4">
                            <ul class="pagination mb-0">
                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/recruiter/find-cv?page=${currentPage - 1}&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">
                                        &laquo;
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${currentPage == i ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/recruiter/find-cv?page=${i}&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">
                                            ${i}
                                        </a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/recruiter/find-cv?page=${currentPage + 1}&keyword=${fn:escapeXml(keyword)}&category=${fn:escapeXml(category)}">
                                        &raquo;
                                    </a>
                                </li>
                            </ul>
                        </nav>
                    </c:if>
                </main>
            </div>
        </div>

        <div class="modal fade" id="inviteCandidateModal" tabindex="-1"
             aria-labelledby="inviteCandidateModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content border-0 shadow">
                    <form id="inviteCandidateForm"
                          action="${pageContext.request.contextPath}/recruiter/invite-candidate"
                          method="post">
                        <div class="modal-header">
                            <div>
                                <h5 class="modal-title fw-bold"
                                    id="inviteCandidateModalLabel">
                                    Mời ứng viên
                                </h5>
                                <div class="text-secondary small">
                                    Gửi lời mời ứng tuyển qua email hệ thống
                                </div>
                            </div>
                            <button type="button" class="btn-close"
                                    data-bs-dismiss="modal"
                                    aria-label="Đóng"></button>
                        </div>
                        <div class="modal-body">
                            <input type="hidden" name="candidateId"
                                   id="inviteCandidateId">
                            <input type="hidden" name="cvId" id="inviteCvId">

                            <div class="invite-candidate-summary mb-3">
                                <div class="row g-3">
                                    <div class="col-md-4">
                                        <div class="summary-label">Ứng viên</div>
                                        <div class="fw-semibold user-content"
                                             id="inviteCandidateName"></div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="summary-label">
                                            Vị trí mong muốn
                                        </div>
                                        <div class="user-content"
                                             id="inviteCandidateTitle"></div>
                                    </div>
                                    <div class="col-md-4">
                                        <div class="summary-label">Email</div>
                                        <div class="text-break"
                                             id="inviteCandidateEmail"></div>
                                    </div>
                                </div>
                            </div>

                            <c:if test="${not inviteEnabled}">
                                <div class="alert alert-warning" role="alert">
                                    <i class="bi bi-exclamation-triangle me-1"></i>
                                    <c:out value="${inviteDisabledMessage}"/>
                                    <c:if test="${not empty inviteJobs || inviteDisabledMessage == 'Bạn chưa có công việc đang tuyển để gửi lời mời.'}">
                                        <a class="alert-link ms-1"
                                           href="${pageContext.request.contextPath}/recruiter/job-list">
                                            Quản lý tin tuyển dụng
                                        </a>
                                    </c:if>
                                </div>
                            </c:if>

                            <div class="mb-3">
                                <label for="inviteJobId"
                                       class="form-label fw-semibold">
                                    Công việc <span class="text-danger">*</span>
                                </label>
                                <select class="form-select" id="inviteJobId"
                                        name="jobId" required
                                        <c:if test="${empty inviteJobs}">disabled</c:if>>
                                    <option value="">Chọn công việc</option>
                                    <c:forEach items="${inviteJobs}" var="job">
                                        <option value="${fn:escapeXml(job.jobId)}">
                                            <c:out value="${job.title}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                                <div class="invalid-feedback">
                                    Vui lòng chọn công việc cần mời.
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="inviteSubject"
                                       class="form-label fw-semibold">
                                    Tiêu đề email
                                    <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control"
                                       id="inviteSubject" name="subject"
                                       minlength="5" maxlength="200" required>
                                <div class="form-text">
                                    Từ 5 đến 200 ký tự.
                                </div>
                                <div class="invalid-feedback">
                                    Tiêu đề email phải từ 5 đến 200 ký tự.
                                </div>
                            </div>

                            <div>
                                <label for="inviteMessage"
                                       class="form-label fw-semibold">
                                    Nội dung lời mời
                                    <span class="text-danger">*</span>
                                </label>
                                <textarea class="form-control"
                                          id="inviteMessage" name="message"
                                          rows="7" minlength="10"
                                          maxlength="2000" required></textarea>
                                <div class="form-text">
                                    Từ 10 đến 2000 ký tự. Nội dung sẽ được
                                    xử lý an toàn trước khi đưa vào email.
                                </div>
                                <div class="invalid-feedback">
                                    Nội dung lời mời phải từ 10 đến 2000 ký tự.
                                </div>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button"
                                    class="btn btn-outline-secondary"
                                    data-bs-dismiss="modal">
                                Hủy
                            </button>
                            <button type="submit" class="btn btn-primary"
                                    id="sendInvitationButton"
                                    <c:if test="${not inviteEnabled}">disabled</c:if>>
                                <span class="invite-submit-label">
                                    <i class="bi bi-send me-1"></i>
                                    Gửi lời mời
                                </span>
                                <span class="invite-submit-loading d-none">
                                    <span class="spinner-border spinner-border-sm me-1"
                                          aria-hidden="true"></span>
                                    Đang gửi...
                                </span>
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <div class="d-none" aria-hidden="true">
            <input type="hidden" id="inviteCompanyName"
                   value="<c:out value='${inviteCompanyName}'/>">
            <input type="hidden" id="inviteFlashCandidateId"
                   value="<c:out value='${inviteFormCandidateId}'/>">
            <input type="hidden" id="inviteFlashCvId"
                   value="<c:out value='${inviteFormCvId}'/>">
            <input type="hidden" id="inviteFlashJobId"
                   value="<c:out value='${inviteFormJobId}'/>">
            <input type="hidden" id="inviteFlashSubject"
                   value="<c:out value='${inviteFormSubject}'/>">
            <textarea id="inviteFlashMessage"><c:out value="${inviteFormMessage}"/></textarea>
        </div>

        <%@ include file="./../../public/notify.jsp" %>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            document.addEventListener("DOMContentLoaded", function () {
                const modalElement = document.getElementById("inviteCandidateModal");
                const form = document.getElementById("inviteCandidateForm");
                const candidateIdInput = document.getElementById("inviteCandidateId");
                const cvIdInput = document.getElementById("inviteCvId");
                const candidateName = document.getElementById("inviteCandidateName");
                const candidateTitle = document.getElementById("inviteCandidateTitle");
                const candidateEmail = document.getElementById("inviteCandidateEmail");
                const jobSelect = document.getElementById("inviteJobId");
                const subjectInput = document.getElementById("inviteSubject");
                const messageInput = document.getElementById("inviteMessage");
                const sendButton = document.getElementById("sendInvitationButton");
                const companyName = document.getElementById("inviteCompanyName").value.trim();
                let submitting = false;

                function selectedJobTitle() {
                    if (!jobSelect || jobSelect.selectedIndex < 0) {
                        return "";
                    }
                    return jobSelect.options[jobSelect.selectedIndex].text.trim();
                }

                function defaultSubject() {
                    const jobTitle = selectedJobTitle();
                    if (jobTitle && jobSelect.value) {
                        return "[CV Project] Lời mời ứng tuyển vị trí "
                                + jobTitle + (companyName ? " tại " + companyName : "");
                    }
                    return "[CV Project] Lời mời ứng tuyển"
                            + (companyName ? " tại " + companyName : "");
                }

                function fillCandidate(button, keepFormValues) {
                    candidateIdInput.value = button.dataset.candidateId || "";
                    cvIdInput.value = button.dataset.cvId || "";
                    candidateName.textContent = button.dataset.candidateName || "Ứng viên";
                    candidateTitle.textContent = button.dataset.candidateTitle || "Chưa cập nhật";
                    candidateEmail.textContent = button.dataset.candidateEmail || "Chưa cập nhật";
                    form.classList.remove("was-validated");

                    if (!keepFormValues) {
                        if (jobSelect && !jobSelect.disabled) {
                            jobSelect.value = "";
                        }
                        subjectInput.value = defaultSubject();
                        messageInput.value = "Xin chào "
                                + (button.dataset.candidateName || "bạn")
                                + ",\n\nChúng tôi đã xem CV công khai của bạn "
                                + "và muốn mời bạn ứng tuyển vào vị trí đang tuyển dụng.\n\n"
                                + "Rất mong nhận được phản hồi từ bạn.";
                    }
                }

                document.querySelectorAll(".invite-candidate-btn")
                        .forEach(function (button) {
                            button.addEventListener("click", function () {
                                fillCandidate(button, false);
                            });
                        });

                if (jobSelect) {
                    jobSelect.addEventListener("change", function () {
                        if (!subjectInput.dataset.edited
                                || subjectInput.value.startsWith("[CV Project]")) {
                            subjectInput.value = defaultSubject();
                        }
                    });
                }

                subjectInput.addEventListener("input", function () {
                    subjectInput.dataset.edited = "true";
                });

                form.addEventListener("submit", function (event) {
                    if (submitting || !form.checkValidity()) {
                        event.preventDefault();
                        event.stopPropagation();
                        form.classList.add("was-validated");
                        return;
                    }

                    submitting = true;
                    sendButton.disabled = true;
                    sendButton.querySelector(".invite-submit-label")
                            .classList.add("d-none");
                    sendButton.querySelector(".invite-submit-loading")
                            .classList.remove("d-none");
                });

                const flashCandidateId = document
                        .getElementById("inviteFlashCandidateId").value;
                const flashCvId = document
                        .getElementById("inviteFlashCvId").value;
                if (flashCandidateId && flashCvId) {
                    const matchingButton = Array.from(document
                            .querySelectorAll(".invite-candidate-btn"))
                            .find(function (button) {
                                return button.dataset.candidateId === flashCandidateId
                                        && button.dataset.cvId === flashCvId;
                            });
                    if (matchingButton) {
                        fillCandidate(matchingButton, true);
                        if (jobSelect && !jobSelect.disabled) {
                            jobSelect.value = document
                                    .getElementById("inviteFlashJobId").value;
                        }
                        subjectInput.value = document
                                .getElementById("inviteFlashSubject").value;
                        messageInput.value = document
                                .getElementById("inviteFlashMessage").value;
                        bootstrap.Modal.getOrCreateInstance(modalElement).show();
                    }
                }
            });
        </script>
    </body>
</html>
