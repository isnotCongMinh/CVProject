<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>

<html lang="vi">
    <head>

        <meta charset="UTF-8">
        <title>Danh sách công ty</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/user-content.css">

        <style>

            body{
                background:#f8fafc;
            }

            .section-title{
                font-weight:700;
                font-size:2rem;
                text-align:center;
                margin-bottom:50px;
            }

            .company-card{
                background:#fff;
                border-radius:16px;
                overflow:hidden;
                border:1px solid #e5e7eb;
                transition:.3s;
                height:100%;
            }

            .company-card:hover{
                transform:translateY(-5px);
                box-shadow:0 15px 30px rgba(0,0,0,.08);
            }

            .company-banner{
                height:180px;
                background:linear-gradient(
                    135deg,
                    #2563eb,
                    #60a5fa
                    );
            }

            .company-body{
                padding:20px;
                position:relative;
            }

            .company-logo{

                width:80px;
                height:80px;

                background:white;
                border-radius:12px;

                display:flex;
                align-items:center;
                justify-content:center;

                border:1px solid #e5e7eb;

                margin-top:-60px;
                overflow:hidden;
            }

            .company-logo img{
                width:100%;
                height:100%;
                object-fit:contain;
                padding:5px;
            }

            .company-name{
                font-weight:700;
                margin-top:15px;
                min-height:55px;
            }

            .company-desc{
                color:#6b7280;

                overflow:hidden;

                display:-webkit-box;
                -webkit-line-clamp:4;
                -webkit-box-orient:vertical;

                min-height:96px;
            }

            .company-meta{
                color:#6b7280;
                font-size:14px;
            }

        </style>

    </head>

    <body>

        <%@ include file="./../public/header.jsp" %>

        <section class="py-5">

            <div class="container">

                <h2 class="section-title">
                    DANH SÁCH CÁC CÔNG TY
                </h2>

                <div class="row g-4">

                    <c:forEach items="${companies}" var="c">

                        <div class="col-lg-4 col-md-6">

                            <div class="company-card">

                                <div class="company-banner"></div>

                                <div class="company-body">

                                    <div class="company-logo">
                                        <c:choose>
                                            <c:when test="${not empty c.logoUrl}">
                                                <img src="${pageContext.request.contextPath}/${c.logoUrl}"
                                                     alt="${c.companyName}">
                                            </c:when>

                                            <c:otherwise>
                                                <div class="d-flex align-items-center justify-content-center w-100 h-100">
                                                    <i class="bi bi-building fs-1 text-secondary"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <h5 class="company-name user-content"><c:out value="${c.companyName}"/></h5>

                                    <div class="company-meta mb-2">

                                        <i class="bi bi-geo-alt"></i>
                                        <span class="user-content-inline"><c:out value="${c.address}"/></span>

                                    </div>

                                    <div class="company-meta mb-3">

                                        <i class="bi bi-people"></i>
                                        ${c.companySize}

                                    </div>

                                    <p class="company-desc user-content"><c:out value="${c.description}"/></p>

                                    <a href="${pageContext.request.contextPath}/company-detail?id=${c.companyId}"
                                       class="btn btn-outline-primary w-100">

                                        Xem công ty

                                    </a>

                                </div>

                            </div>

                        </div>

                    </c:forEach>

                </div>

            </div>

        </section>

    </body>
</html>
