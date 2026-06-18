package dal.skill;

import dal.DAO;
import enums.SkillStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.CvSkill;
import model.Skill;
import model.cvapply.CvApplySkill;

public class SkillDAO extends DAO {

    public List<Skill> getListSkillByJobCategoryId(String jobCategoryId) {
        List<Skill> skillList = new ArrayList<>();
        String sql = """
                SELECT skill_id,
                       job_category_id,
                       name,
                       status,
                       icon_url,
                       created_at,
                       updated_at
                FROM tb_skills
                WHERE job_category_id = ?
                ORDER BY created_at DESC, skill_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobCategoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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
                    skillList.add(skill);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải danh sách kỹ năng.", e);
        }

        return skillList;
    }

    public boolean hasActiveSkillsByCategoryId(String jobCategoryId) {
        String sql = """
                SELECT COUNT(*)
                FROM tb_skills
                WHERE job_category_id = ?
                  AND LOWER(status) = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobCategoryId);
            ps.setString(2, SkillStatus.ACTIVE.getValue());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể kiểm tra kỹ năng đang hoạt động.", e);
        }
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

    public boolean existsByName(String name) {
        return existsByNameExceptId(name, null);
    }

    public boolean existsByNameExceptId(String name, String excludedSkillId) {
        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM tb_skills
                WHERE LOWER(LTRIM(RTRIM(name))) = LOWER(?)
                """);
        if (excludedSkillId != null && !excludedSkillId.isBlank()) {
            sql.append(" AND skill_id <> ?");
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            ps.setString(1, name.trim());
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
        String sql = """
                UPDATE tb_skills
                SET name = ?,
                    status = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND job_category_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, skill.getName());
            ps.setString(2, skill.getStatus().getValue());
            ps.setString(3, skill.getSkillId());
            ps.setString(4, skill.getJobCategoryId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể cập nhật kỹ năng.", e);
        }
    }

    public boolean updateSkillStatus(String skillId, String jobCategoryId,
            SkillStatus skillStatus) {
        String sql = """
                UPDATE tb_skills
                SET status = ?,
                    updated_at = GETDATE()
                WHERE skill_id = ?
                  AND job_category_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, skillStatus.getValue());
            ps.setString(2, skillId);
            ps.setString(3, jobCategoryId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể cập nhật trạng thái kỹ năng.", e);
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
                         SELECT * 
                         FROM tb_skills
                         WHERE LOWER(status) = ?
                         """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(1, SkillStatus.ACTIVE.getValue());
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
        try {
            List<Skill> skillList = new ArrayList<>();
            String sql = """
                         SELECT * 
                         FROM tb_skills
                         WHERE skill_id IN (
                            select [skill_id] 
                            from [tb_cv_skill] 
                            where [cv_id] = ?
                         )
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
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
        SELECT skill_id,
               name
        FROM tb_skills
        WHERE LOWER(status) = ?
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);
        st.setString(1, SkillStatus.ACTIVE.getValue());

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

            list.add(skill);
        }

    } catch (Exception e) {
        e.printStackTrace();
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
                                    ,[cv_apply_id])
                              VALUES
                               ( ?, ?, ? )
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (CvApplySkill cs : cvSkills) {
                index = 1;
                ps.setString(index++, cs.getCvApplySkillId());
                ps.setString(index++, cs.getSkillId());
                ps.setString(index++, cs.getCvApplyId());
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
