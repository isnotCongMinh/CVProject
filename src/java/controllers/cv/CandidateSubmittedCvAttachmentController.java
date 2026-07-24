package controllers.cv;

import dal.candidate.CandidateDAO;
import dal.cv.CvAttachmentDAO;
import dal.cvapply.CvApplyDAO;
import enums.ApplyType;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import model.Candidate;
import model.User;
import model.cv.CvAttachment;
import model.cvapply.CvApply;

@WebServlet(urlPatterns = {
    "/candidate/view-submitted-cv-file",
    "/candidate/view-uploaded-cv-file"
})
public class CandidateSubmittedCvAttachmentController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null || user.getRole() == null
                || !"candidate".equalsIgnoreCase(user.getRole().getValue())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Candidate candidate = new CandidateDAO().getCandidateDetailByUserId(user.getUserId());
        if (candidate == null || candidate.getCandidateId() == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String attachmentUrl;
        if ("/candidate/view-uploaded-cv-file".equals(
                request.getServletPath())) {
            String attachmentId = trimToNull(
                    request.getParameter("attachmentId"));
            if (attachmentId == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            CvAttachment attachment = new CvAttachmentDAO()
                    .getByIdAndCandidateId(
                            attachmentId, candidate.getCandidateId());
            if (attachment == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            attachmentUrl = trimToNull(attachment.getUrl());
        } else {
            String cvApplyId = trimToNull(request.getParameter("cvApplyId"));
            if (cvApplyId == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            CvApply application = new CvApplyDAO().getById(cvApplyId);
            if (application == null
                    || application.getApplyType() != ApplyType.ATTACHED_CV
                    || !candidate.getCandidateId().equals(
                            application.getCandidateId())) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            attachmentUrl = trimToNull(application.getAttachmentUrl());
        }

        if (attachmentUrl == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        if (isAbsoluteUrl(attachmentUrl)) {
            response.sendRedirect(attachmentUrl);
            return;
        }

        String resourcePath = toResourcePath(request, attachmentUrl);
        if (resourcePath == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path localFile = resolveLocalFile(resourcePath);
        if (localFile != null) {
            streamLocalFile(response, localFile);
            return;
        }

        try (InputStream input = getServletContext().getResourceAsStream(resourcePath)) {
            if (input == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            streamResource(response, input, getFileName(resourcePath));
        }
    }

    private void streamLocalFile(HttpServletResponse response, Path file)
            throws IOException {
        String fileName = file.getFileName().toString();
        response.setContentType(getContentType(fileName));
        setFileHeaders(response, fileName);
        response.setContentLengthLong(Files.size(file));
        try (InputStream input = Files.newInputStream(file);
                ServletOutputStream output = response.getOutputStream()) {
            input.transferTo(output);
        }
    }

    private void streamResource(HttpServletResponse response, InputStream input,
            String fileName) throws IOException {
        response.setContentType(getContentType(fileName));
        setFileHeaders(response, fileName);
        try (ServletOutputStream output = response.getOutputStream()) {
            input.transferTo(output);
        }
    }

    private void setFileHeaders(HttpServletResponse response, String fileName) {
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Content-Disposition",
                getContentDispositionType(fileName)
                + "; filename=\"" + toAsciiFileName(fileName) + "\"; filename*=UTF-8''"
                + encodeFileName(fileName));
    }

    private String getContentDispositionType(String fileName) {
        String lowerName = fileName.toLowerCase(Locale.ROOT);
        return lowerName.endsWith(".pdf") ? "inline" : "attachment";
    }

    private Path resolveLocalFile(String resourcePath) {
        String relativePath = resourcePath.startsWith("/")
                ? resourcePath.substring(1)
                : resourcePath;
        Path normalizedRelativePath = Path.of(relativePath).normalize();
        if (normalizedRelativePath.isAbsolute()
                || normalizedRelativePath.startsWith("..")) {
            return null;
        }

        List<Path> roots = new ArrayList<>();
        String realRoot = getServletContext().getRealPath("/");
        if (realRoot != null) {
            roots.add(Path.of(realRoot));
        }
        roots.add(resolveSourceWebRoot(Path.of(System.getProperty("user.dir"))));
        try {
            roots.add(resolveSourceWebRoot(Path.of(
                    CandidateSubmittedCvAttachmentController.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI())));
        } catch (Exception ignored) {
        }

        for (Path root : roots) {
            if (root == null) {
                continue;
            }
            Path normalizedRoot = root.toAbsolutePath().normalize();
            Path candidateFile = normalizedRoot.resolve(normalizedRelativePath).normalize();
            if (candidateFile.startsWith(normalizedRoot)
                    && Files.isRegularFile(candidateFile)) {
                return candidateFile;
            }
        }
        return null;
    }

    private Path resolveSourceWebRoot(Path start) {
        Path projectRoot = findProjectRoot(start);
        return projectRoot == null ? null : projectRoot.resolve("web");
    }

    private Path findProjectRoot(Path start) {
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

    private String toResourcePath(HttpServletRequest request, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return null;
        }
        normalized = normalized.replace("\\", "/");

        String contextPath = request.getContextPath();
        if (!contextPath.isBlank()
                && (normalized.equals(contextPath)
                || normalized.startsWith(contextPath + "/"))) {
            normalized = normalized.substring(contextPath.length());
        } else {
            String contextName = contextPath.startsWith("/")
                    ? contextPath.substring(1)
                    : contextPath;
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
        return "/" + resourcePath.toString().replace("\\", "/");
    }

    private String getContentType(String fileName) {
        String lowerName = fileName.toLowerCase(Locale.ROOT);
        if (lowerName.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (lowerName.endsWith(".doc")) {
            return "application/msword";
        }
        if (lowerName.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        return "application/octet-stream";
    }

    private String getFileName(String resourcePath) {
        return Path.of(resourcePath).getFileName().toString();
    }

    private String toAsciiFileName(String fileName) {
        String sanitized = fileName.replace("\\", "_").replace("\"", "'");
        StringBuilder result = new StringBuilder(sanitized.length());
        for (int i = 0; i < sanitized.length(); i++) {
            char ch = sanitized.charAt(i);
            result.append(ch <= 0x7f ? ch : '_');
        }
        return result.toString();
    }

    private String encodeFileName(String fileName) {
        return URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }

    private boolean isAbsoluteUrl(String value) {
        String lowerValue = value.toLowerCase(Locale.ROOT);
        return lowerValue.startsWith("http://")
                || lowerValue.startsWith("https://");
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
