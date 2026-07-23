<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn"
           uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Quản lý tin tuyển dụng</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css" rel="stylesheet">
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/tom-select/dist/css/tom-select.bootstrap5.min.css" rel="stylesheet">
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

            /* Custom form styling */
            .form-section-title {
                font-size: 1.1rem;
                font-weight: 600;
                color: #334155;
                margin-bottom: 1rem;
                padding-bottom: 0.5rem;
                border-bottom: 1px solid #e2e8f0;
            }

            .radio-grid {
                display: grid;
                grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
                gap: 12px;
            }
        </style>
    </head>

    <body>
        <div class="admin-wrapper">

            <jsp:include page="/view/recruiter/sidebar.jsp" />

            <div class="main-content">
                <main class="page-content">
                    <div class="job-container container-fluid px-0">

                        <div class="d-flex align-items-center justify-content-between mb-4">
                            <div>
                                <h2 class="h3 mb-1 text-gray-800 fw-bold">Tạo tin tuyển dụng mới</h2>
                                <p class="text-muted mb-0">Điền các thông tin chi tiết để đăng bài tuyển dụng</p>
                            </div>
                        </div>

                        <c:if test="${not empty message}">
                            <div class="alert alert-success alert-dismissible fade show shadow-sm border-0" role="alert">
                                <i class="bi bi-check-circle-fill me-2"></i> ${message}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <div class="card shadow-sm border-0 rounded-4">
                            <div class="card-body p-4 p-lg-5">
                                <c:if test="${not empty error}">
                                    <div class="alert alert-danger">
                                        ${error}
                                    </div>
                                </c:if>

                                <script>
                                    document
                                            .getElementById("createForm")
                                            .addEventListener(
                                                    "submit",
                                                    function (e) {

                                                        const validDate =
                                                                validateDeadline();

                                                        const validQuantity =
                                                                quantityError.innerText === "";

                                                        if (!validDate || !validQuantity) {

                                                            e.preventDefault();
                                                        }
                                                    }
                                            );
                                </script>

                                <form id="createForm" action="${pageContext.request.contextPath}/recruiter/createjob" method="post">

                                    <div class="form-section-title mt-0"><i class="bi bi-info-circle me-2"></i>Thông tin chung</div>
                                    <div class="row g-4 mb-4">
                                        <div class="col-md-6">
                                            <label class="form-label fw-medium text-dark">Tiêu đề công việc <span class="text-danger">*</span></label>
                                            <input type="text" class="form-control form-control-lg fs-6" name="job_title" placeholder="VD: Frontend Developer" value="${param.job_title}" required>
                                        </div>

                                        <div class="col-md-6">
                                            <label class="form-label fw-medium text-dark">
                                                Cấp bậc công việc
                                            </label>

                                            <select class="form-select form-select-lg fs-6"
                                                    name="level">

                                                <option value="INTERN"
                                                        ${empty param.level || param.level == 'INTERN' ? 'selected' : ''}>
                                                    Intern
                                                </option>

                                                <option value="FRESHER"
                                                        ${param.level == 'FRESHER' ? 'selected' : ''}>
                                                    Fresher
                                                </option>

                                                <option value="JUNIOR"
                                                        ${param.level == 'JUNIOR' ? 'selected' : ''}>
                                                    Junior
                                                </option>

                                                <option value="MIDDLE"
                                                        ${param.level == 'MIDDLE' ? 'selected' : ''}>
                                                    Middle
                                                </option>

                                                <option value="SENIOR"
                                                        ${param.level == 'SENIOR' ? 'selected' : ''}>
                                                    Senior
                                                </option>

                                                <option value="LEADER"
                                                        ${param.level == 'LEADER' ? 'selected' : ''}>
                                                    Leader
                                                </option>

                                                <option value="TEAM_LEADER"
                                                        ${param.level == 'TEAM_LEADER' ? 'selected' : ''}>
                                                    Team Leader
                                                </option>

                                                <option value="MANAGER"
                                                        ${param.level == 'MANAGER' ? 'selected' : ''}>
                                                    Manager
                                                </option>

                                                <option value="DIRECTOR"
                                                        ${param.level == 'DIRECTOR' ? 'selected' : ''}>
                                                    Director
                                                </option>

                                            </select>
                                        </div>

                                        <div class="col-md-4">
                                            <label class="form-label fw-medium text-dark">Tỉnh/Thành phố <span class="text-danger">*</span></label>
                                            <select id="city" class="form-select" name="location" required>
                                                <option value="">Chọn tỉnh</option>
                                            </select>
                                        </div>

                                        <div class="col-md-4">
                                            <label class="form-label fw-medium text-dark">
                                                Số lượng tuyển <span class="text-danger">*</span>
                                            </label>

                                            <input type="text"
                                                   id="quantity"
                                                   class="form-control"
                                                   name="quantity"
                                                   min="1"
                                                   placeholder="Nhập số lượng"
                                                   value="${param.quantity}"
                                                   required>

                                            <small id="quantityError"
                                                   class="text-danger"></small>
                                        </div>

                                        <div class="col-md-4">
                                            <label class="form-label fw-medium text-dark">
                                                Hạn nộp hồ sơ
                                                <span class="text-danger">*</span>
                                            </label>

                                            <input type="date"
                                                   id="expiredAt"
                                                   class="form-control"
                                                   value="${not empty invalidDate
                                                            ? invalidDate
                                                            : job.expiredAt.toLocalDate()}"
                                                   name="expired_at"
                                                   max="2040-12-31"
                                                   required>

                                            <small id="expiredAtError"
                                                   class="text-danger"></small>
                                        </div>
                                    </div>
                                    <label class="form-label fw-bold">
                                        Kĩ năng
                                    </label>

                                    <select
                                        id="skills"
                                        multiple
                                        class="form-select"
                                        name="skills">

                                        <c:forEach items="${skills}" var="s">

                                            <c:set var="checked" value="false"/>

                                            <c:forEach items="${selectedSkills}" var="selected">

                                                <c:if test="${selected eq s.skillId}">
                                                    <c:set var="checked" value="true"/>
                                                </c:if>

                                            </c:forEach>

                                            <option value="${s.skillId}"
                                                    data-category-type="${s.categoryType}"
                                                    <c:if test="${checked}">
                                                        selected="selected"
                                                    </c:if>>
                                                ${s.name}
                                            </option>

                                        </c:forEach>

                                    </select>
                                    <div class="p-3 mt-3 bg-light rounded-3 border" id="matchingImportancePanel">
                                        <div class="fw-semibold text-primary mb-1">
                                            <i class="bi bi-sliders me-1"></i>Tiêu chí Quan Trọng
                                        </div>
                                        <small class="text-muted d-block mb-3">Tiêu chí quan trọng sẽ có trọng số cao hơn và được đánh giá nghiêm ngặt hơn.</small>
                                        <div class="row g-2">
                                            <div class="col-md-6"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="technicalImportant" name="technical_important" ${job.technicalImportant ? 'checked' : ''}><label class="form-check-label" for="technicalImportant" title="Chỉ bật khi có kỹ năng kỹ thuật yêu cầu">Kỹ năng kỹ thuật là tiêu chí quan trọng</label></div></div>
                                            <div class="col-md-6"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="experienceImportant" name="experience_important" ${job.experienceImportant ? 'checked' : ''}><label class="form-check-label" for="experienceImportant">Kinh nghiệm là tiêu chí quan trọng</label></div></div>

                                            <div class="col-md-6"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="projectImportant" name="project_important" ${job.projectImportant ? 'checked' : ''}><label class="form-check-label" for="projectImportant" title="Chỉ bật khi có kỹ năng kỹ thuật hoặc ngoại ngữ">Kinh nghiệm dự án là tiêu chí quan trọng</label></div></div>
                                            <div class="col-md-6"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="educationImportant" name="education_important" ${job.educationImportant ? 'checked' : ''}><label class="form-check-label" for="educationImportant" title="Chỉ bật khi JD có yêu cầu học vấn hoặc chuyên ngành">Học vấn là tiêu chí quan trọng</label></div></div>

                                            <div class="col-md-6"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="projectImportant" name="project_important" ${job.projectImportant ? 'checked' : ''}><label class="form-check-label" for="projectImportant" title="Chỉ bật khi Yêu cầu ứng viên có yêu cầu kinh nghiệm dự án">Kinh nghiệm dự án là tiêu chí quan trọng</label></div></div>
                                            <div class="col-md-6" id="educationImportanceOption"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="educationImportant" name="education_important" ${job.educationImportant && not empty param.education && param.education != 'NO_REQUIREMENT' ? 'checked' : ''} ${empty param.education || param.education == 'NO_REQUIREMENT' ? 'disabled' : ''}><label class="form-check-label" for="educationImportant" title="Chỉ bật khi tin tuyển dụng có yêu cầu học vấn">Học vấn là tiêu chí quan trọng</label></div></div>

                                            <div class="col-md-6"><div class="form-check"><input class="form-check-input matching-importance" type="checkbox" id="languageImportant" name="language_important" ${job.languageImportant ? 'checked' : ''}><label class="form-check-label" for="languageImportant" title="Chỉ bật khi có yêu cầu ngoại ngữ">Ngoại ngữ là tiêu chí quan trọng</label></div></div>
                                        </div>
                                    </div>
                                    <div class="form-section-title mt-5"><i class="bi bi-wallet2 me-2"></i>Lương, Kinh nghiệm & Học vấn</div>
                                    <div class="row g-4 mb-4">

                                        <div class="col-xl-4">
                                            <div class="p-4 bg-light rounded-3 border h-100">

                                                <label class="form-label fw-bold text-primary mb-3">
                                                    Mức lương đề nghị
                                                </label>

                                                <div class="radio-grid">

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal1"
                                                               value="UNDER_10_MILLION"
                                                               ${empty param.salary || param.salary == 'UNDER_10_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal1">
                                                            Dưới 10 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal2"
                                                               value="FROM_10_TO_15_MILLION"
                                                               ${param.salary == 'FROM_10_TO_15_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal2">
                                                            10 - 15 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal3"
                                                               value="FROM_15_TO_20_MILLION"
                                                               ${param.salary == 'FROM_15_TO_20_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal3">
                                                            15 - 20 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal4"
                                                               value="FROM_20_TO_25_MILLION"
                                                               ${param.salary == 'FROM_20_TO_25_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal4">
                                                            20 - 25 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal5"
                                                               value="FROM_25_TO_30_MILLION"
                                                               ${param.salary == 'FROM_25_TO_30_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal5">
                                                            25 - 30 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal6"
                                                               value="FROM_30_TO_50_MILLION"
                                                               ${param.salary == 'FROM_30_TO_50_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal6">
                                                            30 - 50 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal7"
                                                               value="OVER_50_MILLION"
                                                               ${param.salary == 'OVER_50_MILLION' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal7">
                                                            Trên 50 triệu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="salary"
                                                               id="sal8"
                                                               value="NEGOTIABLE"
                                                               ${param.salary == 'NEGOTIABLE' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="sal8">
                                                            Thỏa thuận
                                                        </label>
                                                    </div>

                                                </div>

                                            </div>
                                        </div>

                                        <div class="col-xl-4">
                                            <div class="p-4 bg-light rounded-3 border h-100">

                                                <label class="form-label fw-bold text-primary mb-3">
                                                    Yêu cầu kinh nghiệm
                                                </label>

                                                <div class="radio-grid">

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp1"
                                                               value="NO_EXPERIENCE"
                                                               ${empty param.experience || param.experience == 'NO_EXPERIENCE' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp1">
                                                            Không yêu cầu
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp2"
                                                               value="UNDER_1_YEAR"
                                                               ${param.experience == 'UNDER_1_YEAR' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp2">
                                                            Dưới 1 năm
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp3"
                                                               value="ONE_YEAR"
                                                               ${param.experience == 'ONE_YEAR' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp3">
                                                            1 năm
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp4"
                                                               value="TWO_YEARS"
                                                               ${param.experience == 'TWO_YEARS' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp4">
                                                            2 năm
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp5"
                                                               value="THREE_YEARS"
                                                               ${param.experience == 'THREE_YEARS' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp5">
                                                            3 năm
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp6"
                                                               value="FOUR_YEARS"
                                                               ${param.experience == 'FOUR_YEARS' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp6">
                                                            4 năm
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp7"
                                                               value="FIVE_YEARS"
                                                               ${param.experience == 'FIVE_YEARS' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp7">
                                                            5 năm
                                                        </label>
                                                    </div>

                                                    <div class="form-check">
                                                        <input class="form-check-input"
                                                               type="radio"
                                                               name="experience"
                                                               id="exp8"
                                                               value="OVER_5_YEARS"
                                                               ${param.experience == 'OVER_5_YEARS' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="exp8">
                                                            Trên 5 năm
                                                        </label>
                                                    </div>

                                                </div>

                                            </div>
                                        </div>

                                        <div class="col-xl-4">
                                            <div class="p-4 bg-light rounded-3 border h-100">
                                                <label class="form-label fw-bold text-primary mb-3">
                                                    Yêu cầu học vấn
                                                </label>
                                                <div class="radio-grid">
                                                    <div class="form-check">
                                                        <input class="form-check-input" type="radio"
                                                               name="education" id="edu1"
                                                               value="NO_REQUIREMENT"
                                                               ${empty param.education || param.education == 'NO_REQUIREMENT' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="edu1">Không yêu cầu</label>
                                                    </div>
                                                    <div class="form-check">
                                                        <input class="form-check-input" type="radio"
                                                               name="education" id="edu2"
                                                               value="GRADUATED"
                                                               ${param.education == 'GRADUATED' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="edu2">Tốt nghiệp</label>
                                                    </div>
                                                    <div class="form-check">
                                                        <input class="form-check-input" type="radio"
                                                               name="education" id="edu3"
                                                               value="COLLEGE"
                                                               ${param.education == 'COLLEGE' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="edu3">Cao đẳng</label>
                                                    </div>
                                                    <div class="form-check">
                                                        <input class="form-check-input" type="radio"
                                                               name="education" id="edu4"
                                                               value="UNIVERSITY"
                                                               ${param.education == 'UNIVERSITY' ? 'checked' : ''}>
                                                        <label class="form-check-label" for="edu4">Đại học</label>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="form-section-title mt-5"><i class="bi bi-file-earmark-text me-2"></i>Nội dung chi tiết</div>
                                    <div class="row g-4 mb-4">
                                        <div class="col-12">
                                            <label class="form-label fw-medium text-dark">Mô tả công việc</label>
                                            <textarea class="form-control" name="description" rows="5" placeholder="Nhập chi tiết công việc...">${param.description}</textarea>
                                        </div>

                                        <div class="col-12">
                                            <label class="form-label fw-medium text-dark">Yêu cầu ứng viên</label>
                                            <textarea class="form-control" name="requirements" rows="5" placeholder="Nhập các yêu cầu về kỹ năng, thái độ...">${param.requirements}</textarea>
                                        </div>

                                        <div class="col-12">
                                            <label class="form-label fw-medium text-dark">Quyền lợi được hưởng</label>
                                            <textarea class="form-control" name="benefits" rows="5" placeholder="Nhập các quyền lợi, bảo hiểm, thưởng...">${param.benefits}</textarea>
                                        </div>
                                    </div>

                                    <div class="form-section-title mt-5"><i class="bi bi-telephone me-2"></i>Liên hệ</div>
                                    <div class="row g-4 mb-5">
                                        <div class="col-md-6">
                                            <label class="form-label fw-medium text-dark">Số điện thoại liên hệ</label>
                                            <div class="input-group">
                                                <span class="input-group-text bg-light"><i class="bi bi-telephone-fill text-muted"></i></span>
                                                <input type="text" class="form-control bg-light text-muted" value="${sessionScope.user.phoneNumber}" readonly>
                                            </div>
                                        </div>
                                    </div>

                                    <hr class="mb-4">
                                    <div class="d-flex flex-wrap gap-3 justify-content-end">
                                        <a href="${pageContext.request.contextPath}/recruiter/job-list" class="btn btn-light border px-4 py-2 fw-medium">
                                            Hủy bỏ
                                        </a>
                                        <button type="reset" class="btn btn-outline-secondary px-4 py-2 fw-medium">
                                            <i class="bi bi-arrow-counterclockwise me-1"></i> Làm mới
                                        </button>
                                        <button type="submit" class="btn btn-primary px-4 py-2 fw-medium">
                                            <i class="bi bi-send-fill me-1"></i> Gửi duyệt ngay
                                        </button>
                                    </div>

                                </form>
                            </div>
                        </div>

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
            const selectedLocation = "${param.location}";
            window.onload = async () => {
                try {
                    const response = await fetch("https://esgoo.net/api-tinhthanh/1/0.htm");
                    const data = await response.json();
                    citySelect.innerHTML = '<option value="">Chọn tỉnh</option>';
                    data.data.forEach(province => {
                        const option = document.createElement("option");
                        option.value = province.full_name;
                        option.textContent = province.full_name;
                        if (province.full_name === selectedLocation) {
                            option.selected = true;
                        }
                        citySelect.appendChild(option);
                    });
                } catch (e) {
                    console.error("LOAD PROVINCES ERROR", e);
                }
            };
        </script>
        <script>
            const quantity =
                    document.getElementById("quantity");

            const quantityError =
                    document.getElementById("quantityError");

            quantity.addEventListener("input", function () {

                const value =
                        this.value.trim();

                if (value === "") {

                    quantityError.innerText =
                            "Vui lòng nhập số lượng tuyển";

                    return;
                }

                if (!Number.isInteger(Number(value))) {

                    quantityError.innerText =
                            "Chỉ được nhập số nguyên";

                    return;
                }

                if (Number(value) <= 0) {

                    quantityError.innerText =
                            "Số lượng phải lớn hơn 0";

                    return;
                }

                quantityError.innerText = "";

            });
        </script>
        <script>
            const expiredAt =
                    document.getElementById("expiredAt");

            const expiredAtError =
                    document.getElementById("expiredAtError");

            function validateDeadline() {

                if (!expiredAt.value) {

                    expiredAtError.innerText = "";
                    return false;
                }

                const selected =
                        new Date(expiredAt.value);

                selected.setHours(0, 0, 0, 0);

                const today =
                        new Date();

                today.setHours(0, 0, 0, 0);

                if (selected < today) {

                    expiredAtError.innerText =
                            "Hạn nộp hồ sơ phải lớn hơn hoặc bằng ngày hiện tại";

                    return false;
                }

                if (selected.getFullYear() > 2040) {

                    expiredAtError.innerText =
                            "Năm không được vượt quá 2040";

                    return false;
                }

                expiredAtError.innerText = "";

                return true;
            }

            expiredAt.addEventListener(
                    "change",
                    validateDeadline
                    );
        </script>
        <script src="https://cdn.jsdelivr.net/npm/tom-select/dist/js/tom-select.complete.min.js"></script>
        <script>

            const skillsTomSelect = new TomSelect("#skills", {
                plugins: ['remove_button'],
                create: false,
                maxItems: null,
                placeholder: "Tìm và chọn kỹ năng..."

            document.addEventListener("DOMContentLoaded", function () {

                const skillSelect = document.getElementById("skills");

                if (!skillSelect) {
                    console.error("Không tìm thấy phần tử #skills");
                    return;
                }

                if (typeof TomSelect === "undefined") {
                    console.error("Tom Select chưa được tải");
                    return;
                }

                const skillsTomSelect = new TomSelect(skillSelect, {
                    plugins: {
                        remove_button: {
                            title: "Xóa kỹ năng"
                        }
                    },
                    create: false,
                    maxItems: null,
                    closeAfterSelect: false,
                    hideSelected: true,
                    placeholder: "Tìm và chọn kỹ năng..."
                });

                function normalizeMatchingRequirement(value) {
                    return (value || "")
                            .normalize("NFD")
                            .replace(/[\u0300-\u036f]/g, "")
                            .toLowerCase();
                }

                function hasProjectExperienceRequirement(value) {
                    const positivePatterns = [
                        /\bco kinh nghiem (?:ve )?du an\b/,
                        /\bco kinh nghiem (?:da )?(?:tung )?(?:tham gia|lam viec (?:trong|voi)|lam|thuc hien|phat trien|trien khai|hoan thanh|xay dung)\b.{0,80}\bdu an\b/,
                        /\bda (?:tung )?(?:tham gia|thuc hien|phat trien|trien khai|hoan thanh|xay dung)\b.{0,80}\bdu an\b/,
                        /\bda (?:tung )?lam (?:it nhat )?(?:(?:mot|hai|ba|bon|nam|sau|bay|tam|chin|muoi|\d+) )?(?:cac )?du an\b/,
                        /\bco (?:it nhat )?(?:(?:mot|hai|ba|bon|nam|sau|bay|tam|chin|muoi|\d+) )?(?:cac )?du an (?:thuc te|ca nhan)\b/,
                        /\b(?:must )?(?:have|has) (?:proven )?project experience\b/,
                        /\bexperience (?:in |of )?(?:working|participating|developing|building|implementing|delivering|deploying|completing)\b.{0,80}\bprojects?\b/,
                        /\b(?:participated|developed|built|implemented|delivered|completed|deployed)\b.{0,80}\bprojects?\b/,
                        /\bworked (?:on|in)\b.{0,80}\bprojects?\b/
                    ];

                    const negativePatterns = [
                        /\bkhong (?:yeu cau|can|bat buoc)\b.{0,80}\b(?:kinh nghiem.{0,30})?du an\b/,
                        /\b(?:no|not|without)\b.{0,50}\bproject experience\b/,
                        /\bproject experience\b.{0,40}\b(?:not required|optional)\b/
                    ];

                    return (value || "")
                            .split(/[\r\n.!?;•]+/)
                            .some(function (segment) {
                                const normalized =
                                        normalizeMatchingRequirement(segment)
                                                .replace(/đ/g, "d")
                                                .replace(/\s+/g, " ")
                                                .trim();

                                return normalized !== ""
                                        && !negativePatterns.some(function (pattern) {
                                            return pattern.test(normalized);
                                        })
                                        && positivePatterns.some(function (pattern) {
                                            return pattern.test(normalized);
                                        });
                            });
                }

                function syncMatchingImportanceCheckboxes() {
                    const selectedTypes =
                            Array.from(skillSelect.selectedOptions)
                                    .map(function (option) {
                                        return (
                                                option.dataset.categoryType
                                                || "TECHNICAL"
                                                ).toUpperCase();
                                    });

                    const experience =
                            document.querySelector(
                                    'input[name="experience"]:checked'
                                    );

                    const education =
                            document.querySelector(
                                    'input[name="education"]:checked'
                                    );

                    const requirements =
                            document.querySelector(
                                    'textarea[name="requirements"]'
                                    );

                    const hasTechnical =
                            selectedTypes.includes("TECHNICAL");

                    const hasLanguage =
                            selectedTypes.includes("LANGUAGE");

                    const hasProject =
                            hasProjectExperienceRequirement(
                                    requirements ? requirements.value : ""
                                    );

                    const hasEducation =
                            education
                            && education.value !== "NO_REQUIREMENT";

                    const hasExperience =
                            experience
                            && experience.value !== "NO_EXPERIENCE";

                    function setActive(id, active) {
                        const checkbox = document.getElementById(id);

                        if (!checkbox) {
                            return;
                        }

                        checkbox.disabled = !active;

                        if (!active) {
                            checkbox.checked = false;
                        }
                    }

                    setActive("technicalImportant", hasTechnical);
                    setActive("experienceImportant", hasExperience);
                    setActive("projectImportant", hasProject);
                    setActive("educationImportant", hasEducation);
                    setActive("languageImportant", hasLanguage);
                }

                skillsTomSelect.on(
                        "change",
                        syncMatchingImportanceCheckboxes
                        );

                document.querySelectorAll(
                        'input[name="experience"], '
                        + 'input[name="education"], '
                        + 'textarea[name="requirements"]'
                        ).forEach(function (element) {
                    element.addEventListener(
                            "input",
                            syncMatchingImportanceCheckboxes
                            );

                    element.addEventListener(
                            "change",
                            syncMatchingImportanceCheckboxes
                            );
                });

                const createForm =
                        document.getElementById("createForm");

                if (createForm) {
                    createForm.addEventListener(
                            "submit",
                            function (event) {
                                const validDate =
                                        validateDeadline();

                                const validQuantity =
                                        quantityError.innerText === "";

                                if (!validDate || !validQuantity) {
                                    event.preventDefault();
                                }
                            }
                    );

                    createForm.addEventListener(
                            "reset",
                            function () {
                                window.setTimeout(function () {
                                    skillsTomSelect.clear(true);
                                    syncMatchingImportanceCheckboxes();
                                    quantityError.innerText = "";
                                    expiredAtError.innerText = "";
                                }, 0);
                            }
                    );
                }

                syncMatchingImportanceCheckboxes();

            });

            function normalizeMatchingRequirement(value) {
                return (value || '').normalize('NFD')
                        .replace(/[\u0300-\u036f]/g, '').toLowerCase();
            }

            function syncMatchingImportanceCheckboxes() {
                const skillSelect = document.getElementById('skills');
                const selectedTypes = Array.from(skillSelect.selectedOptions)
                        .map(option => (option.dataset.categoryType || 'TECHNICAL').toUpperCase());
                const experience = document.querySelector('input[name="experience"]:checked');
                const description = document.querySelector('textarea[name="description"]');
                const requirements = document.querySelector('textarea[name="requirements"]');
                const requirementText = normalizeMatchingRequirement(
                        (description ? description.value : '') + ' '
                        + (requirements ? requirements.value : ''));
                const hasTechnical = selectedTypes.includes('TECHNICAL');
                const hasLanguage = selectedTypes.includes('LANGUAGE');
                const hasProject = hasTechnical || hasLanguage;
                const hasEducation = /(education|degree|bachelor|university|college|hoc van|bang cap|tot nghiep|dai hoc|cao dang|chuyen nganh)/.test(requirementText);
                const hasExperience = experience
                        && experience.value !== 'NO_EXPERIENCE';

                function setActive(id, active) {
                    const checkbox = document.getElementById(id);
                    checkbox.disabled = !active;
                    if (!active) {
                        checkbox.checked = false;
                    }
                }
                setActive('technicalImportant', hasTechnical);
                setActive('experienceImportant', hasExperience);
                setActive('projectImportant', hasProject);
                setActive('educationImportant', hasEducation);
                setActive('languageImportant', hasLanguage);
            }

            skillsTomSelect.on('change', syncMatchingImportanceCheckboxes);
            document.querySelectorAll('input[name="experience"], textarea[name="description"], textarea[name="requirements"]')
                    .forEach(element => {
                        element.addEventListener(
                                'input', syncMatchingImportanceCheckboxes);
                        element.addEventListener(
                                'change', syncMatchingImportanceCheckboxes);
                    });
            syncMatchingImportanceCheckboxes();
        </script>

    </body>
</html>
