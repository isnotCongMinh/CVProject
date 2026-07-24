(function () {
    "use strict";

    function initializePackagePurchaseConfirmation() {
        const modalElement = document.getElementById("packageSwitchModal");
        const purchaseButtons = document.querySelectorAll(".js-package-purchase");

        if (!modalElement || purchaseButtons.length === 0) {
            return;
        }

        const modal = bootstrap.Modal.getOrCreateInstance(modalElement);
        const confirmButton = document.getElementById("confirmPackagePurchase");
        const currentPackageElements
                = modalElement.querySelectorAll("[data-current-package-name]");
        const targetPackageElements
                = modalElement.querySelectorAll("[data-target-package-name]");
        const hasActivePackage
                = modalElement.dataset.hasActivePackage === "true";
        const activePackageName
                = modalElement.dataset.activePackageName || "";

        let pendingPaymentUrl = null;
        let redirecting = false;

        function redirectToPayment(button, paymentUrl, confirmedSwitch) {
            if (redirecting || !paymentUrl) {
                return;
            }

            redirecting = true;
            button.disabled = true;
            button.setAttribute("aria-disabled", "true");

            if (confirmedSwitch) {
                const separator = paymentUrl.includes("?") ? "&" : "?";
                paymentUrl += separator + "confirmSwitch=true";
            }

            window.location.assign(paymentUrl);
        }

        purchaseButtons.forEach(function (button) {
            button.addEventListener("click", function () {
                const paymentUrl = button.dataset.paymentUrl;
                const targetPackageName = button.dataset.packageName || "";

                if (!hasActivePackage) {
                    redirectToPayment(button, paymentUrl, false);
                    return;
                }

                pendingPaymentUrl = paymentUrl;

                currentPackageElements.forEach(function (element) {
                    element.textContent = activePackageName;
                });
                targetPackageElements.forEach(function (element) {
                    element.textContent = targetPackageName;
                });

                modal.show();
            });
        });

        confirmButton.addEventListener("click", function () {
            if (!pendingPaymentUrl || redirecting) {
                return;
            }

            confirmButton.disabled = true;
            confirmButton.innerHTML
                    = '<span class="spinner-border spinner-border-sm me-2" '
                    + 'aria-hidden="true"></span>Đang chuyển hướng...';

            redirectToPayment(
                    confirmButton,
                    pendingPaymentUrl,
                    true
            );
        });

        modalElement.addEventListener("hidden.bs.modal", function () {
            if (redirecting) {
                return;
            }

            pendingPaymentUrl = null;
            confirmButton.disabled = false;
            confirmButton.innerHTML
                    = '<i class="bi bi-check-circle-fill me-2"></i>'
                    + 'Xác nhận mua';
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener(
                "DOMContentLoaded",
                initializePackagePurchaseConfirmation
        );
    } else {
        initializePackagePurchaseConfirmation();
    }
}());
