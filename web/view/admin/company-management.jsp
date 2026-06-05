<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Company Management</title>

        <style>

            body{
                font-family: Arial, sans-serif;
                padding: 30px;
                background: #f5f7fa;
            }

            .header{
                display:flex;
                justify-content:space-between;
                align-items:center;
                margin-bottom:20px;
            }

            .filters{
                display:flex;
                gap:10px;
                margin-bottom:20px;
            }

            .filters a{
                text-decoration:none;
                padding:8px 15px;
                border-radius:6px;
                background:white;
                border:1px solid #ddd;
                color:black;
            }

            .filters a:hover{
                background:#0d6efd;
                color:white;
            }

            table{
                width:100%;
                border-collapse:collapse;
                background:white;
            }

            th{
                background:#0d6efd;
                color:white;
                padding:12px;
            }

            td{
                padding:12px;
                border-bottom:1px solid #ddd;
            }

            .pending{
                color:orange;
                font-weight:bold;
            }

            .approved{
                color:green;
                font-weight:bold;
            }

            .rejected{
                color:red;
                font-weight:bold;
            }

            .btn{
                border:none;
                padding:7px 12px;
                border-radius:5px;
                cursor:pointer;
            }

            .approve{
                background:#198754;
                color:white;
            }

            .reject{
                background:#dc3545;
                color:white;
            }

            .detail{
                background:#0d6efd;
                color:white;
                text-decoration:none;
                padding:7px 12px;
                border-radius:5px;
            }

            form{
                display:inline;
            }

        </style>

    </head>
    <body>

        <div class="header">

            <h2>Company Management</h2>

        </div>

        <div class="filters">

            <a href="${pageContext.request.contextPath}/admin/company-management">
                All
            </a>

            <a href="${pageContext.request.contextPath}/admin/company-management?status=PENDING">
                Pending
            </a>

            <a href="${pageContext.request.contextPath}/admin/company-management?status=APPROVED">
                Approved
            </a>

            <a href="${pageContext.request.contextPath}/admin/company-management?status=REJECTED">
                Rejected
            </a>

        </div>

        <table>

            <tr>
                <th>Company Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>

            <c:forEach items="${companies}" var="c">

                <tr>

                    <td>${c.companyName}</td>

                    <td>${c.email}</td>

                    <td>${c.phoneNumber}</td>

                    <td>

                        <c:choose>

                            <c:when test="${c.status == 'PENDING'}">
                                <span class="pending">
                                    PENDING
                                </span>
                            </c:when>

                            <c:when test="${c.status == 'APPROVED'}">
                                <span class="approved">
                                    APPROVED
                                </span>
                            </c:when>

                            <c:otherwise>
                                <span class="rejected">
                                    REJECTED
                                </span>
                            </c:otherwise>

                        </c:choose>

                    </td>

                    <td>

                        <a class="detail"
                           href="${pageContext.request.contextPath}/admin/company-management?action=detail&companyId=${c.companyId}">
                            Detail
                        </a>

                        <c:if test="${c.status == 'PENDING'}">

                            <form action="${pageContext.request.contextPath}/admin/company-management"
                                  method="post">

                                <input type="hidden"
                                       name="companyId"
                                       value="${c.companyId}">

                                <button class="btn approve"
                                        type="submit"
                                        name="action"
                                        value="approve">
                                    Approve
                                </button>

                            </form>

                            <button class="btn reject"
                                    type="button"
                                    onclick="rejectCompany('${c.companyId}')">
                                Reject
                            </button>

                        </c:if>

                    </td>

                </tr>

            </c:forEach>

        </table>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script> 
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
    </body>
</html>