package controllers.admin;

import dal.jobcategory.JobCategoryDAO;
import dal.skill.SkillDAO;
import enums.JobCategoryStatus;
import enums.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import model.JobCategory;
import model.Skill;
import model.User;

@WebServlet(name = "AdminJobCategoryManagementServlet", urlPatterns = {"/admin/job-category-management"})
public class AdminJobCategoryManagementServlet extends HttpServlet {

    private static final String LIST_VIEW = "/view/admin/job-category-management.jsp";
    private static final String FORM_VIEW = "/view/admin/job-category-form.jsp";
    private static final String DETAIL_VIEW = "/view/admin/job-category-detail.jsp";
    private static final DateTimeFormatter DATE_TIME_FORMATTER
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ensureAdmin(request, response)) {
            return;
        }

        String action = trimToNull(request.getParameter("action"));
        if (action == null) {
            showList(request, response);
            return;
        }

        switch (action) {
            case "create":
                showCreateForm(request, response);
                break;
            case "edit":
                showEditForm(request, response);
                break;
            case "detail":
                showDetail(request, response);
                break;
            default:
                response.sendRedirect(managementUrl(request));
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ensureAdmin(request, response)) {
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String action = trimToNull(request.getParameter("action"));
        if (action == null) {
            response.sendRedirect(managementUrl(request) + "?error=invalid-action");
            return;
        }

        switch (action) {
            case "create":
                createCategory(request, response);
                break;
            case "update":
                updateCategory(request, response);
                break;
            case "delete":
                softDeleteCategory(request, response);
                break;
            case "activate":
                activateCategory(request, response);
                break;
            default:
                response.sendRedirect(managementUrl(request) + "?error=invalid-action");
                break;
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        applyFlashMessage(request);

        String keyword = normalizeOptionalText(request.getParameter("keyword"));
        JobCategoryStatus statusFilter = parseStatusFilter(request.getParameter("status"));
        String sortParam = normalizeSort(request.getParameter("sort"));
        boolean hasActiveFilters = keyword != null
                || statusFilter != null
                || !"created_desc".equals(sortParam);

        request.setAttribute("keywordParam", keyword == null ? "" : keyword);
        request.setAttribute("statusParam",
                statusFilter == null ? "" : statusFilter.getValue());
        request.setAttribute("sortParam", sortParam);
        request.setAttribute("hasActiveFilters", hasActiveFilters);

        try {
            List<JobCategory> jobCategories = new JobCategoryDAO()
                    .getListJobCategory(keyword, statusFilter, sortParam);
            request.setAttribute("jobCategories", jobCategories);
            request.setAttribute("createdAtTexts", buildCategoryDateMap(jobCategories, true));
            request.setAttribute("updatedAtTexts", buildCategoryDateMap(jobCategories, false));
        } catch (RuntimeException e) {
            request.setAttribute("jobCategories", Collections.emptyList());
            request.setAttribute("loadFailed", true);
            request.setAttribute("errorMessage",
                    "Không thể tải danh sách danh mục nghề nghiệp. Vui lòng thử lại.");
        }

        request.getRequestDispatcher(LIST_VIEW).forward(request, response);
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareForm(request, false, null, "", "", Collections.emptyMap());
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("id"));
        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return;
        }

        try {
            JobCategory category = new JobCategoryDAO().getById(jobCategoryId);
            if (category == null) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }

            prepareForm(request, true, jobCategoryId, category.getName(),
                    category.getDescription(), Collections.emptyMap());
            request.getRequestDispatcher(FORM_VIEW).forward(request, response);
        } catch (RuntimeException e) {
            response.sendRedirect(managementUrl(request) + "?error=load-failed");
        }
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("id"));
        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return;
        }

        try {
            JobCategory category = new JobCategoryDAO().getById(jobCategoryId);
            if (category == null) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }

            List<Skill> skills = new SkillDAO().getListSkillByJobCategoryId(jobCategoryId);
            request.setAttribute("category", category);
            request.setAttribute("categoryCreatedAtText", formatDateTime(category.getCreatedAt()));
            request.setAttribute("categoryUpdatedAtText", formatDateTime(category.getUpdatedAt()));
            request.setAttribute("skills", skills);
            request.setAttribute("skillCreatedAtTexts", buildSkillDateMap(skills, true));
            request.setAttribute("skillUpdatedAtTexts", buildSkillDateMap(skills, false));
            request.getRequestDispatcher(DETAIL_VIEW).forward(request, response);
        } catch (RuntimeException e) {
            response.sendRedirect(managementUrl(request) + "?error=load-failed");
        }
    }

    private void createCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = normalizeText(request.getParameter("name"));
        String description = normalizeOptionalText(request.getParameter("description"));
        Map<String, String> errors = validateName(name);

        JobCategoryDAO dao = new JobCategoryDAO();
        try {
            if (!errors.containsKey("name") && dao.existsByName(name)) {
                errors.put("name", "Tên danh mục nghề nghiệp đã tồn tại.");
            }

            if (!errors.isEmpty()) {
                prepareForm(request, false, null, name, description, errors);
                request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                return;
            }

            JobCategory category = new JobCategory();
            category.setJobCategoryId(UUID.randomUUID().toString());
            category.setName(name);
            category.setDescription(description);
            category.setStatus(JobCategoryStatus.ACTIVE);

            if (!dao.insert(category)) {
                throw new IllegalStateException("Insert returned no affected row.");
            }
            response.sendRedirect(managementUrl(request) + "?result=created");
        } catch (RuntimeException e) {
            request.setAttribute("formError",
                    "Không thể thêm danh mục nghề nghiệp. Vui lòng thử lại.");
            prepareForm(request, false, null, name, description, errors);
            request.getRequestDispatcher(FORM_VIEW).forward(request, response);
        }
    }

    private void updateCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        String name = normalizeText(request.getParameter("name"));
        String description = normalizeOptionalText(request.getParameter("description"));
        Map<String, String> errors = validateName(name);

        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return;
        }

        JobCategoryDAO dao = new JobCategoryDAO();
        try {
            JobCategory existingCategory = dao.getById(jobCategoryId);
            if (existingCategory == null) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }

            if (!errors.containsKey("name")
                    && dao.existsByNameExcludingId(name, jobCategoryId)) {
                errors.put("name", "Tên danh mục nghề nghiệp đã tồn tại.");
            }

            if (!errors.isEmpty()) {
                prepareForm(request, true, jobCategoryId, name, description, errors);
                request.getRequestDispatcher(FORM_VIEW).forward(request, response);
                return;
            }

            JobCategory category = new JobCategory();
            category.setJobCategoryId(jobCategoryId);
            category.setName(name);
            category.setDescription(description);

            if (!dao.update(category)) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            response.sendRedirect(managementUrl(request) + "?result=updated");
        } catch (RuntimeException e) {
            request.setAttribute("formError",
                    "Không thể cập nhật danh mục nghề nghiệp. Vui lòng thử lại.");
            prepareForm(request, true, jobCategoryId, name, description, errors);
            request.getRequestDispatcher(FORM_VIEW).forward(request, response);
        }
    }

    private void softDeleteCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return;
        }

        try {
            JobCategoryDAO dao = new JobCategoryDAO();
            JobCategory category = dao.getById(jobCategoryId);
            if (category == null) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            if (category.getStatus() == JobCategoryStatus.INACTIVE) {
                response.sendRedirect(managementUrl(request) + "?result=already-inactive");
                return;
            }

            if (!dao.softDelete(jobCategoryId)) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            response.sendRedirect(managementUrl(request) + "?result=deleted");
        } catch (RuntimeException e) {
            response.sendRedirect(managementUrl(request) + "?error=operation-failed");
        }
    }

    private void activateCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return;
        }

        try {
            JobCategoryDAO dao = new JobCategoryDAO();
            JobCategory category = dao.getById(jobCategoryId);
            if (category == null) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            if (category.getStatus() == JobCategoryStatus.ACTIVE) {
                response.sendRedirect(managementUrl(request) + "?result=already-active");
                return;
            }
            if (category.getStatus() != JobCategoryStatus.INACTIVE) {
                response.sendRedirect(managementUrl(request) + "?error=invalid-status");
                return;
            }

            if (!dao.activateJobCategory(jobCategoryId)) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            response.sendRedirect(managementUrl(request) + "?result=activated");
        } catch (RuntimeException e) {
            response.sendRedirect(managementUrl(request) + "?error=operation-failed");
        }
    }

    private boolean ensureAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("user") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser.getRole() != Role.SYSTEM_ADMIN) {
            response.sendRedirect(request.getContextPath() + "/home");
            return false;
        }
        return true;
    }

    private void prepareForm(HttpServletRequest request, boolean editMode,
            String jobCategoryId, String name, String description,
            Map<String, String> fieldErrors) {
        request.setAttribute("editMode", editMode);
        request.setAttribute("jobCategoryId", jobCategoryId);
        request.setAttribute("nameValue", name == null ? "" : name);
        request.setAttribute("descriptionValue", description == null ? "" : description);
        request.setAttribute("fieldErrors", fieldErrors);
    }

    private Map<String, String> validateName(String name) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (name == null || name.isBlank()) {
            errors.put("name", "Tên danh mục nghề nghiệp là bắt buộc.");
        } else if (name.length() > 255) {
            errors.put("name", "Tên danh mục nghề nghiệp không được vượt quá 255 ký tự.");
        }
        return errors;
    }

    private void applyFlashMessage(HttpServletRequest request) {
        String result = request.getParameter("result");
        if ("created".equals(result)) {
            request.setAttribute("successMessage", "Đã thêm danh mục nghề nghiệp thành công.");
        } else if ("updated".equals(result)) {
            request.setAttribute("successMessage", "Đã cập nhật danh mục nghề nghiệp thành công.");
        } else if ("deleted".equals(result)) {
            request.setAttribute("successMessage",
                    "Danh mục nghề nghiệp đã được chuyển sang trạng thái ngừng hoạt động.");
        } else if ("already-inactive".equals(result)) {
            request.setAttribute("infoMessage", "Danh mục nghề nghiệp này đã ngừng hoạt động.");
        } else if ("activated".equals(result)) {
            request.setAttribute("successMessage",
                    "Kích hoạt lại danh mục nghề nghiệp thành công.");
        } else if ("already-active".equals(result)) {
            request.setAttribute("infoMessage", "Danh mục nghề nghiệp này đang hoạt động.");
        }

        String error = request.getParameter("error");
        if ("not-found".equals(error)) {
            request.setAttribute("errorMessage", "Không tìm thấy danh mục nghề nghiệp.");
        } else if ("load-failed".equals(error)) {
            request.setAttribute("errorMessage", "Không thể tải thông tin danh mục nghề nghiệp.");
        } else if ("operation-failed".equals(error)) {
            request.setAttribute("errorMessage", "Không thể thực hiện thao tác. Vui lòng thử lại.");
        } else if ("invalid-action".equals(error)) {
            request.setAttribute("errorMessage", "Thao tác không hợp lệ.");
        } else if ("invalid-status".equals(error)) {
            request.setAttribute("errorMessage", "Trạng thái danh mục nghề nghiệp không hợp lệ.");
        }
    }

    private Map<String, String> buildCategoryDateMap(List<JobCategory> categories,
            boolean useCreatedAt) {
        Map<String, String> formattedDates = new LinkedHashMap<>();
        for (JobCategory category : categories) {
            LocalDateTime dateTime = useCreatedAt
                    ? category.getCreatedAt() : category.getUpdatedAt();
            formattedDates.put(category.getJobCategoryId(), formatDateTime(dateTime));
        }
        return formattedDates;
    }

    private Map<String, String> buildSkillDateMap(List<Skill> skills, boolean useCreatedAt) {
        Map<String, String> formattedDates = new LinkedHashMap<>();
        for (Skill skill : skills) {
            LocalDateTime dateTime = useCreatedAt
                    ? skill.getCreatedAt() : skill.getUpdatedAt();
            formattedDates.put(skill.getSkillId(), formatDateTime(dateTime));
        }
        return formattedDates;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "--" : dateTime.format(DATE_TIME_FORMATTER);
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeOptionalText(String value) {
        String normalized = normalizeText(value);
        return normalized.isEmpty() ? null : normalized;
    }

    private JobCategoryStatus parseStatusFilter(String value) {
        String normalized = normalizeText(value);
        if (JobCategoryStatus.ACTIVE.getValue().equals(normalized)) {
            return JobCategoryStatus.ACTIVE;
        }
        if (JobCategoryStatus.INACTIVE.getValue().equals(normalized)) {
            return JobCategoryStatus.INACTIVE;
        }
        return null;
    }

    private String normalizeSort(String value) {
        String normalized = normalizeText(value);
        if ("created_asc".equals(normalized)
                || "updated_desc".equals(normalized)
                || "updated_asc".equals(normalized)) {
            return normalized;
        }
        return "created_desc";
    }

    private String trimToNull(String value) {
        String normalized = normalizeText(value);
        return normalized.isEmpty() ? null : normalized;
    }

    private String managementUrl(HttpServletRequest request) {
        return request.getContextPath() + "/admin/job-category-management";
    }
}
