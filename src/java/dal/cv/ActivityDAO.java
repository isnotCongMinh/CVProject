package dal.cv;

import dal.DAO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.Activity;



public class ActivityDAO extends DAO {
    public List<Activity> getListActivityByCvId(String cvId) {
        try {
            List<Activity> activityList = new ArrayList<>();
            String sql = """
                         select * from [tb_activities]
                         where cv_id = ?
                         """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cvId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                Activity ac = new Activity();

                ac.setActivityId(rs.getString("activity_id"));
                ac.setCvId(rs.getString("cv_id"));
                // xử lý LocalDateTime
                Timestamp startTime = rs.getTimestamp("date_start");
                Timestamp endTime = rs.getTimestamp("date_end");
                ac.setDateStart(startTime != null? startTime.toLocalDateTime(): null);
                ac.setDateEnd(endTime != null? endTime.toLocalDateTime(): null);
                ac.setOrganizationName(rs.getString("organization_name"));
                ac.setPosition(rs.getString("position"));
                ac.setDescription(rs.getString("description"));
                activityList.add(ac);
            }

            rs.close();
            ps.close();
            
            return activityList;
        } catch(Exception e) {
            this.status = e.getMessage();
            throw new IllegalArgumentException("Hệ thống lỗi. Vui lòng thử lại sau!");
        }
    }
    
    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_activities where cv_id = ?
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

    public void createListActivity(List<Activity> activitys) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_activities]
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
            for (Activity cs : activitys) {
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
