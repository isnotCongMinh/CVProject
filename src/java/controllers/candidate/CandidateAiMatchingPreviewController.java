package controllers.candidate;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import enums.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import model.User;
import service.matching.CandidateAiMatchingPreviewService;
import service.matching.CandidateAiMatchingPreviewService.PreviewAccessDeniedException;
import service.matching.CandidateAiMatchingPreviewService.PreviewNotFoundException;
import service.matching.CandidateAiMatchingPreviewService.PreviewOperationException;
import utils.CandidateAiMatchingPreviewAccessUtils;
import utils.CvFileResourceResolver;
import utils.CvFileResourceResolver.UnsupportedCvFileException;

@WebServlet(name = "CandidateAiMatchingPreviewController", urlPatterns = {
    "/candidate/ai-matching-preview"
})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = CandidateAiMatchingPreviewController.MAX_FILE_SIZE,
        maxRequestSize = CandidateAiMatchingPreviewController.MAX_REQUEST_SIZE
)
public class CandidateAiMatchingPreviewController extends HttpServlet {

    public static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    public static final long MAX_REQUEST_SIZE = 11L * 1024 * 1024;

    private static final Gson GSON = new GsonBuilder()
            .serializeNulls().create();
    private static final String EMPTY_FILE_MESSAGE
            = "File CV không được để trống.";
    private static final String FILE_TOO_LARGE_MESSAGE
            = "Dung lượng file CV không được vượt quá 10MB.";
    private static final String SUPPORTED_FILE_MESSAGE
            = "Hiện tại hệ thống chỉ hỗ trợ AI Matching cho file PDF và DOCX.";
    private static final String UNREADABLE_FILE_MESSAGE
            = "Không thể đọc nội dung CV. Vui lòng kiểm tra lại file.";

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        HttpSession session = request.getSession(false);
        User user = session != null
                && session.getAttribute("user") instanceof User
                        ? (User) session.getAttribute("user") : null;
        if (user == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "unauthorized",
                    "Bạn cần đăng nhập để sử dụng AI Matching Preview.");
            return;
        }
        if (user.getRole() != Role.CANDIDATE) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    "candidate_required",
                    "Chức năng này chỉ dành cho tài khoản ứng viên.");
            return;
        }
        if (!CandidateAiMatchingPreviewAccessUtils.hasAccess(user)) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    "active_package_required",
                    "AI Matching Preview yêu cầu gói nâng cấp còn hiệu lực.");
            return;
        }

        final String jobId;
        final String cvSourceType;
        try {
            jobId = trimToNull(request.getParameter("jobId"));
            cvSourceType = trimToNull(
                    request.getParameter("cvSourceType"));
        } catch (IllegalStateException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "file_too_large", FILE_TOO_LARGE_MESSAGE);
            return;
        }
        if (jobId == null || cvSourceType == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "invalid_request",
                    "Vui lòng chọn hoặc upload một CV để phân tích.");
            return;
        }

        CandidateAiMatchingPreviewService previewService
                = new CandidateAiMatchingPreviewService();
        try {
            Object result;
            switch (cvSourceType) {
                case CandidateAiMatchingPreviewService.SOURCE_SYSTEM_CV -> {
                    String cvId = trimToNull(request.getParameter("cvId"));
                    if (cvId == null) {
                        throw invalidUpload("invalid_request",
                                "Vui lòng chọn hoặc upload một CV để phân tích.");
                    }
                    result = previewService.previewSystemCv(
                            user.getUserId(), jobId, cvId);
                }
                case CandidateAiMatchingPreviewService.SOURCE_EXISTING_UPLOAD -> {
                    String uploadedCvId = trimToNull(
                            request.getParameter("uploadedCvId"));
                    if (uploadedCvId == null) {
                        throw invalidUpload("invalid_request",
                                "Vui lòng chọn hoặc upload một CV để phân tích.");
                    }
                    result = previewService.previewExistingUploadedCv(
                            user.getUserId(), jobId, uploadedCvId,
                            getServletContext(), request.getContextPath());
                }
                case CandidateAiMatchingPreviewService.SOURCE_NEW_UPLOAD ->
                    result = processNewUploadedFile(request, previewService,
                            user.getUserId(), jobId);
                default -> throw invalidUpload("unsupported_source",
                        "Nguồn CV không hợp lệ.");
            }
            writeJson(response, HttpServletResponse.SC_OK, result);
        } catch (InvalidUploadException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    e.code, e.getMessage());
        } catch (PreviewOperationException e) {
            Throwable cause = e.getCause();
            String causeSummary = cause == null
                    ? "none"
                    : cause.getClass().getSimpleName() + ": "
                    + String.valueOf(cause.getMessage());
            log("Candidate AI Matching Preview operation failed. code="
                    + e.getCode() + ", cause=" + causeSummary);
            writeError(response, e.getHttpStatus(),
                    e.getCode(), e.getPublicMessage());
        } catch (PreviewAccessDeniedException e) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    "access_denied", e.getMessage());
        } catch (PreviewNotFoundException e) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND,
                    "not_found", e.getMessage());
        } catch (IllegalStateException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST,
                    "file_too_large", FILE_TOO_LARGE_MESSAGE);
        } catch (Exception e) {
            log("Candidate AI Matching Preview failed.", e);
            writeError(response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "preview_failed",
                    "Không thể phân tích CV lúc này. Vui lòng thử lại sau.");
        }
    }

    private Object processNewUploadedFile(HttpServletRequest request,
            CandidateAiMatchingPreviewService previewService,
            String userId, String jobId) throws Exception {
        Part filePart = request.getPart("previewCvFile");
        if (filePart == null || filePart.getSize() == 0) {
            throw invalidUpload("empty_file", EMPTY_FILE_MESSAGE);
        }
        if (filePart.getSize() > MAX_FILE_SIZE) {
            throw invalidUpload("file_too_large", FILE_TOO_LARGE_MESSAGE);
        }

        String originalFileName = safeSubmittedFileName(
                filePart.getSubmittedFileName());
        if (originalFileName == null) {
            throw invalidUpload("empty_file", EMPTY_FILE_MESSAGE);
        }

        final String extension;
        try {
            extension = CvFileResourceResolver
                    .requireSupportedExtension(originalFileName);
        } catch (UnsupportedCvFileException e) {
            throw invalidUpload("unsupported_file", SUPPORTED_FILE_MESSAGE);
        }
        if (!isAllowedMimeType(extension, filePart.getContentType())) {
            throw invalidUpload("unsupported_file", SUPPORTED_FILE_MESSAGE);
        }

        Path temporaryFile = Files.createTempFile(
                "candidate-cv-preview-", "." + extension);
        try {
            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, temporaryFile,
                        StandardCopyOption.REPLACE_EXISTING);
            }
            long copiedSize = Files.size(temporaryFile);
            if (copiedSize == 0) {
                throw invalidUpload("empty_file", EMPTY_FILE_MESSAGE);
            }
            if (copiedSize > MAX_FILE_SIZE) {
                throw invalidUpload(
                        "file_too_large", FILE_TOO_LARGE_MESSAGE);
            }
            return previewService.previewNewUploadedFile(
                    userId, jobId, temporaryFile.toFile(),
                    originalFileName);
        } catch (InvalidUploadException | PreviewOperationException e) {
            throw e;
        } catch (IOException e) {
            throw invalidUpload("unreadable_file", UNREADABLE_FILE_MESSAGE);
        } finally {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException e) {
                log("Could not delete candidate preview temporary file.");
            }
            try {
                filePart.delete();
            } catch (IOException ignored) {
            }
        }
    }

    private boolean isAllowedMimeType(String extension, String contentType) {
        String normalized = trimToNull(contentType);
        if (normalized == null) {
            return true;
        }
        normalized = normalized.split(";", 2)[0]
                .trim().toLowerCase(Locale.ROOT);
        if ("application/octet-stream".equals(normalized)) {
            return true;
        }
        if ("pdf".equals(extension)) {
            return "application/pdf".equals(normalized)
                    || "application/x-pdf".equals(normalized);
        }
        return "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                .equals(normalized)
                || "application/zip".equals(normalized)
                || "application/x-zip-compressed".equals(normalized);
    }

    private String safeSubmittedFileName(String submittedFileName) {
        String normalized = trimToNull(submittedFileName);
        if (normalized == null) {
            return null;
        }
        normalized = normalized.replace('\\', '/');
        int slashIndex = normalized.lastIndexOf('/');
        String fileName = slashIndex >= 0
                ? normalized.substring(slashIndex + 1) : normalized;
        fileName = fileName.replaceAll("[\\r\\n\\t]", "_").trim();
        return fileName.isEmpty() ? null : fileName;
    }

    private InvalidUploadException invalidUpload(String code,
            String message) {
        return new InvalidUploadException(code, message);
    }

    private void writeError(HttpServletResponse response, int status,
            String code, String message) throws IOException {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", false);
        payload.put("code", code);
        payload.put("message", message);
        writeJson(response, status, payload);
    }

    private void writeJson(HttpServletResponse response, int status,
            Object payload) throws IOException {
        response.setStatus(status);
        GSON.toJson(payload, response.getWriter());
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static final class InvalidUploadException
            extends RuntimeException {

        private final String code;

        private InvalidUploadException(String code, String message) {
            super(message);
            this.code = code;
        }
    }
}
