package dal.cvapply;


import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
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

    public List<ActivityApply> getByCvApplyId(String cvApplyId) {
        List<ActivityApply> activities = new ArrayList<>();
        String sql = """
                SELECT activity_id,
                       cv_id,
                       date_start,
                       date_end,
                       organization_name,
                       position,
                       description
                FROM tb_activities_apply
                WHERE cv_id = ?
                ORDER BY date_start DESC, activity_id ASC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cvApplyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ActivityApply activity = new ActivityApply();
                    activity.setActivityId(rs.getString("activity_id"));
                    activity.setCvId(rs.getString("cv_id"));
                    Timestamp dateStart = rs.getTimestamp("date_start");
                    Timestamp dateEnd = rs.getTimestamp("date_end");
                    if (dateStart != null) {
                        activity.setDateStart(dateStart.toLocalDateTime());
                    }
                    if (dateEnd != null) {
                        activity.setDateEnd(dateEnd.toLocalDateTime());
                    }
                    activity.setOrganizationName(rs.getString("organization_name"));
                    activity.setPosition(rs.getString("position"));
                    activity.setDescription(rs.getString("description"));
                    activities.add(activity);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể tải hoạt động trong CV ứng tuyển.", e);
        }
        return activities;
    }
}
