<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
    <head>

        <meta charset="UTF-8">

        <title>
            Quản lý tin tuyển dụng
        </title>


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
            <jsp:include page="/view/recruiter/sidebar.jsp" />

            <!-- MAIN -->
            <div class="main-content">

                <main class="page-content">
                    <div class="job-container">

                        <!-- HEADER -->
                        <div>

                            <div>

                                <h1>Tạo tin tuyển dụng mới</h1>

                            </div>

                        </div>

                        <!-- SUCCESS MESSAGE -->
                        <c:if test="${not empty message}">
                            <div>
                                ${message}
                            </div>
                        </c:if>

                        <!-- COMPANY INFO -->
                        <div>

                            <div>

                                <label>Tên công ty</label>

                                <input type="text"
                                       value="${company.companyName}"
                                       readonly>

                            </div>

                            <div>

                                <label>Company Logo</label>

                                <img src="${company.logoUrl}"
                                     alt="Company Logo">

                            </div>

                        </div>

                        <!-- FORM -->
                        <form id="createForm"
                              action="${pageContext.request.contextPath}/createjob"
                              method="post">

                            <!-- ROW 1 -->
                            <div >
                                <div>
                                    <label>tiêu đề</label>
                                    <input type="text"
                                           name="job_title"
                                           placeholder="Frontend Developer"
                                           required>
                                </div>
                                <div>
                                    <label>Cấp bậc công việc</label>
                                    <select name="level">
                                        <option value="INTERN">Intern</option>
                                        <option value="FRESHER">Fresher</option>
                                        <option value="JUNIOR">Junior</option>
                                        <option value="MIDDLE">Middle</option>
                                        <option value="SENIOR">Senior</option>
                                        <option value="LEADER">Leader</option>
                                        <option value="TEAM_LEADER">Team Leader</option>
                                        <option value="MANAGER">Manager</option>
                                        <option value="DIRECTOR">Director</option>
                                    </select>
                                </div>
                                <div>
                                    <label>Expired Date</label>
                                    <input type="date"
                                           name="expired_at"
                                           required>
                                </div>
                            </div>

                            <!-- LOCATION -->
                            <div>
                                <div>
                                    <label>Tỉnh/Thành phố</label>
                                    <select id="city"
                                            name="location"
                                            required>
                                        <option value="">Chọn tỉnh</option>
                                    </select>
                                </div>
                            </div>

                            <!-- SALARY -->
                            <div>
                                <h3>Lương</h3>
                                <div>                        
                                    <label >
                                        <input type="radio" name="salary" value="UNDER_10_MILLION">
                                        <span>Dưới 10 triệu</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="salary" value="FROM_10_TO_15_MILLION">
                                        <span>10 - 15 triệu</span>
                                    </label>
                                    <label >
                                        <input type="radio" name="salary" value="FROM_15_TO_20_MILLION">
                                        <span>15 - 20 triệu</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="salary" value="FROM_20_TO_25_MILLION">
                                        <span>20 - 25 triệu</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="salary" value="FROM_25_TO_30_MILLION">
                                        <span>25 - 30 triệu</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="salary" value="FROM_30_TO_50_MILLION">
                                        <span>30 - 50 triệu</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="salary" value="OVER_50_MILLION">
                                        <span>Above 50 triệu</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="salary" value="NEGOTIABLE">
                                        <span>Có thể thương lượng</span>
                                    </label>
                                </div>
                            </div>

                            <!-- EXPERIENCE -->
                            <div>
                                <h3>Kinh nghiệm</h3>
                                <div>
                                    <label>
                                        <input type="radio" name="experience" value="NO_EXPERIENCE" checked>
                                        <span>Không kinh nghiệm</span>
                                    </label>
                                    <label >
                                        <input type="radio" name="experience" value="UNDER_1_YEAR">
                                        <span>Dưới 1 năm</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="experience" value="ONE_YEAR">
                                        <span>1 năm</span>
                                    </label>
                                    <label >
                                        <input type="radio" name="experience" value="TWO_YEARS">
                                        <span>2 năm</span>
                                    </label>
                                    <label>
                                        <input type="radio" name="experience" value="THREE_YEARS">
                                        <span>3 năm</span>
                                    </label>
                                    <label >
                                        <input type="radio" name="experience" value="FOUR_YEARS">
                                        <span>4 năm</span>
                                    </label>
                                    <label >
                                        <input type="radio" name="experience" value="FIVE_YEARS">
                                        <span>5 năm</span>
                                    </label>
                                    <label >
                                        <input type="radio" name="experience" value="OVER_5_YEARS">
                                        <span>trên 5 năm</span>
                                    </label>
                                </div>
                            </div>

                            <!-- QUANTITY -->
                            <div >
                                <div >
                                    <label>Số lượng</label>
                                    <input type="text"
                                           name="quantity"
                                           inputmode="numeric"
                                           pattern="[0-9]+"
                                           placeholder="Nhập số lượng"
                                           required>
                                </div>
                            </div>

                            <!-- CONTACT -->
                            <div >
                                <div >
                                    <label>Số điện thoại liên hệ</label>
                                    <input type="text" value="${company.phoneNumber}" readonly>
                                </div>
                            </div>

                            <!-- DESCRIPTION -->
                            <div >
                                <label>Mô tả công việc</label>
                                <textarea name="description"

                                          placeholder="Enter job description here..."></textarea>
                            </div>

                            <!-- REQUIREMENTS -->
                            <div >
                                <label>Những yêu cầu</label>
                                <textarea name="requirements"

                                          placeholder="Enter job requirements here..."></textarea>
                            </div>

                            <!-- BENEFITS -->
                            <div>
                                <label>Những lợi ích</label>
                                <textarea name="benefits"

                                          placeholder="Enter benefits here..."></textarea>
                            </div>

                            <!-- BUTTONS -->
                            <div >
                                <button type="submit" name="action" value="add" >Add To List</button>
                                <button type="submit" >Submit For Review</button>
                                <button type="reset" >Reset</button>
                                <a href="${pageContext.request.contextPath}/recruiter/job-list"
                                   >
                                    Cancel
                                </a>
                            </div>
                        </form>
                    </div>


                </main>
            </div>
        </div>
        <%@ include file="./../public/notify.jsp" %>                                           
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            function toggleSidebar() {
                const sidebar = document.getElementById("sidebar");
                const icon = document.getElementById("collapseIcon");
                sidebar.classList.toggle("collapsed");
                if (sidebar.classList.contains("collapsed")) {
                    icon.classList.remove("bi-chevron-left");
                    icon.classList.add("bi-chevron-right");
                } else {
                    icon.classList.remove("bi-chevron-right");
                    icon.classList.add("bi-chevron-left");
                }
            }
        </script>
        <script>

            const citySelect = document.getElementById("city");
            window.onload = async () => {
                try {
                    const response =
                            await fetch("https://esgoo.net/api-tinhthanh/1/0.htm");
                    const data = await response.json();

                    citySelect.innerHTML = '<option value="">Select Province</option>';

                    data.data.forEach(province => {

                        const option =
                                document.createElement("option");

                        option.value =
                                province.full_name;

                        option.textContent =
                                province.full_name;

                        citySelect.appendChild(option);

                    });

                } catch (e) {

                    console.error(
                            "LOAD PROVINCES ERROR", e);
                }
            };

        </script>

    </body>
</html>