<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Company Management</title>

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

        </style>

    </head>

    <body>

        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content">

                    <div class="mb-4">

                        <h2 class="fw-bold">
                            Company Management
                        </h2>

                        <p class="text-muted">
                            Manage recruiter companies
                        </p>

                    </div>

                    <!-- FILTER -->

                    <div class="card shadow-sm border-0 mb-4">

                        <div class="card-body">

                            <div class="d-flex gap-2 flex-wrap">

                                <a href="${pageContext.request.contextPath}/admin/company-management"
                                   class="btn btn-outline-primary">

                                    All

                                </a>

                                <a href="${pageContext.request.contextPath}/admin/company-management?status=PENDING"
                                   class="btn btn-outline-warning">

                                    Pending

                                </a>

                                <a href="${pageContext.request.contextPath}/admin/company-management?status=APPROVED"
                                   class="btn btn-outline-success">

                                    Approved

                                </a>

                                <a href="${pageContext.request.contextPath}/admin/company-management?status=REJECTED"
                                   class="btn btn-outline-danger">

                                    Rejected

                                </a>

                            </div>

                        </div>

                    </div>

                    <!-- TABLE -->

                    <div class="card shadow-sm border-0">

                        <div class="table-responsive">

                    <table class="table table-hover mb-0">

                        <thead class="table-light">

                            <tr>

                                <th>Company Name</th>

                                <th>Email</th>

                                <th>Phone</th>

                                <th>Status</th>

                                <th>Action</th>

                            </tr>

                        </thead>

                        <tbody>

                            <c:choose>

                                <c:when test="${empty companies}">

                                    <tr>

                                        <td colspan="5"
                                            class="text-center py-5 text-muted">

                                            No companies found

                                        </td>

                                    </tr>

                                </c:when>

                                <c:otherwise>

                                    <c:forEach items="${companies}" var="c">

                                        <tr>

                                            <td class="fw-semibold">
                                                ${c.companyName}
                                            </td>

                                            <td>
                                                ${c.email}
                                            </td>

                                            <td>
                                                ${c.phoneNumber}
                                            </td>

                                            <td>

                                                <c:choose>

                                                    <c:when test="${c.status == 'PENDING'}">

                                                        <span class="badge bg-warning text-dark">
                                                            Pending
                                                        </span>

                                                    </c:when>

                                                    <c:when test="${c.status == 'APPROVED'}">

                                                        <span class="badge bg-success">
                                                            Approved
                                                        </span>

                                                    </c:when>

                                                    <c:when test="${c.status == 'REJECTED'}">

                                                        <span class="badge bg-danger">
                                                            Rejected
                                                        </span>

                                                    </c:when>

                                                    <c:otherwise>

                                                        <span class="badge bg-secondary">
                                                            Locked
                                                        </span>

                                                    </c:otherwise>

                                                </c:choose>

                                            </td>

                                            <td>

                                                <div class="d-flex gap-2">

                                                    <a href="${pageContext.request.contextPath}/admin/company?id=${c.companyId}"
                                                       class="btn btn-outline-primary btn-sm">

                                                        Detail

                                                    </a>

                                                    <c:if test="${c.status == 'PENDING'}">

                                                        <form action="${pageContext.request.contextPath}/admin/company-management"
                                                              method="post">

                                                            <input type="hidden"
                                                                   name="companyId"
                                                                   value="${c.companyId}">

                                                            <button type="submit"
                                                                    name="action"
                                                                    value="approve"
                                                                    class="btn btn-success btn-sm">

                                                                Approve

                                                            </button>

                                                        </form>

                                                        <button type="button"
                                                                class="btn btn-danger btn-sm"
                                                                onclick="rejectCompany('${c.companyId}')">

                                                            Reject

                                                        </button>

                                                    </c:if>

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

                </div>
            </main>
        </div>

        <!-- REJECT FORM -->

        <form id="rejectForm"
              action="${pageContext.request.contextPath}/admin/company-management"
              method="post"
              style="display:none;">

            <input type="hidden"
                   name="action"
                   value="reject">

            <input type="hidden"
                   name="companyId"
                   id="rejectCompanyId">

            <input type="hidden"
                   name="reason"
                   id="rejectReason">

        </form>

        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

        <script>

                                                                    function rejectCompany(companyId) {

                                                                        Swal.fire({

                                                                            title: 'Reject Company',

                                                                            input: 'textarea',

                                                                            inputLabel: 'Reason',

                                                                            inputPlaceholder:
                                                                                    'Enter reject reason...',

                                                                            showCancelButton: true,

                                                                            confirmButtonText: 'Reject',

                                                                            cancelButtonText: 'Cancel',

                                                                            inputValidator: (value) => {

                                                                                if (!value) {
                                                                                    return 'Please enter reason!';
                                                                                }

                                                                            }

                                                                        }).then((result) => {

                                                                            if (result.isConfirmed) {

                                                                                document.getElementById(
                                                                                        'rejectCompanyId'
                                                                                        ).value = companyId;

                                                                                document.getElementById(
                                                                                        'rejectReason'
                                                                                        ).value = result.value;

                                                                                document.getElementById(
                                                                                        'rejectForm'
                                                                                        ).submit();
                                                                            }

                                                                        });

                                                                    }

        </script>

        <%@ include file="./../public/notify.jsp" %>

    </body>
</html>
