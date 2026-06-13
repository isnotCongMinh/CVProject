package dal.skill;

import dal.DAO;
import enums.SkillStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.CvSkill;
import model.Skill;

public class SkillDAO extends DAO {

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
                skill.setStatus(SkillStatus.valueOf(rs.getString("status")));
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
                          
                         """;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Skill skill = new Skill();

                skill.setSkillId(rs.getString("skill_id"));
                skill.setJobCategoryId(rs.getString("job_category_id"));
                skill.setName(rs.getString("name"));
                skill.setStatus(SkillStatus.valueOf(rs.getString("status")));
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
                skill.setStatus(SkillStatus.valueOf(rs.getString("status")));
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
        WHERE status = 'ACTIVE'
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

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

}
