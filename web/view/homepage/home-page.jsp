<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Trang chủ tuyển dụng</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/homepage.css"/>
</head>
<body>
<%@ include file="./../public/header.jsp" %>
<!-- Hero Section -->
<section class="hero-section">
    <div class="container text-center">

        <div class="hero-badge mb-4">
            <i class="bi bi-graph-up"></i>
            Hơn 10,000+ việc làm IT đang tuyển dụng
        </div>

        <h1 class="fw-bold display-4">
            Tìm công việc IT <br>
            <span class="text-info">phù hợp với bạn</span>
        </h1>

        <p class="text-light mt-3 mb-5 mx-auto" style="max-width:700px;">
            Kết nối hàng nghìn lập trình viên, kỹ sư và chuyên gia công nghệ
            với các cơ hội việc làm tốt nhất tại Việt Nam.
        </p>

        <!-- Search Form -->
        <form action="jobs" method="get" class="search-box row g-2 align-items-center">

            <div class="col-md-5">
                <div class="input-group">
                    <span class="input-group-text bg-white border-0">
                        <i class="bi bi-search"></i>
                    </span>

                    <input type="text"
                           class="form-control border-0"
                           name="keyword"
                           placeholder="Tên công việc, kỹ năng...">
                </div>
            </div>

            <div class="col-md-4">
                <div class="input-group">
                    <span class="input-group-text bg-white border-0">
                        <i class="bi bi-geo-alt"></i>
                    </span>

                    <select id="city"  name="location" class="form-select border-0">
                        <option value="">Tất cả địa điểm</option>
                        <option value="Hà Nội">Hà Nội</option>
                        <option value="TP. Hồ Chí Minh">TP. Hồ Chí Minh</option>
                        <option value="Đà Nẵng">Đà Nẵng</option>
                    </select>
                </div>
            </div>

            <div class="col-md-3">
                <button type="submit" class="btn btn-primary w-100 py-2 rounded-3">
                    Tìm kiếm
                </button>
            </div>
        </form>

        <!-- Tags -->
        <div class="mt-4 d-flex flex-wrap justify-content-center gap-1">

            <c:forEach items="${categorys}" var="cat">

                <a href="jobs?category=${cat.jobCategoryId}"
                   class="tag-btn text-decoration-none">

                    ${cat.name}

                </a>

            </c:forEach>

        </div>
    </div>
</section>

<!-- Stats -->
<section class="bg-white border-bottom py-5">
    <div class="container">
        <div class="row text-center">

            <div class="col-md-3 col-6 mb-4">
                <div class="stat-icon mx-auto text-primary">
                    <i class="bi bi-briefcase"></i>
                </div>
                <h3 class="fw-bold mt-3">10,000+</h3>
                <p class="text-muted">Việc làm đang tuyển</p>
            </div>

            <div class="col-md-3 col-6 mb-4">
                <div class="stat-icon mx-auto text-info">
                    <i class="bi bi-building"></i>
                </div>
                <h3 class="fw-bold mt-3">2,500+</h3>
                <p class="text-muted">Công ty IT</p>
            </div>

            <div class="col-md-3 col-6 mb-4">
                <div class="stat-icon mx-auto text-success">
                    <i class="bi bi-people"></i>
                </div>
                <h3 class="fw-bold mt-3">500K+</h3>
                <p class="text-muted">Ứng viên đã đăng ký</p>
            </div>

            <div class="col-md-3 col-6 mb-4">
                <div class="stat-icon mx-auto text-warning">
                    <i class="bi bi-check-circle"></i>
                </div>
                <h3 class="fw-bold mt-3">85%</h3>
                <p class="text-muted">Tỷ lệ tuyển dụng thành công</p>
            </div>

        </div>
    </div>
</section>

