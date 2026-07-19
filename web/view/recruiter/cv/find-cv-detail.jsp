<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Chi tiết CV - ${cv.fullName}</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/user-content.css">
        <style>
            body {
                background: #f8fafc;
                color: #1e293b;
            }

            .cv-detail-page {
                padding: 32px;
            }

            .cv-card {
                border: none;
                border-radius: 1rem;
                box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
            }

            .section-title {
                font-size: 1.25rem;
                font-weight: 700;
                color: #111827;
                border-bottom: 2px solid #2563eb;
                padding-bottom: 0.5rem;
                margin-bottom: 1.5rem;
                display: flex;
                align-items: center;
                gap: 10px;
            }

            .timeline-item {
                position: relative;
                padding-left: 1.5rem;
                border-left: 2px solid #e2e8f0;
                margin-bottom: 1.5rem;
            }

            .timeline-item::before {
                content: "";
                position: absolute;
                left: -9px;
                top: 5px;
                width: 16px;
                height: 16px;
                border-radius: 50%;
                background: #2563eb;
                border: 3px solid #fff;
            }

            .text-blue {
                color: #2563eb;
            }

            .info-label {
                font-weight: 600;
                color: #64748b;
                width: 30px;
                display: inline-block;
            }

            .avatar-lg {
                width: 150px;
                height: 150px;
                object-fit: cover;
                border: 5px solid #fff;
            }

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
        </style>
    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./../sidebar.jsp" %>

            <main class="main-content">
                <div class="cv-detail-page">
                    <c:choose>
                        <c:when test="${empty cv}">
                            <div class="text-center bg-white border rounded-4 shadow-sm p-5">
                                <i class="bi bi-file-earmark-x text-secondary" style="font-size:72px;"></i>
                                <h4 class="fw-bold mt-3 mb-2">Khong tim thay CV</h4>
                                <p class="text-secondary mb-4">CV khong ton tai, thieu ma CV hoac ban khong co quyen xem CV nay.</p>
                                <a href="${pageContext.request.contextPath}/recruiter/find-cv" class="btn btn-primary rounded-pill px-4">
                                    <i class="bi bi-arrow-left me-1"></i> Quay lai danh sach CV
                                </a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="d-flex justify-content-between align-items-center mb-4">
                                <a href="${pageContext.request.contextPath}/recruiter/find-cv" class="btn btn-outline-secondary rounded-pill">
                                    <i class="bi bi-arrow-left me-1"></i> Quay lại
                                </a>
                                <button id="downloadBtn" type="button" class="btn btn-primary" onclick="downloadPDF()">
                                    Download CV
                                </button>
                            </div>

                            <div class="row g-4" id="pdf-content">
                                <div class="col-lg-4">
                                    <div class="card cv-card shadow-sm mb-4">
                                        <div class="card-body text-center p-4">
                                            <img src="${empty cv.avatarUrl ? 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png' : cv.avatarUrl}"
                                                 class="rounded-circle avatar-lg shadow-sm mb-3">
                                            <h3 class="fw-bold mb-1 user-content"><c:out value="${cv.fullName}"/></h3>
                                            <p class="text-blue fw-medium mb-3 user-content"><c:out value="${cv.expectedJobTitle}"/></p>
                                            <span class="badge rounded-pill ${cv.status.value == 'public' ? 'bg-success-subtle text-success' : 'bg-danger-subtle text-danger'} px-3 py-2">
                                                ${cv.status.value == 'public' ? 'Công khai' : 'Riêng tư'}
                                            </span>
                                        </div>
                                        <hr class="m-0">
                                        <div class="card-body p-4">
                                            <h6 class="fw-bold mb-3">Thông tin liên hệ</h6>
                                            <div class="mb-2">
                                                <span class="info-label"><i class="bi bi-envelope"></i></span> ${cv.email}
                                            </div>
                                            <div class="mb-2">
                                                <span class="info-label"><i class="bi bi-telephone"></i></span> ${cv.phoneNumber}
                                            </div>
                                            <div class="mb-2">
                                                <span class="info-label"><i class="bi bi-telephone"></i></span> ${cv.dateOfBirth.format(formatter)}
                                            </div>
                                            <div class="mb-2">
                                                <span class="info-label"><i class="bi bi-geo-alt"></i></span> ${cv.address}
                                            </div>
                                            <div class="mb-2">
                                                <span class="info-label"><i class="bi bi-gender-ambiguous"></i></span> ${cv.gender == true ? "Nam" : "Nữ"}
                                            </div>
                                            <c:if test="${not empty cv.website}">
                                                <div class="mb-2 text-truncate">
                                                    <span class="info-label"><i class="bi bi-globe"></i></span>
                                                    <a href="${cv.website}" target="_blank" class="text-decoration-none">${cv.website}</a>
                                                </div>
                                            </c:if>
                                        </div>
                                    </div>

                                    <div class="card border-0 shadow-sm rounded-4 overflow-hidden mb-4">
                                        <div class="p-4">
                                            <h6 class="fw-bold mb-3 text-uppercase">
                                                <i class="bi bi-stars text-primary me-2"></i>
                                                Kỹ năng
                                            </h6>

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

                                    <div class="card cv-card shadow-sm mb-4">
                                        <div class="card-body p-4">
                                            <h6 class="fw-bold mb-3 text-uppercase"><i class="bi bi-patch-check me-2 text-blue"></i>Chứng chỉ</h6>
                                            <c:forEach var="cert" items="${certificateList}">
                                                <div class="mb-3">
                                                    <div class="fw-bold small">${cert.name}</div>
                                                    <small class="text-secondary">${cert.issueDate.format(formatter)}</small>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </div>

                                    <div class="card cv-card shadow-sm mb-4">
                                        <div class="card-body p-4">
                                            <h6 class="fw-bold mb-3 text-uppercase"><i class="bi bi-trophy me-2 text-blue"></i>Giải thưởng</h6>
                                            <c:forEach var="award" items="${awardList}">
                                                <div class="mb-3">
                                                    <div class="fw-bold small">${award.name}</div>
                                                    <small class="text-secondary">${award.issueDate.format(formatter)}</small>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </div>

                                    <div class="card cv-card shadow-sm">
                                        <div class="card-body p-4">
                                            <h6 class="fw-bold mb-2 text-uppercase"><i class="bi bi-heart me-2 text-blue"></i>Sở thích</h6>
                                            <p class="mb-0 text-secondary small user-content"><c:out value="${cv.hobby}"/></p>
                                        </div>
                                    </div>
                                </div>

                                <div class="col-lg-8">
                                    <div class="card cv-card shadow-sm p-4 mb-4">
                                        <div class="section-title">
                                            <i class="bi bi-person-badge text-blue"></i> Mục tiêu nghề nghiệp
                                        </div>
                                        <p class="mb-0 lh-lg user-content"><c:out value="${cv.careerObjective}"/></p>
                                    </div>

                                    <div class="card cv-card shadow-sm p-4 mb-4">
                                        <div class="section-title">
                                            <i class="bi bi-briefcase text-blue"></i> Kinh nghiệm làm việc
                                        </div>
                                        <c:forEach var="exp" items="${workExperienceList}">
                                            <div class="timeline-item">
                                                <div class="d-flex justify-content-between align-items-start mb-1">
                                                    <h5 class="fw-bold mb-0">${exp.position}</h5>
                                                    <span class="badge bg-light text-dark border">${exp.dateStart.format(formatter)} - ${empty exp.dateEnd ? 'Hiện tại' : exp.dateEnd.format(formatter)}</span>
                                                </div>
                                                <div class="text-blue fw-semibold mb-2">${exp.companyName}</div>
                                                <p class="text-secondary small mb-0 user-content"><c:out value="${exp.description}"/></p>
                                            </div>
                                        </c:forEach>
                                    </div>

                                    <div class="card cv-card shadow-sm p-4 mb-4">
                                        <div class="section-title">
                                            <i class="bi bi-mortarboard text-blue"></i> Học vấn
                                        </div>
                                        <c:forEach var="edu" items="${educationList}">
                                            <div class="timeline-item">
                                                <div class="d-flex justify-content-between align-items-start mb-1">
                                                    <h5 class="fw-bold mb-0">${edu.major}</h5>
                                                    <span class="badge bg-light text-dark border">${edu.dateStart.format(formatter)} - ${edu.dateEnd.format(formatter)}</span>
                                                </div>
                                                <div class="text-blue fw-semibold mb-2">${edu.schoolName}</div>
                                                <p class="text-secondary small mb-0 user-content"><c:out value="${edu.description}"/></p>
                                            </div>
                                        </c:forEach>
                                    </div>

                                    <div class="card cv-card shadow-sm p-4 mb-4">
                                        <div class="section-title">
                                            <i class="bi bi-kanban text-blue"></i> Dự án tiêu biểu
                                        </div>
                                        <c:forEach var="proj" items="${projectList}">
                                            <div class="mb-4 border-bottom pb-3 last-child-border-0">
                                                <div class="d-flex justify-content-between align-items-center mb-2">
                                                    <h6 class="fw-bold mb-0 text-uppercase">${proj.projectName}</h6>
                                                    <small class="text-secondary">${proj.dateStart.format(formatter)} - ${proj.dateEnd.format(formatter)}</small>
                                                </div>
                                                <div class="mb-2"><span class="badge bg-primary-subtle text-primary">Vị trí: ${proj.position}</span></div>
                                                <p class="text-secondary small user-content"><c:out value="${proj.description}"/></p>
                                            </div>
                                        </c:forEach>
                                    </div>

                                    <div class="card cv-card shadow-sm p-4">
                                        <div class="section-title">
                                            <i class="bi bi-people text-blue"></i> Người giới thiệu
                                        </div>
                                        <div class="row">
                                            <c:forEach var="ref" items="${referenceList}">
                                                <div class="col-md-6 mb-3">
                                                    <div class="p-3 border rounded-3 bg-light">
                                                        <div class="fw-bold user-content"><c:out value="${ref.name}"/></div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </main>
        </div>

        <%@ include file="./../../public/notify.jsp" %>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdnjs.cloudflare.com/ajax/libs/html2pdf.js/0.10.1/html2pdf.bundle.min.js"></script>
        <script>
                                    function downloadPDF() {
                                        const element = document.getElementById('pdf-content');
                                        const button = document.getElementById('downloadBtn');

                                        if (!element) {
                                            alert('Không tìm thấy nội dung để tải PDF.');
                                            return;
                                        }

                                        if (typeof html2pdf === 'undefined') {
                                            alert('Thư viện tạo PDF chưa tải xong. Vui lòng thử lại.');
                                            return;
                                        }

                                        button.disabled = true;
                                        button.textContent = 'Đang tạo PDF...';

                                        const opt = {
                                            margin: 0.35,
                                            filename: '${cv.fullName}-${cv.expectedJobTitle}.pdf',
                                            image: {type: 'jpeg', quality: 0.98},
                                            html2canvas: {
                                                scale: 2,
                                                useCORS: true,
                                                backgroundColor: '#ffffff'
                                            },
                                            jsPDF: {
                                                unit: 'in',
                                                format: 'a4',
                                                orientation: 'portrait'
                                            }
                                        };

                                        html2pdf().set(opt).from(element).save().finally(() => {
                                            button.disabled = false;
                                            button.textContent = 'Download CV';
                                        });
                                    }
        </script>
    </body>
</html>
