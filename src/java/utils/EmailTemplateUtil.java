package utils;

public class EmailTemplateUtil {

    public static String companyApproved() {

        return """
            <h2>Chúc mừng!</h2>
            <p>Công ty của bạn đã được xác nhận!</p>
            """;
    }

    public static String companyRejected(String reason) {

        return """
            <h2>Đăng kí công ty bị từ chối!</h2>

            <p>Lí do:</p>

            <p>
            """ + reason + """
            </p>
                           
            
            """;
    }

    public static String forgotPasswordOtp(String otp) {

        return """
        <div style="font-family: Arial, sans-serif;">
            <h2>Yêu cầu đặt lại mật khẩu</h2>

            <p>Bạn vừa yêu cầu đặt lại mật khẩu tài khoản.</p>

            <p>Mã xác thực của bạn là:</p>

            <h1 style="
                color: #2563eb;
                letter-spacing: 5px;
                text-align: center;">
        """ + otp + """
            </h1>

            <p>Mã này có hiệu lực trong 5 phút.</p>

            <p>Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email.</p>
        </div>
        """;
    }
}
