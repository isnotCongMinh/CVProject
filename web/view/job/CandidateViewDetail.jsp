<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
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
</head>
<body class="bg-light">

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
                            <div class="rounded-3 bg-light border d-flex align-items-center justify-content-center flex-shrink-0" style="width: 64px; height: 64px; overflow: hidden;">
                                <img src="${job.companyId}" alt="${job.companyId}" class="img-fluid object-fit-contain" style="max-height: 56px;" 
                                     onerror="this.style.display='none'; this.nextElementSibling.style.display='block';">
                                <span style="display: none; font-size: 1.5rem; font-weight: 700; color: #2563eb;">
                                    ${fn:substring(job.companyId, 0, 1)}
                                </span>
                            </div>

                            <div class="flex-grow-1 min-w-0">
                                <h1 class="h3 fw-bold text-dark mb-1" style="line-height: 1.3;">${job.title}</h1>
                                <a href="companies/${job.companyId}" class="d-inline-flex align-items-center gap-1 text-primary text-decoration-none hover-underline text-sm">
                                    <i class="bi bi-building"></i>
                                    ${job.companyId}
                                    <i class="bi bi-box-arrow-up-right ms-1" style="font-size: 0.75rem;"></i>
                                </a>
                            </div>
                        </div>

                        <div class="d-flex flex-wrap gap-2 mb-4">
                            <span class="badge bg-success bg-opacity-10 text-success border border-success-subtle rounded-pill px-3 py-2 fw-medium text-xs">
                                ${job.status.getValue() == 'APPROVED' ? 'Đang tuyển' : job.status.getValue() }
                            </span>
                            
                        </div>

                        <div class="row row-cols-2 row-cols-md-3 g-4 p-4 bg-light rounded-4 mb-4">
                            <div class="col d-flex gap-3">
                                <i class="bi bi-currency-dollar fs-5 text-success mt-1"></i>
                                <div>
                                    <p class="text-muted mb-0" style="font-size: 0.75rem;">Mức lương</p>
                                    <p class="text-dark fw-semibold mb-0 text-sm">${job.salary}</p>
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
                                    <p class="text-dark fw-semibold mb-0 text-sm">${job.experience}</p>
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
                                        ${job.level}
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

                        <section class="border-top pt-5">
                            <h3 class="h6 fw-bold mb-4">Thông tin thêm</h3>
                            <div class="row row-cols-1 row-cols-sm-2 justify-content-between gy-3 text-sm">
                                <div class="col d-flex justify-content-between pe-sm-4">
                                    <span class="text-muted">Mã tin</span>
                                    <span class="text-dark font-monospace fw-medium">${job.jobId}</span>
                                </div>
                                <div class="col d-flex justify-content-between ps-sm-4">
                                    <span class="text-muted">Ngành nghề</span>
                                    <span class="text-dark fw-medium">${job.companyIndustry}</span>
                                </div>
                                <div class="col d-flex justify-content-between pe-sm-4">
                                    <span class="text-muted">Ngày đăng</span>
                                    <span class="text-dark"><fmt:formatDate value="${job.createdAt}" pattern="dd/MM/yyyy" /></span>
                                </div>
                                <div class="col d-flex justify-content-between ps-sm-4">
                                    <span class="text-muted">Cập nhật</span>
                                    <span class="text-dark"><fmt:formatDate value="${job.updatedAt}" pattern="dd/MM/yyyy" /></span>
                                </div>
                                <c:if test="${not empty job.approveAt}">
                                    <div class="col d-flex justify-content-between pe-sm-4">
                                        <span class="text-muted">Duyệt lúc</span>
                                        <span class="text-dark"><fmt:formatDate value="${job.approveAt}" pattern="dd/MM/yyyy" /></span>
                                    </div>
                                </c:if>
                            </div>
                        </section>

                    </div>
                </div>

                <div class="col-lg-4 d-flex flex-column gap-4">
                    
                    <div class="card border-0 shadow-sm rounded-4 p-4">
                        <h3 class="h6 fw-bold mb-3">Về công ty</h3>
                        <div class="d-flex align-items-center gap-3 mb-4">
                            <div class="rounded-3 bg-light border d-flex align-items-center justify-content-center overflow-hidden" style="width: 48px; height: 48px;">
                                <img src="${job.companyLogo}" alt="${job.companyId}" class="img-fluid object-fit-contain p-1">
                            </div>
                            <div>
                                <p class="fw-semibold text-dark mb-0">${job.companyId}</p>
                                <p class="text-muted mb-0 text-xs">${job.companyIndustry}</p>
                            </div>
                        </div>
                        <a href="companies/${job.companyId}" class="btn btn-outline-secondary w-100 d-flex justify-content-center align-items-center gap-2">
                            <i class="bi bi-building"></i> Xem trang công ty
                        </a>
                    </div>

                    <c:if test="${not job.expired}">
                        <div class="card border-0 shadow-sm rounded-4 p-4 bg-gradient-primary text-white text-center">
                            <h3 class="h5 fw-semibold mb-2">Sẵn sàng ứng tuyển?</h3>
                            <p class="text-white-50 text-sm mb-4">Còn ${job.daysLeft} ngày để nộp hồ sơ. Đừng bỏ lỡ cơ hội này!</p>
                            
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

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>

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
        
        if(isSidebar) {
            btn.classList.remove('btn-light', 'text-primary');
            btn.classList.add('btn-success', 'text-white');
            btn.innerHTML = 'Đã ứng tuyển <i class="bi bi-check-lg ms-1"></i>';
            
            // Đồng bộ nút ở nội dung chính
            const mainBtn = document.getElementById('btnApply');
            if(mainBtn) {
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
            if(sidebarBtn) {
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