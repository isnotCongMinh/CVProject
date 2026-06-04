<%@page contentType="text/html"
        pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <title>User Detail</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.7/dist/css/bootstrap.min.css"
          rel="stylesheet">

</head>

<body>

<div class="container mt-5">

    <div class="card">

        <div class="card-header">

            <h3>User Details</h3>

        </div>

        <div class="card-body">

            <div class="text-center mb-4">

                <img src="${user.avatarUrl}"
                     width="150"
                     height="150"
                     class="rounded-circle">

                <h2 class="mt-3">
                    ${user.fullName}
                </h2>

                <p>
                    @${user.username}
                </p>

            </div>

            <hr>

            <div class="row">

                <div class="col-md-6">

                    <p>
                        <strong>Email:</strong>
                        ${user.email}
                    </p>

                    <p>
                        <strong>Phone:</strong>
                        ${user.phoneNumber}
                    </p>

                    <p>
                        <strong>Role:</strong>
                        ${user.role}
                    </p>

                    <p>
                        <strong>Status:</strong>
                        ${user.status}
                    </p>

                </div>

                <div class="col-md-6">

                    <p>
                        <strong>Gender:</strong>
                        ${user.gender}
                    </p>

                    <p>
                        <strong>Date Of Birth:</strong>
                        ${user.dateOfBirth}
                    </p>

                    <p>
                        <strong>Created At:</strong>
                        ${user.createdAt}
                    </p>

                    <p>
                        <strong>Last Login:</strong>
                        ${user.lastLoginAt}
                    </p>

                </div>

            </div>

            <div class="mt-4">

                <a href="account"
                   class="btn btn-secondary">

                    Back

                </a>

                

            </div>

        </div>

    </div>

</div>

</body>
</html>