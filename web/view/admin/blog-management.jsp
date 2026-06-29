<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <base href="${pageContext.request.contextPath}/">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Quản lý bài đăng – Admin</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.min.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/sidebar.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/blog.css" rel="stylesheet">
        <link href="${pageContext.request.contextPath}/css/blog-management.css" rel="stylesheet">
    </head>
    <body>
        <div class="admin-wrapper">
            <%@ include file="./sidebar.jsp" %>

            <div class="main-content">
                <div class="page-content">

                    <%-- Header --%>
                    <div class="page-header d-flex align-items-center justify-content-between">
                        <div>
                            <h5><i class="bi bi-journals text-primary me-2"></i>Quản lý bài đăng</h5>
                            <p>Duyệt, từ chối và quản lý toàn bộ bài đăng trong hệ thống</p>
                        </div>

                        <%-- Header actions --%>
                        <div class="page-header-actions">
                        <div class="dropdown">
                            <button class="btn btn-light position-relative shadow-sm"
                                    id="adminBlogNotificationBtn"
                                    type="button"
                                    data-notification-toggle="dropdown"
                                    data-bs-auto-close="outside"
                                    title="Thong bao">
                                <i class="bi bi-bell"></i>
                                <c:if test="${blogUnreadNotifications > 0}">
                                    <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                                        ${blogUnreadNotifications}
                                    </span>
                                </c:if>
                            </button>
                            <div class="dropdown-menu dropdown-menu-end shadow border-0 p-2"
                                 id="adminBlogNotificationMenu"
                                 style="min-width:320px;border-radius:14px">
                                <div class="fw-semibold px-2 py-2">Thong bao</div>
                                <c:choose>
                                    <c:when test="${empty blogNotifications}">
                                        <div class="text-muted px-2 py-3" style="font-size:13px">
                                            Chua co thong bao nao.
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach items="${blogNotifications}" var="noti">
                                            <a class="dropdown-item rounded-3 py-2 ${noti.isRead ? '' : 'fw-semibold bg-light'}"
                                               href="${pageContext.request.contextPath}/notification/read?id=${noti.id}">
                                                <div class="fw-semibold" style="font-size:13px">
                                                    <c:out value="${noti.title}"/>
                                                </div>
                                                <div class="text-muted" style="font-size:12px;white-space:normal">
                                                    <c:out value="${noti.message}"/>
                                                </div>
                                            </a>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <a href="${pageContext.request.contextPath}/admin/blog/form"
                           class="btn-create d-inline-flex align-items-center gap-1">
                            <i class="bi bi-plus-lg"></i> Đăng bài
                        </a>
                    </div>
                    </div>

                    <c:set var="cntPending" value="0"/>
                    <c:set var="cntApprove" value="0"/>
                    <c:set var="cntReject"  value="0"/>
                    <c:forEach items="${posts}" var="p">
                        <c:if test="${p.status.name() eq 'PENDING'}"><c:set var="cntPending" value="${cntPending + 1}"/></c:if>
                        <c:if test="${p.status.name() eq 'APPROVE'}"><c:set var="cntApprove" value="${cntApprove + 1}"/></c:if>
                        <c:if test="${p.status.name() eq 'REJECT'}"> <c:set var="cntReject"  value="${cntReject  + 1}"/></c:if>
                    </c:forEach>
                    <div class="stats-row">
                        <div class="stat-card">
                            <div class="stat-icon stat-icon-all"><i class="bi bi-journals"></i></div>
                            <div><div class="stat-value">${fn:length(posts)}</div><div class="stat-label">Tổng</div></div>
                        </div>
                        <div class="stat-card">
                            <div class="stat-icon stat-icon-pending"><i class="bi bi-hourglass-split"></i></div>
                            <div><div class="stat-value">${cntPending}</div><div class="stat-label">Chờ duyệt</div></div>
                        </div>
                        <div class="stat-card">
                            <div class="stat-icon stat-icon-approve"><i class="bi bi-check-circle"></i></div>
                            <div><div class="stat-value">${cntApprove}</div><div class="stat-label">Đã duyệt</div></div>
                        </div>
                        <div class="stat-card">
                            <div class="stat-icon stat-icon-reject"><i class="bi bi-x-circle"></i></div>
                            <div><div class="stat-value">${cntReject}</div><div class="stat-label">Từ chối</div></div>
                        </div>
                    </div>

                    <%-- Status tabs --%>
                    <div class="status-tabs" style="display:none">
                        <a href="${pageContext.request.contextPath}/admin/blog?keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${empty param.status ? 'tab-all' : ''}">Tất cả</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?status=pending&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.status eq 'pending' ? 'tab-pending' : ''}"> Chờ duyệt</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?status=approve&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.status eq 'approve' ? 'tab-approve' : ''}"> Đã duyệt</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?status=reject&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.status eq 'reject' ? 'tab-reject' : ''}"> Từ chối</a>
                        <c:choose>
                            <c:when test="${param.mine eq '1'}">
                                <a href="${pageContext.request.contextPath}/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                                   class="status-tab tab-all">
                                    <i class="bi bi-person-lines-fill me-1"></i> Của tôi
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}&mine=1"
                                   class="status-tab">
                                    <i class="bi bi-person-lines-fill me-1"></i> Của tôi
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="status-tabs">
                        <a href="${pageContext.request.contextPath}/admin/blog?keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${empty param.status and param.mine ne '1' ? 'tab-all' : ''}">Tất cả</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?status=pending&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.status eq 'pending' ? 'tab-pending' : ''}">Chờ duyệt</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?status=approve&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.status eq 'approve' ? 'tab-approve' : ''}">Đã duyệt</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?status=reject&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.status eq 'reject' ? 'tab-reject' : ''}">Từ chối</a>
                        <a href="${pageContext.request.contextPath}/admin/blog?mine=1&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                           class="status-tab ${param.mine eq '1' ? 'tab-all' : ''}">Của tôi</a>
                    </div>

                    <%-- Filter bar --%>
                    <form action="${pageContext.request.contextPath}/admin/blog" method="get" class="filter-bar">
                        <input type="hidden" name="status" value="${fn:escapeXml(param.status)}">
                        <input type="hidden" name="mine" value="${fn:escapeXml(param.mine)}">
                        <div class="search-wrap">
                            <i class="bi bi-search"></i>
                            <input type="text" name="keyword"
                                   placeholder="Tìm theo tiêu đề, nội dung..."
                                   value="${fn:escapeXml(param.keyword)}">
                        </div>
                        <select name="sort" class="filter-select">
                            <option value="newest" ${param.sort eq 'newest' or empty param.sort ? 'selected' : ''}>Mới nhất</option>
                            <option value="oldest" ${param.sort eq 'oldest' ? 'selected' : ''}>Cũ nhất</option>
                        </select>
                        <button type="submit" class="btn-filter">Lọc</button>
                        <%--
                            <c:when test="${param.mine eq '1'}">
                                <a href="${pageContext.request.contextPath}/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}"
                                   class="btn-filter d-inline-flex align-items-center gap-1">
                                    <i class="bi bi-journals"></i> Tất cả
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}&mine=1"
                                   class="btn-filter d-inline-flex align-items-center gap-1">
                                    <i class="bi bi-person-lines-fill"></i> Của tôi
                                </a>
                            </c:otherwise>
                        --%>
                    </form>

                    <%-- Table --%>
                    <div class="table-card">
                        <c:choose>
                            <c:when test="${empty posts}">
                                <div class="empty-state">
                                    <i class="bi bi-inbox"></i>
                                    <p>Không có bài đăng nào phù hợp</p>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <table>
                                    <thead>
                                        <tr>
                                            <th style="width:48px">#</th>
                                            <th style="width:64px">Ảnh</th>
                                            <th>Tiêu đề</th>
                                            <th style="width:160px">Tác giả</th>
                                            <th style="width:110px">Trạng thái</th>
                                            <th style="width:110px">Ngày tạo</th>
                                            <th style="width:130px" class="text-center">Hành động</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${posts}" var="post" varStatus="st">
                                            <tr>
                                                <td class="text-muted">${st.index + 1}</td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty post.attachments}">
                                                            <c:choose>
                                                                <c:when test="${fn:startsWith(post.attachments[0].url,'http')}">
                                                                    <img src="${post.attachments[0].url}" class="thumb-mini" alt="">
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <img src="${pageContext.request.contextPath}${post.attachments[0].url}" class="thumb-mini" alt="">
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="thumb-placeholder"><i class="bi bi-file-earmark-text"></i></div>
                                                            </c:otherwise>
                                                        </c:choose>
                                                </td>
                                                <td>
                                                    <div class="cell-title">
                                                        <span class="t-title">${fn:escapeXml(post.title)}</span>
                                                        <span class="t-excerpt">${fn:escapeXml(post.content)}</span>
                                                    </div>
                                                </td>
                                                <td>
                                                    <div class="author-cell">
                                                        <div class="author-avatar">
                                                            <c:choose>
                                                                <c:when test="${not empty post.userCreated.avatarUrl}">
                                                                    <img src="${pageContext.request.contextPath}/${post.userCreated.avatarUrl}" alt="">
                                                                </c:when>
                                                                <c:when test="${not empty post.userCreated.fullName}">
                                                                    ${fn:toUpperCase(fn:substring(post.userCreated.fullName,0,1))}
                                                                </c:when>
                                                                <c:otherwise>U</c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                        <span class="author-name-text">
                                                            <c:out value="${post.userCreated.fullName}" default="Unknown"/>
                                                        </span>
                                                    </div>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${post.status.name() eq 'APPROVE'}"><span class="badge-approve">Đã duyệt</span></c:when>
                                                        <c:when test="${post.status.name() eq 'PENDING'}"><span class="badge-pending">Chờ duyệt</span></c:when>
                                                        <c:when test="${post.status.name() eq 'REJECT'}"><span class="badge-reject">Từ chối</span></c:when>
                                                    </c:choose>
                                                </td>
                                                <td class="text-muted">
                                                    <c:if test="${post.createdAt != null}">
                                                        ${fn:substring(post.createdAt.toString(), 0, 10)}
                                                    </c:if>
                                                </td>
                                                <td class="text-center">
                                                    <a href="${pageContext.request.contextPath}/admin/blog/detail?postId=${post.postId}"
   class="btn-icon btn-icon-view" title="Xem">
                                                        <i class="bi bi-eye"></i>
                                                    </a>
                                                    <c:if test="${post.status.name() ne 'APPROVE'}">
                                                        <button class="btn-icon btn-icon-approve" title="Duyệt"
                                                                onclick="confirmApprove('${post.postId}')">
                                                            <i class="bi bi-check-lg"></i>
                                                        </button>
                                                    </c:if>
                                                    <c:if test="${post.status.name() ne 'REJECT'}">
                                                        <button class="btn-icon btn-icon-reject" title="Từ chối"
                                                                onclick="confirmReject('${post.postId}')">
                                                            <i class="bi bi-x-lg"></i>
                                                        </button>
                                                    </c:if>
                                                    <button class="btn-icon btn-icon-del" title="Xóa"
                                                            onclick="confirmDelete('${post.postId}')">
                                                        <i class="bi bi-trash"></i>
                                                    </button>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </c:otherwise>
                        </c:choose>
                    </div>

                </div><%-- /page-content --%>
            </div><%-- /main-content --%>
        </div><%-- /admin-wrapper --%>

        <%-- Hidden forms cho actions --%>
        <form id="approveForm" action="${pageContext.request.contextPath}/blog/approve" method="post" style="display:none">
            <input type="hidden" name="postId" id="approvePostId">
            <input type="hidden" name="back" value="/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}&mine=${param.mine}">
        </form>
        <form id="rejectForm" action="${pageContext.request.contextPath}/blog/reject" method="post" style="display:none">
            <input type="hidden" name="postId" id="rejectPostId">
            <input type="hidden" name="back" value="/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}&mine=${param.mine}">
        </form>
        <form id="deleteForm" action="${pageContext.request.contextPath}/admin/blog" method="post" style="display:none">
            <input type="hidden" name="postId" id="deletePostId">
            <input type="hidden" name="back" value="/admin/blog?status=${fn:escapeXml(param.status)}&keyword=${fn:escapeXml(param.keyword)}&sort=${param.sort}&mine=${param.mine}">
        </form>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11/dist/sweetalert2.all.min.js"></script>
        <script>
                                                                document.addEventListener('DOMContentLoaded', function () {
                                                                    const btn = document.getElementById('adminBlogNotificationBtn');
                                                                    const menu = document.getElementById('adminBlogNotificationMenu');
                                                                    if (btn && menu) {
                                                                        btn.addEventListener('click', function (event) {
                                                                            event.preventDefault();
                                                                            event.stopPropagation();
                                                                            if (window.bootstrap && window.bootstrap.Dropdown) {
                                                                                window.bootstrap.Dropdown.getOrCreateInstance(btn).toggle();
                                                                                return;
                                                                            }
                                                                            menu.classList.toggle('show');
                                                                        });
                                                                    }

                                                                    const accountBtn = document.querySelector('.account-dropdown .account-trigger');
                                                                    const accountMenu = document.querySelector('.account-dropdown .account-menu');
                                                                    if (accountBtn && accountMenu) {
                                                                        accountBtn.addEventListener('click', function (event) {
                                                                            event.preventDefault();
                                                                            event.stopPropagation();
                                                                            if (window.bootstrap && window.bootstrap.Dropdown) {
                                                                                window.bootstrap.Dropdown.getOrCreateInstance(accountBtn).toggle();
                                                                                return;
                                                                            }
                                                                            accountMenu.classList.toggle('show');
                                                                            accountBtn.setAttribute('aria-expanded', accountMenu.classList.contains('show'));
                                                                        });
                                                                    }

                                                                    document.addEventListener('click', function (event) {
                                                                        if (menu && menu.classList.contains('show')
                                                                                && !menu.contains(event.target)
                                                                                && !btn.contains(event.target)) {
                                                                            menu.classList.remove('show');
                                                                        }
                                                                        if (accountMenu && accountMenu.classList.contains('show')
                                                                                && !accountMenu.contains(event.target)
                                                                                && !accountBtn.contains(event.target)) {
                                                                            accountMenu.classList.remove('show');
                                                                            accountBtn.setAttribute('aria-expanded', 'false');
                                                                        }
                                                                    });
                                                                });

                                                                function confirmApprove(postId) {
                                                                    Swal.fire({
                                                                        icon: 'question', title: 'Duyệt bài đăng này?',
                                                                        showCancelButton: true,
                                                                        confirmButtonColor: '#16a34a', cancelButtonColor: '#64748b',
                                                                        confirmButtonText: 'Duyệt', cancelButtonText: 'Huỷ'
                                                                    }).then(r => {
                                                                        if (r.isConfirmed) {
                                                                            document.getElementById('approvePostId').value = postId;
                                                                            document.getElementById('approveForm').submit();
                                                                        }
                                                                    });
                                                                }
                                                                function confirmReject(postId) {
                                                                    Swal.fire({
                                                                        icon: 'warning', title: 'Từ chối bài đăng này?',
                                                                        showCancelButton: true,
                                                                        confirmButtonColor: '#ea580c', cancelButtonColor: '#64748b',
                                                                        confirmButtonText: 'Từ chối', cancelButtonText: 'Huỷ'
                                                                    }).then(r => {
                                                                        if (r.isConfirmed) {
                                                                            document.getElementById('rejectPostId').value = postId;
                                                                            document.getElementById('rejectForm').submit();
                                                                        }
                                                                    });
                                                                }
                                                                function confirmDelete(postId) {
                                                                    Swal.fire({
                                                                        icon: 'error', title: 'Xoá bài đăng?',
                                                                        text: 'Hành động này không thể hoàn tác.',
                                                                        showCancelButton: true,
                                                                        confirmButtonColor: '#ef4444', cancelButtonColor: '#64748b',
                                                                        confirmButtonText: 'Xoá', cancelButtonText: 'Huỷ'
                                                                    }).then(r => {
                                                                        if (r.isConfirmed) {
                                                                            document.getElementById('deletePostId').value = postId;
                                                                            document.getElementById('deleteForm').submit();
                                                                        }
                                                                    });
                                                                }
        </script>
        <%@ include file="./../public/notify.jsp" %>
    </body>
</html>