<!-- Job Categories -->
<section class="bg-light py-5">
    <div class="container">

        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h2>Khám phá theo lĩnh vực</h2>
                <p class="text-muted">
                    Tìm kiếm công việc theo chuyên môn của bạn
                </p>
            </div>
        </div>

        <div class="row g-4">

            <c:forEach items="${categorys}" var="cat">
                <div class="col-md-3 col-sm-6">
                    <a href="jobs?category=${cat.jobCategoryId}"
                       class="card category-card border text-decoration-none text-dark h-100 shadow-sm">

                        <div class="card-body text-center p-4">

                            <!-- Icon Image -->
                            <div class="mb-3">
                                <img src="${cat.iconUrl}"
                                     alt="${cat.name}"
                                     class="img-fluid rounded-circle border p-2 bg-light"
                                     style="width: 80px; height: 80px; object-fit: contain;">
                            </div>

                            <!-- Category Name -->
                            <h5 class="fw-semibold mb-0">
                                ${cat.name}
                            </h5>

                        </div>
                    </a>
                </div>
            </c:forEach>

        </div>
    </div>
</section>

<!-- Featured Jobs -->
<section class="py-5">
    <div class="container">

        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h2>Danh sách việc làm</h2>
                <p class="text-muted">
                    Cơ hội việc làm từ các công ty hàng đầu
                </p>
            </div>

            <a href="jobs" class="btn btn-outline-primary">
                Xem tất cả →
            </a>
        </div>

        <div class="row">

            <c:forEach items="${jobs}" var="job">

                <div class="col-md-4 mb-4">

                    <div class="card h-100 shadow-sm border-0 rounded-4">

                        <div class="card-body p-4">

                            <!-- Logo + thông tin -->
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

                                <div class="flex-grow-1">
                                    <h5 class="fw-bold mb-0">
                                        ${job.title}
                                    </h5>
                                    
                                    <p class="text-muted small mb-1">
                                        ${companyDAO.getDetailCompany(job.companyId).getCompanyName()}
                                    </p>

                                    

                                </div>

                            </div>

                            <!-- Địa điểm -->
                            <p class="text-secondary mb-2">
                                <i class="bi bi-geo-alt text-danger"></i>
                                ${job.location}
                            </p>

                            <!-- Lương -->
                            <p class="text-primary fw-bold fs-5 mb-3">
                                ${job.experience.getValue()}
                            </p>

                            <!-- Button -->
                            <a href="job-detail?id=${job.jobId}"
                               class="btn btn-primary rounded-3 w-100">

                                Xem chi tiết

                            </a>

                        </div>

                    </div>

                </div>

            </c:forEach>

        </div>
    </div>
</section>

<!-- CTA -->
<section class="cta-section py-5">
    <div class="container">

        <div class="row align-items-center">
            <div class="col-lg-8 text-center text-lg-start">
                <h2 class="fw-bold">
                    Bạn là nhà tuyển dụng?
                </h2>

                <p class="text-light">
                    Đăng tin tuyển dụng miễn phí và tiếp cận hơn
                    500,000 ứng viên IT chất lượng cao.
                </p>
            </div>

            <div class="col-lg-4 text-center text-lg-end">
                <button class="btn btn-outline-light me-2">
                    Tìm hiểu thêm
                </button>

                <button class="btn btn-light text-primary">
                    Đăng tin ngay
                </button>
            </div>
        </div>

    </div>
</section>
<%@ include file="./../public/notify.jsp" %>
<script>
            const citySelect = document.getElementById("city");
            window.onload = async () => {
                try {
                    const response = await fetch("https://esgoo.net/api-tinhthanh/1/0.htm");
                    const data = await response.json();
                    citySelect.innerHTML = '<option value="">Chọn tỉnh</option>';
                    data.data.forEach(province => {
                        const option = document.createElement("option");
                        option.value = province.full_name;
                        option.textContent = province.full_name;
                        citySelect.appendChild(option);
                    });
                } catch (e) {
                    console.error("LOAD PROVINCES ERROR", e);
                }
            };
        </script>
</body>
</html>