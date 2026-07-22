<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Thay đổi mật khẩu</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/adminChange-password.css" rel="stylesheet">

    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <main class="main-content">
                <div class="admin-password-page">
                    <div class="admin-password-shell">
                        <div class="admin-password-head">
                            <div>
                                <h1 class="admin-password-title">Thay đổi mật khẩu</h1>
                                <p class="admin-password-subtitle">
                                    Cập nhật mật khẩu đăng nhập để bảo vệ tài khoản của bạn.
                                </p>
                            </div>
                            <a href="${pageContext.request.contextPath}/admin/profile" class="cancel-top-btn">
                                <i class="bi bi-arrow-left"></i>
                                Quay lại
                            </a>
                        </div>

                        <section class="admin-password-card">
                            <div class="admin-password-card-head">
                                <div class="admin-password-icon">
                                    <i class="bi bi-shield-lock"></i>
                                </div>
                                <div>
                                    <h2 class="admin-password-heading">Bảo mật tài khoản</h2>
                                    <p class="admin-password-note">
                                        Sử dụng mật khẩu đủ mạnh và không chia sẻ mật khẩu với người khác.
                                    </p>
                                </div>
                            </div>

                            <c:if test="${not empty errorMessage}">
                                <div class="alert alert-danger admin-password-alert" role="alert">
                                    <i class="bi bi-exclamation-circle"></i>
                                    <span><c:out value="${errorMessage}" /></span>
                                </div>
                            </c:if>

                            <c:if test="${not empty successMessage}">
                                <div class="alert alert-success admin-password-alert" role="alert">
                                    <i class="bi bi-check-circle"></i>
                                    <span><c:out value="${successMessage}" /></span>
                                </div>
                            </c:if>

                            <form action="${pageContext.request.contextPath}/admin/change-password"
                                  method="post"
                                  autocomplete="off"
                                  class="admin-password-form">
                                <div>
                                    <label for="email" class="form-label admin-password-label">Email đăng nhập</label>
                                    <input type="email"
                                           id="email"
                                           class="form-control admin-password-input admin-readonly-input"
                                           value="${fn:escapeXml(currentUser.email)}"
                                           autocomplete="off"
                                           readonly>
                                </div>

                                <div>
                                    <label for="currentPassword" class="form-label admin-password-label">Mật khẩu hiện tại</label>
                                    <input type="password"
                                           id="currentPassword"
                                           name="currentPassword"
                                           class="form-control admin-password-input"
                                           value=""
                                           autocomplete="new-password">
                                </div>

                                <div>
                                    <label for="newPassword" class="form-label admin-password-label">Mật khẩu mới</label>
                                    <input type="password"
                                           id="newPassword"
                                           name="newPassword"
                                           class="form-control admin-password-input"
                                           value=""
                                           autocomplete="new-password">
                                    <div class="admin-password-hint">Mật khẩu mới cần tối thiểu 10 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.</div>
                                    <c:if test="${not empty passwordErrors}">
                                        <div class="alert alert-danger admin-password-alert mt-2 mb-0" role="alert">
                                            <i class="bi bi-exclamation-circle"></i>
                                            <ul class="mb-0 ps-3">
                                                <c:forEach var="err" items="${passwordErrors}">
                                                    <li><c:out value="${err}" /></li>
                                                </c:forEach>
                                            </ul>
                                        </div>
                                    </c:if>
                                </div>

                                <div>
                                    <label for="confirmPassword" class="form-label admin-password-label">Xác nhận mật khẩu mới</label>
                                    <input type="password"
                                           id="confirmPassword"
                                           name="confirmPassword"
                                           class="form-control admin-password-input"
                                           value=""
                                           autocomplete="new-password">
                                </div>

                                <div class="admin-password-actions">
                                    <button type="submit" class="admin-save-password-btn">
                                        <i class="bi bi-check-circle"></i>
                                        Lưu thay đổi
                                    </button>
                                </div>
                            </form>
                        </section>
                    </div>
                </div>
            </main>
        </div>
    </body>
</html>
