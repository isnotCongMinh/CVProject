package controllers.admin;

import dal.jobcategory.JobCategoryDAO;
import dal.skill.SkillDAO;
import enums.JobCategoryStatus;
import enums.Role;
import enums.SkillStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import model.JobCategory;
import model.JobCategoryStatusSummary;
import model.Skill;
import model.User;

@WebServlet(name = "AdminJobCategoryManagementServlet", urlPatterns = {"/admin/job-category-management"})
public class AdminJobCategoryManagementServlet extends HttpServlet {

    private static final String LIST_VIEW = "/view/admin/job-category-management.jsp";
    private static final String FORM_VIEW = "/view/admin/job-category-form.jsp";
    private static final String DETAIL_VIEW = "/view/admin/job-category-detail.jsp";
    private static final String ACTIVE_MENU = "job-category-management";
    private static final int PAGE_SIZE = 5;
    private static final DateTimeFormatter DATE_TIME_FORMATTER
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!ensureAdmin(request, response)) {
            return;
        }
        request.setAttribute("activeMenu", ACTIVE_MENU);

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

        request.setAttribute("activeMenu", ACTIVE_MENU);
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
            case "createSkill":
                createSkill(request, response);
                break;
            case "updateSkill":
                updateSkill(request, response);
                break;
            case "deactivateSkill":
                updateSkillStatus(request, response, SkillStatus.INACTIVE);
                break;
            case "activateSkill":
                updateSkillStatus(request, response, SkillStatus.ACTIVE);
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
        int requestedPage = parsePage(request.getParameter("page"));
        boolean hasActiveFilters = keyword != null
                || statusFilter != null
                || !"created_desc".equals(sortParam);

        request.setAttribute("keywordParam", keyword == null ? "" : keyword);
        request.setAttribute("statusParam",
                statusFilter == null ? "" : statusFilter.getValue());
        request.setAttribute("sortParam", sortParam);
        request.setAttribute("hasActiveFilters", hasActiveFilters);

        try {
            JobCategoryDAO jobCategoryDAO = new JobCategoryDAO();
            JobCategoryStatusSummary statusSummary
                    = jobCategoryDAO.getStatusSummary(keyword, statusFilter);
            int totalItems = statusSummary.getTotal();
            int totalPages = totalItems == 0 ? 0 : (totalItems + PAGE_SIZE - 1) / PAGE_SIZE;
            int currentPage = normalizeCurrentPage(requestedPage, totalPages);
            int offset = (currentPage - 1) * PAGE_SIZE;

            List<JobCategory> jobCategories = jobCategoryDAO
                    .getListJobCategory(keyword, statusFilter, sortParam, offset, PAGE_SIZE);
            int startItem = totalItems == 0 ? 0 : offset + 1;
            int endItem = Math.min(currentPage * PAGE_SIZE, totalItems);

            request.setAttribute("jobCategories", jobCategories);
            request.setAttribute("totalCategoryCount", statusSummary.getTotal());
            request.setAttribute("activeCategoryCount", statusSummary.getActive());
            request.setAttribute("inactiveCategoryCount", statusSummary.getInactive());
            request.setAttribute("createdAtTexts", buildCategoryDateMap(jobCategories, true));
            request.setAttribute("updatedAtTexts", buildCategoryDateMap(jobCategories, false));
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("pageSize", PAGE_SIZE);
            request.setAttribute("startItem", startItem);
            request.setAttribute("endItem", endItem);
            request.setAttribute("paginationItems", buildPaginationItems(currentPage, totalPages));
        } catch (RuntimeException e) {
            request.setAttribute("jobCategories", Collections.emptyList());
            request.setAttribute("totalCategoryCount", 0);
            request.setAttribute("activeCategoryCount", 0);
            request.setAttribute("inactiveCategoryCount", 0);
            request.setAttribute("loadFailed", true);
            request.setAttribute("currentPage", 1);
            request.setAttribute("totalPages", 0);
            request.setAttribute("totalItems", 0);
            request.setAttribute("pageSize", PAGE_SIZE);
            request.setAttribute("startItem", 0);
            request.setAttribute("endItem", 0);
            request.setAttribute("paginationItems", Collections.emptyList());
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

            forwardDetail(request, response, category);
        } catch (RuntimeException e) {
            response.sendRedirect(managementUrl(request) + "?error=load-failed");
        }
    }

    private void createSkill(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        String name = normalizeText(request.getParameter("skillName"));

        JobCategory category = getCategoryOrRedirect(jobCategoryId, request, response);
        if (category == null) {
            return;
        }
        if (category.getStatus() != JobCategoryStatus.ACTIVE) {
            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&error=category-inactive-create-skill");
            return;
        }

        Map<String, String> errors = validateSkillName(name);
        SkillDAO skillDAO = new SkillDAO();
        try {
            if (!errors.containsKey("name") && skillDAO.existsByName(name)) {
                errors.put("name", "Kỹ năng này đã tồn tại trong hệ thống.");
            }

            if (!errors.isEmpty()) {
                prepareSkillForm(request, "create", null, name, "", errors);
                forwardDetail(request, response, category);
                return;
            }

            Skill skill = new Skill();
            skill.setSkillId(UUID.randomUUID().toString());
            skill.setJobCategoryId(jobCategoryId);
            skill.setName(name);
            skill.setStatus(SkillStatus.ACTIVE);

            if (!skillDAO.createSkill(skill)) {
                throw new IllegalStateException("Insert returned no affected row.");
            }
            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&result=skill-created");
        } catch (RuntimeException e) {
            request.setAttribute("skillFormError",
                    "Không thể thêm kỹ năng. Vui lòng thử lại.");
            prepareSkillForm(request, "create", null, name, "", errors);
            forwardDetail(request, response, category);
        }
    }

    private void updateSkill(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        String skillId = trimToNull(request.getParameter("skillId"));
        String name = normalizeText(request.getParameter("skillName"));
        SkillStatus skillStatus = parseSkillStatus(request.getParameter("skillStatus"));

        JobCategory category = getCategoryOrRedirect(jobCategoryId, request, response);
        if (category == null) {
            return;
        }

        SkillDAO skillDAO = new SkillDAO();
        try {
            Skill existingSkill = skillId == null ? null : skillDAO.getSkillById(skillId);
            if (!belongsToCategory(existingSkill, jobCategoryId)) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-not-found");
                return;
            }
            if (skillStatus == SkillStatus.ACTIVE
                    && existingSkill.getStatus() != SkillStatus.ACTIVE
                    && category.getStatus() != JobCategoryStatus.ACTIVE) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=category-inactive-activate-skill");
                return;
            }

            Map<String, String> errors = validateSkill(name, skillStatus);
            if (!errors.containsKey("name")
                    && skillDAO.existsByNameExceptId(name, skillId)) {
                errors.put("name", "Kỹ năng này đã tồn tại trong hệ thống.");
            }

            if (!errors.isEmpty()) {
                prepareSkillForm(request, "edit", skillId, name,
                        skillStatus == null ? "" : skillStatus.getValue(), errors);
                forwardDetail(request, response, category);
                return;
            }

            Skill skill = new Skill();
            skill.setSkillId(skillId);
            skill.setJobCategoryId(jobCategoryId);
            skill.setName(name);
            skill.setStatus(skillStatus);

            if (!skillDAO.updateSkill(skill)) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-not-found");
                return;
            }
            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&result=skill-updated");
        } catch (RuntimeException e) {
            request.setAttribute("skillFormError",
                    "Không thể cập nhật kỹ năng. Vui lòng thử lại.");
            prepareSkillForm(request, "edit", skillId, name,
                    skillStatus == null ? "" : skillStatus.getValue(),
                    validateSkill(name, skillStatus));
            forwardDetail(request, response, category);
        }
    }

    private void updateSkillStatus(HttpServletRequest request,
            HttpServletResponse response, SkillStatus targetStatus) throws IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        String skillId = trimToNull(request.getParameter("skillId"));

        JobCategory category = getCategoryOrRedirect(jobCategoryId, request, response);
        if (category == null) {
            return;
        }

        try {
            SkillDAO skillDAO = new SkillDAO();
            Skill skill = skillId == null ? null : skillDAO.getSkillById(skillId);
            if (!belongsToCategory(skill, jobCategoryId)) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-not-found");
                return;
            }
            if (targetStatus == SkillStatus.ACTIVE
                    && category.getStatus() != JobCategoryStatus.ACTIVE) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=category-inactive-activate-skill");
                return;
            }

            if (skill.getStatus() == targetStatus) {
                String result = targetStatus == SkillStatus.ACTIVE
                        ? "skill-already-active" : "skill-already-inactive";
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&result=" + result);
                return;
            }
            if (skill.getStatus() == null) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-invalid-status");
                return;
            }

            if (!skillDAO.updateSkillStatus(skillId, jobCategoryId, targetStatus)) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-not-found");
                return;
            }

            String result = targetStatus == SkillStatus.ACTIVE
                    ? "skill-activated" : "skill-deactivated";
            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&result=" + result);
        } catch (RuntimeException e) {
            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&error=skill-operation-failed");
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

            if (new SkillDAO().hasActiveSkillsByCategoryId(jobCategoryId)) {
                response.sendRedirect(managementUrl(request)
                        + "?error=category-has-active-skills");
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

    private JobCategory getCategoryOrRedirect(String jobCategoryId,
            HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return null;
        }

        try {
            JobCategory category = new JobCategoryDAO().getById(jobCategoryId);
            if (category == null) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return null;
            }
            return category;
        } catch (RuntimeException e) {
            response.sendRedirect(managementUrl(request) + "?error=load-failed");
            return null;
        }
    }

    private void forwardDetail(HttpServletRequest request, HttpServletResponse response,
            JobCategory category) throws ServletException, IOException {
        List<Skill> skills = new SkillDAO()
                .getListSkillByJobCategoryId(category.getJobCategoryId());
        long activeSkillCount = skills.stream()
                .filter(skill -> skill.getStatus() == SkillStatus.ACTIVE)
                .count();
        long inactiveSkillCount = skills.stream()
                .filter(skill -> skill.getStatus() == SkillStatus.INACTIVE)
                .count();
        applyDetailFlashMessage(request);
        request.setAttribute("category", category);
        request.setAttribute("categoryActive",
                category.getStatus() == JobCategoryStatus.ACTIVE);
        request.setAttribute("categoryCreatedAtText", formatDateTime(category.getCreatedAt()));
        request.setAttribute("categoryUpdatedAtText", formatDateTime(category.getUpdatedAt()));
        request.setAttribute("skills", skills);
        request.setAttribute("skillCount", skills.size());
        request.setAttribute("totalSkillCount", skills.size());
        request.setAttribute("activeSkillCount", activeSkillCount);
        request.setAttribute("inactiveSkillCount", inactiveSkillCount);
        request.setAttribute("skillCreatedAtTexts", buildSkillDateMap(skills, true));
        request.setAttribute("skillUpdatedAtTexts", buildSkillDateMap(skills, false));
        request.getRequestDispatcher(DETAIL_VIEW).forward(request, response);
    }

    private void prepareSkillForm(HttpServletRequest request, String mode,
            String skillId, String name, String statusValue,
            Map<String, String> errors) {
        request.setAttribute("skillFormMode", mode);
        request.setAttribute("skillIdValue", skillId == null ? "" : skillId);
        request.setAttribute("skillNameValue", name == null ? "" : name);
        request.setAttribute("skillStatusValue",
                statusValue == null ? "" : statusValue);
        request.setAttribute("skillFieldErrors", errors);
    }

    private Map<String, String> validateSkill(String name, SkillStatus skillStatus) {
        Map<String, String> errors = validateSkillName(name);
        if (skillStatus == null) {
            errors.put("status", "Trạng thái kỹ năng không hợp lệ.");
        }
        return errors;
    }

    private Map<String, String> validateSkillName(String name) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (name == null || name.isBlank()) {
            errors.put("name", "Tên kỹ năng không được để trống.");
        } else if (name.length() > 255) {
            errors.put("name", "Tên kỹ năng không được vượt quá 255 ký tự.");
        }
        return errors;
    }

    private SkillStatus parseSkillStatus(String value) {
        String normalized = normalizeText(value);
        if (SkillStatus.ACTIVE.getValue().equalsIgnoreCase(normalized)) {
            return SkillStatus.ACTIVE;
        }
        if (SkillStatus.INACTIVE.getValue().equalsIgnoreCase(normalized)) {
            return SkillStatus.INACTIVE;
        }
        return null;
    }

    private boolean belongsToCategory(Skill skill, String jobCategoryId) {
        return skill != null
                && jobCategoryId != null
                && jobCategoryId.equals(skill.getJobCategoryId());
    }

    private void applyDetailFlashMessage(HttpServletRequest request) {
        String result = request.getParameter("result");
        if ("skill-created".equals(result)) {
            request.setAttribute("successMessage", "Thêm kỹ năng thành công.");
        } else if ("skill-updated".equals(result)) {
            request.setAttribute("successMessage", "Cập nhật kỹ năng thành công.");
        } else if ("skill-deactivated".equals(result)) {
            request.setAttribute("successMessage", "Đã chuyển kỹ năng sang trạng thái ngừng hoạt động.");
        } else if ("skill-activated".equals(result)) {
            request.setAttribute("successMessage", "Kích hoạt lại kỹ năng thành công.");
        } else if ("skill-already-active".equals(result)) {
            request.setAttribute("infoMessage", "Kỹ năng này đang hoạt động.");
        } else if ("skill-already-inactive".equals(result)) {
            request.setAttribute("infoMessage", "Kỹ năng này đã ngừng hoạt động.");
        }

        String error = request.getParameter("error");
        if ("skill-not-found".equals(error)) {
            request.setAttribute("errorMessage",
                    "Không tìm thấy kỹ năng trong danh mục nghề nghiệp này.");
        } else if ("skill-invalid-status".equals(error)) {
            request.setAttribute("errorMessage", "Trạng thái kỹ năng không hợp lệ.");
        } else if ("category-inactive-create-skill".equals(error)) {
            request.setAttribute("errorMessage",
                    "Không thể thêm kỹ năng vì danh mục nghề nghiệp đang ngừng "
                    + "hoạt động. Vui lòng kích hoạt lại danh mục trước.");
        } else if ("category-inactive-activate-skill".equals(error)) {
            request.setAttribute("errorMessage",
                    "Không thể kích hoạt kỹ năng vì danh mục nghề nghiệp đang "
                    + "ngừng hoạt động. Vui lòng kích hoạt lại danh mục trước.");
        } else if ("skill-operation-failed".equals(error)) {
            request.setAttribute("errorMessage",
                    "Không thể thực hiện thao tác với kỹ năng. Vui lòng thử lại.");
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
                    "Đã chuyển danh mục nghề nghiệp sang trạng thái ngừng hoạt động.");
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
        } else if ("category-has-active-skills".equals(error)) {
            request.setAttribute("errorMessage",
                    "Không thể ngừng hoạt động danh mục nghề nghiệp vì vẫn còn "
                    + "kỹ năng đang hoạt động. Vui lòng ngừng hoạt động toàn bộ "
                    + "kỹ năng trong danh mục trước.");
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

    private int parsePage(String value) {
        try {
            int page = Integer.parseInt(normalizeText(value));
            return page < 1 ? 1 : page;
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private int normalizeCurrentPage(int requestedPage, int totalPages) {
        if (totalPages == 0) {
            return 1;
        }
        return Math.min(Math.max(requestedPage, 1), totalPages);
    }

    private List<Integer> buildPaginationItems(int currentPage, int totalPages) {
        List<Integer> items = new ArrayList<>();
        if (totalPages <= 1) {
            return items;
        }
        if (totalPages <= 7) {
            for (int page = 1; page <= totalPages; page++) {
                items.add(page);
            }
            return items;
        }

        addPaginationItem(items, 1);
        int start = Math.max(2, currentPage - 1);
        int end = Math.min(totalPages - 1, currentPage + 1);

        if (start > 2) {
            addPaginationItem(items, -1);
        }

        for (int page = start; page <= end; page++) {
            addPaginationItem(items, page);
        }

        if (end < totalPages - 1) {
            addPaginationItem(items, -1);
        }

        addPaginationItem(items, totalPages);
        return items;
    }

    private void addPaginationItem(List<Integer> items, int value) {
        if (items.isEmpty() || items.get(items.size() - 1) != value) {
            items.add(value);
        }
    }

    private String trimToNull(String value) {
        String normalized = normalizeText(value);
        return normalized.isEmpty() ? null : normalized;
    }

    private String managementUrl(HttpServletRequest request) {
        return request.getContextPath() + "/admin/job-category-management";
    }

    private String detailUrl(HttpServletRequest request, String jobCategoryId) {
        return managementUrl(request) + "?action=detail&id="
                + URLEncoder.encode(jobCategoryId, StandardCharsets.UTF_8);
    }
}
