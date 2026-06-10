<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

    <!-- SweetAlert2 -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>

    <script>
        document.addEventListener("DOMContentLoaded", function () {

            const type = "<c:out value='${type}' />".trim();
            const mess = "<c:out value='${mess}' />".trim();
            const href = "<c:out value='${href}' />".trim();



            if (type === "success") {
                if (href) {
                    Swal.fire({
                        icon: 'success',
                        title: 'Success',
                        text: mess,
                        timer: 2000,
                        timerProgressBar: true,
                        showConfirmButton: true,
                        allowOutsideClick: false
                    }).then(() => {
                        if (href) {
//                            window.location.href = href;
                            window.location.replace(href);
                        }
                    });
                }
                else {
                    Swal.fire({
                        icon: 'success',
                        title: 'Success',
                        text: mess,
                        timer: 2000,
                        timerProgressBar: true,
                        showConfirmButton: true,
                        allowOutsideClick: false
                    });
                }
            }
            else if (type === "error") {
                if (href) {
                    Swal.fire({
                        icon: 'error',
                        title: 'Error',
                        text: mess,
                        timer: 2000,
                        timerProgressBar: true,
                        showConfirmButton: true,
                        allowOutsideClick: false
                    }).then(() => {
                        if (href) {
//                            window.location.href = href;
                            window.location.replace(href);
                        }
                    });
                }
                else {
                    Swal.fire({
                        icon: 'error',
                        title: 'Error',
                        text: mess,
                        timer: 2000,
                        timerProgressBar: true,
                        showConfirmButton: true,
                        allowOutsideClick: false
                    });
                }

            }
            else if (href) {
//                window.location.href = href;
                window.location.replace(href);
            }
        });
    </script>