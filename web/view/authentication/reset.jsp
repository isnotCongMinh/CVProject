<%@page contentType="text/html" pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Đặt lại mật khẩu</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet">
    </head>

    <body>

        <div class="container mt-5">

            <div class="row justify-content-center">

                <div class="col-md-5">

                    <div class="card shadow">

                        <div class="card-body">

                            <h3 class="text-center mb-4">
                                Đặt lại mật khẩu
                            </h3>

                            <form action="${pageContext.request.contextPath}/reset"
                                  method="post">

                                <div class="mb-3">

                                    <label>Mật khẩu mới</label>

                                    <input type="password"
                                           class="form-control"
                                           name="newPassword"
                                           required>

                                </div>

                                <button class="btn btn-primary w-100"
                                        type="submit">

                                    Cập nhật mật khẩu

                                </button>

                            </form>

                        </div>

                    </div>

                </div>

            </div>

        </div>

    </body>
</html>