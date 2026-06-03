package utils;

public class ValidationUtils {

    //check email
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        // trước @          @ domain         . com, vn, edu
        String regex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(regex);
    }

    //check password
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }

        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]{8,}$";

        return password.matches(regex);
    }

    // Check username
    public static boolean isValidUsername(String username) {

        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        String regex = "^[a-zA-Z0-9_]{4,20}$";

        return username.matches(regex);
    }

    // Check full name
    public static boolean isValidFullName(String fullName) {

        if (fullName == null || fullName.trim().isEmpty()) {
            return false;
        }

        String regex = "^[a-zA-ZÀ-ỹ\\s]{3,20}$";

    return fullName.trim().matches(regex);
    }

    // Check empty string
    public static boolean isNullOrEmpty(String value) {

        return value == null || value.trim().isEmpty();
    }

}
