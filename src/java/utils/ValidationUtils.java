//package utils;
//import java.net.URI;
//import java.time.LocalDate;
//import java.time.Period;
//
//public class ValidationUtils {
//
//    //check email
//    public static boolean isValidEmail(String email) {
//        if (email == null || email.trim().isEmpty()) {
//            return false;
//        }
//        // trước @          @ domain         . com, vn, edu
//        String regex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
//        return email.matches(regex);
//    }
//
//    //check password
//    public static boolean isValidPassword(String password) {
//        if (password == null || password.trim().isEmpty()) {
//            return false;
//        }
//
//        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]{8,}$";
//
//        return password.matches(regex);
//    }
//
//    // Check username
//    public static boolean isValidUsername(String username) {
//
//        if (username == null || username.trim().isEmpty()) {
//            return false;
//        }
//
//        String regex = "^[a-zA-Z0-9_]{4,20}$";
//
//        return username.matches(regex);
//    }
//
//    // Check full name
//    public static boolean isValidFullName(String fullName) {
//
//        if (fullName == null || fullName.trim().isEmpty()) {
//            return false;
//        }
//
//        String regex = "^[a-zA-ZÀ-ỹ\\s]{3,100}$";
//
//        return fullName.trim().matches(regex);
//    }
//
//    // Check empty string
//    public static boolean isNullOrEmpty(String value) {
//
//        return value == null || value.trim().isEmpty();
//    }
//
//    public static boolean isValidTaxCode(String taxCode) {
//        if (taxCode == null) {
//            return false;
//        }
//
//        taxCode = taxCode.trim();
//
//        // 10 số hoặc 10 số-3 số
//        return taxCode.matches("^\\d{10}(-\\d{3})?$");
//    }
//
//    public static boolean isValidAddress(String address) {
//        if (address == null) {
//            return false;
//        }
//
//        address = address.trim();
//
//        return address.length() >= 5
//                && address.length() <= 255;
//    }
//
//    public static boolean isValidCompanyName(String companyName) {
//
//        if (companyName == null || companyName.trim().isEmpty()) {
//            return false;
//        }
//
//        String regex
//                = "^[\\p{L}\\d\\s.,&()\\-_/]{3,100}$";
//
//        return companyName.trim().matches(regex);
//    }
//
//    public static String normalizeCompanyName(String name) {
//
//        if (name == null) {
//            return "";
//        }
//
//        name = name.toLowerCase().trim();
//
//        // chuẩn hóa khoảng trắng
//        name = name.replaceAll("\\s+", " ");
//
//        String[] prefixes = {
//            "công ty trách nhiệm hữu hạn",
//            "công ty tnhh",
//            "cty tnhh",
//            "công ty cổ phần",
//            "công ty cp",
//            "ctcp",
//            "công ty hợp danh",
//            "công ty tư nhân",
//            "doanh nghiệp tư nhân",
//            "dntn",
//            "công ty một thành viên",
//            "công ty mtv",
//            "cty mtv",
//            "công ty",
//            "cty"
//        };
//
//        boolean found;
//
//        do {
//            found = false;
//
//            for (String prefix : prefixes) {
//
//                if (name.startsWith(prefix + " ")) {
//
//                    name = name.substring(prefix.length()).trim();
//                    found = true;
//                    break;
//                }
//            }
//
//        } while (found);
//
//        return name;
//    }
//
//    // Check phone number
//    public static boolean isValidPhoneNumber(String phoneNumber) {
//
//        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
//            return false;
//        }
//
//        phoneNumber = phoneNumber.trim();
//
//        // Bắt đầu bằng 0 và có đúng 10 chữ số
//        return phoneNumber.matches("^0\\d{9}$");
//    }
//
//    public static boolean isValidDateOfBirth(String dateOfBirth) {
//
//        if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
//            return false;
//        }
//
//        try {
//            LocalDate dob = LocalDate.parse(dateOfBirth);
//
//            if (dob.isAfter(LocalDate.now())) {
//                return false;
//            }
//
//            return Period.between(dob, LocalDate.now()).getYears() >= 15;
//
//        } catch (Exception e) {
//            return false;
//        }
//    }
//
//}
package utils;

