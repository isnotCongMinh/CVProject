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
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import model.JobCategory;
import model.JobCategoryStatusSummary;
import model.Skill;
import model.User;

@WebServlet(name = "AdminJobCategoryManagementServlet", urlPatterns = {"/admin/job-category-management"})
public class AdminJobCategoryManagementServlet extends HttpServlet {

    private static final String LIST_VIEW = "/view/admin/job-category-management.jsp";
    // job-category-form.jsp is retained for reference, but create/edit are
    // rendered as modals inside LIST_VIEW.
    private static final String DETAIL_VIEW = "/view/admin/job-category-detail.jsp";
    private static final String ACTIVE_MENU = "job-category-management";
    private static final int PAGE_SIZE = 5;
    private static final String PENDING_SKILL_RESOLUTION
            = "pendingSkillResolution";
    private static final String DETAIL_SUCCESS_FLASH
            = "jobCategoryDetailSuccessFlash";
    private static final String DETAIL_ERROR_FLASH
            = "jobCategoryDetailErrorFlash";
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
            case "deactivate":
                updateCategoryStatus(request, response, JobCategoryStatus.INACTIVE);
                break;
            case "delete":
                softDeleteCategory(request, response);
                break;
            case "activate":
                updateCategoryStatus(request, response, JobCategoryStatus.ACTIVE);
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
            case "deleteSkill":
                softDeleteSkill(request, response);
                break;
            case "resolveExistingSkill":
                resolveExistingSkill(request, response);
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
        String categoryTypeFilter = resolveListCategoryTypeFilter(request);
        String sortParam = normalizeSort(request.getParameter("sort"));
        int requestedPage = parsePage(request.getParameter("page"));
        boolean hasActiveFilters = keyword != null
                || statusFilter != null
                || categoryTypeFilter != null
                || !"created_desc".equals(sortParam);

        request.setAttribute("keywordParam", keyword == null ? "" : keyword);
        request.setAttribute("statusParam",
                statusFilter == null ? "" : statusFilter.getValue());
        request.setAttribute("categoryTypeParam",
                categoryTypeFilter == null ? "" : categoryTypeFilter);
        request.setAttribute("sortParam", sortParam);
        request.setAttribute("hasActiveFilters", hasActiveFilters);

        try {
            JobCategoryDAO jobCategoryDAO = new JobCategoryDAO();
            JobCategoryStatusSummary statusSummary
                    = jobCategoryDAO.getStatusSummary(
                            keyword, statusFilter, categoryTypeFilter);
            int totalItems = statusSummary.getTotal();
            int totalPages = totalItems == 0 ? 0 : (totalItems + PAGE_SIZE - 1) / PAGE_SIZE;
            int currentPage = normalizeCurrentPage(requestedPage, totalPages);
            int offset = (currentPage - 1) * PAGE_SIZE;

            List<JobCategory> jobCategories = jobCategoryDAO
                    .getListJobCategory(keyword, statusFilter,
                            categoryTypeFilter, sortParam, offset, PAGE_SIZE);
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
        prepareForm(request, false, null, "", "", JobCategory.TYPE_TECHNICAL,
                Collections.emptyMap());
        request.setAttribute("showCreateCategoryModal", true);
        request.setAttribute("createCategoryRouteMode", true);
        showList(request, response);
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
            if (!isManageableCategory(category)) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }

