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
            <h2>Thay đổi mật khẩu</h2>

            <p>Mã xác thực:</p>

            <h1>
            """ + otp + """
            </h1>

            <p>Mã này chỉ tồn tại 5 phút.</p>
            """;
    }
}
