<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/admindashboard.css" rel="stylesheet">
    <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/sidebar.css">
       
</head>

<body>

<div class="admin-wrapper">

            <%@ include file="./sidebar.jsp" %>

            <div class="main-content">

                <main class="page-content">
                    
<div class="admin-content">

    <div class="dashboard-header">
        <div>
            <h1 class="dashboard-title">Dashboard</h1>
            <div class="dashboard-subtitle">Tổng quan hoạt động hệ thống tuyển dụng</div>
        </div>

        <div class="header-right">
            <span>28/06/2026</span>
            <button class="refresh-btn">
                <i class="bi bi-arrow-clockwise"></i>
                Làm mới
            </button>
            <div class="bell-wrap">
                <i class="bi bi-bell"></i>
                <span class="bell-dot"></span>
            </div>
        </div>
    </div>

    <div class="dashboard-body">

        <!-- STAT CARDS -->
        <div class="stat-grid">

            <div class="stat-card">
                <div class="stat-change up">↗ +3.2%</div>
                <div class="stat-icon bg-blue">
                    <i class="bi bi-people"></i>
                </div>
                <div class="stat-value">14,382</div>
                <div class="stat-label">Tổng tài khoản</div>
            </div>

            <div class="stat-card">
                <div class="stat-change up">↗ +1.8%</div>
                <div class="stat-icon bg-purple">
                    <i class="bi bi-building"></i>
                </div>
                <div class="stat-value">2,841</div>
                <div class="stat-label">Nhà tuyển dụng</div>
            </div>

            <div class="stat-card">
                <div class="stat-change up">↗ +4.1%</div>
                <div class="stat-icon bg-green">
                    <i class="bi bi-person-check"></i>
                </div>
                <div class="stat-value">11,541</div>
                <div class="stat-label">Ứng viên</div>
            </div>

            <div class="stat-card">
                <div class="stat-change down">- 2.4%</div>
                <div class="stat-icon bg-red">
                    <i class="bi bi-x-circle"></i>
                </div>
                <div class="stat-value">58</div>
                <div class="stat-label">Tài khoản bị cấm</div>
            </div>

            <div class="stat-card">
                <div class="stat-change up">↗ +0.9%</div>
                <div class="stat-icon bg-purple">
                    <i class="bi bi-buildings"></i>
                </div>
                <div class="stat-value">1,204</div>
                <div class="stat-label">Tổng công ty</div>
            </div>

            <div class="stat-card">
                <div class="stat-change warning-text">Mới hôm nay</div>
                <div class="stat-icon bg-orange">
                    <i class="bi bi-clock"></i>
                </div>
                <div class="stat-value">24</div>
                <div class="stat-label">Công ty chờ duyệt</div>
            </div>

            <div class="stat-card">
                <div class="stat-change up">↗ +5.7%</div>
                <div class="stat-icon bg-cyan">
                    <i class="bi bi-layout-text-sidebar"></i>
                </div>
                <div class="stat-value">1,681</div>
                <div class="stat-label">Tổng tin tuyển dụng</div>
            </div>

            <div class="stat-card">
                <div class="stat-change warning-text">Cần xử lý</div>
                <div class="stat-icon bg-orange">
                    <i class="bi bi-exclamation-circle"></i>
                </div>
                <div class="stat-value">38</div>
                <div class="stat-label">Tin chờ duyệt</div>
            </div>

        </div>

        <!-- CHART + TODO -->
        <div class="dashboard-row">

            <div class="panel-card">
                <div class="d-flex justify-content-between align-items-center">
                    <div class="panel-title">Tăng trưởng người dùng</div>
                    <a href="#" class="panel-link">Chi tiết <i class="bi bi-chevron-right"></i></a>
                </div>

                <div class="fake-chart">
                    <div class="chart-line">
                        <svg viewBox="0 0 700 140" preserveAspectRatio="none">
                            <polyline
                                points="0,110 110,85 220,65 340,45 470,20 600,-5 700,-20"
                                fill="none"
                                stroke="#0891b2"
                                stroke-width="4"
                                stroke-linecap="round"
                            />
                            <circle cx="220" cy="65" r="5" fill="#2563eb"/>
                        </svg>
                    </div>
                </div>

                <div class="chart-months">
                    <span>T1</span>
                    <span>T2</span>
                    <span>T3</span>
                    <span>T4</span>
                    <span>T5</span>
                    <span>T6</span>
                    <span>T7</span>
                </div>

                <div class="chart-legend">
                    <span><i class="legend-dot" style="background:#2563eb"></i>Ứng viên</span>
                    <span><i class="legend-dot" style="background:#0891b2"></i>Nhà tuyển dụng</span>
                </div>
            </div>

            <div class="panel-card">
                <div class="panel-title">Việc cần xử lý</div>

                <div class="todo-list">
                    <div class="todo-item">
                        <div class="todo-left">
                            <div class="todo-icon" style="background:#fff7ed; color:#ea580c;">
                                <i class="bi bi-building"></i>
                            </div>
                            <div class="todo-title">Công ty chờ duyệt</div>
                        </div>
                        <div>
                            <span class="todo-number">24</span>
                            <i class="bi bi-chevron-right"></i>
                        </div>
                    </div>

                    <div class="todo-item">
                        <div class="todo-left">
                            <div class="todo-icon" style="background:#eff6ff; color:#2563eb;">
                                <i class="bi bi-briefcase"></i>
                            </div>
                            <div class="todo-title">Tin tuyển dụng chờ duyệt</div>
                        </div>
                        <div>
                            <span class="todo-number">38</span>
                            <i class="bi bi-chevron-right"></i>
                        </div>
                    </div>

                    <div class="todo-item">
                        <div class="todo-left">
                            <div class="todo-icon" style="background:#f5f3ff; color:#7c3aed;">
                                <i class="bi bi-file-earmark-text"></i>
                            </div>
                            <div class="todo-title">Bài đăng chờ duyệt</div>
                        </div>
                        <div>
                            <span class="todo-number">18</span>
                            <i class="bi bi-chevron-right"></i>
                        </div>
                    </div>

                    <div class="todo-item">
                        <div class="todo-left">
                            <div class="todo-icon" style="background:#fef2f2; color:#ef4444;">
                                <i class="bi bi-exclamation-circle"></i>
                            </div>
                            <div class="todo-title">Tin sắp hết hạn</div>
                        </div>
                        <div>
                            <span class="todo-number">5</span>
                            <i class="bi bi-chevron-right"></i>
                        </div>
                    </div>
                </div>
            </div>

        </div>

        <!-- DONUT + PACKAGE -->
        <div class="dashboard-row-2">

            <div class="panel-card">
                <div class="panel-title">Trạng thái tin tuyển dụng</div>

                <div class="donut-wrap">
                    <div class="donut"></div>

                    <div class="status-list">
                        <div class="status-row">
                            <div class="status-name">
                                <span class="legend-dot" style="background:#2563eb"></span>
                                Đang hoạt động
                            </div>
                            <div class="status-value">1,284</div>
                            <div class="status-percent">76%</div>
                        </div>

                        <div class="status-row">
                            <div class="status-name">
                                <span class="legend-dot" style="background:#f59e0b"></span>
                                Chờ duyệt
                            </div>
                            <div class="status-value">38</div>
                            <div class="status-percent">2%</div>
                        </div>

                        <div class="status-row">
                            <div class="status-name">
                                <span class="legend-dot" style="background:#94a3b8"></span>
                                Hết hạn
                            </div>
                            <div class="status-value">312</div>
                            <div class="status-percent">19%</div>
                        </div>

                        <div class="status-row">
                            <div class="status-name">
                                <span class="legend-dot" style="background:#ef4444"></span>
                                Bị từ chối
                            </div>
                            <div class="status-value">47</div>
                            <div class="status-percent">3%</div>
                        </div>

                        <div class="status-total">
                            <span>Tổng cộng</span>
                            <span>1,681</span>
                        </div>
                    </div>
                </div>
            </div>

            <div class="panel-card">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <div class="panel-title mb-0">Gói đăng ký & lượt mua</div>
                    <a href="#" class="panel-link">Xem thêm <i class="bi bi-chevron-right"></i></a>
                </div>

                <div class="package-tabs">
                    <div class="package-box">
                        <div class="package-value">3</div>
                        <div class="package-label">Tổng gói</div>
                    </div>

                    <div class="package-box blue">
                        <div class="package-value">1,165</div>
                        <div class="package-label">Lượt mua</div>
                    </div>

                    <div class="package-box green">
                        <div class="package-value">786M</div>
                        <div class="package-label">Doanh thu</div>
                    </div>
                </div>

                <div class="package-row">
                    <span class="package-money">168.4Mđ</span>
                    <strong>Gói Cơ bản</strong>
                    <span>842 lượt mua</span>
                </div>

                <div class="package-row">
                    <span class="package-money">351.0Mđ</span>
                    <strong>Gói Doanh nghiệp</strong>
                    <span>234 lượt mua</span>
                </div>

                <div class="package-row">
                    <span class="package-money">267.0Mđ</span>
                    <strong>Gói Premium</strong>
                    <span>89 lượt mua</span>
                </div>
            </div>

        </div>

        <!-- LATEST JOB TABLE -->
        <div class="table-card">
            <div class="table-header">
                <div class="panel-title mb-0">Tin tuyển dụng mới nhất</div>
                <a href="#" class="panel-link">Xem tất cả <i class="bi bi-chevron-right"></i></a>
            </div>

            <table class="dashboard-table">
                <thead>
                <tr>
                    <th>Tên công việc</th>
                    <th>Công ty</th>
                    <th>Số lượng</th>
                    <th>Ngày tạo</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
                </thead>

                <tbody>
                <tr>
                    <td class="job-title">Senior Frontend Engineer</td>
                    <td class="muted">Tiki Corporation</td>
                    <td>3</td>
                    <td class="muted">28/06/2026</td>
                    <td><span class="badge-soft badge-active">Hoạt động</span></td>
                    <td>
                        <div class="action-icons">
                            <i class="bi bi-eye"></i>
                            <i class="bi bi-three-dots"></i>
                        </div>
                    </td>
                </tr>

                <tr>
                    <td class="job-title">Product Manager</td>
                    <td class="muted">VNG Cloud</td>
                    <td>1</td>
                    <td class="muted">28/06/2026</td>
                    <td><span class="badge-soft badge-pending">Chờ duyệt</span></td>
                    <td>
                        <div class="action-icons">
                            <i class="bi bi-eye"></i>
                            <i class="bi bi-check-circle"></i>
                            <i class="bi bi-x-circle"></i>
                            <i class="bi bi-three-dots"></i>
                        </div>
                    </td>
                </tr>

                <tr>
                    <td class="job-title">Data Analyst</td>
                    <td class="muted">MoMo E-Wallet</td>
                    <td>5</td>
                    <td class="muted">27/06/2026</td>
                    <td><span class="badge-soft badge-active">Hoạt động</span></td>
                    <td>
                        <div class="action-icons">
                            <i class="bi bi-eye"></i>
                            <i class="bi bi-three-dots"></i>
                        </div>
                    </td>
                </tr>

                <tr>
                    <td class="job-title">DevOps Engineer</td>
                    <td class="muted">FPT Software</td>
                    <td>2</td>
                    <td class="muted">27/06/2026</td>
                    <td><span class="badge-soft badge-pending">Chờ duyệt</span></td>
                    <td>
                        <div class="action-icons">
                            <i class="bi bi-eye"></i>
                            <i class="bi bi-check-circle"></i>
                            <i class="bi bi-x-circle"></i>
                            <i class="bi bi-three-dots"></i>
                        </div>
                    </td>
                </tr>

                <tr>
                    <td class="job-title">UI/UX Designer</td>
                    <td class="muted">Shopee Vietnam</td>
                    <td>2</td>
                    <td class="muted">26/06/2026</td>
                    <td><span class="badge-soft badge-active">Hoạt động</span></td>
                    <td>
                        <div class="action-icons">
                            <i class="bi bi-eye"></i>
                            <i class="bi bi-three-dots"></i>
                        </div>
                    </td>
                </tr>

                <tr>
                    <td class="job-title">Backend Java Developer</td>
                    <td class="muted">Techcombank</td>
                    <td>4</td>
                    <td class="muted">26/06/2026</td>
                    <td><span class="badge-soft badge-expired">Hết hạn</span></td>
                    <td>
                        <div class="action-icons">
                            <i class="bi bi-eye"></i>
                            <i class="bi bi-three-dots"></i>
                        </div>
                    </td>
                </tr>
                </tbody>
            </table>
        </div>

        <!-- COMPANY + POST -->
        <div class="two-tables">

            <div class="table-card mt-0">
                <div class="table-header">
                    <div class="panel-title mb-0">Công ty mới đăng ký</div>
                    <a href="#" class="panel-link">Xem tất cả <i class="bi bi-chevron-right"></i></a>
                </div>

                <table class="dashboard-table">
                    <thead>
                    <tr>
                        <th>Tên công ty</th>
                        <th>Email</th>
                        <th>Trạng thái</th>
                        <th>Hành động</th>
                    </tr>
                    </thead>

                    <tbody>
                    <tr>
                        <td class="job-title">Grab Vietnam</td>
                        <td class="muted">hr@grab.vn</td>
                        <td><span class="badge-soft badge-pending">Chờ duyệt</span></td>
                        <td>
                            <div class="action-icons">
                                <i class="bi bi-check-circle"></i>
                                <i class="bi bi-x-circle"></i>
                            </div>
                        </td>
                    </tr>

                    <tr>
                        <td class="job-title">NashTech Global</td>
                        <td class="muted">talent@nashtech.com</td>
                        <td><span class="badge-soft badge-active">Đã duyệt</span></td>
                        <td>
                            <div class="action-icons">
                                <i class="bi bi-eye"></i>
                            </div>
                        </td>
                    </tr>

                    <tr>
                        <td class="job-title">KMS Technology</td>
                        <td class="muted">jobs@kms-tech.com</td>
                        <td><span class="badge-soft badge-pending">Chờ duyệt</span></td>
                        <td>
                            <div class="action-icons">
                                <i class="bi bi-check-circle"></i>
                                <i class="bi bi-x-circle"></i>
                            </div>
                        </td>
                    </tr>
                    </tbody>
                </table>
            </div>

            <div class="table-card mt-0">
                <div class="table-header">
                    <div class="panel-title mb-0">Bài đăng cộng đồng mới</div>
                    <a href="#" class="panel-link">Xem tất cả <i class="bi bi-chevron-right"></i></a>
                </div>

                <table class="dashboard-table">
                    <thead>
                    <tr>
                        <th>Tiêu đề</th>
                        <th>Tác giả</th>
                        <th>Trạng thái</th>
                    </tr>
                    </thead>

                    <tbody>
                    <tr>
                        <td class="job-title">Chia sẻ kinh nghiệm phỏng vấn tại...</td>
                        <td class="muted">Nguyễn Minh Tuấn</td>
                        <td><span class="badge-soft badge-pending">Chờ duyệt</span></td>
                    </tr>

                    <tr>
                        <td class="job-title">Review công ty FSOFT sau 2 năm...</td>
                        <td class="muted">Trần Thị Lan Anh</td>
                        <td><span class="badge-soft badge-active">Đã duyệt</span></td>
                    </tr>

                    <tr>
                        <td class="job-title">Tips viết CV cho fresher ngành IT</td>
                        <td class="muted">Lê Quang Hưng</td>
                        <td><span class="badge-soft badge-pending">Chờ duyệt</span></td>
                    </tr>
                    </tbody>
                </table>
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