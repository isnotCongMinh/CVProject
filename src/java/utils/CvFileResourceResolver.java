package utils;

import jakarta.servlet.ServletContext;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Resolves an existing CV reference to a local file. Local application paths
 * are resolved only under known web roots. Remote HTTP(S) references are
 * downloaded to a bounded temporary file and deleted when the returned
 * resource is closed.
 */
public final class CvFileResourceResolver {

    public static final long MAX_REMOTE_FILE_SIZE = 10L * 1024 * 1024;

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 3;
    private static final String SUPPORTED_FILE_MESSAGE
            = "Hiện tại hệ thống chỉ hỗ trợ AI Matching cho file PDF và DOCX.";

    private CvFileResourceResolver() {
    }

    public static ResolvedCvFile resolveStoredFile(ServletContext context,
            String contextPath, String storedReference,
            boolean allowRemote) throws IOException {
        String reference = trimToNull(storedReference);
        if (reference == null) {
            throw new IllegalArgumentException("Không tìm thấy file CV.");
        }

        if (isRemoteReference(reference)) {
            if (!allowRemote) {
                throw new IllegalArgumentException(
                        "CV upload phải là file cục bộ PDF hoặc DOCX.");
            }
            return downloadRemoteFile(reference);
        }

        String extension = requireSupportedExtension(reference);
        Path localPath = resolveLocalFile(context, contextPath, reference);
        if (localPath == null) {
            throw new IllegalArgumentException("Không tìm thấy file CV.");
        }
        return new ResolvedCvFile(localPath,
                localPath.getFileName().toString(), extension, false);
    }

    public static String requireSupportedExtension(String fileName) {
        String normalizedName = trimToNull(fileName);
        if (normalizedName == null) {
            throw new UnsupportedCvFileException(SUPPORTED_FILE_MESSAGE);
        }
        String pathOnly = normalizedName;
        try {
            URI uri = URI.create(normalizedName);
            if (uri.getPath() != null && !uri.getPath().isBlank()) {
                pathOnly = uri.getPath();
            }
        } catch (IllegalArgumentException ignored) {
        }
        int dotIndex = pathOnly.lastIndexOf('.');
        String extension = dotIndex >= 0 && dotIndex < pathOnly.length() - 1
                ? pathOnly.substring(dotIndex + 1).toLowerCase(Locale.ROOT)
                : "";
        if (!"pdf".equals(extension) && !"docx".equals(extension)) {
            throw new UnsupportedCvFileException(SUPPORTED_FILE_MESSAGE);
        }
        return extension;
    }

