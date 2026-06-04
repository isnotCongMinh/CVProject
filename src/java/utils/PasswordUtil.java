package utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {

    private static final String PBKDF2_PREFIX = "pbkdf2$";
    private static final String SHA256_PREFIX = "sha256$";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private PasswordUtil() {
    }

    public static String hashPassword(String rawPassword) {

        if (rawPassword == null) {
            return null;
        }

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH);

        return PBKDF2_PREFIX
                + ITERATIONS
                + "$"
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean matches(String rawPassword, String storedPassword) {

        if (rawPassword == null || storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith(PBKDF2_PREFIX)) {
            return matchesPbkdf2(rawPassword, storedPassword);
        }

        if (storedPassword.startsWith(SHA256_PREFIX)) {
            return sha256(rawPassword).equals(storedPassword.substring(SHA256_PREFIX.length()));
        }

        return storedPassword.equals(rawPassword);
    }

    private static boolean matchesPbkdf2(String rawPassword, String storedPassword) {

        String[] parts = storedPassword.split("\\$");

        if (parts.length != 4) {
            return false;
        }

        try {

            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
            byte[] actualHash = pbkdf2(rawPassword.toCharArray(), salt, iterations, expectedHash.length * 8);

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLength) {

        try {

            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLength);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {

            throw new IllegalStateException("PBKDF2 password hashing is not available", e);
        }
    }

    private static String sha256(String value) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(encodedHash.length * 2);

            for (byte b : encodedHash) {
                hex.append(String.format("%02x", b));
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }
}