            prepareForm(request, true, jobCategoryId, category.getName(),
                    category.getDescription(),
                    normalizeExistingCategoryType(category.getCategoryType()),
                    Collections.emptyMap());
            request.setAttribute("showEditCategoryModal", true);
            request.setAttribute("editCategoryRouteMode", true);
            showList(request, response);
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
            if (!isManageableCategory(category)) {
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

        Map<String, String> errors = validateSkillName(name);
        SkillDAO skillDAO = new SkillDAO();
        try {
            Skill existingSkill = null;
            if (!errors.containsKey("name")) {
                existingSkill = skillDAO
                        .findSkillByNormalizedNameIncludingDeleted(name);
            }

            if (existingSkill != null) {
                if (existingSkill.getStatus() == null) {
                    errors.put("name",
                            "Kỹ năng này có trạng thái không hợp lệ và không thể xử lý.");
                } else {
                    boolean sameCategory = jobCategoryId
                            .equals(existingSkill.getJobCategoryId());
                    if (sameCategory
                            && existingSkill.getStatus() != SkillStatus.DELETED) {
                        errors.put("name", "Kỹ năng “"
                                + existingSkill.getName()
                                + "” đã tồn tại trong danh mục này.");
                    } else {
                        String token = queuePendingSkillResolution(
                                request, existingSkill, category);
                        response.sendRedirect(detailUrl(request, jobCategoryId)
                                + "&confirm="
                                + URLEncoder.encode(
                                        token, StandardCharsets.UTF_8));
                        return;
                    }
                }
            }

            if (!errors.isEmpty()) {
                prepareSkillForm(request, "create", null, name, "",
                        jobCategoryId, errors);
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
            prepareSkillForm(request, "create", null, name, "",
                    jobCategoryId, errors);
            forwardDetail(request, response, category);
        }
    }

    private void updateSkill(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        String skillId = trimToNull(request.getParameter("skillId"));
        String name = normalizeText(request.getParameter("skillName"));
        String targetCategoryId = trimToNull(
                request.getParameter("targetCategoryId"));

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

            Map<String, String> errors = validateSkillName(name);
            JobCategory targetCategory = targetCategoryId == null
                    ? null : new JobCategoryDAO().getById(targetCategoryId);
            if (!isManageableCategory(targetCategory)) {
                errors.put("category",
                        "Danh mục nghề nghiệp đích không tồn tại hoặc đã bị xóa.");
            }
            if (!errors.containsKey("name")
                    && skillDAO.existsByNameExceptId(name, skillId)) {
                errors.put("name", "Kỹ năng “" + name
                        + "” đã tồn tại trong hệ thống. Vui lòng sử dụng kỹ năng "
                        + "hiện có thay vì đổi tên thành một kỹ năng trùng lặp.");
            }

            if (!errors.isEmpty()) {
                prepareSkillForm(request, "edit", skillId, name,
                        existingSkill.getStatus() == null
                                ? "" : existingSkill.getStatus().getValue(),
                        targetCategoryId == null
                                ? jobCategoryId : targetCategoryId, errors);
                forwardDetail(request, response, category);
                return;
            }

            if (!skillDAO.updateSkillNameAndCategory(
                    skillId, name, targetCategoryId)) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-not-found");
                return;
            }

            if (!jobCategoryId.equals(targetCategoryId)) {
                setDetailFlash(request, DETAIL_SUCCESS_FLASH,
                        "Đã chuyển kỹ năng “" + name + "” từ “"
                        + category.getName() + "” sang “"
                        + targetCategory.getName() + "”.");
                response.sendRedirect(detailUrl(request, targetCategoryId));
            } else {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&result=skill-updated");
            }
        } catch (RuntimeException e) {
            request.setAttribute("skillFormError",
                    "Không thể cập nhật kỹ năng. Vui lòng thử lại.");
            prepareSkillForm(request, "edit", skillId, name,
                    "", targetCategoryId == null
                            ? jobCategoryId : targetCategoryId,
                    validateSkillName(name));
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
            if (category.getStatus() != JobCategoryStatus.ACTIVE) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=category-inactive-change-skill-status");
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

    private void softDeleteSkill(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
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

            if (!skillDAO.softDeleteSkill(skillId, jobCategoryId)) {
                response.sendRedirect(detailUrl(request, jobCategoryId)
                        + "&error=skill-not-found");
                return;
            }

            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&result=skill-deleted");
        } catch (RuntimeException e) {
            response.sendRedirect(detailUrl(request, jobCategoryId)
                    + "&error=skill-operation-failed");
        }
    }

