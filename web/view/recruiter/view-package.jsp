<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Gói dịch vụ Recruiter</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">

        <style>
            body {
                background: #f8fafc;
            }

            .page-content {
                padding: 30px;
            }

            .package-card {
                border: none;
                border-radius: 18px;
                box-shadow: 0 10px 25px rgba(15, 23, 42, 0.08);
                transition: 0.2s;
                height: 100%;
            }

            .package-card:hover {
                transform: translateY(-4px);
                box-shadow: 0 16px 35px rgba(15, 23, 42, 0.12);
            }

            .package-icon {
                width: 54px;
                height: 54px;
                border-radius: 16px;
                background: #eff6ff;
                color: #2563eb;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 26px;
                margin-bottom: 16px;
            }

            .price {
                font-size: 30px;
                font-weight: 700;
                color: #2563eb;
            }

            .duration {
                color: #64748b;
                font-size: 14px;
            }

            .feature-badge {
                background: #e0f2fe;
                color: #0369a1;
                border-radius: 999px;
                padding: 6px 12px;
                font-size: 13px;
                font-weight: 600;
            }

            .empty-box {
                background: white;
                border-radius: 18px;
                padding: 60px 20px;
                text-align: center;
                box-shadow: 0 10px 25px rgba(15, 23, 42, 0.06);
            }
        </style>
    </head>

    <body>

        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">

                <div class="page-content">

                    <div class="mb-4">
                        <h2 class="fw-bold mb-1">
                            Gói dịch vụ Recruiter
                        </h2>
                        <p class="text-muted mb-0">
                            Chọn gói phù hợp để mở rộng quyền đăng tin và tìm kiếm CV
                        </p>
                    </div>
                    <c:if test="${not empty sessionScope.user}">
                        <div class="card border-0 shadow-sm rounded-4 mb-4">
                            <div class="card-body">

                                <h5 class="fw-bold mb-2">
                                    Gói hiện tại:
                                    <span class="badge bg-primary fs-6">
                                        <c:choose>
                                            <c:when test="${not empty activePackage}">
                                                <c:out value="${activePackage.name}"/>
                                            </c:when>
                                            <c:otherwise>FREE</c:otherwise>
                                        </c:choose>
                                    </span>
                                </h5>

                                <c:if test="${not empty activePackage}">
                                    <div class="text-muted">
                                        <i class="bi bi-calendar-check"></i>
                                        Ngày đăng ký:
                                        ${sessionScope.user.membershipUpdatedAtText}

                                        <span class="mx-2">|</span>

                                        <i class="bi bi-calendar-x"></i>
                                        Ngày hết hạn:
                                        ${sessionScope.user.membershipExpiredAtText}
                                    </div>
                                </c:if>

                            </div>
                        </div>
                    </c:if>

                    <c:choose>

                        <c:when test="${empty aipackages}">
                            <div class="empty-box">
                                <i class="bi bi-box-seam fs-1 text-muted"></i>
                                <h5 class="mt-3 fw-bold">
                                    Chưa có gói dịch vụ nào
                                </h5>
                                <p class="text-muted mb-0">
                                    Hiện tại chưa có gói Recruiter đang hoạt động.
                                </p>
                            </div>
                        </c:when>

                        <c:otherwise>
                            <div class="row g-4">

                                <c:forEach items="${aipackages}" var="p">

                                    <div class="col-md-6 col-xl-4">
                                        <div class="card package-card">

                                            <div class="card-body p-4">

                                                <div class="package-icon">
                                                    <i class="bi bi-stars"></i>
                                                </div>

                                                <div class="d-flex justify-content-between align-items-start mb-3">
                                                    <h5 class="fw-bold mb-0">
                                                        ${p.name}
                                                    </h5>

                                                    <span class="feature-badge">
                                                        Recruiter
                                                    </span>
                                                </div>

                                                <div class="mb-3">
                                                    <span class="price">
                                                        <fmt:formatNumber value="${p.price}" type="number"/>
                                                    </span>
                                                    <span class="text-muted">
                                                        VNĐ
                                                    </span>
                                                </div>

                                                <div class="duration mb-4">
                                                    <i class="bi bi-clock me-1"></i>
                                                    Thời hạn: ${p.durationMonths} tháng
                                                </div>

                                                <c:if test="${not empty p.description}">
                                                    <p class="text-muted">
                                                        ${p.description}
                                                    </p>
                                                </c:if>

                                                <div class="d-grid">

                                                    <c:choose>

                                                        <c:when test="${not empty activePackage
                                                                        and activePackage.packageId eq p.packageId}">
                                                            <button class="btn btn-secondary btn-lg rounded-3" disabled>
                                                                <i class="bi bi-check-circle-fill me-2"></i>
                                                                Đang sử dụng
                                                            </button>
                                                        </c:when>
                                                        <c:when test="${company.status.getValue().equalsIgnoreCase('locked')}">

        <button class="btn btn-secondary w-100" disabled>
            <i class="fa-solid fa-ban"></i>
            Công ty đang bị khóa không thể thanh toán
        </button>

    </c:when>
                                                        <c:otherwise>
                                                            <c:url var="paymentUrl"
                                                                   value="/payment/vnpay/create">
                                                                <c:param name="packageId"
                                                                         value="${p.packageId}"/>
                                                            </c:url>
                                                            <button type="button"
                                                                    class="btn btn-primary btn-lg rounded-3 js-package-purchase"
                                                                    data-package-name="<c:out value='${p.name}'/>"
                                                                    data-payment-url="<c:out value='${paymentUrl}'/>">

                                                                <i class="bi bi-credit-card-fill me-2"></i>
                                                                Thanh toán ngay

                                                            </button>
                                                        </c:otherwise>

                                                    </c:choose>

                                                </div>

                                            </div>

                                        </div>
                                    </div>

                                </c:forEach>

                            </div>
                        </c:otherwise>

                    </c:choose>

                </div>

            </main>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>

        <%@ include file="./../public/notify.jsp" %>
        <jsp:include page="/view/public/package-switch-modal.jsp"/>

    </body>
</html>
