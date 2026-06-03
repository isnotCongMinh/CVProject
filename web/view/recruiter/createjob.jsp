<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>

    <head>

        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <title>Create Job</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/job-form.css">

    </head>

    <body>

        <div class="job-container">

            <!-- HEADER -->
            <div class="job-header">

                <h1>Tạo tin tuyển dụng mới</h1>

                

            </div>

            <!-- SUCCESS MESSAGE -->
            <c:if test="${not empty message}">
                <div class="success-message">
                    ${message}
                </div>
            </c:if>

            <!-- COMPANY INFO -->
            <div class="company-box">

                <div class="company-info">

                    <label>Tên công ty</label>

                    <input type="text"
                           value="${company.companyName}"
                           readonly>

                </div>

                <div class="logo-box">

                    <img src="${company.logoUrl}"
                         alt="Company Logo">

                </div>

            </div>

            <!-- FORM -->
            <form id="createForm"
                  action="${pageContext.request.contextPath}/createjob"
                  method="post">

                <!-- ROW 1 -->
                <div class="grid-3">

                    <div class="form-group">

                        <label>tiêu đề</label>

                        <input type="text"
                               name="job_title"
                               placeholder="Frontend Developer"
                               required>

                    </div>

                    <div class="form-group">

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

                    <div class="form-group">

                        <label>Expired Date</label>

                        <input type="date"
                               name="expired_at"
                               required>

                    </div>

                </div>
               



                <!-- LOCATION -->

                <div class="grid-1">

                    <div class="form-group">

                        <label>Tỉnh/Thành phố</label>

                        <select id="city"
                                name="location"
                                required>

                            <option value="">
                                Chọn tỉnh
                            </option>

                        </select>

                    </div>

                </div>

                <!-- SALARY -->

                <div class="section-block">

                    <h3 class="section-title">Lương</h3>

                    <div class="option-grid">

                        

                        <label class="option-card">
                            <input type="radio" name="salary" value="UNDER_10_MILLION">
                            <span>Dưới 10 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="FROM_10_TO_15_MILLION">
                            <span>10 - 15 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="FROM_15_TO_20_MILLION">
                            <span>15 - 20 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="FROM_20_TO_25_MILLION">
                            <span>20 - 25 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="FROM_25_TO_30_MILLION">
                            <span>25 - 30 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="FROM_30_TO_50_MILLION">
                            <span>30 - 50 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="OVER_50_MILLION">
                            <span>Above 50 triệu</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="salary" value="NEGOTIABLE">
                            <span>Có thể thương lượng</span>
                        </label>

                    </div>

                </div>

                <!-- EXPERIENCE -->

                <div class="section-block">

                    <h3 class="section-title">Kinh nghiệm</h3>

                    <div class="option-grid">

                        <label class="option-card">
                            <input type="radio" name="experience" value="NO_EXPERIENCE" checked>
                            <span>Không kinh nghiệm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="UNDER_1_YEAR">
                            <span>Dưới 1 năm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="ONE_YEAR">
                            <span>1 năm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="TWO_YEARS">
                            <span>2 năm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="THREE_YEARS">
                            <span>3 năm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="FOUR_YEARS">
                            <span>4 năm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="FIVE_YEARS">
                            <span>5 năm</span>
                        </label>

                        <label class="option-card">
                            <input type="radio" name="experience" value="OVER_5_YEARS">
                            <span>trên 5 năm</span>
                        </label>

                    </div>

                </div>

                <!-- QUANTITY -->

                <div class="grid-1">

                    <div class="form-group">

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

                <div class="grid-1">

                    <div class="form-group">

                        <label>Số điện thoại liên hệ</label>

                        <input type="text"
                               value="${company.phone}"
                               readonly>

                    </div>

                </div>



                <!-- DESCRIPTION -->
                <div class="form-group margin-bottom">

                    <label>Mô tả công việc</label>

                    <textarea name="description"
                              placeholder="Enter job description here..."></textarea>

                </div>

                <!-- REQUIREMENTS -->
                <div class="form-group margin-bottom">

                    <label>Những yêu cầu</label>

                    <textarea name="requirements"
                              placeholder="Enter job requirements here..."></textarea>

                </div>

                <!-- BENEFITS -->
                <div class="form-group margin-bottom">

                    <label>Những lợi ích</label>

                    <textarea name="benefits"
                              placeholder="Enter benefits here..."></textarea>

                </div>

                <!-- BUTTONS -->
                <div class="button-group">
                    <button type="submit"
                            name="action"
                            value="add"
                            class="btn btn-success">
                        Add To List
                    </button>
                    <button type="submit"
                            class="btn btn-primary">
                        Submit For Review
                    </button>

                    <button type="reset"
                            class="btn btn-secondary">
                        Reset
                    </button>

                    <a href="${pageContext.request.contextPath}/home">

                        <button type="button"
                                class="btn btn-danger">
                            Cancel
                        </button>

                    </a>

                </div>

            </form>

        </div>


        <script>

            const citySelect =
                    document.getElementById("city");

            window.onload = async () => {

                try {

                    const response =
                            await fetch(
                                    "https://esgoo.net/api-tinhthanh/1/0.htm"
                                    );

                    const data =
                            await response.json();

                    citySelect.innerHTML =
                            '<option value="">Select Province</option>';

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
                            "LOAD PROVINCES ERROR",
                            e
                            );

                }

            };

        </script>



    </body>
</html>