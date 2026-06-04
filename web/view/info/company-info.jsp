
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
    <head>
        <title>Company Registration</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/company-info-style.css">
    </head>
    <body>

        <div class="page-wrapper">

            <div class="company-container">

                <div class="banner">
                    <h1>Register Your Company</h1>
                    <p>
                        Create a recruiter profile and start hiring qualified
                        candidates on our recruitment platform.
                    </p>
                </div>

                <%
                String rejectedMessage =
                        (String) session.getAttribute("rejectedMessage");

                if (rejectedMessage != null) {
                    session.removeAttribute("rejectedMessage");
                %>

                <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

                <script>
                    Swal.fire({
                        icon: 'warning',
                        title: 'Company Rejected',
                        text: '<%= rejectedMessage %>',
                        confirmButtonText: 'Update Information'
                    });
                </script>

                <%
                }
                %>


                <div class="step-box">
                    <div class="step">1</div>
                    <div class="step-line"></div>
                    <div class="step-label">
                        Company Information
                    </div>
                </div>

                <div class="form-card">

                    <div class="section-title">
                        <h2>Company Details</h2>
                        <p>
                            Please provide accurate information about your company.
                        </p>
                    </div>

                    <% String error = (String) request.getAttribute("error"); %>

                    <% if (error != null) { %>
                    <div style="
                         background:#ffe5e5;
                         color:#d32f2f;
                         border:1px solid #d32f2f;
                         padding:12px;
                         border-radius:8px;
                         margin-bottom:20px;
                         font-weight:500;">
                        <%= error %>
                    </div>
                    <% } %>

                    <form action="${pageContext.request.contextPath}/company-register"
                          method="post"
                          enctype="multipart/form-data">

                        <div class="form-grid">

                            <div class="form-group">
                                <label>Company Name *</label>
                                <input type="text"
                                       name="companyName"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Tax Code *</label>
                                <input type="text"
                                       name="taxCode"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Company Size</label>

                                <select name="companySize">
                                    <option value="">Select company size</option>
                                    <option>1 - 10 Employees</option>
                                    <option>11 - 50 Employees</option>
                                    <option>51 - 200 Employees</option>
                                    <option>201 - 500 Employees</option>
                                    <option>500+ Employees</option>
                                </select>
                            </div>

                            <div class="form-group">
                                <label>Company Email *</label>
                                <input type="email"
                                       name="email"
                                       required>
                            </div>

                            <div class="form-group full">
                                <label>Address *</label>
                                <input type="text"
                                       name="address"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Phone Number</label>
                                <input type="text"
                                       name="phoneNumber">
                            </div>

                            <div class="form-group">
                                <label>Website URL</label>
                                <input type="text"
                                       name="websiteUrl">
                            </div>

                            <div class="form-group full">
                                <label>Company Logo</label>

                                <div class="logo-upload">
                                    <input type="file"
                                           name="logo"
                                           accept="image/*">
                                </div>
                            </div>

                            <div class="form-group full">
                                <label>Company Description</label>

                                <textarea name="description"
                                          placeholder="Tell candidates about your company, culture and mission..."></textarea>
                            </div>

                        </div>

                        <button class="submit-btn" type="submit">
                            Continue Registration
                        </button>

                    </form>

                </div>

            </div>

        </div>

    </body>
</html>

