package dal;

import dal.DBContext;
import java.sql.PreparedStatement;
import java.sql.ResultSet;import java.util.ArrayList;
import java.util.List;
;

public class JobSkillDAO extends DBContext {

  public boolean insertJobSkill(
        String jobSkillId,
        String skillId,
        String jobId) {

    String sql = """
        INSERT INTO tb_job_skill(
            job_skill_id,
            skill_id,
            job_id
        )
        VALUES (?, ?, ?)
        """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

        st.setString(1, jobSkillId);
        st.setString(2, skillId);
        st.setString(3, jobId);

        return st.executeUpdate() > 0;

    } catch (Exception e) {

        e.printStackTrace();
    }

    return false;
}
public List<String> getSkillIdsByJobId(String jobId) {

    List<String> skillIds = new ArrayList<>();

    String sql = """
                 SELECT skill_id
                 FROM tb_job_skill
                 WHERE job_id = ?
                 """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

        st.setString(1, jobId);

        ResultSet rs = st.executeQuery();

        while (rs.next()) {

            skillIds.add(
                    rs.getString("skill_id")
            );
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return skillIds;
}  
public boolean deleteData(String jobId) {

    String sql = """
                 DELETE FROM tb_job_skill
                 WHERE job_id = ?
                 """;

    try {

        PreparedStatement st =
                connection.prepareStatement(sql);

        st.setString(1, jobId);

        return st.executeUpdate() > 0;

    } catch (Exception e) {

        e.printStackTrace();
    }

    return false;
}
}