    private static ResolvedCvFile downloadRemoteFile(String reference)
            throws IOException {
        String extension = requireSupportedExtension(reference);
        URI currentUri = parseAndValidateRemoteUri(reference);

        for (int redirectCount = 0;
                redirectCount <= MAX_REDIRECTS; redirectCount++) {
            HttpURLConnection connection = null;
            try {
                URL url = currentUri.toURL();
                connection = (HttpURLConnection) url.openConnection();
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
                connection.setReadTimeout(READ_TIMEOUT_MS);
                connection.setRequestProperty("Accept",
                        "application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document,application/octet-stream");
                connection.setRequestProperty("User-Agent",
                        "CVProject-AiMatching/1.0");

                int responseCode = connection.getResponseCode();
                if (responseCode >= 300 && responseCode < 400) {
                    String location = trimToNull(
                            connection.getHeaderField("Location"));
                    if (location == null || redirectCount == MAX_REDIRECTS) {
                        throw new IOException("Remote CV redirect is invalid.");
                    }
                    currentUri = parseAndValidateRemoteUri(
                            currentUri.resolve(location).toString());
                    continue;
                }
                if (responseCode < 200 || responseCode >= 300) {
                    throw new IOException(
                            "Remote CV returned HTTP " + responseCode + ".");
                }

                long contentLength = connection.getContentLengthLong();
                if (contentLength > MAX_REMOTE_FILE_SIZE) {
                    throw new CvFileTooLargeException(
                            "Dung lượng file CV không được vượt quá 10MB.");
                }
                validateRemoteContentType(
                        connection.getContentType(), extension);

                Path temporaryFile = Files.createTempFile(
                        "cv-ai-matching-", "." + extension);
                boolean completed = false;
                try (InputStream input = connection.getInputStream()) {
                    copyWithLimit(input, temporaryFile,
                            MAX_REMOTE_FILE_SIZE);
                    completed = true;
                    return new ResolvedCvFile(temporaryFile,
                            fileNameFromUri(currentUri, extension),
                            extension, true);
                } finally {
                    if (!completed) {
                        Files.deleteIfExists(temporaryFile);
                    }
                }
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }
        throw new IOException("Remote CV redirect limit exceeded.");
    }

    private static void copyWithLimit(InputStream input, Path target,
            long maxBytes) throws IOException {
        long total = 0L;
        byte[] buffer = new byte[8192];
        try (java.io.OutputStream output = Files.newOutputStream(target)) {
            int read;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) {
                    throw new CvFileTooLargeException(
                            "Dung lượng file CV không được vượt quá 10MB.");
                }
                output.write(buffer, 0, read);
            }
        }
    }

    private static void validateRemoteContentType(String contentType,
            String extension) {
        String normalized = trimToNull(contentType);
        if (normalized == null) {
            return;
        }
        normalized = normalized.split(";", 2)[0]
                .trim().toLowerCase(Locale.ROOT);
        if ("application/octet-stream".equals(normalized)
                || ("pdf".equals(extension)
                && ("application/pdf".equals(normalized)
                || "application/x-pdf".equals(normalized)))
                || ("docx".equals(extension)
                && ("application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        .equals(normalized)
                || "application/zip".equals(normalized)
                || "application/x-zip-compressed".equals(normalized)))) {
            return;
        }
        throw new UnsupportedCvFileException(SUPPORTED_FILE_MESSAGE);
    }

    private static URI parseAndValidateRemoteUri(String reference)
            throws IOException {
        final URI uri;
        try {
            uri = URI.create(reference).normalize();
        } catch (IllegalArgumentException e) {
            throw new IOException("Remote CV URL is invalid.", e);
        }
        String scheme = uri.getScheme() == null
                ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!("http".equals(scheme) || "https".equals(scheme))
                || uri.getHost() == null || uri.getUserInfo() != null) {
            throw new IOException("Remote CV URL is invalid.");
        }
        for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
            if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                    || address.isLinkLocalAddress()
                    || address.isSiteLocalAddress()
                    || address.isMulticastAddress()) {
                throw new IOException("Remote CV host is not allowed.");
            }
        }
        return uri;
    }

    private static Path resolveLocalFile(ServletContext context,
            String contextPath, String reference) {
        String resourcePath = toResourcePath(contextPath, reference);
        if (resourcePath == null) {
            return null;
        }
        String relativePath = resourcePath.startsWith("/")
                ? resourcePath.substring(1) : resourcePath;
        Path normalizedRelativePath = Path.of(relativePath).normalize();
        if (normalizedRelativePath.isAbsolute()
                || normalizedRelativePath.startsWith("..")) {
            return null;
        }

        List<Path> roots = new ArrayList<>();
        if (context != null) {
            String realRoot = context.getRealPath("/");
            if (realRoot != null) {
                roots.add(Path.of(realRoot));
            }
        }
        roots.add(resolveSourceWebRoot(Path.of(System.getProperty("user.dir"))));
        try {
            roots.add(resolveSourceWebRoot(Path.of(
                    CvFileResourceResolver.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI())));
        } catch (Exception ignored) {
        }

        for (Path root : roots) {
            if (root == null) {
                continue;
            }
            Path normalizedRoot = root.toAbsolutePath().normalize();
            Path candidate = normalizedRoot.resolve(normalizedRelativePath)
                    .normalize();
            if (candidate.startsWith(normalizedRoot)
                    && Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static String toResourcePath(String contextPath,
            String reference) {
        String normalized = reference.replace('\\', '/');
        String safeContextPath = contextPath == null ? "" : contextPath;
        if (!safeContextPath.isBlank()
                && (normalized.equals(safeContextPath)
                || normalized.startsWith(safeContextPath + "/"))) {
            normalized = normalized.substring(safeContextPath.length());
        } else {
            String contextName = safeContextPath.startsWith("/")
                    ? safeContextPath.substring(1) : safeContextPath;
            if (!contextName.isBlank()
                    && normalized.startsWith(contextName + "/")) {
                normalized = normalized.substring(contextName.length());
            }
        }
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        Path resourcePath = Path.of(normalized.substring(1)).normalize();
        if (resourcePath.isAbsolute() || resourcePath.startsWith("..")) {
            return null;
        }
        return "/" + resourcePath.toString().replace('\\', '/');
    }

    private static Path resolveSourceWebRoot(Path start) {
        Path current = start.toAbsolutePath().normalize();
        if (!Files.isDirectory(current)) {
            current = current.getParent();
        }
        for (int i = 0; current != null && i < 10; i++) {
            if (Files.isDirectory(current.resolve("web"))
                    && Files.isDirectory(current.resolve("src"))) {
                return current.resolve("web");
            }
            current = current.getParent();
        }
        return null;
    }

    private static boolean isRemoteReference(String value) {
        String lowerValue = value.toLowerCase(Locale.ROOT);
        return lowerValue.startsWith("http://")
                || lowerValue.startsWith("https://");
    }

    private static String fileNameFromUri(URI uri, String extension) {
        String path = uri.getPath();
        if (path != null && !path.isBlank()) {
            Path fileName = Path.of(path).getFileName();
            if (fileName != null && !fileName.toString().isBlank()) {
                return fileName.toString();
            }
        }
        return "CV-upload." + extension;
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public static final class ResolvedCvFile implements AutoCloseable {

        private final Path path;
        private final String fileName;
        private final String extension;
        private final boolean temporary;

        private ResolvedCvFile(Path path, String fileName,
                String extension, boolean temporary) {
            this.path = path;
            this.fileName = fileName;
            this.extension = extension;
            this.temporary = temporary;
        }

        public File getFile() {
            return path.toFile();
        }

        public String getFileName() {
            return fileName;
        }

        public String getExtension() {
            return extension;
        }

        @Override
        public void close() throws IOException {
            if (temporary) {
                Files.deleteIfExists(path);
            }
        }
    }

    public static class UnsupportedCvFileException
            extends IllegalArgumentException {

        public UnsupportedCvFileException(String message) {
            super(message);
        }
    }

    public static class CvFileTooLargeException extends IOException {

        public CvFileTooLargeException(String message) {
            super(message);
        }
    }
}