    @SuppressWarnings("unchecked")
    private void resolveExistingSkill(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        Object pendingValue = session == null ? null
                : session.getAttribute(PENDING_SKILL_RESOLUTION);
        Map<String, String> pending = pendingValue instanceof Map
                ? (Map<String, String>) pendingValue : null;
        String token = trimToNull(request.getParameter("resolutionToken"));

        if (pending == null || token == null
                || !token.equals(pending.get("token"))) {
            response.sendRedirect(managementUrl(request)
                    + "?error=invalid-action");
            return;
        }
        session.removeAttribute(PENDING_SKILL_RESOLUTION);

        String skillId = pending.get("skillId");
        String targetCategoryId = pending.get("targetCategoryId");
        if (skillId == null || targetCategoryId == null) {
            response.sendRedirect(managementUrl(request)
                    + "?error=invalid-action");
            return;
        }
        String fallbackUrl = detailUrl(request, targetCategoryId);

        try {
            JobCategoryDAO categoryDAO = new JobCategoryDAO();
            JobCategory targetCategory = categoryDAO.getById(targetCategoryId);
            if (!isManageableCategory(targetCategory)) {
                setDetailFlash(request, DETAIL_ERROR_FLASH,
                        "Không thể chuyển kỹ năng vì danh mục nghề nghiệp đích "
                        + "không tồn tại hoặc đã bị xóa.");
                response.sendRedirect(fallbackUrl);
                return;
            }

            SkillDAO skillDAO = new SkillDAO();
            Skill skill = skillDAO.getSkillById(skillId);
            if (skill == null || skill.getStatus() == null) {
                setDetailFlash(request, DETAIL_ERROR_FLASH,
                        "Không tìm thấy kỹ năng cần xử lý.");
                response.sendRedirect(fallbackUrl);
                return;
            }

            JobCategory sourceCategory
                    = categoryDAO.getById(skill.getJobCategoryId());
            String sourceCategoryName = sourceCategory == null
                    ? pending.get("sourceCategoryName")
                    : sourceCategory.getName();
            boolean sameCategory = targetCategoryId
                    .equals(skill.getJobCategoryId());
            boolean updated;
            String successMessage;

            if (skill.getStatus() == SkillStatus.DELETED) {
                if (sameCategory) {
                    updated = skillDAO.restoreSkill(skillId);
                    successMessage = "Đã khôi phục kỹ năng “"
                            + skill.getName() + "”.";
                } else {
                    updated = skillDAO.restoreAndMoveSkill(
                            skillId, targetCategoryId);
                    successMessage = "Đã khôi phục và chuyển kỹ năng “"
                            + skill.getName() + "” sang “"
                            + targetCategory.getName() + "”.";
                }
            } else if (skill.getStatus() == SkillStatus.ACTIVE
                    || skill.getStatus() == SkillStatus.INACTIVE) {
                if (sameCategory) {
                    setDetailFlash(request, DETAIL_ERROR_FLASH,
                            "Kỹ năng “" + skill.getName()
                            + "” đã tồn tại trong danh mục này.");
                    response.sendRedirect(fallbackUrl);
                    return;
                }
                updated = skillDAO.moveSkillToCategory(
                        skillId, targetCategoryId);
                successMessage = "Đã chuyển kỹ năng “" + skill.getName()
                        + "” từ “" + sourceCategoryName + "” sang “"
                        + targetCategory.getName() + "”.";
            } else {
                updated = false;
                successMessage = null;
            }

            if (!updated) {
                setDetailFlash(request, DETAIL_ERROR_FLASH,
                        "Không thể xử lý kỹ năng vì dữ liệu đã thay đổi. "
                        + "Vui lòng thử lại.");
            } else {
                setDetailFlash(request, DETAIL_SUCCESS_FLASH, successMessage);
            }
            response.sendRedirect(fallbackUrl);
        } catch (RuntimeException e) {
            setDetailFlash(request, DETAIL_ERROR_FLASH,
                    "Không thể thực hiện thao tác với kỹ năng. Vui lòng thử lại.");
            response.sendRedirect(fallbackUrl);
        }
    }

