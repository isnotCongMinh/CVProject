<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>

<html>
    <head>
        <meta charset="UTF-8">
        <title>Package Management</title>


        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">

        <style>

            body{
                background:#f8fafc;
            }

            .page-content{
                padding:30px;
            }

            .table td{
                vertical-align:middle;
            }

            .table th{
                white-space:nowrap;
            }

            .custom-pagination {
                gap: 12px;
            }

            .custom-pagination .page-link {
                border: none;
                background: #e5e7eb;
                color: #0f172a;
                border-radius: 10px;
                padding: 12px 18px;
                font-size: 18px;
                min-width: 52px;
                text-align: center;
            }

            .custom-pagination .page-item.active .page-link {
                background: #3b82f6;
                color: white;
            }

            .custom-pagination .page-item.disabled .page-link {
                opacity: 0.5;
                pointer-events: none;
            }

        </style>


    </head>

    <body>

        <div class="admin-wrapper">


            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">

                <div class="page-content">

                    <!-- HEADER -->

                    <div class="d-flex justify-content-between align-items-center mb-4">

                        <div>

                            <h2 class="fw-bold">
                                Quản lý gói đăng ký
                            </h2>

                            <p class="text-muted mb-0">
                                Quản lý các gói thành viên Candidate và Recruiter
                            </p>

                        </div>

                        <a href="${pageContext.request.contextPath}/admin/package/create"
                           class="btn btn-primary">

                            <i class="bi bi-plus-circle"></i>
                            Thêm gói

                        </a>

                    </div>

                    <!-- FILTER -->

                    <div class="card shadow-sm border-0 mb-4">

                        <div class="card-body">

                            <form method="get"
                                  action="${pageContext.request.contextPath}/admin/packages">

                                <div class="row g-2">

                                    <div class="col-md-3">

                                        <input type="text"
                                               name="keyword"
                                               class="form-control"
                                               placeholder="Tìm kiếm gói..."
                                               value="${param.keyword}">

                                    </div>

                                    <div class="col-md-2">

                                        <select name="feature"
                                                class="form-select"
                                                onchange="this.form.submit()">

                                            <option value="">
                                                Tất cả loại
                                            </option>

                                            <option value="candidate"
                                                    ${param.feature == 'candidate' ? 'selected' : ''}>
                                                Ứng viên
                                            </option>

                                            <option value="recruiter"
                                                    ${param.feature == 'recruiter' ? 'selected' : ''}>
                                                Nhà tuyển dụng
                                            </option>

                                        </select>

                                    </div>

                                    <div class="col-md-2">

                                        <select name="status"
                                                class="form-select"
                                                onchange="this.form.submit()">

                                            <option value="">
                                                Tất cả trạng thái
                                            </option>

                                            <option value="active"
                                                    ${param.status == 'active' ? 'selected' : ''}>
                                                Đang hoạt động
                                            </option>

                                            <option value="inactive"
                                                    ${param.status == 'inactive' ? 'selected' : ''}>
                                                Ngừng hoạt động

                                            </option>

                                        </select>

                                    </div>

                                    <div class="col-md-3">

                                        <select name="sort"
                                                class="form-select"
                                                onchange="this.form.submit()">

                                            <option value="newest">
                                                Mới nhất
                                            </option>

                                            <option value="oldest">
                                                Cũ nhất
                                            </option>

                                            <option value="nameAsc">
                                                Tên A-Z
                                            </option>

                                            <option value="nameDesc">
                                                Tên Z-A
                                            </option>

                                            <option value="priceAsc">
                                                Giá tăng dần
                                            </option>

                                            <option value="priceDesc">
                                                Giá giảm dần
                                            </option>

                                        </select>

                                    </div>

                                    <div class="col-md-2">

                                        <button type="submit"
                                                class="btn btn-primary w-100">

                                            Tìm kiếm

                                        </button>

                                    </div>

                                </div>

                            </form>

                        </div>

                    </div>

                    <!-- TABLE -->

                    <div class="card shadow-sm border-0">

                        <div class="table-responsive">

                            <table class="table table-hover mb-0">

                                <thead class="table-light">

                                    <tr>

                                        <th>Tên gói</th>

                                        <th>Đối tượng</th>

                                        <th>Giá</th>

                                        <th>Thời hạn</th>

                                        <th>Trạng thái</th>

                                        <th>Hành động</th>

                                    </tr>

                                </thead>

                                <tbody>

                                    <c:choose>

                                        <c:when test="${empty packages}">

                                            <tr>

                                                <td colspan="6"
                                                    class="text-center py-5 text-muted">

                                                    Không có gói nào

                                                </td>

                                            </tr>

                                        </c:when>

                                        <c:otherwise>

                                            <c:forEach items="${packages}" var="p">

                                                <tr>

                                                    <td class="fw-semibold">
                                                        ${p.name}
                                                    </td>

                                                    <td>

                                                        <c:choose>

                                                            <c:when test="${p.features == 'CANDIDATE'}">

                                                                <span class="badge bg-primary">
                                                                    Ứng viên
                                                                </span>

                                                            </c:when>

                                                            <c:otherwise>

                                                                <span class="badge bg-info">
                                                                    Nhà tuyển dụng
                                                                </span>

                                                            </c:otherwise>

                                                        </c:choose>

                                                    </td>

                                                    <td>

                                                        ${p.price}

                                                    </td>

                                                    <td>

                                                        ${p.durationMonths} tháng

                                                    </td>

                                                    <td>

                                                        <c:choose>

                                                            <c:when test="${p.status == 'ACTIVE'}">

                                                                <span class="badge bg-success">
                                                                    Đang hoạt động
                                                                </span>

                                                            </c:when>

                                                            <c:otherwise>

                                                                <span class="badge bg-secondary">
                                                                    Ngừng hoạt động
                                                                </span>

                                                            </c:otherwise>

                                                        </c:choose>

                                                    </td>

                                                    <td>

                                                        <div class="d-flex gap-2">

                                                            <a href="${pageContext.request.contextPath}/admin/package/edit?id=${p.packageId}"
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

                    <c:if test="${totalPages > 1}">
                        <nav class="mt-4">
                            <ul class="pagination custom-pagination justify-content-center">

                                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/admin/packages?page=${currentPage - 1}&keyword=${param.keyword}&feature=${param.feature}&status=${param.status}&sort=${param.sort}">
                                        Prev
                                    </a>
                                </li>

                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <li class="page-item ${i == currentPage ? 'active' : ''}">
                                        <a class="page-link"
                                           href="${pageContext.request.contextPath}/admin/packages?page=${i}&keyword=${param.keyword}&feature=${param.feature}&status=${param.status}&sort=${param.sort}">
                                            ${i}
                                        </a>
                                    </li>
                                </c:forEach>

                                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                                    <a class="page-link"
                                       href="${pageContext.request.contextPath}/admin/packages?page=${currentPage + 1}&keyword=${param.keyword}&feature=${param.feature}&status=${param.status}&sort=${param.sort}">
                                        Next
                                    </a>
                                </li>

                            </ul>
                        </nav>
                    </c:if>

                </div>

            </main>


        </div>

        <form id="deleteForm"
              action="${pageContext.request.contextPath}/admin/package/delete"
              method="post"
              style="display:none;">


            <input type="hidden"
                   id="deletePackageId"
                   name="packageId">


        </form>

        <form id="activateForm"
              action="${pageContext.request.contextPath}/admin/package/activate"
              method="post"
              style="display:none;">

            <input type="hidden"
                   id="activatePackageId"
                   name="packageId">

        </form>


        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

        <script>

                                                                                function deactivatePackage(packageId) {

                                                                                    Swal.fire({

                                                                                        title: 'Vô hiệu hóa gói?',

                                                                                        text: 'Gói sẽ bị ngừng bán',

                                                                                        icon: 'warning',

                                                                                        showCancelButton: true,

                                                                                        confirmButtonText: 'Vô hiệu hóa',

                                                                                        cancelButtonText: 'Hủy'

                                                                                    }).then((result) => {

                                                                                        if (result.isConfirmed) {

                                                                                            document.getElementById(
                                                                                                    'deletePackageId'
                                                                                                    ).value = packageId;

                                                                                            document.getElementById(
                                                                                                    'deleteForm'
                                                                                                    ).submit();
                                                                                        }

                                                                                    });

                                                                                }
                                                                                function activatePackage(packageId) {

                                                                                    Swal.fire({

                                                                                        title: 'Kích hoạt lại gói?',

                                                                                        text: 'Gói sẽ được bán trở lại',

                                                                                        icon: 'question',

                                                                                        showCancelButton: true,

                                                                                        confirmButtonText: 'Kích hoạt',

                                                                                        cancelButtonText: 'Hủy'

                                                                                    }).then((result) => {

                                                                                        if (result.isConfirmed) {

                                                                                            document.getElementById(
                                                                                                    'activatePackageId'
                                                                                                    ).value = packageId;

                                                                                            document.getElementById(
                                                                                                    'activateForm'
                                                                                                    ).submit();
                                                                                        }

                                                                                    });

                                                                                }

        </script>
        <%@ include file="./../public/notify.jsp" %>
    </body>
</html>
