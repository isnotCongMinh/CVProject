package utils;

import java.time.LocalDate;
import java.time.Period;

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

        String regex = "^[a-zA-ZÀ-ỹ\\s]{3,100}$";

        return fullName.trim().matches(regex);
    }

    // Check empty string
    public static boolean isNullOrEmpty(String value) {

        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidTaxCode(String taxCode) {
        if (taxCode == null) {
            return false;
        }

        taxCode = taxCode.trim();

        // 10 số hoặc 10 số-3 số
        return taxCode.matches("^\\d{10}(-\\d{3})?$");
    }

    public static boolean isValidAddress(String address) {
        if (address == null) {
            return false;
        }

        address = address.trim();

        return address.length() >= 5
                && address.length() <= 255;
    }

    public static boolean isValidCompanyName(String companyName) {

        if (companyName == null || companyName.trim().isEmpty()) {
            return false;
        }

        String regex
                = "^[\\p{L}\\d\\s.,&()\\-_/]{3,100}$";

        return companyName.trim().matches(regex);
    }

    public static String normalizeCompanyName(String name) {

        if (name == null) {
            return "";
        }

        name = name.toLowerCase().trim();

        // chuẩn hóa khoảng trắng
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

    // Check phone number
    public static boolean isValidPhoneNumber(String phoneNumber) {

        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }

        phoneNumber = phoneNumber.trim();

        // Bắt đầu bằng 0 và có đúng 10 chữ số
        return phoneNumber.matches("^0\\d{9}$");
    }

    public static boolean isValidDateOfBirth(String dateOfBirth) {

        if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
            return false;
        }

        try {
            LocalDate dob = LocalDate.parse(dateOfBirth);

            if (dob.isAfter(LocalDate.now())) {
                return false;
            }

            return Period.between(dob, LocalDate.now()).getYears() >= 15;

        } catch (Exception e) {
            return false;
        }
    }

}
