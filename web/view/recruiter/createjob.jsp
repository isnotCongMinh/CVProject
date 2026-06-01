<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>

<html>

    <head>


        <meta http-equiv="Content-Type"
              content="text/html; charset=UTF-8">

        <meta name="viewport"
              content="width=device-width, initial-scale=1.0">

        <title>Create Job</title>

        <link rel="stylesheet"
              href="/CVProject/css/job-form.css">


    </head>

    <body>

        <div class="job-container">


            <!-- HEADER -->
            <div class="job-header">

                <h1>Create A New Job Posting</h1>

                <select class="status-select"
                        name="status"
                        form="createForm">

                    <option value="ACTIVE">ACTIVE</option>
                    <option value="PENDING">PENDING</option>
                    <option value="DRAFT">DRAFT</option>

                </select>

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

                    <label>Company Name</label>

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

                        <label>Job Title</label>

                        <input type="text"
                               name="job_title"
                               placeholder="Frontend Developer"
                               required>

                    </div>

                    <div class="form-group">

                        <label>Job Level</label>

                        <select name="level">

                            <option value="Intern">Intern</option>
                            <option value="Fresher">Fresher</option>
                            <option value="Junior">Junior</option>
                            <option value="Middle">Middle</option>
                            <option value="Senior">Senior</option>

                        </select>

                    </div>

                    <div class="form-group">

                        <label>Expired Date</label>

                        <input type="date"
                               name="expired_at"
                               required>

                    </div>

                </div>

                <!-- ROW 2 -->
                <div class="grid-3">

                   <div class="form-group">
    <label>Province / City</label>
    <select id="city"
            name="city"
            required>
        <option value="">
            Select City
        </option>
    </select>
</div>

<div class="form-group">
    <label>District</label>
    <select id="district"
            name="district"
            required>
        <option value="">
            Select District
        </option>
    </select>
</div>

<div class="form-group">
    <label>Ward</label>
    <select id="ward"
            name="ward"
            required>
        <option value="">
            Select Ward
        </option>
    </select>
</div>
<div class="grid-1">

    <div class="form-group">
        <label>Address Detail</label>

        <input type="text"
               name="address_detail"
               placeholder="123 Nguyen Hue Street"
               required>
    </div>

</div>
                </div>

                <!-- ROW 3 -->
                <div class="grid-3">

                    <div class="form-group">

                        <label>Salary</label>

                        <input type="text"
                               name="salary"
                               placeholder="$1000 - $2000"
                               required>

                    </div>

                    <div class="form-group">

                        <label>Quantity</label>

                        <input type="number"
                               name="quantity"
                               min="1"
                               required>

                    </div>

                    <div class="form-group">

                        <label>Experience</label>

                        <input type="text"
                               name="experience"
                               placeholder="2 years experience"
                               required>

                    </div>

                </div>

                <!-- ROW 4 -->
                <div class="grid-2">

                    <div class="form-group">

                        <label>Contact Phone</label>

                        <input type="text"
                               value="${company.phone}"
                               readonly>

                    </div>

                </div>

                <!-- DESCRIPTION -->
                <div class="form-group margin-bottom">

                    <label>Job Description</label>

                    <textarea name="description"
                              placeholder="Enter job description here..."></textarea>

                </div>

                <!-- REQUIREMENTS -->
                <div class="form-group margin-bottom">

                    <label>Requirements</label>

                    <textarea name="requirements"
                              placeholder="Enter job requirements here..."></textarea>

                </div>

                <!-- BENEFITS -->
                <div class="form-group margin-bottom">

                    <label>Benefits</label>

                    <textarea name="benefits"
                              placeholder="Enter benefits here..."></textarea>

                </div>

                <!-- BUTTON -->
                <div class="button-group">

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

const citySelect = document.getElementById("city");
const districtSelect = document.getElementById("district");
const wardSelect = document.getElementById("ward");

// ================= LOAD PROVINCES =================

window.onload = async function () {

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

            option.dataset.id =
                province.id;

            citySelect.appendChild(option);

        });

    } catch (e) {

        console.error(
            "LOAD PROVINCES ERROR",
            e
        );

    }

};

// ================= LOAD DISTRICTS =================

citySelect.addEventListener(
    "change",
    async function () {

        districtSelect.innerHTML =
            '<option value="">Select District</option>';

        wardSelect.innerHTML =
            '<option value="">Select Ward</option>';

        const provinceId =
            this.options[this.selectedIndex]
                .dataset.id;

        if (!provinceId)
            return;

        try {

            const response =
                await fetch(
                    `https://esgoo.net/api-tinhthanh/2/${provinceId}.htm`
                );

            const data =
                await response.json();

            data.data.forEach(district => {

                const option =
                    document.createElement("option");

                option.value =
                    district.full_name;

                option.textContent =
                    district.full_name;

                option.dataset.id =
                    district.id;

                districtSelect.appendChild(option);

            });

        } catch (e) {

            console.error(
                "LOAD DISTRICTS ERROR",
                e
            );

        }

    }
);

// ================= LOAD WARDS =================

districtSelect.addEventListener(
    "change",
    async function () {

        wardSelect.innerHTML =
            '<option value="">Select Ward</option>';

        const districtId =
            this.options[this.selectedIndex]
                .dataset.id;

        if (!districtId)
            return;

        try {

            const response =
                await fetch(
                    `https://esgoo.net/api-tinhthanh/3/${districtId}.htm`
                );

            const data =
                await response.json();

            data.data.forEach(ward => {

                const option =
                    document.createElement("option");

                option.value =
                    ward.full_name;

                option.textContent =
                    ward.full_name;

                wardSelect.appendChild(option);

            });

        } catch (e) {

            console.error(
                "LOAD WARDS ERROR",
                e
            );

        }

    }
);

</script>

    </body>

</html>
