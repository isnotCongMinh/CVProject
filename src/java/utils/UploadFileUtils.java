package utils;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public class UploadFileUtils {

    private UploadFileUtils() {
    }

    public static Path uploadImage(Part attachment, long maxFileSize, String path) {
        if (attachment == null
                || attachment.getSize() == 0) {
            return null;
        }
        if (!FileUtils.isImage(attachment)) {
            throw new RuntimeException("File type not supported");
        }
        if (attachment.getSize() > maxFileSize) {
            throw new RuntimeException("File size exceeded");
        }
        String originalFileName = FileUtils.getSubmittedFileName(attachment);
        Path targetDir = Path.of(path);
        Path uploadedFilePath = null;

        try {
            Files.createDirectories(targetDir);
            String extension = FileUtils.getFileExtension(originalFileName).orElseThrow();
            String newFileName = UUID.randomUUID() + "." + extension;
            uploadedFilePath = targetDir.resolve(newFileName);
            FileUtils.saveFile(attachment,uploadedFilePath);
            return uploadedFilePath;
        } catch (Exception e) {
            System.out.println("Error when upload image: " + e.getMessage());
            if (uploadedFilePath != null) {
                try {
                    Files.deleteIfExists(uploadedFilePath);
                } catch (IOException ignored) {
                    System.out.println("Error delete file when upload image by: " + e.getMessage());
                }
            }
            throw new RuntimeException(e);
        }
    }

    public static Path uploadFile(Part attachment, long maxFileSize, String path) {
        if (attachment == null
                || attachment.getSize() == 0) {
            return null;
        }
        if (!FileUtils.isOfficeFile(attachment)) {
            throw new RuntimeException("File type not supported");
        }
        if (attachment.getSize() > maxFileSize) {
            throw new RuntimeException("File size exceeded");
        }
        String originalFileName = FileUtils.getSubmittedFileName(attachment);
        Path targetDir = Path.of(path);
        try {
            Files.createDirectories(targetDir);
            Path uploadedFilePath = FileUtils.resolveDuplicateName( targetDir, originalFileName );
            FileUtils.saveFile(attachment, uploadedFilePath);
            return uploadedFilePath;
        } catch (Exception e) {
            System.out.println("Error save file by: " + e.getMessage());
            if (targetDir != null) {
                try {
                    Files.deleteIfExists(targetDir);
                } catch (IOException ignored) {
                    System.out.println("Error delete file when upload file by: " + e.getMessage());
                }
            }
            throw new RuntimeException(e);
        }
    }
    
    public static Path uploadAllFileType(Part attachment, long maxFileSize, String path) {
        if (attachment == null
                || attachment.getSize() == 0) {
            return null;
        }
        if (attachment.getSize() > maxFileSize) {
            throw new RuntimeException("File size exceeded");
        }
        String originalFileName = FileUtils.getSubmittedFileName(attachment);
        Path targetDir = Path.of(path);
        try {
            Files.createDirectories(targetDir);
            Path uploadedFilePath = FileUtils.resolveDuplicateName( targetDir, originalFileName );
            FileUtils.saveFile(attachment, uploadedFilePath);
            return uploadedFilePath;
        } catch (Exception e) {
            System.out.println("Error save file by: " + e.getMessage());
            if (targetDir != null) {
                try {
                    Files.deleteIfExists(targetDir);
                } catch (IOException ignored) {
                    System.out.println("Error delete file when upload file by: " + e.getMessage());
                }
            }
            throw new RuntimeException(e);
        }
    }

    public static void deleteFile(String filePath) {
        try {
            Files.deleteIfExists( Path.of(filePath));
        } catch (Exception e) {
            System.out.println("Error delete file by: " + e.getMessage());
        }
    }
}
