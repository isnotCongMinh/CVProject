package dal.skill;

import enums.SkillStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import model.Skill;

public class SkillDAOFilterTest {

    private static final String CATEGORY_ID = "CAT001";

    public static void main(String[] args) {
        SkillDAO dao = new SkillDAO();

        List<Skill> active = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, null, "active", "newest");
        assertTrue("active filter",
                active.stream().allMatch(
                        skill -> skill.getStatus() == SkillStatus.ACTIVE));
        assertTrue("active excludes ASP.NET Core",
                active.stream().noneMatch(skill
                        -> "ASP.NET Core".equalsIgnoreCase(skill.getName())));

        List<Skill> inactive = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, null, "inactive", "newest");
        assertTrue("inactive filter",
                inactive.stream().allMatch(
                        skill -> skill.getStatus() == SkillStatus.INACTIVE));
        assertTrue("inactive includes ASP.NET Core",
                inactive.stream().anyMatch(skill
                        -> "ASP.NET Core".equalsIgnoreCase(skill.getName())));

        List<Skill> sqlSkills = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, "SQL", "all", "newest");
        assertTrue("SQL search not empty", !sqlSkills.isEmpty());
        assertTrue("SQL search names",
                sqlSkills.stream().allMatch(skill -> skill.getName()
                        .toLowerCase(Locale.ROOT).contains("sql")));
        assertTrue("SQL search category",
                sqlSkills.stream().allMatch(skill -> CATEGORY_ID.equals(
                        skill.getJobCategoryId())));

        List<Skill> updatedAsc = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, null, "all", "updated_asc");
        assertSorted("updated ascending", updatedAsc, true);

        List<Skill> updatedDesc = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, null, "all", "updated_desc");
        assertSorted("updated descending", updatedDesc, false);

        List<Skill> defaults = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, null, "all", "newest");
        assertCreatedDescending(defaults);

        List<Skill> legacySort = dao.getListSkillByJobCategoryId(
                CATEGORY_ID, null, "all", "name_asc");
        assertCreatedDescending(legacySort);

        System.out.println("SkillDAOFilterTest passed"
                + " | active=" + active.size()
                + " inactive=" + inactive.size()
                + " SQL=" + sqlSkills.size());
    }

    private static void assertSorted(String name, List<Skill> skills,
            boolean ascending) {
        for (int i = 1; i < skills.size(); i++) {
            LocalDateTime previous = skills.get(i - 1).getUpdatedAt();
            LocalDateTime current = skills.get(i).getUpdatedAt();
            if (previous == null || current == null) {
                continue;
            }
            int comparison = previous.compareTo(current);
            if ((ascending && comparison > 0)
                    || (!ascending && comparison < 0)) {
                throw new AssertionError(name + " failed at index " + i);
            }
        }
    }

    private static void assertCreatedDescending(List<Skill> skills) {
        for (int i = 1; i < skills.size(); i++) {
            LocalDateTime previous = skills.get(i - 1).getCreatedAt();
            LocalDateTime current = skills.get(i).getCreatedAt();
            if (previous != null && current != null
                    && previous.isBefore(current)) {
                throw new AssertionError(
                        "created descending failed at index " + i);
            }
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError(name + " failed");
        }
    }
}
