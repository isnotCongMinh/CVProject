<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Quản lý mức gói</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">

        <style>
            body {
                background:#f8fafc;
            }
            .page-content {
                padding:30px;
            }
            .table td {
                vertical-align:middle;
            }
            .table th {
                white-space:nowrap;
            }
        </style>
    </head>

    <body>
        <div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content">

                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h2 class="fw-bold">
                                <c:choose>
                                    <c:when test="${feature == 'candidate'}">
                                        AI Matching JD cho ứng viên
                                    </c:when>
                                    <c:otherwise>
                                        AI Screening CV cho nhà tuyển dụng
                                    </c:otherwise>
                                </c:choose>
                            </h2>

                            <p class="text-muted mb-0">
                                Quản lý các mức gói: MEDIUM, PRO, VIP...
                            </p>
                        </div>

                        <a href="${pageContext.request.contextPath}/admin/package/create?feature=${feature}"
                           class="btn btn-primary">
                            <i class="bi bi-plus-circle"></i>
                            Thêm mức gói
                        </a>
                    </div>

                    <div class="card shadow-sm border-0">
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Mức gói</th>
                                        <th>Giá</th>
                                        <th>Thời hạn</th>
                                        <th>Mô tả</th>
                                        <th>Trạng thái</th>
                                        <th>Hành động</th>
                                    </tr>
                                </thead>

                                <tbody>
                                <c:choose>
                                    <c:when test="${empty packages}">
                                        <tr>
                                            <td colspan="6" class="text-center py-5 text-muted">
                                                Chưa có mức gói nào
                                            </td>
                                        </tr>
                                    </c:when>

                                    <c:otherwise>
                                        <c:forEach items="${packages}" var="p">
                                            <tr>
                                                <td class="fw-semibold">${p.name}</td>
                                                <td>${p.price}</td>
                                                <td>${p.durationMonths} tháng</td>
                                                <td>${p.description}</td>

                                                <td>
                                            <c:choose>
                                                <c:when test="${p.status == 'ACTIVE'}">
                                                    <span class="badge bg-success">Đang hoạt động</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-secondary">Ngừng hoạt động</span>
                                                </c:otherwise>
                                            </c:choose>
                                            </td>

                                            <td>
                                                <div class="d-flex gap-2">
                                                    <a href="${pageContext.request.contextPath}/admin/package/edit?id=${p.packageId}&feature=${feature}"
                                                       class="btn btn-warning btn-sm">
                                                        Sửa
                                                    </a>

                                                    <c:choose>
                                                        <c:when test="${p.status == 'ACTIVE'}">
                                                            <button type="button"
                                                                    class="btn btn-danger btn-sm"
                                                                    onclick="deactivatePackage('${p.packageId}')">
                                                                Vô hiệu hóa
                                                            </button>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <button type="button"
                                                                    class="btn btn-success btn-sm"
                                                                    onclick="activatePackage('${p.packageId}')">
                                                                Kích hoạt lại
                                                            </button>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </td>
                                            </tr>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <a href="${pageContext.request.contextPath}/admin/packages"
                       class="btn btn-outline-secondary mt-4">
                        Quay lại
                    </a>

                </div>
            </main>
        </div>

        <form id="deleteForm"
              action="${pageContext.request.contextPath}/admin/package/delete"
              method="post"
              style="display:none;">
            <input type="hidden" id="deletePackageId" name="packageId">
            <input type="hidden" name="feature" value="${feature}">
        </form>

        <form id="activateForm"
              action="${pageContext.request.contextPath}/admin/package/activate"
              method="post"
              style="display:none;">
            <input type="hidden" id="activatePackageId" name="packageId">
            <input type="hidden" name="feature" value="${feature}">
        </form>

        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

        <script>
                                                                        function deactivatePackage(packageId) {
                                                                            Swal.fire({
                                                                                title: 'Vô hiệu hóa mức gói?',
                                                                                text: 'Mức gói sẽ bị ngừng bán',
                                                                                icon: 'warning',
                                                                                showCancelButton: true,
                                                                                confirmButtonText: 'Vô hiệu hóa',
                                                                                cancelButtonText: 'Hủy'
                                                                            }).then((result) => {
                                                                                if (result.isConfirmed) {
                                                                                    document.getElementById('deletePackageId').value = packageId;
                                                                                    document.getElementById('deleteForm').submit();
                                                                                }
                                                                            });
                                                                        }

                                                                        function activatePackage(packageId) {
                                                                            Swal.fire({
                                                                                title: 'Kích hoạt lại mức gói?',
                                                                                text: 'Mức gói sẽ được bán trở lại',
                                                                                icon: 'question',
                                                                                showCancelButton: true,
                                                                                confirmButtonText: 'Kích hoạt',
                                                                                cancelButtonText: 'Hủy'
                                                                            }).then((result) => {
                                                                                if (result.isConfirmed) {
                                                                                    document.getElementById('activatePackageId').value = packageId;
                                                                                    document.getElementById('activateForm').submit();
                                                                                }
                                                                            });
                                                                        }
        </script>

        <%@ include file="./../public/notify.jsp" %>

    </body>
</html>