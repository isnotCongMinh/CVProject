<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Tìm việc làm IT</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.1/font/bootstrap-icons.css" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/candidate-view-job.css"/>
    </head>
    <body class="bg-light">
        <%@ include file="./../public/header.jsp" %>

        <div class="container py-4" style="max-width: 1200px;">
            <div class="mb-4">
                <h1 class="text-dark mb-1 h3">Tìm việc làm IT</h1>
                <p class="text-muted" style="font-size: 0.9375rem;">
                    ${fn:length(totalJobs)} cơ hội việc làm đang chờ bạn
                </p>
            </div>

            <form id="searchForm" action="jobs" method="GET" class="mb-4">
                <div class="d-flex gap-2 mb-3">
                    <div class="input-group bg-white border rounded-3 p-1 focus-ring transition-all">
                        <span class="input-group-text bg-transparent border-0 text-muted">
                            <i class="bi bi-search"></i>
                        </span>
                        <input type="text" class="form-control border-0 shadow-none" name="keyword" 
                               id="keywordInput" placeholder="Tên công việc, kỹ năng, công ty..." 
                               value="${param.keyword}">
                        <c:if test="${not empty param.keyword}">
                            <button type="button" class="btn border-0 text-muted" onclick="clearInput('keywordInput')">
                                <i class="bi bi-x-lg"></i>
                            </button>
                        </c:if>
                    </div>
                    <button type="submit" class="btn btn-primary px-4 rounded-3">Tìm kiếm</button>
                    <button type="button" class="btn btn-outline-secondary rounded-3 d-flex align-items-center gap-2" 
                            data-bs-toggle="collapse" data-bs-target="#filterCollapse">
                        <i class="bi bi-sliders"></i>
                        <span class="d-none d-sm-inline">Bộ lọc</span>
                    </button>
                </div>

                <div class="collapse ${not empty param.location or not empty param.experience or not empty param.level or not empty param.salary ? 'show' : ''}" id="filterCollapse">
                    <div class="card card-body rounded-3 mb-3 border-0 shadow-sm">
                        <div class="row g-3">
                            <div class="col-6 col-md-3">
                                <label class="form-label text-muted fw-medium" style="font-size: 0.8125rem;">Địa điểm</label>
                                <select name="location" id="locationSelect" class="form-select form-select-sm text-secondary">
                                    <option value="">Tất cả</option>
                                    <c:forEach items="${locationOptions}" var="loc">
                                        <option value="${loc}" ${param.location == loc ? 'selected' : ''}>${loc}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-6 col-md-3">
                                <label class="form-label text-muted fw-medium" style="font-size: 0.8125rem;">Kinh nghiệm</label>
                                <select name="experience" id="experienceSelect" class="form-select form-select-sm text-secondary">
                                    <option value="">Tất cả</option>
                                    <c:forEach items="${experienceOptions}" var="exp">
                                        <option value="${exp}" ${param.experience == exp ? 'selected' : ''}>${exp}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-6 col-md-3">
                                <label class="form-label text-muted fw-medium" style="font-size: 0.8125rem;">Cấp độ</label>
                                <select name="level" id="levelSelect" class="form-select form-select-sm text-secondary">
                                    <option value="">Tất cả</option>
                                    <c:forEach items="${levelOptions}" var="lvl">
                                        <option value="${lvl}" ${param.level == lvl ? 'selected' : ''}>${lvl}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-6 col-md-3">
                                <label class="form-label text-muted fw-medium" style="font-size: 0.8125rem;">Mức lương</label>
                                <select name="salary" id="salarySelect" class="form-select form-select-sm text-secondary">
                                    <option value="">Tất cả</option>
                                    <c:forEach items="${salaryOptions}" var="sal">
                                        <option value="${sal}" ${param.salary == sal ? 'selected' : ''}>${sal}</option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>
                    </div>
                </div>

                <c:if test="${not empty param.keyword or not empty param.location or not empty param.experience or not empty param.level or not empty param.salary}">
                    <div class="d-flex flex-wrap gap-2 mb-4 align-items-center">
                        <c:if test="${not empty param.keyword}">
                            <span class="badge bg-primary bg-opacity-10 text-primary border border-primary rounded-pill py-2 px-3 filter-badge d-flex align-items-center gap-1">
                                "${param.keyword}"
                                <i class="bi bi-x-circle-fill ms-1" style="cursor: pointer;" onclick="removeFilter('keywordInput')"></i>
                            </span>
                        </c:if>
                        <c:if test="${not empty param.location}">
                            <span class="badge bg-white text-dark border rounded-pill py-2 px-3 filter-badge d-flex align-items-center gap-1">
                                ${param.location}
                                <i class="bi bi-x ms-1" style="cursor: pointer;" onclick="removeFilter('locationSelect')"></i>
                            </span>
                        </c:if>
                        <c:if test="${not empty param.experience}">
                            <span class="badge bg-white text-dark border rounded-pill py-2 px-3 filter-badge d-flex align-items-center gap-1">
                                ${param.experience}
                                <i class="bi bi-x ms-1" style="cursor: pointer;" onclick="removeFilter('experienceSelect')"></i>
                            </span>
                        </c:if>
                        <c:if test="${not empty param.level}">
                            <span class="badge bg-white text-dark border rounded-pill py-2 px-3 filter-badge d-flex align-items-center gap-1">
                                ${param.level}
                                <i class="bi bi-x ms-1" style="cursor: pointer;" onclick="removeFilter('levelSelect')"></i>
                            </span>
                        </c:if>
                        <c:if test="${not empty param.salary}">
                            <span class="badge bg-white text-dark border rounded-pill py-2 px-3 filter-badge d-flex align-items-center gap-1">
                                ${param.salary}
                                <i class="bi bi-x ms-1" style="cursor: pointer;" onclick="removeFilter('salarySelect')"></i>
                            </span>
                        </c:if>
                        <button type="button" class="btn btn-link text-muted text-decoration-none filter-badge hover-danger p-0 ms-2" onclick="clearAllFilters()">
                            Xóa tất cả
                        </button>
                    </div>
                </c:if>
            </form>

            <div class="d-flex justify-content-between align-items-center mb-3">
                <p class="text-muted mb-0" style="font-size: 0.875rem;">
                    Hiển thị <span class="text-dark fw-medium">${fn:length(pagedJobs)}</span> / ${fn:length(totalJobs)} kết quả
                </p>
                <div class="d-flex gap-1">
                    <button class="btn btn-sm text-muted view-mode-btn active" id="btnGrid" onclick="setViewMode('grid')">
                        <i class="bi bi-grid"></i>
                    </button>
                    <button class="btn btn-sm text-muted view-mode-btn" id="btnList" onclick="setViewMode('list')">
                        <i class="bi bi-list-task"></i>
                    </button>
                </div>
            </div>

            <c:choose>
                <c:when test="${not empty pagedJobs}">
                    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4" id="jobContainer">
                        <c:forEach items="${pagedJobs}" var="job">

                            <div class="col job-item">

                                <div class="card h-100 border-0 shadow-sm job-card rounded-3">

                                    <div class="card-body d-flex flex-column">

                                        <!-- Logo + Company -->
                                        <div class="d-flex align-items-center gap-3 mb-3">

                                            <div class="rounded-3 border bg-white d-flex
                                                        align-items-center justify-content-center
                                                        overflow-hidden flex-shrink-0"
                                                 style="width: 56px; height: 56px;">

                                                <img src="${companyDAO.getDetailCompany(job.companyId).getLogoUrl()}"
                                                     
                                                     class="img-fluid object-fit-contain p-1"
                                                     style="max-height: 48px;"
                                                     onerror="this.style.display='none';">

                                            </div>

                                            <div class="flex-grow-1 min-w-0">

                                                <h5 class="card-title fw-bold text-dark mb-1">
                                                    ${job.title}
                                                </h5>

                                                <h6 class="card-subtitle text-muted mb-0 text-truncate">
                                                    ${companyDAO.getDetailCompany(job.companyId).getCompanyName()}
                                                </h6>

                                            </div>

                                        </div>

                                        <!-- Badge info -->
                                        <div class="d-flex flex-wrap gap-2 mb-3">

                                            <span class="badge bg-light text-secondary border fw-normal">
                                                <i class="bi bi-geo-alt me-1"></i>
                                                ${job.location}
                                            </span>

                                            <span class="badge bg-light text-secondary border fw-normal">
                                                <i class="bi bi-briefcase me-1"></i>
                                                ${job.experience.getValue()}
                                            </span>

                                            <span class="badge bg-light text-secondary border fw-normal">
                                                <i class="bi bi-currency-dollar me-1"></i>
                                                ${job.salary.getValue()}
                                            </span>

                                        </div>

                                        <!-- Button -->
                                        <a class="btn btn-outline-primary btn-sm
                                                  w-100 rounded-pill mt-auto"
                                           href="job-detail?id=${job.jobId}">

                                            Xem chi tiết

                                        </a>

                                    </div>

                                </div>

                            </div>

                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="py-5 text-center bg-white rounded-3 border shadow-sm">
                        <i class="bi bi-briefcase text-secondary opacity-50" style="font-size: 3rem;"></i>
                        <h4 class="text-secondary mt-3">Không tìm thấy việc làm phù hợp</h4>
                        <p class="text-muted">Hãy thử thay đổi từ khóa hoặc bộ lọc</p>
                        <button type="button" class="btn btn-outline-secondary" onclick="clearAllFilters()">Xóa bộ lọc</button>
                    </div>
                </c:otherwise>
            </c:choose>

            <!-- PAGINATION -->
            <c:if test="${totalPages > 0}">

                <div class="d-flex justify-content-center mt-4">

                    <nav aria-label="Page navigation">

                        <ul class="pagination">

                            <!-- Previous -->
                            <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">

                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/jobs?page=${currentPage - 1}&keyword=${searchQuery}"
                                   aria-label="Previous">

                                    <span aria-hidden="true">
                                        &laquo;
                                    </span>

                                </a>

                            </li>

                            <!-- Page Number -->
                            <c:forEach begin="1" end="${totalPages}" var="i">

                                <li class="page-item ${currentPage == i ? 'active' : ''}">

                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/jobs?page=${i}&keyword=${searchQuery}">

                                        ${i}

                                    </a>

                                </li>

                            </c:forEach>

                            <!-- Next -->
                            <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">

                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/jobs?page=${currentPage + 1}&keyword=${searchQuery}"
                                   aria-label="Next">

                                    <span aria-hidden="true">
                                        &raquo;
                                    </span>

                                </a>

                            </li>

                        </ul>

                    </nav>

                </div>

            </c:if>

        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
        <script>
                            // Xóa từng trường nhập liệu và submit lại form
                            function removeFilter(elementId) {
                                document.getElementById(elementId).value = '';
                                document.getElementById('searchForm').submit();
                            }

                            // Xóa input keyword nhưng chưa submit (nếu nhấn nút X trong ô tìm kiếm)
                            function clearInput(elementId) {
                                document.getElementById(elementId).value = '';
                                document.getElementById('searchForm').submit();
                            }

                            // Xóa tất cả bộ lọc
                            function clearAllFilters() {
                                document.getElementById('keywordInput').value = '';
                                document.getElementById('locationSelect').value = '';
                                document.getElementById('experienceSelect').value = '';
                                document.getElementById('levelSelect').value = '';
                                document.getElementById('salarySelect').value = '';

                                // Reset URL params bằng cách gán lại window.location về URL gốc (không có query string)
                                window.location.href = window.location.pathname;
                            }

                            // Toggle Grid / List View bằng Javascript
                            function setViewMode(mode) {
                                const container = document.getElementById('jobContainer');
                                const btnGrid = document.getElementById('btnGrid');
                                const btnList = document.getElementById('btnList');

                                if (!container)
                                    return;

                                if (mode === 'grid') {
                                    container.className = 'row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4';
                                    btnGrid.classList.add('active');
                                    btnList.classList.remove('active');
                                } else {
                                    container.className = 'row row-cols-1 g-3';
                                    btnList.classList.add('active');
                                    btnGrid.classList.remove('active');
                                }
                            }
        </script>
        <%@ include file="./../public/notify.jsp" %>
    </body>
</html>