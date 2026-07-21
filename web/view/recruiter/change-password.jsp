<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <title>Thay đổi mật khẩu</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.13.1/font/bootstrap-icons.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recruiterProfile.css">

        <style>
            .recruiter-password-content {
                align-items: center;
                display: flex;
                justify-content: center;
                min-height: calc(100vh - 56px);
                padding: 32px 0;
            }

            .password-page-head {
                align-items: flex-start;
                display: block;
                margin-bottom: 24px;
            }

            .change-password-shell {
                width: 100%;
                max-width: 780px;
            }

            .password-topbar {
                display: flex;
                justify-content: flex-start;
                margin-bottom: 16px;
            }

            .back-profile-btn {
                background: #ffffff;
                border: 1px solid #dbe3ee;
                border-radius: 12px;
                color: #334155;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 9px;
                font-weight: 700;
                min-height: 48px;
                padding: 12px 17px;
                text-decoration: none;
                box-shadow: 0 8px 18px rgba(15, 23, 42, 0.05);
                transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease, transform 0.18s ease, box-shadow 0.18s ease;
            }

            .back-profile-btn:hover {
                background: #f8fafc;
                border-color: #93c5fd;
                color: var(--recruiter-primary);
                transform: translateY(-1px);
                box-shadow: 0 12px 24px rgba(37, 99, 235, 0.12);
            }

            .back-profile-btn i {
                font-size: 17px;
            }

            .change-password-card {
                width: 100%;
                background: rgba(255, 255, 255, 0.96);
                border: 1px solid var(--recruiter-border);
                border-radius: 18px;
                box-shadow: var(--recruiter-shadow);
                padding: 28px;
            }

            .change-password-card-header {
                display: flex;
                align-items: flex-start;
                gap: 14px;
                margin-bottom: 22px;
            }

            .change-password-icon {
                width: 46px;
                height: 46px;
                border-radius: 14px;
                background: var(--recruiter-soft-blue);
                color: var(--recruiter-primary);
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
                font-size: 22px;
            }

            .change-password-heading {
                color: var(--recruiter-text);
                font-size: 20px;
                font-weight: 750;
                margin: 0 0 5px;
            }

            .change-password-note {
                color: var(--recruiter-muted);
                font-size: 14px;
                line-height: 1.55;
                margin: 0;
            }

            .password-alert {
                display: flex;
                align-items: flex-start;
                gap: 10px;
                border: 0;
                border-radius: 14px;
                font-weight: 600;
                margin-bottom: 18px;
                padding: 13px 15px;
            }

            .change-password-form {
                display: grid;
                gap: 16px;
            }

            .password-label {
                color: #334155;
                font-size: 14px;
                font-weight: 700;
                margin-bottom: 8px;
            }

            .password-input {
                min-height: 50px;
                border: 1px solid #dbe3ef;
                border-radius: 13px;
                background: #ffffff;
                color: var(--recruiter-text);
                font-size: 15px;
                padding: 12px 14px;
                transition: border-color 0.18s ease, box-shadow 0.18s ease, background 0.18s ease;
            }

            .password-input:hover {
                border-color: #cbd5e1;
                background: #fbfdff;
            }

            .password-input:focus {
                border-color: var(--recruiter-primary);
                box-shadow: 0 0 0 4px rgba(13, 110, 253, 0.12);
            }

            .readonly-input {
                background: #f8fafc;
                color: #64748b;
            }

            .password-hint {
                color: var(--recruiter-muted);
                font-size: 13px;
                margin-top: 7px;
            }

            .password-actions-row {
                display: flex;
                justify-content: flex-end;
                margin-top: 4px;
            }

            .save-password-btn {
                background: var(--recruiter-primary);
                border: 1px solid var(--recruiter-primary);
                border-radius: 12px;
                color: #ffffff;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 9px;
                font-weight: 750;
                min-height: 48px;
                padding: 12px 18px;
                box-shadow: 0 8px 18px rgba(13, 110, 253, 0.22);
                transition: background 0.18s ease, border-color 0.18s ease, transform 0.18s ease, box-shadow 0.18s ease;
            }

            .save-password-btn:hover {
                background: #0B5ED7;
                border-color: #0B5ED7;
                color: #ffffff;
                transform: translateY(-1px);
                box-shadow: 0 12px 26px rgba(13, 110, 253, 0.28);
            }

            @media (max-width: 991px) {
                .password-page-head {
                    display: block;
                }
            }

            @media (max-width: 575px) {
                .change-password-card {
                    padding: 22px;
                }

                .change-password-card-header {
                    display: grid;
                }

                .save-password-btn {
                    width: 100%;
                }

                .password-actions-row {
                    justify-content: stretch;
                }

                .password-topbar .back-profile-btn {
                    width: 100%;
                }
            }
        </style>
    </head>
    <body>
        <div class="admin-wrapper recruiter-layout">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="page-content recruiter-page">
                    <div class="recruiter-shell recruiter-password-content">
                        <div class="change-password-shell">
                            <div class="password-topbar">
                                <a href="${pageContext.request.contextPath}/recruiter/profile" class="back-profile-btn">
                                    <i class="bi bi-arrow-left"></i>
                                    Quay lại
                                </a>
                            </div>

                            <div class="page-head password-page-head">
                                <h1 class="page-title">Thay đổi mật khẩu</h1>
                                <p class="page-subtitle">Cập nhật mật khẩu đăng nhập để bảo vệ tài khoản của bạn.</p>
                            </div>

                            <section class="change-password-card">
                                <div class="change-password-card-header">
                                    <div class="change-password-icon">
                                        <i class="bi bi-shield-lock"></i>
                                    </div>
                                    <div>
                                        <h2 class="change-password-heading">Bảo mật tài khoản</h2>
                                        <p class="change-password-note">Sử dụng mật khẩu đủ mạnh và không chia sẻ mật khẩu với người khác.</p>
                                    </div>
                                </div>

                                <c:if test="${not empty errorMessage}">
                                    <div class="alert alert-danger password-alert" role="alert">
                                        <i class="bi bi-exclamation-circle"></i>
                                        <span><c:out value="${errorMessage}"/></span>
                                    </div>
                                </c:if>

                                <c:if test="${not empty successMessage}">
                                    <div class="alert alert-success password-alert" role="alert">
                                        <i class="bi bi-check-circle"></i>
                                        <span><c:out value="${successMessage}"/></span>
                                    </div>
                                </c:if>

                                <form action="${pageContext.request.contextPath}/recruiter/change-password"
                                      method="post"
                                      autocomplete="off"
                                      class="change-password-form">
                                    <div>
                                        <label for="email" class="form-label password-label">Email đăng nhập</label>
                                        <input type="email"
                                               id="email"
                                               class="form-control password-input readonly-input"
                                               value="<c:out value='${currentUser.email}'/>"
                                               autocomplete="off"
                                               readonly>
                                    </div>

                                    <div>
                                        <label for="currentPassword" class="form-label password-label">Mật khẩu hiện tại</label>
                                        <input type="password"
                                               id="currentPassword"
                                               name="currentPassword"
                                               class="form-control password-input"
                                               value=""
                                               autocomplete="new-password">
                                    </div>

                                    <div>
                                        <label for="newPassword" class="form-label password-label">Mật khẩu mới</label>
                                        <input type="password"
                                               id="newPassword"
                                               name="newPassword"
                                               class="form-control password-input"
                                               value=""
                                               autocomplete="new-password">
                                        <div class="password-hint">Mật khẩu mới cần có tối thiểu 8 ký tự, gồm chữ hoa, chữ thường và số.</div>
                                        <c:if test="${not empty passwordErrors}">
                                            <div class="alert alert-danger password-alert mt-2 mb-0" role="alert">
                                                <i class="bi bi-exclamation-circle"></i>
                                                <ul class="mb-0 ps-3">
                                                    <c:forEach var="err" items="${passwordErrors}">
                                                        <li><c:out value="${err}"/></li>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                        </c:if>
                                    </div>

                                    <div>
                                        <label for="confirmPassword" class="form-label password-label">Xác nhận mật khẩu mới</label>
                                        <input type="password"
                                               id="confirmPassword"
                                               name="confirmPassword"
                                               class="form-control password-input"
                                               value=""
                                               autocomplete="new-password">
                                    </div>

                                    <div class="password-actions-row">
                                        <button type="submit" class="save-password-btn">
                                            <i class="bi bi-check-circle"></i>
                                            Lưu thay đổi
                                        </button>
                                    </div>
                                </form>
                            </section>
                        </div>
                    </div>
                </div>
            </main>
        </div>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/js/bootstrap.bundle.min.js"></script>
    </body>
</html>
