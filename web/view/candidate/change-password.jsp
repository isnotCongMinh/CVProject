<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <base href="${pageContext.request.contextPath}/">
        <title>Thay đổi mật khẩu</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/candidateProfile.css">
    </head>
    <body>
        <%@ include file="./../public/header.jsp" %>

        <main class="password-page">
            <div class="container password-shell">
                <div class="password-topbar">
                    <a href="${pageContext.request.contextPath}/candidate/profile" class="back-profile-btn">
                        <i class="bi bi-arrow-left"></i>
                        Quay lại hồ sơ
                    </a>
                </div>

                <section class="password-card">
                    <div class="password-card-header">
                        <div class="password-icon">
                            <i class="bi bi-shield-lock"></i>
                        </div>
                        <div>
                            <div class="breadcrumb-text">Trang chủ / Hồ sơ / Hồ sơ ứng viên / Thay đổi mật khẩu</div>
                            <h1 class="page-title">Thay đổi mật khẩu</h1>
                            <p class="page-subtitle">Cập nhật mật khẩu đăng nhập để bảo vệ tài khoản của bạn.</p>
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

                    <form action="${pageContext.request.contextPath}/candidate/change-password"
                          method="post"
                          autocomplete="off"
                          class="password-form">
                        <div class="mb-3">
                            <label for="email" class="form-label password-label">Email đăng nhập</label>
                            <div class="input-with-icon">
                                <input type="email"
                                       id="email"
                                       class="form-control password-input readonly-input"
                                       value="<c:out value='${currentUser.email}'/>"
                                       autocomplete="off"
                                       readonly>
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="currentPassword" class="form-label password-label">Mật khẩu hiện tại</label>
                            <div class="input-with-icon">
                                <input type="password"
                                       id="currentPassword"
                                       name="currentPassword"
                                       class="form-control password-input"
                                       value=""
                                       autocomplete="new-password">
                            </div>
                        </div>

                        <div class="mb-3">
                            <label for="newPassword" class="form-label password-label">Mật khẩu mới</label>
                            <div class="input-with-icon">
                                <input type="password"
                                       id="newPassword"
                                       name="newPassword"
                                       class="form-control password-input"
                                       value=""
                                       autocomplete="new-password">
                            </div>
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

                        <div class="mb-4">
                            <label for="confirmPassword" class="form-label password-label">Xác nhận mật khẩu mới</label>
                            <div class="input-with-icon">
                                <input type="password"
                                       id="confirmPassword"
                                       name="confirmPassword"
                                       class="form-control password-input"
                                       value=""
                                       autocomplete="new-password">
                            </div>
                        </div>

                        <div class="password-actions-row">
                            <button type="submit" class="save-password-btn">
                                Lưu thay đổi
                            </button>
                        </div>
                    </form>
                </section>
            </div>
        </main>
    </body>
</html>
