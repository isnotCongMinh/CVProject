<%-- 
    Document   : company-banned
    Created on : Jun 9, 2026, 10:51:14 AM
    Author     : THIS PC
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>JSP Page</title>
    </head>
    <body>
        <h2>
    Tài khoản công ty đã bị khóa
</h2>

<p>
    Lý do:
</p>

<div>
    ${company.banReason}
</div>

<p>
    Vui lòng liên hệ:

    admin@gmail.com
</p>

<a href="${pageContext.request.contextPath}/logout">
    Quay trở lại
</a>
    </body>
</html>
