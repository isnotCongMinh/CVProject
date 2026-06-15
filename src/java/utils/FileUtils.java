package utils;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

public class FileUtils {

    private FileUtils() {
    }

    private static final List<String> IMAGE_EXTENSIONS =
            List.of(
                    "png",
                    "jpg",
                    "jpeg",
                    "gif",
                    "webp",
                    "bmp",
                    "svg",
                    "heic",
                    "heif"
            );

    private static final List<String> IMAGE_MIME_TYPES =
            List.of(
                    "image/jpeg",
                    "image/jpg",
                    "image/png",
                    "image/gif",
                    "image/webp",
                    "image/bmp",
                    "image/svg+xml",
                    "image/x-icon",
                    "image/heic",
                    "image/heif"
            );

    private static final List<String> EXCEL_EXTENSIONS =
            List.of(
                    "xls",
                    "xlsx"
            );

    private static final List<String> EXCEL_MIME_TYPES =
            List.of(
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );

    private static final List<String> WORD_EXTENSIONS =
            List.of(
                    "doc",
                    "docx"
            );

    private static final List<String> WORD_MIME_TYPES =
            List.of(
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            );

    private static final List<String> PDF_EXTENSIONS =
            List.of(
                    "pdf"
            );

    private static final List<String> PDF_MIME_TYPES =
            List.of(
                    "application/pdf"
            );

    public static boolean isImage(Part file) {

        if (file == null || file.getSize() == 0) {
            return false;
        }

        String contentType =
                file.getContentType();

        return contentType != null
                && IMAGE_MIME_TYPES.contains(contentType);
    }

    public static boolean isExcel(Part file) {

        if (file == null || file.getSize() == 0) {
            return false;
        }

        String contentType =
                file.getContentType();

        return contentType != null
                && EXCEL_MIME_TYPES.contains(contentType);
    }

    public static boolean isWord(Part file) {

        if (file == null || file.getSize() == 0) {
            return false;
        }

        String contentType =
                file.getContentType();

        return contentType != null
                && WORD_MIME_TYPES.contains(contentType);
    }

    public static boolean isPdf(Part file) {

        if (file == null || file.getSize() == 0) {
            return false;
        }

        String contentType =
                file.getContentType();

        return contentType != null
                && PDF_MIME_TYPES.contains(contentType);
    }

    public static boolean isOfficeFile(Part file) {
        return isPdf(file)
                || isExcel(file)
                || isWord(file);
    }

    public static boolean isImage(String path) {

        return getFileExtension(path)
                .map(IMAGE_EXTENSIONS::contains)
                .orElse(false);
    }

    public static boolean isExcel(String path) {

        return getFileExtension(path)
                .map(EXCEL_EXTENSIONS::contains)
                .orElse(false);
    }

    public static boolean isWord(String path) {

        return getFileExtension(path)
                .map(WORD_EXTENSIONS::contains)
                .orElse(false);
    }

    public static boolean isPdf(String path) {

        return getFileExtension(path)
                .map(PDF_EXTENSIONS::contains)
                .orElse(false);
    }

    public static String getMimeType(Part file) {

        if (file == null || file.getSize() == 0) {
            return "unknown";
        }

        return file.getContentType();
    }

    public static void saveFile(
            Part file,
            Path targetPath
    ) throws IOException {

        Files.copy(
                file.getInputStream(),
                targetPath,
                StandardCopyOption.REPLACE_EXISTING
        );
    }

    public static void deleteFile(
            Path targetPath
    ) throws IOException {

        Files.deleteIfExists(targetPath);
    }

    public static String getSubmittedFileName(
            Part part
    ) {

        String fileName =
                part.getSubmittedFileName();

        if (fileName == null) {
            return null;
        }

        return Path.of(fileName)
                .getFileName()
                .toString();
    }

    public static Optional<String> getFileExtension(
            String filename
    ) {

        int dotIndex =
                filename.lastIndexOf('.');

        if (dotIndex > 0
                && dotIndex < filename.length() - 1) {

            return Optional.of(
                    filename.substring(dotIndex + 1)
                            .toLowerCase()
            );
        }

        return Optional.empty();
    }

    public static Path resolveDuplicateName(
            Path targetDir,
            String originalFileName
    ) throws IOException {

        String baseName;
        String extension;

        int dotIndex =
                originalFileName.lastIndexOf('.');

        if (dotIndex > 0) {

            baseName =
                    originalFileName.substring(0, dotIndex);

            extension =
                    originalFileName.substring(dotIndex);

        } else {

            baseName = originalFileName;
            extension = "";
        }

        int counter = 0;

        Path targetFile;

        do {

            String newFileName =
                    counter == 0
                            ? baseName + extension
                            : baseName + "(" + counter + ")" + extension;

            targetFile =
                    targetDir.resolve(newFileName);

            counter++;

        } while (Files.exists(targetFile));

        return targetFile;
    }
}