package utils;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Set;

public final class PostAttachmentValidation {

    public static final int MAX_ATTACHMENTS = 5;
    public static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    public static final int MAX_URL_LENGTH = 500;

    private static final Set<String> ALLOWED_EXTENSIONS
            = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES
            = Set.of("image/jpeg", "image/png", "image/webp");

    private PostAttachmentValidation() {
    }

    public static boolean isValidImage(Part part) throws IOException {
        if (part == null || part.getSize() <= 0 || part.getSize() > MAX_IMAGE_SIZE) {
            return false;
        }

        String extension = getAllowedExtension(part.getSubmittedFileName());
        String contentType = part.getContentType() == null
                ? "" : part.getContentType().toLowerCase(Locale.ROOT);
        if (extension == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            return false;
        }

        try (InputStream input = part.getInputStream()) {
            byte[] header = input.readNBytes(12);
            return switch (extension) {
                case ".jpg", ".jpeg" -> isJpeg(header);
                case ".png" -> isPng(header);
                case ".webp" -> isWebp(header);
                default -> false;
            };
        }
    }

    public static String getAllowedExtension(String fileName) {
        if (fileName == null) {
            return null;
        }
        int dot = fileName.lastIndexOf('.');
        if (dot < 0) {
            return null;
        }
        String extension = fileName.substring(dot).toLowerCase(Locale.ROOT);
        return ALLOWED_EXTENSIONS.contains(extension) ? extension : null;
    }

    public static String normalizeRemoteImageUrl(String rawUrl) {
        if (rawUrl == null) {
            return null;
        }
        String url = rawUrl.trim();
        if (url.isEmpty() || url.length() > MAX_URL_LENGTH || containsControlCharacter(url)) {
            return null;
        }
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null
                    || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null
                    || uri.getHost().isBlank()
                    || uri.getUserInfo() != null) {
                return null;
            }
            return uri.toASCIIString();
        } catch (URISyntaxException ex) {
            return null;
        }
    }

    private static boolean containsControlCharacter(String value) {
        return value.chars().anyMatch(Character::isISOControl);
    }

    private static boolean isJpeg(byte[] header) {
        return header.length >= 3
                && (header[0] & 0xff) == 0xff
                && (header[1] & 0xff) == 0xd8
                && (header[2] & 0xff) == 0xff;
    }

    private static boolean isPng(byte[] header) {
        int[] signature = {0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
        if (header.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if ((header[i] & 0xff) != signature[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean isWebp(byte[] header) {
        return header.length >= 12
                && header[0] == 'R' && header[1] == 'I'
                && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E'
                && header[10] == 'B' && header[11] == 'P';
    }
}
