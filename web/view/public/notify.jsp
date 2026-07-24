<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- SweetAlert2 -->
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

<script>
    document.addEventListener("DOMContentLoaded", function () {

        const type = "<c:out value='${type}' />".trim();
        const mess = "<c:out value='${mess}' />".trim();
        const href = "<c:out value='${href}' />".trim();

        const backToPrevious =
                "<c:out value='${backToPrevious}' />".trim() === "true";

        function handleAfterAlert() {

          
            if (backToPrevious) {
                window.history.back();
                return;
            }

          
            if (href) {
                window.location.replace(href);
            }
        }

        if (type === "success") {

            Swal.fire({
                icon: 'success',
                title: 'Success',
                text: mess,
                timer: backToPrevious ? undefined : 2000,
                timerProgressBar: !backToPrevious,
                showConfirmButton: true,
                confirmButtonText: 'OK',
                allowOutsideClick: false
            }).then(() => {
                handleAfterAlert();
            });

        } else if (type === "error") {

            Swal.fire({
                icon: 'error',
                title: 'Error',
                text: mess,
                timer: backToPrevious ? undefined : 2000,
                timerProgressBar: !backToPrevious,
                showConfirmButton: true,
                confirmButtonText: 'OK',
                allowOutsideClick: false
            }).then(() => {
                handleAfterAlert();
            });

        } else if (backToPrevious) {

            window.history.back();

        } else if (href) {

            window.location.replace(href);
        }
    });
</script>