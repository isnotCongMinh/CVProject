<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <title>Cập nhật CV</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <style>
            body {
                background: #f8fafc;
                color: #1e293b;
            }

            .cv-card {
                border: none;
                border-radius: 1rem;
                box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
            }

            .section-title {
                font-size: 1.25rem;
                font-weight: 700;
                color: #111827;
                border-bottom: 2px solid #2563eb;
                padding-bottom: 0.5rem;
                margin-bottom: 1.5rem;
                display: flex;
                align-items: center;
                gap: 10px;
            }

            .text-blue {
                color: #2563eb;
            }

            .avatar-lg {
                width: 150px;
                height: 150px;
                object-fit: cover;
                border: 5px solid #fff;
            }

            .form-control,
            .form-select {
                border-color: #e2e8f0;
                border-radius: 0.75rem;
                padding: 0.75rem 0.95rem;
            }

            .form-control:focus,
            .form-select:focus {
                border-color: #2563eb;
                box-shadow: 0 0 0 0.2rem rgba(37, 99, 235, 0.12);
            }

            .form-label {
                color: #475569;
                font-weight: 600;
                margin-bottom: 0.45rem;
            }

            .input-icon {
                color: #2563eb;
                width: 24px;
                display: inline-flex;
                justify-content: center;
            }

            .timeline-item {
                position: relative;
                padding-left: 1.5rem;
                border-left: 2px solid #e2e8f0;
                margin-bottom: 1.5rem;
            }

            .timeline-item::before {
                content: "";
                position: absolute;
                left: -9px;
                top: 5px;
                width: 16px;
                height: 16px;
                border-radius: 50%;
                background: #2563eb;
                border: 3px solid #fff;
            }

            .dynamic-item {
                position: relative;
                padding: 1rem;
                border: 1px solid #e2e8f0;
                border-radius: 0.85rem;
                background: #f8fafc;
                margin-bottom: 1rem;
            }

            .dynamic-item.timeline-item {
                background: #fff;
                border-top: 0;
                border-right: 0;
                border-bottom: 0;
                border-radius: 0;
                padding-top: 0;
                padding-right: 0;
                padding-bottom: 0;
            }

            .dynamic-remove {
                position: absolute;
                top: 0;
                right: 0;
                z-index: 2;
            }

            .skills-container {
                display: flex;
                flex-wrap: wrap;
                gap: 12px;
            }

            .skill-tag {
                display: inline-flex;
                align-items: center;
                gap: 8px;
                padding: 10px 14px;
                background: #ffffff;
                border: 1px solid #e9ecef;
                border-radius: 18px;
                box-shadow: 0 2px 10px rgba(0,0,0,0.04);
                font-size: 14px;
                font-weight: 600;
                color: #212529;
            }

            .skill-tag span {
                cursor: pointer;
                color: #dc3545;
                font-weight: 700;
            }

            #skillSuggestions {
                position: absolute;
                z-index: 1000;
                width: 100%;
                max-height: 250px;
                overflow: auto;
                border-radius: 0.75rem;
            }

            .sticky-actions {
                position: sticky;
                bottom: 0;
                z-index: 10;
                background: rgba(248, 250, 252, 0.92);
                backdrop-filter: blur(10px);
                border-top: 1px solid #e2e8f0;
            }
        </style>
    </head>
    <body>

        <%@ include file="./../../public/header.jsp" %>

        <div class="container py-5">
            <c:choose>
                <c:when test="${empty cv && pageContext.request.method == 'GET'}">
                    <div class="text-center bg-white border rounded-4 shadow-sm p-5">
                        <i class="bi bi-file-earmark-x text-secondary" style="font-size:72px;"></i>
                        <h4 class="fw-bold mt-3 mb-2">Không tìm thấy CV</h4>
                        <p class="text-secondary mb-4">CV không tồn tại, thiếu mã CV hoặc bạn không có quyền cập nhật CV này.</p>
                        <a href="cv" class="btn btn-primary rounded-pill px-4">
                            <i class="bi bi-arrow-left me-1"></i> Quay lại danh sách CV
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <form action="${pageContext.request.contextPath}/update-cv" method="post" enctype="multipart/form-data">
                        <input type="hidden" name="cvId" value="${not empty param.cvId ? fn:escapeXml(param.cvId) : (not empty param.id ? fn:escapeXml(param.id) : fn:escapeXml(cv.cvId))}">
                        <input type="hidden" name="oldAvatarUrl" value="${fn:escapeXml(cv.avatarUrl)}">

                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <a href="cv" class="btn btn-outline-secondary rounded-pill">
                                <i class="bi bi-arrow-left me-1"></i> Quay lại
                            </a>
                            <button class="btn btn-primary rounded-pill px-4" type="submit">
                                <i class="bi bi-save me-1"></i> Cập nhật CV
                            </button>
                        </div>

                        <div class="row g-4">
                            <div class="col-lg-4">
                                <div class="card cv-card shadow-sm mb-4">
                                    <div class="card-body text-center p-4">
                                        <img src="${empty cv.avatarUrl ? 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png' : cv.avatarUrl}"
                                             class="rounded-circle avatar-lg shadow-sm mb-3"
                                             id="avatarPreview"
                                             alt="Avatar preview">
                                        
                                        <h3 class="fw-bold mb-1">Thông tin cá nhân</h3>
                                        <p class="text-blue fw-medium mb-3">Vị trí mong muốn và hồ sơ liên hệ</p>
                                        <input type="file" class="form-control" name="avatar" id="avatarInput" accept="image/*">
                                    </div>
                                    <hr class="m-0">
                                    <div class="card-body p-4">
                                        <h6 class="fw-bold mb-3">Thông tin liên hệ</h6>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-person"></i></span>Họ tên<span class="text-danger">*</span></label>
                                            <input class="form-control" name="fullName" placeholder="Nguyễn Văn A" value="${not empty param.fullName ? fn:escapeXml(param.fullName) : fn:escapeXml(cv.fullName)}">
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-briefcase"></i></span>Vị trí mong muốn<span class="text-danger">*</span></label>
                                            <input class="form-control" name="jobTitle" placeholder="Java Developer" value="${not empty param.jobTitle ? fn:escapeXml(param.jobTitle) : fn:escapeXml(cv.expectedJobTitle)}">
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-envelope"></i></span>Email<span class="text-danger">*</span></label>
                                            <input class="form-control" name="email" type="email" placeholder="email@example.com" value="${not empty param.email ? fn:escapeXml(param.email) : fn:escapeXml(cv.email)}">
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-telephone"></i></span>Số điện thoại<span class="text-danger">*</span></label>
                                            <input class="form-control" name="phone" placeholder="0900000000" value="${not empty param.phone ? fn:escapeXml(param.phone) : fn:escapeXml(cv.phoneNumber)}">
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-calendar-event"></i></span>Ngày sinh</label>
                                            <input type="date" class="form-control" name="dob" value="${not empty param.dob ? fn:escapeXml(param.dob) : (empty cv.dateOfBirth ? '' : cv.dateOfBirth.toLocalDate())}">
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-gender-ambiguous"></i></span>Giới tính</label>
                                            <select class="form-select" name="gender">
                                                <option value="true" ${(not empty param.gender && param.gender == 'true') || (empty param.gender && cv.gender == true) ? 'selected' : ''}>Nam</option>
                                                <option value="false" ${(not empty param.gender && param.gender == 'false') || (empty param.gender && cv.gender == false) ? 'selected' : ''}>Nữ</option>
                                            </select>
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-geo-alt"></i></span>Địa chỉ<span class="text-danger">*</span></label>
                                            <input class="form-control" name="address" placeholder="Thành phố, quận/huyện" value="${not empty param.address ? fn:escapeXml(param.address) : fn:escapeXml(cv.address)}">
                                        </div>

                                        <div class="mb-3">
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-globe"></i></span>Website</label>
                                            <input class="form-control" name="website" placeholder="https://portfolio.example.com" value="${not empty param.website ? fn:escapeXml(param.website) : fn:escapeXml(cv.website)}">
                                        </div>

                                        <div>
                                            <label class="form-label"><span class="input-icon"><i class="bi bi-eye"></i></span>Trạng thái</label>
                                            <select class="form-select" name="status">
                                                <option value="private" ${(not empty param.status && param.status == 'private') || (empty param.status && (empty cv.status || cv.status.value == 'private')) ? 'selected' : ''}>Riêng tư</option>
                                                <option value="public" ${(not empty param.status && param.status == 'public') || (empty param.status && not empty cv.status && cv.status.value == 'public') ? 'selected' : ''}>Công khai</option>
                                            </select>
                                        </div>
                                    </div>
                                </div>

                                <div class="card cv-card shadow-sm mb-4">
                                    <div class="card-body p-4">
                                        <h6 class="fw-bold mb-3 text-uppercase">
                                            <i class="bi bi-stars text-primary me-2"></i>Kỹ năng
                                        </h6>
                                        <div class="position-relative">
                                            <input id="skillKeyword" class="form-control" placeholder="Tìm kỹ năng">
                                            <div id="skillSuggestions" class="list-group shadow-sm"></div>
                                        </div>
                                        <div id="selectedSkills" class="skills-container mt-3"></div>
                                        <input type="hidden" id="skillIds" name="skillIds" value="${fn:escapeXml(param.skillIds)}">
                                    </div>
                                </div>

                                <div class="card cv-card shadow-sm mb-4">
                                    <div class="card-body p-4">
                                        <div class="d-flex justify-content-between align-items-center mb-3">
                                            <h6 class="fw-bold mb-0 text-uppercase"><i class="bi bi-patch-check me-2 text-blue"></i>Chứng chỉ</h6>
                                            <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('certificateContainer', 'certificate')">
                                                <i class="bi bi-plus-lg"></i>
                                            </button>
                                        </div>
                                        <div id="certificateContainer"></div>
                                    </div>
                                </div>

                                <div class="card cv-card shadow-sm mb-4">
                                    <div class="card-body p-4">
                                        <div class="d-flex justify-content-between align-items-center mb-3">
                                            <h6 class="fw-bold mb-0 text-uppercase"><i class="bi bi-trophy me-2 text-blue"></i>Giải thưởng</h6>
                                            <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('awardContainer', 'award')">
                                                <i class="bi bi-plus-lg"></i>
                                            </button>
                                        </div>
                                        <div id="awardContainer"></div>
                                    </div>
                                </div>

                                <div class="card cv-card shadow-sm">
                                    <div class="card-body p-4">
                                        <h6 class="fw-bold mb-2 text-uppercase"><i class="bi bi-heart me-2 text-blue"></i>Sở thích</h6>
                                        <textarea class="form-control" rows="4" name="hobby" placeholder="Đọc sách, du lịch, thể thao...">${not empty param.hobby ? fn:escapeXml(param.hobby) : fn:escapeXml(cv.hobby)}</textarea>
                                    </div>
                                </div>
                            </div>

                            <div class="col-lg-8">
                                <div class="card cv-card shadow-sm p-4 mb-4">
                                    <div class="section-title">
                                        <i class="bi bi-person-badge text-blue"></i> Mục tiêu nghề nghiệp
                                    </div>
                                    <textarea class="form-control" rows="5" name="careerObjective" placeholder="Mô tả định hướng nghề nghiệp và giá trị bạn muốn đóng góp">${not empty param.careerObjective ? fn:escapeXml(param.careerObjective) : fn:escapeXml(cv.careerObjective)}</textarea>
                                </div>

                                <div class="card cv-card shadow-sm p-4 mb-4">
                                    <div class="d-flex justify-content-between align-items-center section-title">
                                        <span><i class="bi bi-briefcase text-blue"></i> Kinh nghiệm làm việc</span>
                                        <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('experienceContainer', 'experience')">
                                            <i class="bi bi-plus-lg me-1"></i> Thêm
                                        </button>
                                    </div>
                                    <div id="experienceContainer"></div>
                                </div>

                                <div class="card cv-card shadow-sm p-4 mb-4">
                                    <div class="d-flex justify-content-between align-items-center section-title">
                                        <span><i class="bi bi-mortarboard text-blue"></i> Học vấn</span>
                                        <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('educationContainer', 'education')">
                                            <i class="bi bi-plus-lg me-1"></i> Thêm
                                        </button>
                                    </div>
                                    <div id="educationContainer"></div>
                                </div>

                                <div class="card cv-card shadow-sm p-4 mb-4">
                                    <div class="d-flex justify-content-between align-items-center section-title">
                                        <span><i class="bi bi-kanban text-blue"></i> Dự án tiêu biểu</span>
                                        <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('projectContainer', 'project')">
                                            <i class="bi bi-plus-lg me-1"></i> Thêm
                                        </button>
                                    </div>
                                    <div id="projectContainer"></div>
                                </div>

                                <div class="card cv-card shadow-sm p-4 mb-4">
                                    <div class="d-flex justify-content-between align-items-center section-title">
                                        <span><i class="bi bi-lightning-charge text-blue"></i> Hoạt động</span>
                                        <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('activityContainer', 'activity')">
                                            <i class="bi bi-plus-lg me-1"></i> Thêm
                                        </button>
                                    </div>
                                    <div id="activityContainer"></div>
                                </div>

                                <div class="card cv-card shadow-sm p-4">
                                    <div class="d-flex justify-content-between align-items-center section-title">
                                        <span><i class="bi bi-people text-blue"></i> Người giới thiệu</span>
                                        <button type="button" class="btn btn-sm btn-primary rounded-pill" onclick="addItem('referenceContainer', 'reference')">
                                            <i class="bi bi-plus-lg me-1"></i> Thêm
                                        </button>
                                    </div>
                                    <div id="referenceContainer" class="row"></div>
                                </div>
                            </div>
                        </div>

                        <div class="sticky-actions mt-4 py-3">
                            <div class="container px-0 d-flex justify-content-end gap-2">
                                <a href="cv" class="btn btn-outline-secondary rounded-pill px-4">Hủy</a>
                                <button class="btn btn-primary rounded-pill px-4" type="submit">
                                    <i class="bi bi-save me-1"></i> Cập nhật CV
                                </button>
                            </div>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>

        <div id="skill-data" class="d-none">
            <c:forEach items="${skills}" var="skill">
                <div data-id="${fn:escapeXml(skill.skillId)}" data-name="${fn:escapeXml(skill.name)}"></div>
            </c:forEach>
            <c:if test="${empty skills}">
                <c:forEach items="${skillList}" var="skill">
                    <div data-id="${fn:escapeXml(skill.skillId)}" data-name="${fn:escapeXml(skill.name)}"></div>
                </c:forEach>
            </c:if>
        </div>

        <div id="selected-skill-data" class="d-none">
            <c:forEach items="${skillList}" var="skill">
                <div data-id="${fn:escapeXml(skill.skillId)}" data-name="${fn:escapeXml(skill.name)}"></div>
            </c:forEach>
        </div>

        <div id="restore-data" class="d-none">
            <c:choose>
                <c:when test="${not empty paramValues.certificateNames}">
                    <c:forEach items="${paramValues.certificateNames}" var="name" varStatus="st">
                        <div data-type="certificate"
                             data-name="${fn:escapeXml(name)}"
                             data-issue-date="${fn:escapeXml(paramValues.certificateIssueDates[st.index])}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${certificateList}" var="cert">
                        <div data-type="certificate"
                             data-name="${fn:escapeXml(cert.name)}"
                             data-issue-date="${empty cert.issueDate ? '' : cert.issueDate.toLocalDate()}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty paramValues.awardNames}">
                    <c:forEach items="${paramValues.awardNames}" var="name" varStatus="st">
                        <div data-type="award"
                             data-name="${fn:escapeXml(name)}"
                             data-issue-date="${fn:escapeXml(paramValues.awardIssueDates[st.index])}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${awardList}" var="award">
                        <div data-type="award"
                             data-name="${fn:escapeXml(award.name)}"
                             data-issue-date="${empty award.issueDate ? '' : award.issueDate.toLocalDate()}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty paramValues.educationDateStarts}">
                    <c:forEach items="${paramValues.educationDateStarts}" var="dateStart" varStatus="st">
                        <div data-type="education"
                             data-date-start="${fn:escapeXml(dateStart)}"
                             data-date-end="${fn:escapeXml(paramValues.educationDateEnds[st.index])}"
                             data-school-name="${fn:escapeXml(paramValues.schoolNames[st.index])}"
                             data-major="${fn:escapeXml(paramValues.majors[st.index])}"
                             data-description="${fn:escapeXml(paramValues.educationDescriptions[st.index])}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${educationList}" var="edu">
                        <div data-type="education"
                             data-date-start="${empty edu.dateStart ? '' : edu.dateStart.toLocalDate()}"
                             data-date-end="${empty edu.dateEnd ? '' : edu.dateEnd.toLocalDate()}"
                             data-school-name="${fn:escapeXml(edu.schoolName)}"
                             data-major="${fn:escapeXml(edu.major)}"
                             data-description="${fn:escapeXml(edu.description)}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty paramValues.experienceDateStarts}">
                    <c:forEach items="${paramValues.experienceDateStarts}" var="dateStart" varStatus="st">
                        <div data-type="experience"
                             data-date-start="${fn:escapeXml(dateStart)}"
                             data-date-end="${fn:escapeXml(paramValues.experienceDateEnds[st.index])}"
                             data-company-name="${fn:escapeXml(paramValues.companyNames[st.index])}"
                             data-position="${fn:escapeXml(paramValues.positions[st.index])}"
                             data-description="${fn:escapeXml(paramValues.experienceDescriptions[st.index])}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${workExperienceList}" var="exp">
                        <div data-type="experience"
                             data-date-start="${empty exp.dateStart ? '' : exp.dateStart.toLocalDate()}"
                             data-date-end="${empty exp.dateEnd ? '' : exp.dateEnd.toLocalDate()}"
                             data-company-name="${fn:escapeXml(exp.companyName)}"
                             data-position="${fn:escapeXml(exp.position)}"
                             data-description="${fn:escapeXml(exp.description)}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty paramValues.projectDateStarts}">
                    <c:forEach items="${paramValues.projectDateStarts}" var="dateStart" varStatus="st">
                        <div data-type="project"
                             data-date-start="${fn:escapeXml(dateStart)}"
                             data-date-end="${fn:escapeXml(paramValues.projectDateEnds[st.index])}"
                             data-project-name="${fn:escapeXml(paramValues.projectNames[st.index])}"
                             data-position="${fn:escapeXml(paramValues.projectPositions[st.index])}"
                             data-description="${fn:escapeXml(paramValues.projectDescriptions[st.index])}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${projectList}" var="proj">
                        <div data-type="project"
                             data-date-start="${empty proj.dateStart ? '' : proj.dateStart.toLocalDate()}"
                             data-date-end="${empty proj.dateEnd ? '' : proj.dateEnd.toLocalDate()}"
                             data-project-name="${fn:escapeXml(proj.projectName)}"
                             data-position="${fn:escapeXml(proj.position)}"
                             data-description="${fn:escapeXml(proj.description)}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty paramValues.activityDateStarts}">
                    <c:forEach items="${paramValues.activityDateStarts}" var="dateStart" varStatus="st">
                        <div data-type="activity"
                             data-date-start="${fn:escapeXml(dateStart)}"
                             data-date-end="${fn:escapeXml(paramValues.activityDateEnds[st.index])}"
                             data-activity-name="${fn:escapeXml(paramValues.activityNames[st.index])}"
                             data-position="${fn:escapeXml(paramValues.activityPositions[st.index])}"
                             data-description="${fn:escapeXml(paramValues.activityDescriptions[st.index])}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${activityList}" var="activity">
                        <div data-type="activity"
                             data-date-start="${empty activity.dateStart ? '' : activity.dateStart.toLocalDate()}"
                             data-date-end="${empty activity.dateEnd ? '' : activity.dateEnd.toLocalDate()}"
                             data-activity-name="${fn:escapeXml(activity.organizationName)}"
                             data-position="${fn:escapeXml(activity.position)}"
                             data-description="${fn:escapeXml(activity.description)}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty paramValues.referenceNames}">
                    <c:forEach items="${paramValues.referenceNames}" var="name">
                        <div data-type="reference" data-name="${fn:escapeXml(name)}"></div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${referenceList}" var="ref">
                        <div data-type="reference" data-name="${fn:escapeXml(ref.name)}"></div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>

        <script>
            const skills = [];

            document
                    .querySelectorAll("#skill-data div")
                    .forEach(item => {
                        if (!skills.some(skill => skill.id === item.dataset.id)) {
                            skills.push({
                                id: item.dataset.id,
                                name: item.dataset.name
                            });
                        }
                    });

            const skillKeyword = document.getElementById("skillKeyword");
            const skillSuggestions = document.getElementById("skillSuggestions");
            const selectedSkillsContainer = document.getElementById("selectedSkills");
            const skillIdsInput = document.getElementById("skillIds");
            const avatarInput = document.getElementById("avatarInput");
            const avatarPreview = document.getElementById("avatarPreview");

            let selectedSkills = [];

            if (skillIdsInput && skillIdsInput.value) {
                const restoredSkillIds = skillIdsInput.value.split(",").map(id => id.trim()).filter(Boolean);
                selectedSkills = skills.filter(skill => restoredSkillIds.includes(skill.id));
            } else {
                document.querySelectorAll("#selected-skill-data div").forEach(item => {
                    selectedSkills.push({
                        id: item.dataset.id,
                        name: item.dataset.name
                    });
                });
            }

            renderSkills();

            if (avatarInput) {
                avatarInput.addEventListener("change", function () {
                    const file = this.files && this.files[0];

                    if (file) {
                        avatarPreview.src = URL.createObjectURL(file);
                    }
                });
            }

            if (skillKeyword) {
                skillKeyword.addEventListener("input", function () {
                    const keyword = this.value.trim().toLowerCase();
                    skillSuggestions.innerHTML = "";

                    if (!keyword) {
                        return;
                    }

                    const filtered = skills.filter(skill =>
                        skill.name.toLowerCase().includes(keyword)
                                && !selectedSkills.some(s => s.id === skill.id)
                    );

                    filtered.forEach(skill => {
                        const item = document.createElement("button");
                        item.type = "button";
                        item.className = "list-group-item list-group-item-action";
                        item.textContent = skill.name;
                        item.onclick = () => addSkill(skill);
                        skillSuggestions.appendChild(item);
                    });
                });
            }

            function addSkill(skill) {
                selectedSkills.push(skill);
                renderSkills();
                skillKeyword.value = "";
                skillSuggestions.innerHTML = "";
            }

            function removeSkill(skillId) {
                selectedSkills = selectedSkills.filter(skill => skill.id !== skillId);
                renderSkills();
            }

            function renderSkills() {
                if (!selectedSkillsContainer || !skillIdsInput) {
                    return;
                }

                selectedSkillsContainer.innerHTML = "";

                selectedSkills.forEach(skill => {
                    const tag = document.createElement("div");
                    tag.className = "skill-tag";
                    tag.innerHTML = '<i class="bi bi-stars text-primary"></i>';
                    tag.append(document.createTextNode(skill.name));

                    const removeButton = document.createElement("span");
                    removeButton.textContent = "x";
                    removeButton.onclick = () => removeSkill(skill.id);

                    tag.appendChild(removeButton);
                    selectedSkillsContainer.appendChild(tag);
                });

                skillIdsInput.value = selectedSkills.map(skill => skill.id).join(",");
            }

            document.addEventListener("click", function (e) {
                if (skillKeyword && skillSuggestions && !skillKeyword.contains(e.target) && !skillSuggestions.contains(e.target)) {
                    skillSuggestions.innerHTML = "";
                }
            });

            function removeItem(button) {
                const item = button.closest(".dynamic-item");

                if (item) {
                    item.remove();
                }
            }

            function addItem(containerId, type) {
                let html = "";

                if (type === "education") {
                    html = `
                        <div class="dynamic-item timeline-item">
                            <button type="button" class="btn btn-outline-danger btn-sm rounded-pill dynamic-remove" onclick="removeItem(this)">
                                <i class="bi bi-x-lg"></i>
                            </button>
                            <div class="row g-3 pe-5">
                                <div class="col-md-6">
                                    Ngày bắt đầu
                                    <input type="date" class="form-control" name="educationDateStarts">
                                </div>
                                <div class="col-md-6">
                                    Ngày kết thúc
                                    <input type="date" class="form-control" name="educationDateEnds">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="schoolNames" placeholder="Tên trường">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="majors" placeholder="Chuyên ngành">
                                </div>
                                <div class="col-12">
                                    <textarea class="form-control" rows="3" name="educationDescriptions" placeholder="Mô tả"></textarea>
                                </div>
                            </div>
                        </div>
                    `;
                } else if (type === "experience") {
                    html = `
                        <div class="dynamic-item timeline-item">
                            <button type="button" class="btn btn-outline-danger btn-sm rounded-pill dynamic-remove" onclick="removeItem(this)">
                                <i class="bi bi-x-lg"></i>
                            </button>
                            <div class="row g-3 pe-5">
                                <div class="col-md-6">
                                    Ngày bắt đầu
                                    <input type="date" class="form-control" name="experienceDateStarts">
                                </div>
                                <div class="col-md-6">
                                    Ngày kết thúc
                                    <input type="date" class="form-control" name="experienceDateEnds">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="companyNames" placeholder="Tên công ty">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="positions" placeholder="Vị trí">
                                </div>
                                <div class="col-12">
                                    <textarea class="form-control" rows="3" name="experienceDescriptions" placeholder="Mô tả"></textarea>
                                </div>
                            </div>
                        </div>
                    `;
                } else if (type === "project") {
                    html = `
                        <div class="dynamic-item">
                            <button type="button" class="btn btn-outline-danger btn-sm rounded-pill dynamic-remove" onclick="removeItem(this)">
                                <i class="bi bi-x-lg"></i>
                            </button>
                            <div class="row g-3 pe-5">
                                <div class="col-md-6">
                                    Ngày bắt đầu
                                    <input type="date" class="form-control" name="projectDateStarts">
                                </div>
                                <div class="col-md-6">
                                    Ngày kết thúc
                                    <input type="date" class="form-control" name="projectDateEnds">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="projectNames" placeholder="Tên dự án">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="projectPositions" placeholder="Vị trí trong dự án">
                                </div>
                                <div class="col-12">
                                    <textarea class="form-control" rows="3" name="projectDescriptions" placeholder="Mô tả"></textarea>
                                </div>
                            </div>
                        </div>
                    `;
                } else if (type === "activity") {
                    html = `
                        <div class="dynamic-item">
                            <button type="button" class="btn btn-outline-danger btn-sm rounded-pill dynamic-remove" onclick="removeItem(this)">
                                <i class="bi bi-x-lg"></i>
                            </button>
                            <div class="row g-3 pe-5">
                                <div class="col-md-6">
                                    Ngày bắt đầu
                                    <input type="date" class="form-control" name="activityDateStarts">
                                </div>
                                <div class="col-md-6">
                                    Ngày kết thúc
                                    <input type="date" class="form-control" name="activityDateEnds">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="activityNames" placeholder="Tên hoạt động">
                                </div>
                                <div class="col-md-6">
                                    <input class="form-control" name="activityPositions" placeholder="Vai trò">
                                </div>
                                <div class="col-12">
                                    <textarea class="form-control" rows="3" name="activityDescriptions" placeholder="Mô tả"></textarea>
                                </div>
                            </div>
                        </div>
                    `;
                } else if (type === "reference") {
                    html = `
                        <div class="col-md dynamic-item">
                            <button type="button" class="btn btn-outline-danger btn-sm rounded-pill dynamic-remove" onclick="removeItem(this)">
                                <i class="bi bi-x-lg"></i>
                            </button>
                            <div class="pe-5">
                                <input class="form-control mb-2" name="referenceNames" placeholder="Thông tin người tham chiếu bao gồm tên, chức vụ và thông tin liên hệ">
                            </div>
                        </div>
                    `;
                } else {
                    html = `
                        <div class="dynamic-item">
                            <button type="button" class="btn btn-outline-danger btn-sm rounded-pill dynamic-remove" onclick="removeItem(this)">
                                <i class="bi bi-x-lg"></i>
                            </button>
                            <div class="pe-5">
                                <input type="date" class="form-control mb-2" name="` + type + `IssueDates">
                                <input class="form-control mb-2" name="` + type + `Names" placeholder="Tên">
                            </div>
                        </div>
                    `;
                }

                document.getElementById(containerId).insertAdjacentHTML("beforeend", html);
            }

            function setFieldValue(item, name, value) {
                const field = item.querySelector('[name="' + name + '"]');

                if (field) {
                    field.value = value || "";
                }
            }

            function restoreDynamicItems() {
                const containerByType = {
                    certificate: "certificateContainer",
                    award: "awardContainer",
                    education: "educationContainer",
                    experience: "experienceContainer",
                    project: "projectContainer",
                    activity: "activityContainer",
                    reference: "referenceContainer"
                };

                document.querySelectorAll("#restore-data [data-type]").forEach(data => {
                    const type = data.dataset.type;
                    const containerId = containerByType[type];
                    const container = document.getElementById(containerId);

                    if (!container) {
                        return;
                    }

                    addItem(containerId, type);
                    const item = container.lastElementChild;

                    if (type === "certificate" || type === "award") {
                        setFieldValue(item, type + "IssueDates", data.dataset.issueDate);
                        setFieldValue(item, type + "Names", data.dataset.name);
                    } else if (type === "education") {
                        setFieldValue(item, "educationDateStarts", data.dataset.dateStart);
                        setFieldValue(item, "educationDateEnds", data.dataset.dateEnd);
                        setFieldValue(item, "schoolNames", data.dataset.schoolName);
                        setFieldValue(item, "majors", data.dataset.major);
                        setFieldValue(item, "educationDescriptions", data.dataset.description);
                    } else if (type === "experience") {
                        setFieldValue(item, "experienceDateStarts", data.dataset.dateStart);
                        setFieldValue(item, "experienceDateEnds", data.dataset.dateEnd);
                        setFieldValue(item, "companyNames", data.dataset.companyName);
                        setFieldValue(item, "positions", data.dataset.position);
                        setFieldValue(item, "experienceDescriptions", data.dataset.description);
                    } else if (type === "project") {
                        setFieldValue(item, "projectDateStarts", data.dataset.dateStart);
                        setFieldValue(item, "projectDateEnds", data.dataset.dateEnd);
                        setFieldValue(item, "projectNames", data.dataset.projectName);
                        setFieldValue(item, "projectPositions", data.dataset.position);
                        setFieldValue(item, "projectDescriptions", data.dataset.description);
                    } else if (type === "activity") {
                        setFieldValue(item, "activityDateStarts", data.dataset.dateStart);
                        setFieldValue(item, "activityDateEnds", data.dataset.dateEnd);
                        setFieldValue(item, "activityNames", data.dataset.activityName);
                        setFieldValue(item, "activityPositions", data.dataset.position);
                        setFieldValue(item, "activityDescriptions", data.dataset.description);
                    } else if (type === "reference") {
                        setFieldValue(item, "referenceNames", data.dataset.name);
                    }
                });
            }

            restoreDynamicItems();
        </script>

        <%@ include file="./../../public/notify.jsp" %>
    </body>
</html>