import java.time.LocalDate;
import java.time.Period;

public class ValidationUtils {

    // Check empty string
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    // =========================
    // ERROR MESSAGE VALIDATION
    // =========================
    public static String getFullNameError(
            String fullName,
            String fieldName,
            int minLength,
            int maxLength) {

        if (isNullOrEmpty(fullName)) {
            return fieldName + " không được để trống!";
        }

        String value = fullName.trim();

        if (value.length() < minLength || value.length() > maxLength) {
            return fieldName + " phải chứa từ "
                    + minLength + " đến " + maxLength + " ký tự!";
        }

        for (int index = 0; index < value.length();) {
            int codePoint = value.codePointAt(index);

            if (!Character.isLetter(codePoint) && codePoint != ' ') {
                String invalidCharacter
                        = new String(Character.toChars(codePoint));

                return fieldName + " không được chứa \""
                        + invalidCharacter + "\"!";
            }

            index += Character.charCount(codePoint);
        }

        return null;
    }

    public static String getUsernameError(String username) {
        if (isNullOrEmpty(username)) {
            return "Tên người dùng không được để trống!";
        }

        String value = username.trim();

        if (value.length() < 4 || value.length() > 20) {
            return "Tên người dùng phải chứa từ 4 đến 20 ký tự!";
        }

        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);

            boolean validCharacter
                    = (character >= 'a' && character <= 'z')
                    || (character >= 'A' && character <= 'Z')
                    || Character.isDigit(character)
                    || character == '_';

