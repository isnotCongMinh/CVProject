package dal.skill;

import dal.DAO;
import enums.JobCategoryStatus;
import enums.SkillStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.CvSkill;
import model.Skill;
import model.cvapply.CvApplySkill;

public class SkillDAO extends DAO {

    /** Verified against Vietnamese case/accent-insensitive search on SQL Server 15. */
    private static final String SEARCH_COLLATION
            = "Latin1_General_100_CI_AI";

    public SkillDAO() {
        super();
    }

    public SkillDAO(Connection connection) {
        super(connection);
    }

    public List<Skill> getListSkillByJobCategoryId(String jobCategoryId) {
        return getListSkillByJobCategoryId(
                jobCategoryId, null, "all", "newest");
    }

    public List<Skill> getListSkillByJobCategoryId(String jobCategoryId,
            String keyword, String statusFilter, String sortOption) {
        List<Skill> skillList = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
                SELECT skill_id,
                       job_category_id,
                       name,
                       status,
                       icon_url,
                       created_at,
                       updated_at
                FROM tb_skills
                WHERE job_category_id = ?
                """);
        List<String> parameters = new ArrayList<>();
        parameters.add(jobCategoryId);

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND name COLLATE ")
                    .append(SEARCH_COLLATION)
                    .append(" LIKE ? COLLATE ")
                    .append(SEARCH_COLLATION);
            parameters.add("%" + keyword.trim() + "%");
        }

        if (SkillStatus.ACTIVE.getValue().equals(statusFilter)
                || SkillStatus.INACTIVE.getValue().equals(statusFilter)) {
            sql.append(" AND LOWER(LTRIM(RTRIM(status))) = LOWER(?)");
            parameters.add(statusFilter);
        } else {
            sql.append("""
                     AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                    """);
            parameters.add(SkillStatus.ACTIVE.getValue());
            parameters.add(SkillStatus.INACTIVE.getValue());
        }

        sql.append(resolveCategorySkillOrderBy(sortOption));

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                ps.setString(i + 1, parameters.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    skillList.add(mapSkill(rs));
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải danh sách kỹ năng.", e);
        }

        return skillList;
    }

    private String resolveCategorySkillOrderBy(String sortOption) {
        if ("oldest".equals(sortOption)) {
            return " ORDER BY created_at ASC, skill_id ASC";
        }
        if ("updated_desc".equals(sortOption)) {
            return " ORDER BY updated_at DESC, skill_id ASC";
        }
        if ("updated_asc".equals(sortOption)) {
            return " ORDER BY updated_at ASC, skill_id ASC";
        }
        return " ORDER BY created_at DESC, skill_id ASC";
    }

    public Skill getSkillById(String skillId) {
        String sql = """
                SELECT skill_id,
                       job_category_id,
                       name,
                       status,
                       icon_url,
                       created_at,
                       updated_at
                FROM tb_skills
                WHERE skill_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, skillId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSkill(rs) : null;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải thông tin kỹ năng.", e);
        }
    }

    public Skill findSkillByNormalizedNameIncludingDeleted(String name) {
        String sql = """
                SELECT TOP 1
                       skill_id,
                       job_category_id,
                       name,
                       status,
                       icon_url,
                       created_at,
                       updated_at
                FROM tb_skills
                WHERE LOWER(LTRIM(RTRIM(name)))
                      = LOWER(LTRIM(RTRIM(?)))
                ORDER BY skill_id
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSkill(rs) : null;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tìm kỹ năng theo tên.", e);
        }
    }

    public boolean existsByName(String name) {
        return existsByNameExceptId(name, null);
    }

    public boolean existsByNameExceptId(String name, String excludedSkillId) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM tb_skills
                WHERE LOWER(LTRIM(RTRIM(name)))
                      = LOWER(LTRIM(RTRIM(?)))
                """);
        if (excludedSkillId != null && !excludedSkillId.isBlank()) {
            sql.append(" AND skill_id <> ?");
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            ps.setString(1, name);
            if (excludedSkillId != null && !excludedSkillId.isBlank()) {
                ps.setString(2, excludedSkillId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể kiểm tra tên kỹ năng.", e);
        }
    }

    public boolean createSkill(Skill skill) {
        String sql = """
                INSERT INTO tb_skills
                    (skill_id, job_category_id, name, status, created_at, updated_at)
                VALUES (?, ?, ?, ?, GETDATE(), GETDATE())
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, skill.getSkillId());
            ps.setString(2, skill.getJobCategoryId());
            ps.setString(3, skill.getName());
            ps.setString(4, SkillStatus.ACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể thêm kỹ năng.", e);
        }
    }

    public boolean updateSkill(Skill skill) {
        return updateSkillNameAndCategory(
                skill.getSkillId(), skill.getName(), skill.getJobCategoryId());
    }

    public boolean updateSkillNameAndCategory(String skillId, String name,
            String targetCategoryId) {
        String sql = """
                UPDATE tb_skills
                SET name = ?,
                    job_category_id = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, targetCategoryId);
            ps.setString(3, skillId);
            ps.setString(4, SkillStatus.ACTIVE.getValue());
            ps.setString(5, SkillStatus.INACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể cập nhật kỹ năng.", e);
        }
    }

    public boolean moveSkillToCategory(String skillId, String targetCategoryId) {
        String sql = """
                UPDATE tb_skills
                SET job_category_id = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, targetCategoryId);
            ps.setString(2, skillId);
            ps.setString(3, SkillStatus.ACTIVE.getValue());
            ps.setString(4, SkillStatus.INACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể chuyển danh mục kỹ năng.", e);
        }
    }

    public boolean restoreSkill(String skillId) {
        String sql = """
                UPDATE tb_skills
                SET status = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) = LOWER(?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, SkillStatus.ACTIVE.getValue());
            ps.setString(2, skillId);
            ps.setString(3, SkillStatus.DELETED.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể khôi phục kỹ năng.", e);
        }
    }

    public boolean restoreAndMoveSkill(String skillId, String targetCategoryId) {
        String sql = """
                UPDATE tb_skills
                SET job_category_id = ?,
                    status = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) = LOWER(?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, targetCategoryId);
            ps.setString(2, SkillStatus.ACTIVE.getValue());
            ps.setString(3, skillId);
            ps.setString(4, SkillStatus.DELETED.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể khôi phục và chuyển kỹ năng.", e);
        }
    }

    public boolean updateSkillStatus(String skillId, String jobCategoryId,
            SkillStatus skillStatus) {
        if (skillStatus != SkillStatus.ACTIVE
                && skillStatus != SkillStatus.INACTIVE) {
            throw new IllegalArgumentException("Trạng thái đích không hợp lệ.");
        }

        SkillStatus currentStatus = skillStatus == SkillStatus.ACTIVE
                ? SkillStatus.INACTIVE : SkillStatus.ACTIVE;
        String sql = """
                UPDATE tb_skills
                SET status = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND job_category_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) = LOWER(?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, skillStatus.getValue());
            ps.setString(2, skillId);
            ps.setString(3, jobCategoryId);
            ps.setString(4, currentStatus.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể cập nhật trạng thái kỹ năng.", e);
        }
    }

    public boolean softDeleteSkill(String skillId, String jobCategoryId) {
        String sql = """
                UPDATE tb_skills
                SET status = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND job_category_id = ?
                  AND LOWER(LTRIM(RTRIM(status))) IN (LOWER(?), LOWER(?))
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, SkillStatus.DELETED.getValue());
            ps.setString(2, skillId);
            ps.setString(3, jobCategoryId);
            ps.setString(4, SkillStatus.ACTIVE.getValue());
            ps.setString(5, SkillStatus.INACTIVE.getValue());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể xóa kỹ năng.", e);
        }
    }

    private Skill mapSkill(ResultSet rs) throws SQLException {
        Skill skill = new Skill();
        skill.setSkillId(rs.getString("skill_id"));
        skill.setJobCategoryId(rs.getString("job_category_id"));
        skill.setName(rs.getString("name"));
        skill.setIconUrl(rs.getString("icon_url"));

        skill.setStatus(parseSkillStatus(rs.getString("status")));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            skill.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            skill.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return skill;
    }

    private void mapCategoryMetadata(Skill skill, ResultSet rs)
            throws SQLException {
        skill.setCategoryName(rs.getString("category_name"));
        skill.setCategoryType(normalizeCategoryType(
                rs.getString("category_type")));
    }

    private String normalizeCategoryType(String value) {
        if (value == null || value.isBlank()) {
            return "TECHNICAL";
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return "LANGUAGE".equals(normalized) ? "LANGUAGE" : "TECHNICAL";
    }

    private SkillStatus parseSkillStatus(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            return null;
        }

        try {
            return SkillStatus.valueOf(rawStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public List<Skill> getListSkillByJobId(String jobId) {
        try {
            List<Skill> skillList = new ArrayList<>();
            String sql = """
                         SELECT * 
                         FROM tb_skills
                         WHERE skill_id IN (
                            select [skill_id] 
                            from [tb_job_skill] 
                            where [job_id] = ?
                         )
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, jobId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Skill skill = new Skill();

                skill.setSkillId(rs.getString("skill_id"));
                skill.setJobCategoryId(rs.getString("job_category_id"));
                skill.setName(rs.getString("name"));
                skill.setStatus(parseSkillStatus(rs.getString("status")));
                skill.setIconUrl(rs.getString("icon_url"));
                skill.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                skill.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

                skillList.add(skill);
            }

            rs.close();
            ps.close();

            return skillList;
        } catch (Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }

    public List<Skill> getListSkill() {
        try {
            List<Skill> skillList = new ArrayList<>();
            String sql = """
                         SELECT s.skill_id,
                                s.job_category_id,
                                s.name,
                                s.status,
                                s.icon_url,
                                s.created_at,
                                s.updated_at
                         FROM tb_skills s
                         INNER JOIN tb_job_categories jc
                             ON jc.job_category_id = s.job_category_id
                         WHERE LOWER(LTRIM(RTRIM(s.status))) = LOWER(?)
                           AND LOWER(LTRIM(RTRIM(jc.status))) = LOWER(?)
                         ORDER BY s.name
                         """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(1, SkillStatus.ACTIVE.getValue());
            ps.setString(2, JobCategoryStatus.ACTIVE.getValue());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Skill skill = new Skill();

                skill.setSkillId(rs.getString("skill_id"));
                skill.setJobCategoryId(rs.getString("job_category_id"));
                skill.setName(rs.getString("name"));
                skill.setStatus(parseSkillStatus(rs.getString("status")));
                skill.setIconUrl(rs.getString("icon_url"));
                skill.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                skill.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

                skillList.add(skill);
            }

            rs.close();
            ps.close();

            return skillList;
        } catch (Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }

    public List<Skill> getListSkillByCvId(String cvId) {
        List<Skill> skillList = new ArrayList<>();
        String sql = """
                SELECT s.skill_id,
                       s.job_category_id,
                       jc.name AS category_name,
                       COALESCE(NULLIF(LTRIM(RTRIM(jc.category_type)), ''), 'TECHNICAL') AS category_type,
                       s.name,
                       s.status,
                       s.icon_url,
                       s.created_at,
                       s.updated_at
                FROM dbo.tb_cv_skill cs
                INNER JOIN dbo.tb_skills s
                    ON s.skill_id = cs.skill_id
                LEFT JOIN dbo.tb_job_categories jc
                    ON jc.job_category_id = s.job_category_id
                WHERE cs.cv_id = ?
                ORDER BY s.name ASC, s.skill_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = mapSkill(rs);
                    mapCategoryMetadata(skill, rs);
                    skillList.add(skill);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kỹ năng trong CV.", e);
        }
        return skillList;
    }

    public List<Skill> getSkillsByCvApplyId(String cvApplyId) {
        List<Skill> skills = new ArrayList<>();
        String sql = """
                SELECT cas.skill_id AS skill_id,
                       s.job_category_id,
                       jc.name AS category_name,
                       COALESCE(
                           NULLIF(LTRIM(RTRIM(cas.category_type_snapshot)), ''),
                           NULLIF(LTRIM(RTRIM(jc.category_type)), ''),
                           'TECHNICAL'
                       ) AS category_type,
                       COALESCE(
                           NULLIF(LTRIM(RTRIM(cas.skill_name_snapshot)), ''),
                           s.name
                       ) AS name,
                       s.status,
                       s.icon_url,
                       s.created_at,
                       s.updated_at
                FROM dbo.tb_cv_apply_skill cas
                LEFT JOIN dbo.tb_skills s
                    ON s.skill_id = cas.skill_id
                LEFT JOIN dbo.tb_job_categories jc
                    ON jc.job_category_id = s.job_category_id
                WHERE cas.cv_apply_id = ?
                ORDER BY name ASC, cas.skill_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = mapSkill(rs);
                    mapCategoryMetadata(skill, rs);
                    skills.add(skill);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kỹ năng trong CV ứng tuyển.", e);
        }
        return skills;
    }

    public List<Skill> getJobSkills(String jobId) {
        List<Skill> skills = new ArrayList<>();
        String sql = """
                SELECT s.skill_id,
                       s.job_category_id,
                       jc.name AS category_name,
                       COALESCE(NULLIF(LTRIM(RTRIM(jc.category_type)), ''), 'TECHNICAL') AS category_type,
                       s.name,
                       s.status,
                       s.icon_url,
                       s.created_at,
                       s.updated_at
                FROM dbo.tb_job_skill js
                INNER JOIN dbo.tb_skills s
                    ON s.skill_id = js.skill_id
                LEFT JOIN dbo.tb_job_categories jc
                    ON jc.job_category_id = s.job_category_id
                WHERE js.job_id = ?
                ORDER BY s.name ASC, s.skill_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = mapSkill(rs);
                    mapCategoryMetadata(skill, rs);
                    skills.add(skill);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kỹ năng yêu cầu của tin tuyển dụng.", e);
        }
        return skills;
    }

    public List<Skill> getSkillsByIds(String[] skillIds) {
        List<Skill> skills = new ArrayList<>();
        if (skillIds == null || skillIds.length == 0) {
            return skills;
        }
        String placeholders = String.join(", ",
                java.util.Collections.nCopies(skillIds.length, "?"));
        String sql = """
                SELECT s.skill_id,
                       s.job_category_id,
                       jc.name AS category_name,
                       COALESCE(NULLIF(LTRIM(RTRIM(jc.category_type)), ''), 'TECHNICAL') AS category_type,
                       s.name,
                       s.status,
                       s.icon_url,
                       s.created_at,
                       s.updated_at
                FROM dbo.tb_skills s
                LEFT JOIN dbo.tb_job_categories jc
                    ON jc.job_category_id = s.job_category_id
                WHERE s.skill_id IN (%s)
                ORDER BY s.name ASC, s.skill_id ASC
                """.formatted(placeholders);
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < skillIds.length; i++) {
                ps.setString(i + 1, skillIds[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = mapSkill(rs);
                    mapCategoryMetadata(skill, rs);
                    skills.add(skill);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải kỹ năng đã chọn của tin tuyển dụng.", e);
        }
        return skills;
    }

    public void deleteCvSkillByCvId(String id) {
        try {
            String sql = """
                    delete from tb_cv_skill where cv_id = ?
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, id);
            ps.execute();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }

    public List<Skill> getAllSkills() {

    List<Skill> list = new ArrayList<>();

    String sql = """
        SELECT s.skill_id,
               s.job_category_id,
               jc.name AS category_name,
               COALESCE(NULLIF(LTRIM(RTRIM(jc.category_type)), ''), 'TECHNICAL') AS category_type,
               s.name
        FROM tb_skills s
        INNER JOIN tb_job_categories jc
            ON jc.job_category_id = s.job_category_id
        WHERE LOWER(LTRIM(RTRIM(s.status))) = LOWER(?)
          AND LOWER(LTRIM(RTRIM(jc.status))) = LOWER(?)
        ORDER BY s.name
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);
        st.setString(1, SkillStatus.ACTIVE.getValue());
        st.setString(2, JobCategoryStatus.ACTIVE.getValue());

        ResultSet rs =
                st.executeQuery();

        while (rs.next()) {

            Skill skill =
                    new Skill();

            skill.setSkillId(
                    rs.getString("skill_id")
            );

            skill.setName(
                    rs.getString("name")
            );
            skill.setJobCategoryId(rs.getString("job_category_id"));
            skill.setCategoryName(rs.getString("category_name"));
            skill.setCategoryType(rs.getString("category_type"));

            list.add(skill);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}

    public List<Skill> getSkillsForJobEdit(String jobId) {
        List<Skill> list = new ArrayList<>();
        String sql = """
                SELECT s.skill_id,
                       s.job_category_id,
                       jc.name AS category_name,
                       COALESCE(NULLIF(LTRIM(RTRIM(jc.category_type)), ''), 'TECHNICAL') AS category_type,
                       s.name
                FROM tb_skills s
                INNER JOIN tb_job_categories jc
                    ON jc.job_category_id = s.job_category_id
                WHERE (
                        LOWER(LTRIM(RTRIM(s.status))) = LOWER(?)
                    AND LOWER(LTRIM(RTRIM(jc.status))) = LOWER(?)
                )
                   OR EXISTS (
                        SELECT 1
                        FROM tb_job_skill js
                        WHERE js.job_id = ?
                          AND js.skill_id = s.skill_id
                   )
                ORDER BY s.name
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, SkillStatus.ACTIVE.getValue());
            ps.setString(2, JobCategoryStatus.ACTIVE.getValue());
            ps.setString(3, jobId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill();
                    skill.setSkillId(rs.getString("skill_id"));
                    skill.setJobCategoryId(rs.getString("job_category_id"));
                    skill.setCategoryName(rs.getString("category_name"));
                    skill.setCategoryType(rs.getString("category_type"));
                    skill.setName(rs.getString("name"));
                    list.add(skill);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải danh sách kỹ năng để cập nhật tin tuyển dụng.", e);
        }
        return list;
    }


    public static void main(String[] args) {
        for (Skill s : new SkillDAO().getListSkill()) {
            System.out.println(s.getName());
        }
    }

    public void createListSkill(List<CvSkill> cvSkills) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_cv_skill]
                               ([cv_skill_id]
                               ,[skill_id]
                               ,[cv_id])
                         VALUES
                               ( ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (CvSkill cs : cvSkills) {
                index = 1;
                ps.setString(index++, cs.getCvSkillId());
                ps.setString(index++, cs.getSkillId());
                ps.setString(index++, cs.getCvId());
                ps.addBatch();
            }
            ps.executeBatch();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }
    
    public void createListSkillApply(List<CvApplySkill> cvSkills) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_cv_apply_skill]
                                    ([cv_apply_skill_id]
                                    ,[skill_id]
                                    ,[cv_apply_id]
                                    ,[skill_name_snapshot]
                                    ,[category_type_snapshot])
                              VALUES
                               ( ?, ?, ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (CvApplySkill cs : cvSkills) {
                index = 1;
                ps.setString(index++, cs.getCvApplySkillId());
                ps.setString(index++, cs.getSkillId());
                ps.setString(index++, cs.getCvApplyId());
                ps.setString(index++, cs.getSkillNameSnapshot());
                ps.setString(index++, cs.getCategoryTypeSnapshot());
                ps.addBatch();
            }
            ps.executeBatch();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }
}
