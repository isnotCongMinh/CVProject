package utils;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class UploadFileUtils {

    public static final String URL = "/upload";
    private static final String PATH = "web/upload";
    
    private static int TIME_LIMIT = 2;

    public static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024; // 10mb
    public static final long MAX_FILE_SIZE = 20 * 1024 * 1024; // 20mb

    private static String getPathFromUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.replaceFirst(URL, PATH);
    }

    private UploadFileUtils() {
    }

    public static Path getUploadDirectory(String folder) throws IOException {
        Path uploadRoot = resolveSourceUploadRoot();
        String normalizedFolder = normalizeFolder(folder);
        Path targetDir = normalizedFolder == null
                ? uploadRoot
                : uploadRoot.resolve(normalizedFolder);
        Files.createDirectories(targetDir);
        return targetDir;
    }

    public static String getUploadUrl(String folder, String fileName) {
        String normalizedFolder = normalizeFolder(folder);
        String normalizedFileName = Path.of(fileName).getFileName().toString();
        if (normalizedFolder == null) {
            return URL + "/" + normalizedFileName;
        }
        return URL + "/" + normalizedFolder.replace("\\", "/") + "/" + normalizedFileName;
    }

    public static String getUploadUrl(Path uploadedPath) {
        return getUploadUrl(null, uploadedPath.getFileName().toString());
    }

    private static Path resolveSourceUploadRoot() {
        List<Path> starts = new ArrayList<>();
        starts.add(Path.of(System.getProperty("user.dir")));

        try {
            starts.add(Path.of(UploadFileUtils.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()));
        } catch (Exception ignored) {
            // Fall back to the process working directory below.
        }

        for (Path start : starts) {
            Path projectRoot = findProjectRoot(start);
            if (projectRoot != null) {
                return projectRoot.resolve(PATH);
            }
        }

        return Path.of(PATH).toAbsolutePath().normalize();
    }

    private static Path findProjectRoot(Path start) {
        Path current = start.toAbsolutePath().normalize();
        if (!Files.isDirectory(current)) {
            current = current.getParent();
        }

        for (int i = 0; current != null && i < 10; i++) {
            if (Files.isDirectory(current.resolve("web"))
                    && Files.isDirectory(current.resolve("src"))) {
                return current;
            }
            current = current.getParent();
        }

        return null;
    }

    private static String normalizeFolder(String folder) {
        if (folder == null || folder.isBlank()) {
            return null;
        }
        String normalized = folder.replace("\\", "/");
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized.isBlank() ? null : normalized;
    }

    public static Path uploadImage(Part attachment) {
        //check file
        if (attachment == null || attachment.getSize() == 0) {
            return null;
        }
        if (!FileUtils.isImage(attachment)) {
            throw new IllegalArgumentException("Định dạng file không được hỗ trợ");
        }
        if (attachment.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Kích thước ảnh không được vượt quá " + MAX_IMAGE_SIZE / 1024/ 1024 + "mb");
        }
        String originalFileName = FileUtils.getSubmittedFileName(attachment);
        Path targetDir = resolveSourceUploadRoot();
        Path uploadedFilePath = null;

        try {
            Files.createDirectories(targetDir);
            String extension = FileUtils.getFileExtension(originalFileName).orElseThrow();
            String newFileName = UUID.randomUUID() + "." + extension;
            uploadedFilePath = targetDir.resolve(newFileName);
            FileUtils.saveFile(attachment, uploadedFilePath);
            int retry = 0;
            while (!Files.exists(uploadedFilePath) && retry < TIME_LIMIT * 10) {
                Thread.sleep(100);
                retry++;
            }
            if (!Files.exists(uploadedFilePath)) {
                throw new IllegalArgumentException("Tải lên thất bại: không tìm thấy tệp sau khi lưu.");
            }
            return uploadedFilePath;
        } catch (Exception e) {
            System.err.println("Error when upload image: " + e.getMessage());
            if (uploadedFilePath != null) {
                try {
                    Files.deleteIfExists(uploadedFilePath);
                } catch (IOException ignored) {
                    System.err.println("Error delete file when upload image by: " + e.getMessage());
                }
            }
            throw new IllegalArgumentException(e);
        }
    }

    public static List<Path> uploadMultiImage(List<Part> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return Collections.emptyList();
        }

        List<Path> uploadedPaths = new ArrayList<>();

        try {
            for (Part attachment : attachments) {
                Path uploadedPath = uploadImage(attachment);

                if (uploadedPath != null) {
                    uploadedPaths.add(uploadedPath);
                }
            }
            return uploadedPaths;

        } catch (Exception e) {
            System.err.println("Error when upload multi image: " + e.getMessage());
            for (Path path : uploadedPaths) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    System.err.println("Error delete rollback file: "
                            + path);
                }
            }
            throw new IllegalArgumentException(e);
        }
    }

    public static Path uploadFile(Part attachment) {
        if (attachment == null
                || attachment.getSize() == 0) {
            return null;
        }
        if (!FileUtils.isOfficeFile(attachment)) {
            throw new IllegalArgumentException("Định dạng file không được hỗ trợ");
        }
        if (attachment.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Kịch thước file không được vượt quá " + MAX_FILE_SIZE / 1024/ 1024 + "mb");
        }
        String originalFileName = FileUtils.getSubmittedFileName(attachment);
        Path targetDir = resolveSourceUploadRoot();
        try {
            Files.createDirectories(targetDir);
            Path uploadedFilePath = FileUtils.resolveDuplicateName(targetDir, originalFileName);
            FileUtils.saveFile(attachment, uploadedFilePath);
            int retry = 0;
            while (!Files.exists(uploadedFilePath) && retry < TIME_LIMIT * 10) {
                Thread.sleep(100);
                retry++;
            }
            if (!Files.exists(uploadedFilePath)) {
                throw new IllegalArgumentException("Tải lên thất bại: không tìm thấy tệp sau khi lưu.");
            }
            return uploadedFilePath;
        } catch (Exception e) {
            System.err.println("Error save file by: " + e.getMessage());
            if (targetDir != null) {
                try {
                    Files.deleteIfExists(targetDir);
                } catch (IOException ignored) {
                    System.err.println("Error delete file when upload file by: " + e.getMessage());
                }
            }
            throw new IllegalArgumentException(e);
        }
    }

    public static List<Path> uploadMultiFile(List<Part> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return Collections.emptyList();
        }
        List<Path> uploadedPaths = new ArrayList<>();
        try {
            for (Part attachment : attachments) {
                Path uploadedPath = uploadFile(attachment);

                if (uploadedPath != null) {
                    uploadedPaths.add(uploadedPath);
                }
            }
            return uploadedPaths;

        } catch (Exception e) {
            System.err.println("Error when upload multi image: " + e.getMessage());
            for (Path path : uploadedPaths) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    System.err.println("Error delete rollback file: "
                            + path);
                }
            }
            throw new IllegalArgumentException(e);
        }
    }

    public static Path uploadAllFileType(Part attachment) {
        if (attachment == null
                || attachment.getSize() == 0) {
            return null;
        }
        if (attachment.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Kích thước file không được vượt quá " + MAX_FILE_SIZE / 1024/ 1024 + "mb");
        }
        String originalFileName = FileUtils.getSubmittedFileName(attachment);
        Path targetDir = resolveSourceUploadRoot();
        try {
            Files.createDirectories(targetDir);
            Path uploadedFilePath = FileUtils.resolveDuplicateName(targetDir, originalFileName);
            FileUtils.saveFile(attachment, uploadedFilePath);
            int retry = 0;
            while (!Files.exists(uploadedFilePath) && retry < TIME_LIMIT * 10) {
                Thread.sleep(100);
                retry++;
            }
            if (!Files.exists(uploadedFilePath)) {
                throw new IllegalArgumentException("Tải lên thất bại: không tìm thấy tệp sau khi lưu.");
            }
            return uploadedFilePath;
        } catch (Exception e) {
            System.err.println("Error save file by: " + e.getMessage());
            if (targetDir != null) {
                try {
                    Files.deleteIfExists(targetDir);
                } catch (IOException ignored) {
                    System.err.println("Error delete file when upload file by: " + e.getMessage());
                }
            }
            throw new IllegalArgumentException(e);
        }
    }

    public static List<Path> uploadMultiAllFileType(List<Part> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return Collections.emptyList();
        }
        List<Path> uploadedPaths = new ArrayList<>();
        try {
            for (Part attachment : attachments) {
                Path uploadedPath = uploadAllFileType(attachment);

                if (uploadedPath != null) {
                    uploadedPaths.add(uploadedPath);
                }
            }
            return uploadedPaths;

        } catch (Exception e) {
            System.err.println("Error when upload multi image: " + e.getMessage());
            for (Path path : uploadedPaths) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    System.err.println("Error delete rollback file: "
                            + path);
                }
            }
            throw new IllegalArgumentException(e);
        }
    }

    public static void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Path.of(filePath));
        } catch (Exception e) {
            System.err.println("Error delete file by: " + e.getMessage());
        }
    }

    public static void deleteFile(List<String> filePathList) {
        try {
            for (String filePath : filePathList) {
                Files.deleteIfExists(Path.of(filePath));
            }
        } catch (Exception e) {
            System.err.println("Error delete file by: " + e.getMessage());
        }
    }

    public static void deleteFileByUrl(String url) {
        try {
            String filePath = getPathFromUrl(url);
            Files.deleteIfExists(Path.of(filePath));
        } catch (Exception e) {
            System.err.println("Error delete file by: " + e.getMessage());
        }
    }

    public static void deleteMultiFileByUrl(List<String> urlList) {
        try {
            for (String url : urlList) {
                String filePath = getPathFromUrl(url);
                Files.deleteIfExists(Path.of(filePath));
            }

        } catch (Exception e) {
            System.err.println("Error delete file by: " + e.getMessage());
        }
    }
}
