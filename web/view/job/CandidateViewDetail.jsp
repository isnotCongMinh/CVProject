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
                                    <button id="btnApply" type="button" class="btn btn-primary flex-grow-1 d-flex justify-content-center align-items-center gap-2" onclick="handleApply(this)">
                                        <i class="bi bi-send"></i>
                                        <span>Ứng tuyển ngay</span>
                                    </button>

                                    <button id="btnSave" type="button" class="btn btn-outline-secondary border d-flex justify-content-center align-items-center" 
                                            style="width: 44px; height: 44px;" onclick="handleSave(this)">
                                        <i class="bi bi-heart fs-5"></i>
                                    </button>

                                    <button type="button" class="btn btn-outline-secondary border d-flex justify-content-center align-items-center bg-light hover-bg-white" 
                                            style="width: 44px; height: 44px;">
                                        <i class="bi bi-share fs-5"></i>
                                    </button>
                                </div>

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
                                    <div class="job-content text-secondary" style="font-size: 0.975rem; line-height: 1.8;">
                                        ${job.description}
                                    </div>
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
                                    <div class="job-content text-secondary" style="font-size: 0.975rem; line-height: 1.8;">
                                        ${job.requirements}
                                    </div>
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
                                    <div class="job-content text-secondary" style="font-size: 0.975rem; line-height: 1.8;">
                                        ${job.benefits}
                                    </div>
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

                                    <button id="btnApplySidebar" type="button" class="btn btn-light text-primary fw-medium w-100" onclick="handleApply(this, true)">
                                        Ứng tuyển ngay
                                    </button>
                                </div>
                            </c:if>

                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>


        <script>
            // Xử lý nút "Lưu tin" (Heart icon)
            function handleSave(btn) {
                btn.classList.toggle('btn-saved');
                const icon = btn.querySelector('i');

                if (btn.classList.contains('btn-saved')) {
                    icon.classList.remove('bi-heart');
                    icon.classList.add('bi-heart-fill');
                    // TODO: Gọi API / AJAX để lưu vào database
                } else {
                    icon.classList.remove('bi-heart-fill');
                    icon.classList.add('bi-heart');
                    // TODO: Gọi API / AJAX để xóa khỏi database
                }
            }

            // Xử lý nút "Ứng tuyển" (Gồm nút chính và nút ở Sidebar)
            function handleApply(btn, isSidebar = false) {
                // Vô hiệu hóa nút
                btn.disabled = true;

                if (isSidebar) {
                    btn.classList.remove('btn-light', 'text-primary');
                    btn.classList.add('btn-success', 'text-white');
                    btn.innerHTML = 'Đã ứng tuyển <i class="bi bi-check-lg ms-1"></i>';

                    // Đồng bộ nút ở nội dung chính
                    const mainBtn = document.getElementById('btnApply');
                    if (mainBtn) {
                        mainBtn.disabled = true;
                        mainBtn.classList.remove('btn-primary');
                        mainBtn.classList.add('btn-success');
                        mainBtn.querySelector('span').innerText = 'Đã ứng tuyển';
                    }
                } else {
                    btn.classList.remove('btn-primary');
                    btn.classList.add('btn-success');
                    btn.querySelector('span').innerText = 'Đã ứng tuyển';

                    // Đồng bộ nút ở Sidebar
                    const sidebarBtn = document.getElementById('btnApplySidebar');
                    if (sidebarBtn) {
                        sidebarBtn.disabled = true;
                        sidebarBtn.classList.remove('btn-light', 'text-primary');
                        sidebarBtn.classList.add('btn-success', 'text-white');
                        sidebarBtn.innerHTML = 'Đã ứng tuyển <i class="bi bi-check-lg ms-1"></i>';
                    }
            }

            // TODO: Chuyển hướng tới trang điền form CV hoặc gọi API ứng tuyển tại đây
            }
        </script>

    </body>
</html>