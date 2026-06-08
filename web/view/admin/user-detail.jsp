<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
    <head>

        <meta charset="UTF-8">

        <title>User Detail</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
              rel="stylesheet">
        <!-- Bootstrap -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
              rel="stylesheet">

        <!-- Bootstrap Icon -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css"
              rel="stylesheet">

        <!-- Font Awesome -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css"
              rel="stylesheet">

        <style>

            body {
                background: #f8fafc;
                overflow-x: hidden;
            }

            /* WRAPPER */
            .admin-wrapper {
                display: flex;
                min-height: 100vh;
            }

            /* SIDEBAR */
            .sidebar {
                width: 280px;
                background: #fff;
                border-right: 1px solid #e5e7eb;
                display: flex;
                flex-direction: column;
                transition: .25s ease;
                position: sticky;
                top: 0;
                height: 100vh;
                z-index: 1000;
            }

            .sidebar.collapsed {
                width: 90px;
            }

            .sidebar-header {
                height: 72px;
                border-bottom: 1px solid #f1f5f9;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }

            .logo-box {
                width: 42px;
                height: 42px;
                border-radius: 14px;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-size: 18px;
            }

            .sidebar-menu {
                flex: 1;
                padding: 20px 16px;
            }

            .sidebar .nav-link {
                display: flex;
                align-items: center;
                gap: 14px;
                padding: 13px 14px;
                border-radius: 14px;
                color: #475569;
                font-weight: 500;
                margin-bottom: 10px;
                transition: .2s ease;
            }

            .sidebar .nav-link:hover {
                background: #f8fafc;
                color: #111827;
            }

            .sidebar .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

            .sidebar .nav-link i {
                font-size: 18px;
                min-width: 20px;
            }

            .sidebar-footer {
                padding: 20px;
                border-top: 1px solid #f1f5f9;
            }

            .avatar-admin {
                width: 44px;
                height: 44px;
                border-radius: 50%;
                background: #0d6efd;
                color: white;
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 700;
            }

            /* COLLAPSE */
            .sidebar.collapsed .menu-text,
            .sidebar.collapsed .brand-text,
            .sidebar.collapsed .user-info {
                display: none;
            }

            .sidebar.collapsed .nav-link {
                justify-content: center;
            }

            .sidebar.collapsed .sidebar-footer {
                display: flex;
                justify-content: center;
            }

            /* MAIN CONTENT */
            .main-content {
                flex: 1;
                min-width: 0;
            }

            .page-content {
                padding: 28px;
            }

            /* CARD */
            .stat-card {
                cursor: pointer;
                transition: .2s ease;
                border: 2px solid transparent;
                border-radius: 18px;
            }

            .stat-card:hover {
                transform: translateY(-3px);
            }

            .stat-card.active {
                border-color: #0d6efd;
            }

            /* TABLE */
            .company-logo {
                width: 42px;
                height: 42px;
                object-fit: cover;
                border-radius: 10px;
            }

            .table td {
                vertical-align: middle;
            }

            .table th {
                white-space: nowrap;
            }

            /* MOBILE */
            @media(max-width: 991px) {

                .sidebar {
                    position: fixed;
                    left: -100%;
                }

                .sidebar.show {
                    left: 0;
                }

                .main-content {
                    width: 100%;
                }

            }

            .sidebar-menu .nav-link.active {
                background: #eff6ff;
                color: #2563eb;
            }

        </style>


    </head>

    <body>
        <div class="admin-wrapper">

            <!-- SIDEBAR -->
            <%@ include file="./sidebar.jsp" %>

            <!-- MAIN -->
            <div class="main-content">

                <main class="page-content">
                    <div class="container mt-5">

                        <div class="card">

                            <div class="card-header">

                                <h3>Chi tiết người dùng</h3>

                            </div>

                            <div class="card-body">

                                <div class="text-center mb-4">

                                    <img src="${pageContext.request.contextPath}/${user.avatarUrl}"
                                         width="150"
                                         height="150"
                                         class="rounded-circle">

                                    <h2 class="mt-3">
                                        ${user.fullName}
                                    </h2>

                                    <p>
                                        @${user.username}
                                    </p>

                                </div>

                                <hr>

                                <div class="row">

                                    <div class="col-md-6">

                                        <p>
                                            <strong>Email:</strong>
                                            ${user.email}
                                        </p>

                                        <p>
                                            <strong>Số điện thoại:</strong>
                                            ${user.phoneNumber}
                                        </p>

                                        <p>
                                            <strong>Vai trò:</strong>
                                            ${user.role}
                                        </p>

                                        <p>
                                            <strong>Trạng thái:</strong>
                                            ${user.status}
                                        </p>

                                    </div>

                                    <div class="col-md-6">

                                        <p>
                                            <strong>Giới tính:</strong>
                                            ${user.gender}
                                        </p>

                                        <p>
                                            <strong>Ngày sinh:</strong>
                                            ${user.dateOfBirth}
                                        </p>

                                        <p>
                                            <strong>Tạo lúc:</strong>
                                            ${user.createdAtDisplay}
                                        </p>

                                        <p>
                                            <strong>Đăng nhập lần cuối:</strong>
                                            ${user.lastLoginAtDisplay}
                                        </p>

                                    </div>

                                </div>

                                <div class="mt-4">

                                    <a href="account"
                                       class="btn btn-secondary">

                                        Quay lại trang chính

                                    </a>



                                </div>

                            </div>

                        </div>

                    </div>
                </main>

            </div>

        </div>
        <%@ include file="./../public/notify.jsp" %> 
    </body>
</html>