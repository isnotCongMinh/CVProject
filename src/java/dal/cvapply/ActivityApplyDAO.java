package dal.cvapply;


import dal.DAO;
import java.sql.*;
import java.util.List;
import model.cvapply.ActivityApply;



public class ActivityApplyDAO extends DAO {
    public void createListActivityApply(List<ActivityApply> activitys) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_activities_apply]
                               ([activity_id]
                               ,[cv_id]
                               ,[date_start]
                               ,[date_end]
                               ,[organization_name]
                               ,[position]
                               ,[description])
                         VALUES
                               ( ?, ?, ?, ? ,?,?,?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            for (ActivityApply cs : activitys) {
                index = 1;
                ps.setString(index++, cs.getActivityId());
                ps.setString(index++, cs.getCvId());
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateStart()));
                ps.setTimestamp(index++,Timestamp.valueOf(cs.getDateEnd()));
                ps.setString(index++, cs.getOrganizationName());
                ps.setString(index++, cs.getPosition());
                ps.setString(index++, cs.getDescription());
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
