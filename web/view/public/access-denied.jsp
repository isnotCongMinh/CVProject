<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Access Denied</title>

    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
</head>
<body>

<script>

window.onload = function() {

    const backUrl = "${backUrl}";

    Swal.fire({
        icon: 'error',
        title: 'Error',
        text: 'Bạn không có quyền truy cập vào trang này',
        confirmButtonText: 'OK',
        allowOutsideClick: false
    }).then(() => {

        if(backUrl && backUrl !== "null"){
            window.location.replace(backUrl);
        }else{
            window.location.replace(
                "${pageContext.request.contextPath}/"
            );
        }

    });

};

</script>

</body>
</html>