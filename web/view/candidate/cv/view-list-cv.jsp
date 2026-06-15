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
                                    value="${param.keyword}" placeholder="Tìm kiếm theo tên hoặc vị trí mong muốn">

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

                                                    <h5 class="fw-bold mb-0" style="color:#111827;">

                                                        ${cv.fullName}

                                                    </h5>

                                                    <span class="badge rounded-pill
                                                  ${cv.status.getValue() == 'public'
                                                    ? 'bg-success-subtle text-success'
                                                    : 'bg-danger-subtle text-danger'}">

                                                        ${cv.status.getValue() == 'public' ? "Công khai" : "Riêng tư"}

                                                    </span>

                                                </div>

                                                <div class="mt-2 fw-medium" style="color:#2563eb;">

                                                    <i class="bi bi-briefcase me-1"></i>

                                                    ${cv.expectedJobTitle}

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

                                                        ${cv.address}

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
        </body>

        </html>