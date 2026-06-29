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
<link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/sidebar.css">
        <style>

            
/* USER DETAIL PAGE */
.user-detail-container {
    max-width: 1100px;
    margin: 0 auto;
}

.user-detail-card {
    border: none;
    border-radius: 26px;
    overflow: hidden;
    background: #ffffff;
    box-shadow: 0 20px 45px rgba(15, 23, 42, 0.10);
}

.user-detail-header {
    position: relative;
    padding: 36px 40px 90px;
    background: linear-gradient(135deg, #2563eb 0%, #0ea5e9 45%, #38bdf8 100%);
    color: white;
}

.user-detail-header::after {
    content: "";
    position: absolute;
    inset: 0;
    background:
        radial-gradient(circle at top right, rgba(255,255,255,.35), transparent 35%),
        radial-gradient(circle at bottom left, rgba(255,255,255,.18), transparent 30%);
}

.user-detail-title {
    position: relative;
    z-index: 1;
}

.user-detail-title h3 {
    margin: 0;
    font-weight: 800;
    letter-spacing: .3px;
}

.user-detail-title p {
    margin: 8px 0 0;
    opacity: .9;
}

.profile-box {
    position: relative;
    margin: -70px 36px 0;
    padding: 30px;
    background: white;
    border-radius: 24px;
    box-shadow: 0 16px 35px rgba(15, 23, 42, 0.12);
    z-index: 2;
}

.profile-avatar {
    width: 150px;
    height: 150px;
    border-radius: 50%;
    object-fit: cover;
    border: 6px solid #ffffff;
    box-shadow: 0 12px 30px rgba(37, 99, 235, .28);
    background: #f1f5f9;
}

.profile-name {
    font-size: 30px;
    font-weight: 800;
    color: #0f172a;
    margin-top: 18px;
    margin-bottom: 4px;
}

.profile-username {
    color: #64748b;
    font-size: 16px;
    margin-bottom: 14px;
}

.role-badge,
.status-badge {
    display: inline-flex;
    align-items: center;
    gap: 7px;
    padding: 8px 14px;
    border-radius: 999px;
    font-weight: 700;
    font-size: 13px;
    margin: 4px;
}

.role-badge {
    background: #eff6ff;
    color: #2563eb;
}

.status-badge {
    background: #ecfdf5;
    color: #059669;
}

.user-info-section {
    padding: 30px 36px 36px;
}

.info-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
}

.info-item {
    display: flex;
    align-items: flex-start;
    gap: 14px;
    padding: 18px;
    border-radius: 18px;
    background: #f8fafc;
    border: 1px solid #e5e7eb;
    transition: .2s ease;
}

.info-item:hover {
    transform: translateY(-3px);
    background: #ffffff;
    box-shadow: 0 12px 25px rgba(15, 23, 42, 0.08);
}

.info-icon {
    width: 44px;
    height: 44px;
    border-radius: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #eff6ff;
    color: #2563eb;
    font-size: 18px;
    flex-shrink: 0;
}

.info-content label {
    display: block;
    color: #64748b;
    font-size: 13px;
    font-weight: 700;
    margin-bottom: 5px;
}

.info-content span {
    color: #0f172a;
    font-size: 16px;
    font-weight: 600;
    word-break: break-word;
}

.detail-actions {
    padding: 0 36px 36px;
    display: flex;
    justify-content: flex-start;
}

.btn-back-detail {
    border: none;
    border-radius: 14px;
    padding: 12px 20px;
    background: #0f172a;
    color: white;
    font-weight: 700;
    text-decoration: none;
    transition: .2s ease;
    box-shadow: 0 10px 22px rgba(15, 23, 42, .18);
}

.btn-back-detail:hover {
    transform: translateY(-2px);
    background: #1e293b;
    color: white;
}

@media(max-width: 768px) {
    .user-detail-header {
        padding: 28px 24px 80px;
    }

    .profile-box {
        margin: -60px 18px 0;
        padding: 24px 18px;
    }

    .info-grid {
        grid-template-columns: 1fr;
    }

    .user-info-section,
    .detail-actions {
        padding-left: 18px;
        padding-right: 18px;
    }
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
                   <div class="user-detail-container">

    <div class="user-detail-card">

        <div class="user-detail-header">

            <div class="user-detail-title">
                <h3>
                    <i class="bi bi-person-vcard me-2"></i>
                    Chi tiết người dùng
                </h3>

                <p>
                    Xem thông tin tài khoản, trạng thái và lịch sử đăng nhập của người dùng
                </p>
            </div>

        </div>

        <div class="profile-box text-center">

            <img src="${pageContext.request.contextPath}/${detailUser.avatarUrl}"
                 class="profile-avatar"
                 alt="Avatar người dùng">

            <h2 class="profile-name">
                ${detailUser.fullName}
            </h2>

            <p class="profile-username">
                @${detailUser.username}
            </p>

            <div>
                <span class="role-badge">
                    <i class="bi bi-person-badge"></i>
                    ${detailUser.role}
                </span>

                <span class="status-badge">
                    <i class="bi bi-check-circle-fill"></i>
                    ${detailUser.status}
                </span>
            </div>

        </div>

        <div class="user-info-section">

            <div class="info-grid">

                <div class="info-item">
                    <div class="info-icon">
                        <i class="bi bi-envelope"></i>
                    </div>

                    <div class="info-content">
                        <label>Email</label>
                        <span>${detailUser.email}</span>
                    </div>
                </div>

                <div class="info-item">
                    <div class="info-icon">
                        <i class="bi bi-telephone"></i>
                    </div>

                    <div class="info-content">
                        <label>Số điện thoại</label>
                        <span>${detailUser.phoneNumber}</span>
                    </div>
                </div>

                <div class="info-item">
                    <div class="info-icon">
                        <i class="bi bi-gender-ambiguous"></i>
                    </div>

                    <div class="info-content">
                        <label>Giới tính</label>
                        <span>${detailUser.gender}</span>
                    </div>
                </div>

                <div class="info-item">
                    <div class="info-icon">
                        <i class="bi bi-calendar-heart"></i>
                    </div>

                    <div class="info-content">
                        <label>Ngày sinh</label>
                        <span>${detailUser.dateOfBirth}</span>
                    </div>
                </div>

                <div class="info-item">
                    <div class="info-icon">
                        <i class="bi bi-clock-history"></i>
                    </div>

                    <div class="info-content">
                        <label>Tạo lúc</label>
                        <span>${detailUser.createdAtDisplay}</span>
                    </div>
                </div>

                <div class="info-item">
                    <div class="info-icon">
                        <i class="bi bi-box-arrow-in-right"></i>
                    </div>

                    <div class="info-content">
                        <label>Đăng nhập lần cuối</label>
                        <span>${detailUser.lastLoginAtDisplay}</span>
                    </div>
                </div>

            </div>

        </div>

        <div class="detail-actions">

            <a href="${pageContext.request.contextPath}/admin/account"
               class="btn-back-detail">

                <i class="bi bi-arrow-left me-2"></i>
                Quay lại trang chính

            </a>

        </div>

    </div>

</div>
                </main>

            </div>

        </div>
        <%@ include file="./../public/notify.jsp" %> 
    </body>
</html>
