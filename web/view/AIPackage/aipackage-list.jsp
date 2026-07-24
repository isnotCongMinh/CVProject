<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Danh sách gói dịch vụ</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <style>

            .package-header{
                background: linear-gradient(135deg,#0d6efd,#4f8cff);
                color:white;
                padding:60px 0;
            }

            .package-card{
                transition: .25s;
                border:none;
                border-radius:20px;
            }

            .package-card:hover{
                transform: translateY(-6px);
            }

            .price{
                font-size:32px;
                font-weight:700;
                color:#0d6efd;
            }

            .duration{
                color:#6c757d;
            }

        </style>
    </head>

    <body>

        <%@ include file="./../public/header.jsp" %>

        <!-- Banner -->

        <section class="package-header">

            <div class="container text-center">

                <h1 class="fw-bold">
                    Danh sách gói dịch vụ AI
                </h1>

                <p class="mt-3 mb-0">
                    Nâng cấp tài khoản để sử dụng tính năng AI Matching Preview và AI Jobs Recommend
                </p>

            </div>

        </section>

        <c:if test="${not empty sessionScope.user}">
            <section class="py-4 bg-light border-bottom">
                <div class="container">

                    <div class="card border-0 shadow-sm rounded-4">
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

                </div>
            </section>
        </c:if>

        <!-- Package List -->

        <section class="py-5">

            <div class="container">

                <div class="row g-4">

                    <c:forEach items="${aipackages}" var="p">

                        <div class="col-lg-4 col-md-6">

                            <div class="card shadow-sm package-card h-100">

                                <div class="card-body p-4">

                                    <h4 class="fw-bold mb-3">
                                        ${p.name}
                                    </h4>

                                    <div class="price mb-2">
                                        <fmt:formatNumber value="${p.price}" type="number" groupingUsed="true"/> VNĐ
                                    </div>

                                    <div class="duration mb-3">
                                        ${p.durationMonths} tháng
                                    </div>

                                    <p class="text-muted">
                                        ${p.description}
                                    </p>

                                    <hr>

                                    <div class="d-grid">

                                        <c:choose>

                                            <c:when test="${not empty activePackage
                                                            and activePackage.packageId eq p.packageId}">
                                                <button class="btn btn-secondary" disabled>
                                                    <i class="bi bi-check-circle-fill"></i>
                                                    Đang sử dụng
                                                </button>
                                            </c:when>

                                            <c:otherwise>
                                                <c:url var="paymentUrl"
                                                       value="/payment/vnpay/create">
                                                    <c:param name="packageId"
                                                             value="${p.packageId}"/>
                                                </c:url>
                                                <button type="button"
                                                        class="btn btn-primary js-package-purchase"
                                                        data-package-name="<c:out value='${p.name}'/>"
                                                        data-payment-url="<c:out value='${paymentUrl}'/>">

                                                    <i class="bi bi-lightning-charge-fill"></i>
                                                    Mua ngay

                                                </button>
                                            </c:otherwise>

                                        </c:choose>

                                    </div>

                                </div>

                            </div>

                        </div>

                    </c:forEach>

                </div>

                <c:if test="${empty aipackages}">

                    <div class="text-center py-5">

                        <h5 class="text-muted">
                            Chưa có gói dịch vụ khả dụng
                        </h5>

                    </div>

                </c:if>

            </div>

        </section>
        <jsp:include page="/view/public/notify.jsp"/>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <jsp:include page="/view/public/package-switch-modal.jsp"/>
    </body>
</html>
