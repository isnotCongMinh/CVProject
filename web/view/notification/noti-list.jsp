<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Th&ocirc;ng B&aacute;o</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <style>
            body {
                background: #f8fafc;
            }

            .sidebar {
                z-index: 2000;
            }

            .sidebar .dropdown-menu {
                z-index: 4000;
            }

            .main-content {
                position: relative;
                z-index: 1;
            }

            .noti-shell {
                max-width: 1120px;
            }

            .noti-card-item {
                border-left: 4px solid transparent !important;
            }

            .noti-card-item.unread {
                border-left-color: #2563eb !important;
                background: #f8fbff;
            }

            .noti-icon {
                align-items: center;
                background: #eff6ff;
                border-radius: 50%;
                color: #2563eb;
                display: inline-flex;
                font-size: 24px;
                height: 64px;
                justify-content: center;
                width: 64px;
            }

            .noti-name {
                color: #111827;
            }

            .noti-message {
                color: #64748b;
                line-height: 1.5;
                overflow-wrap: anywhere;
            }

            .noti-empty {
                color: #64748b;
                padding: 52px 20px;
                text-align: center;
            }
        </style>
    </head>
    <body>
        <div class="admin-wrapper">
            <c:choose>
                <c:when test="${sessionScope.user.role.value eq 'system_admin'}">
                    <jsp:include page="/view/admin/sidebar.jsp" />
                </c:when>
                <c:otherwise>
                    <jsp:include page="/view/recruiter/sidebar.jsp" />
                </c:otherwise>
            </c:choose>

            <main class="main-content">
                <div class="page-content">
                    <div class="noti-shell">
                        <div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center mb-4">
                            <div>
                                <h2 class="fw-bold mb-1" style="color:#111827;">
                                    Th&ocirc;ng B&aacute;o
                                </h2>
                                <p class="text-secondary mb-0">
                                    <c:choose>
                                        <c:when test="${unreadNotifications > 0}">
                                            B&#7841;n c&oacute; ${unreadNotifications} th&ocirc;ng b&aacute;o ch&#432;a &#273;&#7885;c.
                                        </c:when>
                                        <c:otherwise>
                                            T&#7845;t c&#7843; th&ocirc;ng b&aacute;o &#273;&atilde; &#273;&#432;&#7907;c &#273;&#7885;c.
                                        </c:otherwise>
                                    </c:choose>
                                </p>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${empty notifications}">
                                <div class="bg-white border rounded-4 shadow-sm noti-empty">
                                    <i class="bi bi-bell-slash d-block mb-2 fs-2"></i>
                                    Ch&#432;a c&oacute; th&ocirc;ng b&aacute;o n&agrave;o.
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="row g-4">
                                    <c:forEach items="${notifications}" var="noti">
                                        <c:url var="readUrl" value="/notification/read">
                                            <c:param name="id" value="${noti.id}" />
                                        </c:url>

                                        <div class="col-12">
                                            <div class="card border-0 shadow-sm rounded-4 noti-card-item ${noti.isRead ? '' : 'unread'}">
                                                <div class="card-body p-4">
                                                    <div class="row align-items-center">
                                                        <div class="col-lg-1 text-center">
                                                            <span class="noti-icon">
                                                                <i class="bi bi-bell"></i>
                                                            </span>
                                                        </div>

                                                        <div class="col-lg-7 mt-3 mt-lg-0">
                                                            <div class="d-flex align-items-center gap-2 flex-wrap">
                                                                <h5 class="fw-bold mb-0 noti-name">
                                                                    <c:out value="${noti.title}" />
                                                                </h5>
                                                                <span class="badge rounded-pill ${noti.isRead ? 'bg-secondary-subtle text-secondary' : 'bg-primary-subtle text-primary'}">
                                                                    <c:choose>
                                                                        <c:when test="${noti.isRead}">
                                                                            &#272;&atilde; &#273;&#7885;c
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            Ch&#432;a &#273;&#7885;c
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </span>
                                                            </div>
                                                            <div class="noti-message mt-2">
                                                                <c:out value="${noti.message}" />
                                                            </div>
                                                        </div>

                                                        <div class="col-lg-2 text-lg-center mt-3 mt-lg-0">
                                                            <small class="text-secondary">
                                                                Th&#7901;i gian
                                                            </small>
                                                            <div class="fw-semibold">
                                                                <c:out value="${noti.createdAt}" />
                                                            </div>
                                                        </div>

                                                        <div class="col-lg-2 mt-4 mt-lg-0">
                                                            <div class="d-grid">
                                                                <a href="${readUrl}" class="btn rounded-3"
                                                                   style="background:#eff6ff;color:#2563eb;">
                                                                    <i class="bi bi-eye me-1"></i>
                                                                    Xem
                                                                </a>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </main>
        </div>

        <script>
            if (!window.bootstrap) {
                const bootstrapScript = document.createElement('script');
                bootstrapScript.src = 'https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js';
                document.body.appendChild(bootstrapScript);
            }
        </script>
    </body>
</html>