            if (!validCharacter) {
                return "Tên người dùng không được chứa \""
                        + character + "\"!";
            }
        }

        return null;
    }

    public static String getEmailError(String email, String fieldName) {
        if (isNullOrEmpty(email)) {
            return fieldName + " không được để trống!";
        }

        String regex
                = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.trim().matches(regex)) {
            return fieldName + " không đúng định dạng!";
        }

        return null;
    }

    public static String getPasswordError(String password) {
        if (isNullOrEmpty(password)) {
            return "Mật khẩu không được để trống!";
        }

        if (password.length() < 8) {
            return "Mật khẩu phải có ít nhất 8 ký tự!";
        }

        if (!password.matches(".*[A-Z].*")) {
            return "Mật khẩu phải chứa ít nhất một chữ hoa!";
        }

        if (!password.matches(".*[a-z].*")) {
            return "Mật khẩu phải chứa ít nhất một chữ thường!";
        }

        if (!password.matches(".*\\d.*")) {
            return "Mật khẩu phải chứa ít nhất một chữ số!";
        }

        String regex
                = "^[A-Za-z\\d!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]+$";

        if (!password.matches(regex)) {
            return "Mật khẩu chứa ký tự không hợp lệ!";
        }

        return null;
    }

    public static String getConfirmPasswordError(
            String password,
            String confirmPassword) {

        if (isNullOrEmpty(confirmPassword)) {
            return "Vui lòng nhập lại mật khẩu!";
        }

        if (password == null || !password.equals(confirmPassword)) {
            return "Mật khẩu xác nhận không khớp!";
        }

        return null;
    }

    public static String getPhoneNumberError(
            String phoneNumber,
            String fieldName) {

        if (isNullOrEmpty(phoneNumber)) {
            return fieldName + " không được để trống!";
        }

        if (!phoneNumber.trim().matches("^0\\d{9}$")) {
            return fieldName
                    + " phải bắt đầu bằng số 0 và gồm đúng 10 chữ số!";
        }

        return null;
    }

    public static String getDateOfBirthError(String dateOfBirth) {
        if (isNullOrEmpty(dateOfBirth)) {
            return "Ngày sinh không được để trống!";
        }

        try {
            LocalDate dob = LocalDate.parse(dateOfBirth);

            if (dob.isAfter(LocalDate.now())) {
                return "Ngày sinh không được lớn hơn ngày hiện tại!";
            }

            if (Period.between(dob, LocalDate.now()).getYears() < 15) {
                return "Người dùng phải từ 15 tuổi trở lên!";
            }

            return null;

        } catch (Exception e) {
            return "Ngày sinh không đúng định dạng!";
        }
    }

    public static String getCompanyNameError(String companyName) {
        if (isNullOrEmpty(companyName)) {
            return "Tên công ty không được để trống!";
        }

        String value = companyName.trim();

        if (value.length() < 3 || value.length() > 100) {
            return "Tên công ty phải chứa từ 3 đến 100 ký tự!";
        }

        String allowedSpecialCharacters = ".,&()-_/";
        boolean containsLetter = false;

        for (int index = 0; index < value.length();) {
            int codePoint = value.codePointAt(index);

            boolean valid = Character.isLetterOrDigit(codePoint)
                    || codePoint == ' '
                    || allowedSpecialCharacters.indexOf(codePoint) >= 0;

            if (!valid) {
                String invalidCharacter
                        = new String(Character.toChars(codePoint));

                return "Tên công ty không được chứa ký tự \""
                        + invalidCharacter + "\"!";
            }

            if (Character.isLetter(codePoint)) {
                containsLetter = true;
            }

            index += Character.charCount(codePoint);
        }

        if (!containsLetter) {
            return "Tên công ty phải chứa ít nhất một chữ cái!";
        }

        return null;
    }

    public static String getTaxCodeError(String taxCode) {
        if (isNullOrEmpty(taxCode)) {
            return "Mã số thuế không được để trống!";
        }

        if (!taxCode.trim().matches("^\\d{10}(-\\d{3})?$")) {
            return "Mã số thuế phải gồm 10 số hoặc có dạng 0102575014-001!";
        }

        return null;
    }

    public static String getAddressError(String address, String fieldName) {
        if (isNullOrEmpty(address)) {
            return fieldName + " không được để trống!";
        }

        String value = address.trim();

        if (value.length() < 5 || value.length() > 255) {
            return fieldName + " phải chứa từ 5 đến 255 ký tự!";
        }

        return null;
    }

    // =========================
    // OLD BOOLEAN METHODS
    // Keep these methods so other code in the project still works.
    // =========================
    public static boolean isValidEmail(String email) {
        return getEmailError(email, "Email") == null;
    }

    public static boolean isValidPassword(String password) {
        return getPasswordError(password) == null;
    }

    public static boolean isValidUsername(String username) {
        return getUsernameError(username) == null;
    }

    public static boolean isValidFullName(String fullName) {
        return getFullNameError(
                fullName,
                "Họ và tên",
                3,
                100
        ) == null;
    }

    public static boolean isValidTaxCode(String taxCode) {
        return getTaxCodeError(taxCode) == null;
    }

    public static boolean isValidAddress(String address) {
        return getAddressError(address, "Địa chỉ") == null;
    }

    public static boolean isValidCompanyName(String companyName) {
        return getCompanyNameError(companyName) == null;
    }

    public static boolean isValidPhoneNumber(String phoneNumber) {
        return getPhoneNumberError(
                phoneNumber,
                "Số điện thoại"
        ) == null;
    }

    public static boolean isValidDateOfBirth(String dateOfBirth) {
        return getDateOfBirthError(dateOfBirth) == null;
    }

    public static String normalizeCompanyName(String name) {
        if (name == null) {
            return "";
        }

        name = name.toLowerCase().trim();
        name = name.replaceAll("\\s+", " ");

        String[] prefixes = {
            "công ty trách nhiệm hữu hạn",
            "công ty tnhh",
            "cty tnhh",
            "công ty cổ phần",
            "công ty cp",
            "ctcp",
            "công ty hợp danh",
            "công ty tư nhân",
            "doanh nghiệp tư nhân",
            "dntn",
            "công ty một thành viên",
            "công ty mtv",
            "cty mtv",
            "công ty",
            "cty"
        };

        boolean found;

        do {
            found = false;

            for (String prefix : prefixes) {
                if (name.startsWith(prefix + " ")) {
                    name = name.substring(prefix.length()).trim();
                    found = true;
                    break;
                }
            }
        } while (found);

        return name;
    }
}