    private void createCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = normalizeText(request.getParameter("name"));
        String categoryType = normalizeExistingCategoryType(
                request.getParameter("categoryType"));
        String description = normalizeOptionalText(request.getParameter("description"));
        Map<String, String> errors = validateName(name);

        JobCategoryDAO dao = new JobCategoryDAO();
        try {
            if (!errors.containsKey("name") && dao.existsByName(name)) {
                errors.put("name", "Tên danh mục nghề nghiệp đã tồn tại.");
            }

            if (!errors.isEmpty()) {
                prepareForm(request, false, null, name, description,
                        categoryType, errors);
                request.setAttribute("showCreateCategoryModal", true);
                showList(request, response);
                return;
            }

            JobCategory category = new JobCategory();
            category.setJobCategoryId(UUID.randomUUID().toString());
            category.setName(name);
            category.setDescription(description);
            category.setCategoryType(categoryType);
            category.setStatus(JobCategoryStatus.ACTIVE);

            if (!dao.insert(category)) {
                throw new IllegalStateException("Insert returned no affected row.");
            }
            response.sendRedirect(managementUrl(request) + "?result=created");
        } catch (RuntimeException e) {
            request.setAttribute("formError",
                    "Không thể thêm danh mục nghề nghiệp. Vui lòng thử lại.");
            prepareForm(request, false, null, name, description,
                    categoryType, errors);
            request.setAttribute("showCreateCategoryModal", true);
            showList(request, response);
        }
    }

    private void updateCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        String name = normalizeText(request.getParameter("name"));
        String submittedCategoryType = normalizeSubmittedCategoryType(
                request.getParameter("categoryType"));
        String categoryType = normalizeExistingCategoryType(submittedCategoryType);
        String description = normalizeOptionalText(request.getParameter("description"));
        Map<String, String> errors = validateName(name);

        if (jobCategoryId == null) {
            response.sendRedirect(managementUrl(request) + "?error=not-found");
            return;
        }

        JobCategoryDAO dao = new JobCategoryDAO();
        try {
            JobCategory existingCategory = dao.getById(jobCategoryId);
            if (!isManageableCategory(existingCategory)) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            if (!errors.containsKey("name")
                    && dao.existsByNameExcludingId(name, jobCategoryId)) {
                errors.put("name", "Tên danh mục nghề nghiệp đã tồn tại.");
            }

            if (!errors.isEmpty()) {
                prepareForm(request, true, jobCategoryId, name, description,
                        categoryType, errors);
                request.setAttribute("showEditCategoryModal", true);
                showList(request, response);
                return;
            }

            JobCategory category = new JobCategory();
            category.setJobCategoryId(jobCategoryId);
            category.setName(name);
            category.setDescription(description);
            category.setCategoryType(categoryType);

            if (!dao.update(category)) {
                response.sendRedirect(managementUrl(request) + "?error=not-found");
                return;
            }
            response.sendRedirect(managementUrl(request) + "?result=updated");
        } catch (RuntimeException e) {
            request.setAttribute("formError",
                    "Không thể cập nhật danh mục nghề nghiệp. Vui lòng thử lại.");
            prepareForm(request, true, jobCategoryId, name, description,
                    categoryType, errors);
            request.setAttribute("showEditCategoryModal", true);
            showList(request, response);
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
            if (!isManageableCategory(category)) {
                response.sendRedirect(listRedirectUrl(request, "error", "not-found"));
                return;
            }

            if (!dao.softDeleteCategory(jobCategoryId)) {
                response.sendRedirect(listRedirectUrl(request, "error", "not-found"));
                return;
            }
            response.sendRedirect(listRedirectUrl(request, "result", "deleted"));
        } catch (RuntimeException e) {
            response.sendRedirect(listRedirectUrl(request, "error", "operation-failed"));
        }
    }

    private void updateCategoryStatus(HttpServletRequest request,
            HttpServletResponse response, JobCategoryStatus targetStatus) throws IOException {
        String jobCategoryId = trimToNull(request.getParameter("jobCategoryId"));
        if (jobCategoryId == null) {
            response.sendRedirect(listRedirectUrl(request, "error", "not-found"));
            return;
        }

        try {
            JobCategoryDAO dao = new JobCategoryDAO();
            JobCategory category = dao.getById(jobCategoryId);
            if (!isManageableCategory(category)) {
                response.sendRedirect(listRedirectUrl(request, "error", "not-found"));
                return;
            }
            if (targetStatus != JobCategoryStatus.ACTIVE
                    && targetStatus != JobCategoryStatus.INACTIVE) {
                response.sendRedirect(listRedirectUrl(request, "error", "invalid-status"));
                return;
            }

            if (category.getStatus() == targetStatus) {
                String result = targetStatus == JobCategoryStatus.ACTIVE
                        ? "already-active" : "already-inactive";
                response.sendRedirect(listRedirectUrl(request, "result", result));
                return;
            }

            JobCategoryStatus expectedCurrentStatus
                    = targetStatus == JobCategoryStatus.ACTIVE
                            ? JobCategoryStatus.INACTIVE : JobCategoryStatus.ACTIVE;
            if (category.getStatus() != expectedCurrentStatus) {
                response.sendRedirect(listRedirectUrl(request, "error", "invalid-status"));
                return;
            }

            if (!dao.updateCategoryStatus(jobCategoryId, targetStatus)) {
                response.sendRedirect(listRedirectUrl(request, "error", "not-found"));
                return;
            }

            String result = targetStatus == JobCategoryStatus.ACTIVE
                    ? "activated" : "deactivated";
            response.sendRedirect(listRedirectUrl(request, "result", result));
        } catch (RuntimeException e) {
            response.sendRedirect(listRedirectUrl(request, "error", "operation-failed"));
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
            if (!isManageableCategory(category)) {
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
        String keywordParameter = request.getParameter("keyword");
        if (keywordParameter == null) {
            keywordParameter = request.getParameter("skillKeyword");
        }
        String statusParameter = request.getParameter("status");
        if (statusParameter == null) {
            statusParameter = request.getParameter("skillStatus");
        }
        String sortParameter = request.getParameter("sort");
        if (sortParameter == null) {
            sortParameter = request.getParameter("skillSort");
        }

        String skillKeyword = normalizeOptionalText(
                keywordParameter);
        String skillStatus = normalizeSkillStatus(
                statusParameter);
        String skillSort = normalizeSkillSort(
                sortParameter);
        int requestedPage = parsePage(request.getParameter("page"));
        boolean hasSkillFilters = skillKeyword != null
                || !"all".equals(skillStatus)
                || !"newest".equals(skillSort);

        SkillDAO skillDAO = new SkillDAO();
        List<Skill> allSkills = skillDAO
                .getListSkillByJobCategoryId(category.getJobCategoryId());
        List<Skill> filteredSkills = skillDAO.getListSkillByJobCategoryId(
                category.getJobCategoryId(), skillKeyword,
                skillStatus, skillSort);
        int totalFilteredSkills = filteredSkills.size();
        int totalSkillPages = totalFilteredSkills == 0
                ? 0 : (int) Math.ceil((double) totalFilteredSkills / PAGE_SIZE);
        int currentSkillPage = normalizeCurrentPage(
                requestedPage, totalSkillPages);
        int skillFromIndex = totalFilteredSkills == 0
                ? 0 : (currentSkillPage - 1) * PAGE_SIZE;
        int skillToIndex = Math.min(
                skillFromIndex + PAGE_SIZE, totalFilteredSkills);
        List<Skill> skills = filteredSkills.subList(
                skillFromIndex, skillToIndex);
        List<JobCategory> manageableCategories = new JobCategoryDAO()
                .getListJobCategory(null, null, "created_desc");
        boolean categoryActive = category.getStatus() == JobCategoryStatus.ACTIVE;
        long activeSkillCount = allSkills.stream()
                .filter(skill -> skill.getStatus() == SkillStatus.ACTIVE)
                .count();
        long inactiveSkillCount = allSkills.stream()
                .filter(skill -> skill.getStatus() == SkillStatus.INACTIVE)
                .count();
        applyDetailFlashMessage(request);
        applyDetailSessionFlash(request);
        applyPendingSkillResolution(request, category);
        request.setAttribute("category", category);
        request.setAttribute("categoryActive", categoryActive);
        request.setAttribute("manageableCategories", manageableCategories);
        request.setAttribute("categoryCreatedAtText", formatDateTime(category.getCreatedAt()));
        request.setAttribute("categoryUpdatedAtText", formatDateTime(category.getUpdatedAt()));
        request.setAttribute("skills", skills);
        request.setAttribute("skillCount", totalFilteredSkills);
        request.setAttribute("totalSkillCount", allSkills.size());
        request.setAttribute("activeSkillCount", activeSkillCount);
        request.setAttribute("inactiveSkillCount", inactiveSkillCount);
        request.setAttribute("skillKeyword",
                skillKeyword == null ? "" : skillKeyword);
        request.setAttribute("skillStatus", skillStatus);
        request.setAttribute("skillSort", skillSort);
        request.setAttribute("hasSkillFilters", hasSkillFilters);
        request.setAttribute("skillCurrentPage", currentSkillPage);
        request.setAttribute("skillTotalPages", totalSkillPages);
        request.setAttribute("totalFilteredSkillCount", totalFilteredSkills);
        request.setAttribute("skillStartItem",
                totalFilteredSkills == 0 ? 0 : skillFromIndex + 1);
        request.setAttribute("skillEndItem", skillToIndex);
        request.setAttribute("skillPaginationItems",
                buildPaginationItems(currentSkillPage, totalSkillPages));
        request.setAttribute("skillCreatedAtTexts", buildSkillDateMap(skills, true));
        request.setAttribute("skillUpdatedAtTexts", buildSkillDateMap(skills, false));
        request.getRequestDispatcher(DETAIL_VIEW).forward(request, response);
    }

    private void prepareSkillForm(HttpServletRequest request, String mode,
            String skillId, String name, String statusValue,
            String categoryIdValue, Map<String, String> errors) {
        request.setAttribute("skillFormMode", mode);
        request.setAttribute("skillIdValue", skillId == null ? "" : skillId);
        request.setAttribute("skillNameValue", name == null ? "" : name);
        request.setAttribute("skillStatusValue",
                statusValue == null ? "" : statusValue);
        request.setAttribute("skillCategoryIdValue",
                categoryIdValue == null ? "" : categoryIdValue);
        request.setAttribute("skillFieldErrors", errors);
    }

    private String queuePendingSkillResolution(HttpServletRequest request,
            Skill skill, JobCategory targetCategory) {
        JobCategory sourceCategory = new JobCategoryDAO()
                .getById(skill.getJobCategoryId());
        boolean sameCategory = targetCategory.getJobCategoryId()
                .equals(skill.getJobCategoryId());
        String resolutionType;
        if (skill.getStatus() == SkillStatus.DELETED) {
            resolutionType = sameCategory ? "restore" : "restoreMove";
        } else {
            resolutionType = "move";
        }

        String token = UUID.randomUUID().toString();
        Map<String, String> pending = new LinkedHashMap<>();
        pending.put("token", token);
        pending.put("type", resolutionType);
        pending.put("skillId", skill.getSkillId());
        pending.put("skillName", skill.getName());
        pending.put("skillStatus", skill.getStatus() == null
                ? "" : skill.getStatus().getValue());
        pending.put("sourceCategoryId", skill.getJobCategoryId());
        pending.put("sourceCategoryName", sourceCategory == null
                ? "Danh mục cũ" : sourceCategory.getName());
        pending.put("targetCategoryId", targetCategory.getJobCategoryId());
        pending.put("targetCategoryName", targetCategory.getName());
        request.getSession().setAttribute(PENDING_SKILL_RESOLUTION, pending);
        return token;
    }

    @SuppressWarnings("unchecked")
    private void applyPendingSkillResolution(HttpServletRequest request,
            JobCategory category) {
        String confirmToken = trimToNull(request.getParameter("confirm"));
        HttpSession session = request.getSession(false);
        if (confirmToken == null || session == null) {
            return;
        }

        Object value = session.getAttribute(PENDING_SKILL_RESOLUTION);
        if (!(value instanceof Map)) {
            return;
        }
        Map<String, String> pending = (Map<String, String>) value;
        if (confirmToken.equals(pending.get("token"))
                && category.getJobCategoryId()
                        .equals(pending.get("targetCategoryId"))) {
            request.setAttribute("pendingSkillResolution", pending);
            request.setAttribute("showSkillResolutionModal", true);
        }
    }

    private void setDetailFlash(HttpServletRequest request,
            String attributeName, String message) {
        request.getSession().setAttribute(attributeName, message);
    }

    private void applyDetailSessionFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }

        Object success = session.getAttribute(DETAIL_SUCCESS_FLASH);
        if (success instanceof String) {
            request.setAttribute("successMessage", success);
            session.removeAttribute(DETAIL_SUCCESS_FLASH);
        }

        Object error = session.getAttribute(DETAIL_ERROR_FLASH);
        if (error instanceof String) {
            request.setAttribute("errorMessage", error);
            session.removeAttribute(DETAIL_ERROR_FLASH);
        }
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

    private boolean belongsToCategory(Skill skill, String jobCategoryId) {
        return skill != null
                && (skill.getStatus() == SkillStatus.ACTIVE
                    || skill.getStatus() == SkillStatus.INACTIVE)
                && jobCategoryId != null
                && jobCategoryId.equals(skill.getJobCategoryId());
    }

    private boolean isManageableCategory(JobCategory category) {
        return category != null
                && (category.getStatus() == JobCategoryStatus.ACTIVE
                    || category.getStatus() == JobCategoryStatus.INACTIVE);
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
        } else if ("skill-deleted".equals(result)) {
            request.setAttribute("successMessage",
                    "Đã xóa kỹ năng khỏi danh sách quản lý.");
        }

        String error = request.getParameter("error");
        if ("skill-not-found".equals(error)) {
            request.setAttribute("errorMessage",
                    "Không tìm thấy kỹ năng trong danh mục nghề nghiệp này.");
        } else if ("skill-invalid-status".equals(error)) {
            request.setAttribute("errorMessage", "Trạng thái kỹ năng không hợp lệ.");
        } else if ("category-inactive-activate-skill".equals(error)
                || "category-inactive-change-skill-status".equals(error)) {
            request.setAttribute("errorMessage",
                    "Hãy kích hoạt lại danh mục nghề nghiệp trước khi thay đổi "
                    + "trạng thái kỹ năng.");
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
            String categoryType,
            Map<String, String> fieldErrors) {
        request.setAttribute("editMode", editMode);
        request.setAttribute("jobCategoryId", jobCategoryId);
        request.setAttribute("nameValue", name == null ? "" : name);
        request.setAttribute("descriptionValue", description == null ? "" : description);
        request.setAttribute("categoryTypeValue",
                categoryType == null ? "" : categoryType);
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

    private boolean isValidCategoryType(String categoryType) {
        return JobCategory.TYPE_TECHNICAL.equals(categoryType)
                || JobCategory.TYPE_LANGUAGE.equals(categoryType);
    }

    private String normalizeSubmittedCategoryType(String value) {
        return normalizeText(value).toUpperCase(Locale.ROOT);
    }

    private String normalizeExistingCategoryType(String value) {
        String normalized = normalizeSubmittedCategoryType(value);
        return isValidCategoryType(normalized)
                ? normalized : JobCategory.TYPE_TECHNICAL;
    }

    private String parseCategoryTypeFilter(String value) {
        String normalized = normalizeSubmittedCategoryType(value);
        return isValidCategoryType(normalized) ? normalized : null;
    }

    private String resolveListCategoryTypeFilter(HttpServletRequest request) {
        String action = trimToNull(request.getParameter("action"));
        if ("POST".equalsIgnoreCase(request.getMethod())
                && ("create".equals(action) || "update".equals(action))) {
            return parseCategoryTypeFilter(request.getParameter("filterCategoryType"));
        }
        return parseCategoryTypeFilter(request.getParameter("categoryType"));
    }

    private void applyFlashMessage(HttpServletRequest request) {
        String result = request.getParameter("result");
        if ("created".equals(result)) {
            request.setAttribute("successMessage", "Đã thêm danh mục nghề nghiệp thành công.");
        } else if ("updated".equals(result)) {
            request.setAttribute("successMessage", "Đã cập nhật danh mục nghề nghiệp thành công.");
        } else if ("deleted".equals(result)) {
            request.setAttribute("successMessage",
                    "Đã xóa danh mục nghề nghiệp khỏi danh sách quản lý.");
        } else if ("deactivated".equals(result)) {
            request.setAttribute("successMessage",
                    "Đã chuyển danh mục nghề nghiệp sang trạng thái ngừng hoạt động.");
        } else if ("already-inactive".equals(result)) {
            request.setAttribute("infoMessage", "Danh mục nghề nghiệp này đã ngừng hoạt động.");
        } else if ("activated".equals(result)) {
            request.setAttribute("successMessage",
                    "Đã kích hoạt lại danh mục nghề nghiệp. "
                    + "Trạng thái riêng của các kỹ năng đã được áp dụng trở lại.");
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

    private String normalizeSkillStatus(String value) {
        String normalized = normalizeText(value).toLowerCase(Locale.ROOT);
        if (SkillStatus.ACTIVE.getValue().equals(normalized)) {
            return SkillStatus.ACTIVE.getValue();
        }
        if (SkillStatus.INACTIVE.getValue().equals(normalized)) {
            return SkillStatus.INACTIVE.getValue();
        }
        return "all";
    }

    private String normalizeSkillSort(String value) {
        String normalized = normalizeText(value);
        if ("oldest".equals(normalized)
                || "updated_desc".equals(normalized)
                || "updated_asc".equals(normalized)) {
            return normalized;
        }
        return "newest";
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
        if (totalPages == 0 || requestedPage > totalPages) {
            return 1;
        }
        return Math.max(requestedPage, 1);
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

    private String listRedirectUrl(HttpServletRequest request,
            String flashType, String flashValue) {
        StringBuilder url = new StringBuilder(managementUrl(request));
        appendQueryParameter(url, flashType, flashValue);

        String keyword = normalizeOptionalText(request.getParameter("keyword"));
        if (keyword != null) {
            appendQueryParameter(url, "keyword", keyword);
        }

        JobCategoryStatus statusFilter = parseStatusFilter(request.getParameter("status"));
        if (statusFilter != null) {
            appendQueryParameter(url, "status", statusFilter.getValue());
        }

        String categoryTypeFilter = resolveListCategoryTypeFilter(request);
        if (categoryTypeFilter != null) {
            appendQueryParameter(url, "categoryType", categoryTypeFilter);
        }

        appendQueryParameter(url, "sort",
                normalizeSort(request.getParameter("sort")));
        appendQueryParameter(url, "page",
                String.valueOf(parsePage(request.getParameter("page"))));
        return url.toString();
    }

    private void appendQueryParameter(StringBuilder url, String name, String value) {
        url.append(url.indexOf("?") >= 0 ? '&' : '?')
                .append(URLEncoder.encode(name, StandardCharsets.UTF_8))
                .append('=')
                .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }
}
