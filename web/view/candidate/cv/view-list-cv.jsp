<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>

    <head>
        <meta charset="UTF-8">
        <title>CV của tôi</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/user-content.css">
    </head>

    <body style="background:#f8fafc;">

        <%@ include file="./../../public/header.jsp" %>

        <div class="container py-5">

            <!-- Header -->
            <div class="d-flex flex-column flex-lg-row
                 justify-content-between align-items-lg-center mb-4">

                <div>

                    <h2 class="fw-bold mb-1" style="color:#111827;">

                        CV của tôi

                    </h2>

                    <p class="text-secondary mb-0">

                        Quản lý CV của bạn dễ dàng và nhanh chóng

                    </p>

                </div>

                <a href="create-cv" class="btn btn-primary rounded-pill px-4 mt-3 mt-lg-0">

                    <i class="bi bi-plus-circle me-2"></i>
                    Tạo CV mới

                </a>

            </div>

            <!-- Search -->
            <form action="cv" method="get" class="bg-white border rounded-4 shadow-sm p-4 mb-4">

                <div class="row g-3">

                    <div class="col-lg-6">

                        <input type="text" class="form-control rounded-3" name="keyword"
                               value="${param.keyword}" placeholder="Tìm kiếm theo vị trí mong muốn">

                    </div>

                    <div class="col-lg-3">

                        <select class="form-select rounded-3" name="status">

                            <option value="">
                                Tất cả trạng thái
                            </option>

                            <c:forEach var="item" items="${CvStatusList}">
                                <option value="${item.name()}" ${param.status==item.name() ? 'selected' : '' }>
                                    ${item.value == "public" ? "Công khai" : "Riêng tư"}
                                </option>
                            </c:forEach>

                        </select>

                    </div>

                    <div class="col-lg-3">

                        <button class="btn btn-primary
                                rounded-pill w-100">

                            <i class="bi bi-search me-2"></i>
                            Tìm kiếm

                        </button>

                    </div>

                </div>

            </form>


            <!-- CV List -->
            <div class="row g-4">

                <c:forEach items="${cvList}" var="cv">

                    <div class="col-12">

                        <div class="card border-0 shadow-sm rounded-4">

                            <div class="card-body p-4">

                                <div class="row align-items-center">

                                    <!-- Avatar -->
                                    <div class="col-lg-2 text-center">

                                        <img src="${empty cv.avatarUrl
                                                    ? 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png'
                                                    : pageContext.request.contextPath.concat('/').concat(cv.avatarUrl)}" class="rounded-circle border" style="width:90px;
                                             height:90px;
                                             object-fit:cover;">

                                    </div>

                                    <!-- Info -->
                                    <div class="col-lg-6 mt-3 mt-lg-0">

                                        <div class="d-flex
                                             align-items-center
                                             gap-2
                                             flex-wrap">

                                            <h5 class="fw-bold mb-0 user-content" style="color:#111827;"><c:out value="${cv.fullName}"/></h5>

                                            <span class="badge rounded-pill
                                                  ${cv.status.getValue() == 'public'
                                                    ? 'bg-success-subtle text-success'
                                                    : 'bg-danger-subtle text-danger'}">

                                                ${cv.status.getValue() == 'public' ? "Công khai" : "Riêng tư"}

                                            </span>

                                        </div>

                                        <div class="mt-2 fw-medium" style="color:#2563eb;">

                                            <i class="bi bi-briefcase me-1"></i>

                                            <span class="user-content-inline"><c:out value="${cv.expectedJobTitle}"/></span>

                                        </div>

                                        <div class="text-secondary mt-3 small">

                                            <div class="mb-1">

                                                <i class="bi bi-envelope me-2"></i>

                                                ${cv.email}

                                            </div>

                                            <div class="mb-1">

                                                <i class="bi bi-telephone me-2"></i>

                                                ${cv.phoneNumber}

                                            </div>

                                            <div>

                                                <i class="bi bi-geo-alt me-2"></i>

                                                <span class="user-content-inline"><c:out value="${cv.address}"/></span>

                                            </div>

                                        </div>

                                    </div>

                                    <!-- Updated Date -->
                                    <div class="col-lg-2
                                         text-lg-center
                                         mt-3 mt-lg-0">

                                        <small class="text-secondary">

                                            Cập nhật

                                        </small>

                                        <div class="fw-semibold">

                                            ${cv.updatedAt.format(formatter)}

                                        </div>

                                    </div>

                                    <!-- Actions -->
                                    <div class="col-lg-2 mt-4 mt-lg-0">

                                        <div class="d-grid gap-2">

                                            <a href="${pageContext.request.contextPath}/candidate/ai-recommend-jobs?cvId=${cv.cvId}"
                                               class="btn-ai-match js-ai-recommend">
                                                <i class="bi bi-stars"></i>
                                                <span>AI gợi ý việc làm</span>
                                            </a>

                                            <a href="detail-cv?id=${cv.cvId}" class="btn rounded-3" style="background:#eff6ff;
                                               color:#2563eb;">

                                                <i class="bi bi-eye me-1"></i>
                                                Xem

                                            </a>

                                            <a href="update-cv?id=${cv.cvId}" class="btn btn-primary rounded-3">

                                                <i class="bi bi-pencil-square me-1"></i>
                                                Chỉnh sửa

                                            </a>

                                            <a href="cv?id=${cv.cvId}&type=delete"
                                               class="btn btn-outline-danger rounded-3"
                                               onclick="return confirm('Bạn có chắc muốn xoá CV này?')">

                                                <i class="bi bi-trash me-1"></i>
                                                Xóa

                                            </a>

                                        </div>

                                    </div>

                                </div>

                            </div>

                        </div>

                    </div>

                </c:forEach>

            </div>

            <!-- Empty -->
            <c:if test="${empty cvList}">

                <div class="text-center py-5">

                    <i class="bi bi-file-earmark-x text-secondary" style="font-size:80px;"></i>

                    <h4 class="fw-bold mt-3">

                        Bạn chưa có CV nào

                    </h4>

                    <p class="text-secondary">

                        Hãy tạo CV đầu tiên để bắt đầu ứng tuyển

                    </p>

                    <a href="create-cv" class="btn btn-primary rounded-pill px-4">

                        Tạo CV ngay

                    </a>

                </div>

            </c:if>

        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 0}">
            <div class="d-flex justify-content-center mt-4">
                <nav>
                    <ul class="pagination gap-1">
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/cv?page=${currentPage - 1}&keyword=${searchQuery}&status=${param.status}">
                                <i class="bi bi-chevron-left" style="font-size:12px;"></i>
                            </a>
                        </li>
                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <li class="page-item ${currentPage == i ? 'active' : ''}">
                                <a class="page-link"
                                   href="${pageContext.request.contextPath}/cv?page=${i}&keyword=${searchQuery}&status=${param.status}">
                                    ${i}
                                </a>
                            </li>
                        </c:forEach>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <a class="page-link"
                               href="${pageContext.request.contextPath}/cv?page=${currentPage + 1}&keyword=${searchQuery}&status=${param.status}">
                                <i class="bi bi-chevron-right" style="font-size:12px;"></i>
                            </a>
                        </li>
                    </ul>
                </nav>
            </div>
        </c:if>
        <%@ include file="./../../public/notify.jsp" %>
        <!-- AI Loading Overlay -->
        <div id="aiLoadingOverlay" class="ai-loading-overlay">
            <div class="ai-loading-card">

                <div class="ai-loading-icon">
                    <i class="bi bi-stars"></i>
                </div>

                <h3 class="ai-loading-title">
                    AI đang phân tích CV của bạn
                </h3>

                <p class="ai-loading-subtitle">
                    Vui lòng chờ trong giây lát, hệ thống đang tìm những công việc phù hợp nhất.
                </p>

                <div class="ai-loading-spinner"></div>

                <div class="ai-step-list">

                    <div class="ai-step active" id="step1">
                        <i class="bi bi-file-earmark-person"></i>
                        <span>Đang đọc thông tin CV...</span>
                    </div>

                    <div class="ai-step" id="step2">
                        <i class="bi bi-tools"></i>
                        <span>Đang phân tích kỹ năng của bạn...</span>
                    </div>

                    <div class="ai-step" id="step3">
                        <i class="bi bi-search"></i>
                        <span>Đang tìm kiếm công việc phù hợp...</span>
                    </div>

                    <div class="ai-step" id="step4">
                        <i class="bi bi-bar-chart-line"></i>
                        <span>Đang chấm điểm mức độ phù hợp...</span>
                    </div>

                </div>

            </div>
        </div>
        <script>
            document.addEventListener("DOMContentLoaded", function () {

                const aiButtons = document.querySelectorAll(".js-ai-recommend");
                const overlay = document.getElementById("aiLoadingOverlay");

                const steps = [
                    document.getElementById("step1"),
                    document.getElementById("step2"),
                    document.getElementById("step3"),
                    document.getElementById("step4")
                ];

                aiButtons.forEach(function (button) {
                    button.addEventListener("click", function (e) {
                        e.preventDefault();

                        const targetUrl = button.getAttribute("href");

                        overlay.classList.add("show");

                        let currentStep = 0;

                        function updateStep() {
                            steps.forEach(function (step, index) {
                                step.classList.remove("active");

                                if (index < currentStep) {
                                    step.classList.add("done");
                                }

                                if (index === currentStep) {
                                    step.classList.add("active");
                                }
                            });

                            currentStep++;

                            if (currentStep < steps.length) {
                                setTimeout(updateStep, 700);
                            } else {
                                setTimeout(function () {
                                    window.location.href = targetUrl;
                                }, 600);
                            }
                        }

                        updateStep();
                    });
                });

            });
        </script>
    </body>

</html>
