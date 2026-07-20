package utils;

public class EmailTemplateUtil {

    private static String wrapper(String title, String content) {
        return """
        <div style="
            background:#f4f6f9;
            padding:40px 0;
            font-family:Arial,sans-serif;">

            <table align="center"
                   width="600"
                   cellpadding="0"
                   cellspacing="0"
                   style="
                       background:#ffffff;
                       border-radius:12px;
                       overflow:hidden;
                       box-shadow:0 4px 12px rgba(0,0,0,0.08);">

                <tr>
                    <td style="
                        background:#2563eb;
                        padding:25px;
                        text-align:center;
                        color:white;">
                        <h1 style="margin:0;">
                            Hệ thống tuyển dụng & tìm kiếm việc làm
                        </h1>
                    </td>
                </tr>

                <tr>
                    <td style="padding:35px;">
        """
                + content
                + """
                    </td>
                </tr>

                <tr>
                    <td style="
                        background:#f8fafc;
                        text-align:center;
                        padding:20px;
                        color:#64748b;
                        font-size:13px;">
                        © 2026 CV Recruitment System<br>
                        Đây là email tự động, vui lòng không trả lời email này.
                    </td>
                </tr>

            </table>
        </div>
        """;
    }

    public static String companyApproved() {

        String content = """
            <h2 style="color:#16a34a;">
                🎉 Công ty đã được phê duyệt
            </h2>

            <p>
                Chúc mừng! Thông tin công ty của bạn đã được quản trị viên xác nhận.
            </p>

            <p>
                Bạn hiện có thể đăng tin tuyển dụng và sử dụng đầy đủ các chức năng dành cho nhà tuyển dụng.
            </p>

            <div style="margin-top:30px;text-align:center;">
                <a href="http://localhost:8080/CVProject/login"
                   style="
                       background:#2563eb;
                       color:white;
                       text-decoration:none;
                       padding:12px 24px;
                       border-radius:8px;
                       display:inline-block;">
                    Đăng nhập ngay
                </a>
            </div>
            """;

        return wrapper("Company Approved", content);
    }

    public static String companyRejected(String reason, String link) {

        String content = """
        <h2 style="color:#dc2626;">
            ❌ Đăng ký công ty bị từ chối
        </h2>

        <p>
            Rất tiếc, thông tin công ty của bạn chưa được phê duyệt.
        </p>

        <div style="
            background:#fef2f2;
            border-left:4px solid #dc2626;
            padding:15px;
            margin:20px 0;">

            <strong>Lý do từ chối:</strong><br><br>
    """
                + reason
                + """
        </div>

        <p>
            Vui lòng cập nhật lại thông tin và gửi yêu cầu xét duyệt mới.
        </p>

        <div style="margin-top:30px;text-align:center;">
            <a href="
    """
                + link
                + """
            "
               style="
                   background:#dc2626;
                   color:white;
                   text-decoration:none;
                   padding:12px 24px;
                   border-radius:8px;
                   display:inline-block;">
                Cập nhật thông tin công ty
            </a>
        </div>
        """;

        return wrapper("Company Rejected", content);
    }

    public static String forgotPasswordOtp(String otp) {

        String content = """
            <h2 style="color:#2563eb;">
                🔐 Đặt lại mật khẩu
            </h2>

            <p>
                Chúng tôi đã nhận được yêu cầu đặt lại mật khẩu cho tài khoản của bạn.
            </p>

            <p>
                Sử dụng mã OTP bên dưới để xác thực:
            </p>

            <div style="
                background:#eff6ff;
                border:2px dashed #2563eb;
                border-radius:10px;
                padding:20px;
                margin:25px 0;
                text-align:center;">

                <span style="
                    font-size:36px;
                    font-weight:bold;
                    letter-spacing:8px;
                    color:#2563eb;">
        """
                + otp
                + """
                </span>

            </div>

            <p>
                Mã OTP có hiệu lực trong <strong>5 phút</strong>.
            </p>

            <p>
                Nếu bạn không yêu cầu đặt lại mật khẩu, hãy bỏ qua email này.
            </p>
            """;

        return wrapper("Forgot Password OTP", content);
    }

    public static String companyBanned(String reason) {

        String content = """
        <h2 style="color:#dc2626;">
            🚫 Tài khoản công ty đã bị vô hiệu hóa
        </h2>

        <p>
            Chúng tôi rất tiếc phải thông báo rằng tài khoản công ty của bạn
            đã bị vô hiệu hóa trên hệ thống tuyển dụng.
        </p>

        <div style="
            background:#fef2f2;
            border-left:4px solid #dc2626;
            padding:15px;
            margin:20px 0;">

            <strong>Lý do vô hiệu hóa:</strong><br><br>
    """
                + reason
                + """
        </div>

        <p>
            Tài khoản của bạn hiện không thể đăng tin tuyển dụng hoặc sử dụng các chức năng dành cho nhà tuyển dụng.
        </p>

        <p>
            Nếu bạn cho rằng đây là quyết định nhầm lẫn, vui lòng liên hệ bộ phận hỗ trợ để được xem xét lại.
        </p>

        <div style="
            margin-top:30px;
            padding:15px;
            background:#f9fafb;
            border-radius:10px;
            text-align:center;
            color:#374151;">

            📩 Email hỗ trợ: support@cvproject.com<br>
            ⏱ Thời gian phản hồi: 24 - 48 giờ
        </div>
        """;

        return wrapper("Company Account Disabled", content);
    }

