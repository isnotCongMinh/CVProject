<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="modal fade"
     id="packageSwitchModal"
     tabindex="-1"
     aria-labelledby="packageSwitchModalLabel"
     aria-hidden="true"
     data-has-active-package="${not empty activePackage}"
     data-active-package-name="<c:out value='${activePackage.name}'/>">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 rounded-4 shadow">
            <div class="modal-header border-0 px-4 pt-4 pb-2">
                <div>
                    <div class="d-inline-flex align-items-center justify-content-center
                         rounded-circle bg-warning-subtle text-warning-emphasis mb-3"
                         style="width: 48px; height: 48px;">
                        <i class="bi bi-arrow-left-right fs-4"></i>
                    </div>
                    <h5 class="modal-title fw-bold" id="packageSwitchModalLabel">
                        Xác nhận chuyển gói dịch vụ
                    </h5>
                </div>
                <button type="button"
                        class="btn-close align-self-start"
                        data-bs-dismiss="modal"
                        aria-label="Đóng"></button>
            </div>

            <div class="modal-body px-4 py-3">
                <div class="rounded-3 bg-light border p-3 mb-3">
                    <span class="text-muted">Gói hiện tại:</span>
                    <strong class="ms-1 text-primary"
                            data-current-package-name></strong>
                </div>

                <p class="mb-2">
                    Bạn đang sử dụng
                    <strong data-current-package-name></strong>.
                </p>
                <p class="mb-3 text-secondary">
                    Nếu bạn mua
                    <strong class="text-dark" data-target-package-name></strong>,
                    gói <strong data-current-package-name></strong> hiện tại sẽ
                    không còn hiệu lực sau khi giao dịch thành công.
                </p>
                <p class="fw-semibold mb-0">
                    Bạn có chắc chắn muốn tiếp tục mua
                    <strong class="text-primary"
                            data-target-package-name></strong>?
                </p>
            </div>

            <div class="modal-footer border-0 px-4 pb-4 pt-2">
                <button type="button"
                        class="btn btn-light border px-4"
                        data-bs-dismiss="modal">
                    Hủy
                </button>
                <button type="button"
                        class="btn btn-primary px-4"
                        id="confirmPackagePurchase">
                    <i class="bi bi-check-circle-fill me-2"></i>
                    Xác nhận mua
                </button>
            </div>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/package-purchase-confirmation.js"></script>
