
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
    <head>
        <title>Company Registration</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/company-info-style.css">
    </head>
    <body>

        <a href="${pageContext.request.contextPath}/login"
   style="
   position:fixed;
   top:20px;
   left:20px;

   padding:12px 20px;

   background:white;
   color:#1e293b;

   text-decoration:none;
   font-weight:600;

   border:1px solid #dbeafe;
   border-radius:16px;

   box-shadow:0 4px 12px rgba(0,0,0,0.08);

   z-index:999;">
    ← Trở lại trang đăng nhập
</a>

        <div class="page-wrapper">

            <div class="company-container">



                <div class="banner">
                    <h1>Đăng kí công ty của bạn</h1>
                    <p>
                        Tạo tài khoản nhà tuyển dụng và kết nối với các ứng viên chất lượng ngay hôm nay.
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
                        Thông tin công ty
                    </div>
                </div>

                <div class="form-card">

                    <div class="section-title">
                        <h2>Chi tiết công ty</h2>
                        <p>
                            Vui lòng cung cấp thông tin chính xác về công ty của bạn.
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
                                <label>Tên công ty *</label>
                                <input type="text"
                                       name="companyName"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Mã số thuế *</label>
                                <input type="text"
                                       name="taxCode"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Quy mô công ty *</label> 

                                <input type="text"
                                       name="companySize"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Email công ty *</label>
                                <input type="email"
                                       name="email"
                                       required>
                            </div>

                            <div class="form-group full">
                                <label>Địa chỉ công ty*</label>
                                <input type="text"
                                       name="address"
                                       required>
                            </div>

                            <div class="form-group">
                                <label>Số điện thoại</label>
                                <input type="text"
                                       name="phoneNumber">
                            </div>

                            <div class="form-group">
                                <label>Website</label>
                                <input type="text"
                                       name="websiteUrl">
                            </div>

                            <div class="form-group full">
                                <label>Logo công ty</label>

                                <div class="logo-upload">
                                    <input type="file"
                                           name="logo"
                                           accept="image/*">
                                </div>
                            </div>

                            <div class="form-group full">
                                <label>Mô tả công ty</label>

                                <textarea name="description"
                                          placeholder="Giới thiệu về doanh nghiệp của bạn..."></textarea>
                            </div>

                        </div>

                        <button class="submit-btn" type="submit">
                            Gửi đăng kí
                        </button>

                    </form>

                </div>

            </div>

        </div>

    </body>
</html>