    public static String companyUnbanned() {

        String content = """
        <h2 style="color:#16a34a;">
            🎉 Tài khoản của bạn đã được khôi phục
        </h2>

        <p>
            Sau khi xem xét, chúng tôi đã mở lại quyền truy cập tài khoản công ty của bạn trên hệ thống.
        </p>

        <p>
            Bạn có thể tiếp tục đăng tin tuyển dụng và sử dụng đầy đủ các tính năng như bình thường.
        </p>

        <div style="
            background:#f0fdf4;
            border-left:4px solid #16a34a;
            padding:15px;
            margin:20px 0;
            border-radius:6px;">

            <strong>Trạng thái:</strong> Đã kích hoạt lại tài khoản
        </div>

        <p>
            Vui lòng tuân thủ các quy định của hệ thống để đảm bảo trải nghiệm sử dụng ổn định.
        </p>

        <div style="margin-top:30px;text-align:center;">
            <a href="http://localhost:8080/CVProject/login"
               style="
                   background:#16a34a;
                   color:white;
                   text-decoration:none;
                   padding:12px 24px;
                   border-radius:8px;
                   display:inline-block;">
                Đăng nhập ngay
            </a>
        </div>
        """;

        return wrapper("Company Unbanned", content);
    }

    public static String jobApproved(String jobId, String jobTitle) {

    String detailUrl =
            "http://localhost:8080/CVProject/recruiter/detail-job?id=" + jobId;

    String content = """
        <h2 style="color:#16a34a;">
            🎉 Tin tuyển dụng đã được phê duyệt
        </h2>

        <p>
            Tin tuyển dụng của bạn đã được quản trị viên xem xét và phê duyệt thành công.
        </p>

        <div style="
            background:#f0fdf4;
            border-left:4px solid #16a34a;
            padding:15px;
            margin:20px 0;">

            <strong>Vị trí tuyển dụng:</strong><br><br>
    """
            + jobTitle
            + """
        </div>

        <p>
            Tin tuyển dụng hiện đã được hiển thị trên hệ thống
            và ứng viên có thể bắt đầu ứng tuyển.
        </p>

        <div style="margin-top:30px;text-align:center;">
            <a href="
    """
            + detailUrl
            + """
            "
               style="
                   background:#16a34a;
                   color:white;
                   text-decoration:none;
                   padding:12px 24px;
                   border-radius:8px;
                   display:inline-block;">
                Xem tin tuyển dụng
            </a>
        </div>
        """;

    return wrapper("Job Approved", content);
}
    public static String jobRejected(
        String jobId,
        String jobTitle,
        String reason) {

    String editUrl =
            "http://localhost:8080/CVProject/recruiter/edit-job?id=" + jobId;

    String content = """
        <h2 style="color:#dc2626;">
            ❌ Tin tuyển dụng bị từ chối
        </h2>

        <p>
            Rất tiếc, tin tuyển dụng của bạn chưa được quản trị viên phê duyệt.
        </p>

        <div style="
            background:#f8fafc;
            border-left:4px solid #2563eb;
            padding:15px;
            margin:20px 0;">

            <strong>Vị trí tuyển dụng:</strong><br><br>
    """
            + jobTitle
            + """
        </div>

        <div style="
            background:#fef2f2;
            border-left:4px solid #dc2626;
            padding:15px;
            margin:20px 0;">

            <strong>Lý do từ chối:</strong><br><br>
    """
            + reason
            + """
        </div>

        <p>
            Vui lòng chỉnh sửa lại nội dung tuyển dụng theo hướng dẫn và gửi yêu cầu xét duyệt lại.
        </p>

        <div style="margin-top:30px;text-align:center;">
            <a href="
    """
            + editUrl
            + """
            "
               style="
                   background:#dc2626;
                   color:white;
                   text-decoration:none;
                   padding:12px 24px;
                   border-radius:8px;
                   display:inline-block;">
                Chỉnh sửa tin tuyển dụng
            </a>
        </div>
        """;

    return wrapper("Job Rejected", content);
}
public static String candidateApproved(
        String fullName,
        String jobTitle) {

    String content = """
        <h2 style="color:#16a34a;">
            🎉 Hồ sơ ứng tuyển đã được duyệt
        </h2>

        <p>Xin chào,
    """
            + fullName
            + """
        </p>

        <p>
            Chúc mừng! Hồ sơ ứng tuyển của bạn đã được nhà tuyển dụng xem xét và chấp thuận.
        </p>

        <div style="
            background:#f0fdf4;
            border-left:4px solid #16a34a;
            padding:15px;
            margin:20px 0;">

            <strong>Vị trí:</strong><br><br>
    """
            + jobTitle
            + """
        </div>

        <p>
            Nhà tuyển dụng có thể sẽ liên hệ với bạn trong thời gian sớm nhất.
        </p>
        """;

    return wrapper("Application Approved", content);
}
public static String candidateRejected(
        String fullName,
        String jobTitle,
        String reason) {

    String content = """
        <h2 style="color:#dc2626;">
            ❌ Hồ sơ ứng tuyển chưa phù hợp
        </h2>

        <p>Xin chào,
    """
            + fullName
            + """
        </p>

        <p>
            Cảm ơn bạn đã quan tâm tới vị trí tuyển dụng dưới đây.
        </p>

        <div style="
            background:#f8fafc;
            border-left:4px solid #2563eb;
            padding:15px;
            margin:20px 0;">

            <strong>Vị trí:</strong><br><br>
    """
            + jobTitle
            + """
        </div>

        <div style="
            background:#fef2f2;
            border-left:4px solid #dc2626;
            padding:15px;
            margin:20px 0;">

            <strong>Lý do:</strong><br><br>
    """
            + reason
            + """
        </div>

        <p>
            Chúc bạn sớm tìm được công việc phù hợp.
        </p>
        """;

    return wrapper("Application Rejected", content);
}
}
