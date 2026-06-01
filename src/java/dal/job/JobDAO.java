package dal.job;

import dal.DAO;
import enums.JobStatus;
import java.util.ArrayList;
import java.util.List;
import model.Job;
import java.sql.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
public class JobDAO extends DAO{
    public int getTotalJobCount() {
    int total = 0;
    try {
        String sql = """
                SELECT COUNT(*) AS total
                FROM tb_jobs
                """;

        PreparedStatement ps = this.connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            total = rs.getInt("total");
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        this.status = e.getMessage();
        e.printStackTrace();
        throw new IllegalArgumentException(
                "Hệ thống lỗi vui lòng thực hiện sau."
        );
    }
    return total;
}
    public List<Job> getListJobWithPage(int pageNo, int pageSize) {
    List<Job> jobs = new ArrayList<>();
    try {

        String sql = """
                SELECT *
                FROM tb_jobs
                ORDER BY created_at DESC
                OFFSET ? ROWS
                FETCH NEXT ? ROWS ONLY
                """;
        PreparedStatement ps = this.connection.prepareStatement(sql);
        int offset = (pageNo - 1) * pageSize;

        ps.setInt(1, offset);
        ps.setInt(2, pageSize);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Job job = new Job();

            job.setJobId(rs.getString("job_id"));
            job.setTitle(rs.getString("title"));
            job.setSalary(rs.getString("salary"));
            job.setLocation(rs.getString("location"));
            job.setExperience(rs.getString("experience"));
            job.setLevel(rs.getString("level"));
            job.setQuantity(rs.getInt("quantity"));
            Timestamp expiredAt = rs.getTimestamp("expired_at");
            if (expiredAt != null) {
                job.setExpiredAt(expiredAt.toLocalDateTime());
            }
            job.setDescription(rs.getString("description"));
            job.setRequirements(rs.getString("requirements"));
            job.setBenefits( rs.getString("benefits") );
            String status = rs.getString("status");
            if (status != null) { 
                job.setStatus(JobStatus.valueOf( status.toUpperCase()));
            }
            Timestamp approveAt = rs.getTimestamp("approve_at");
            if (approveAt != null) {
                job.setApproveAt(approveAt.toLocalDateTime());
            }
            Timestamp createdAt = rs.getTimestamp("created_at");
            if (createdAt != null) {
                job.setCreatedAt(
                        createdAt.toLocalDateTime()
                );
            }
            Timestamp updatedAt = rs.getTimestamp("updated_at");
            if (updatedAt != null) {
                job.setUpdatedAt( updatedAt.toLocalDateTime());
            }
            jobs.add(job);
        }
        rs.close();
        ps.close();
    } catch (Exception e) {
        this.status = e.getMessage();
        e.printStackTrace();
        throw new IllegalArgumentException( "Hệ thống lỗi vui lòng thực hiện sau." );
    }
    return jobs;
}
    
public void createJob(Job job) {

        String sql = """
                     INSERT INTO tb_jobs
                     (
                        job_id,
                        company_id,
                        title,
                        user_created,
                        salary,
                        location,
                        experience,
                        level,
                        quantity,
                        expired_at,
                        description,
                        requirements,
                        benefits,
                        status,
                        approve_at,
                        created_at,
                        updated_at
                     )
                     VALUES
                     (
                        ?,?,?,?,?,?,?,?,?,?,
                        ?,?,?,?,?,GETDATE(),GETDATE()
                     )
                     """;

        try {

            PreparedStatement st = connection.prepareStatement(sql);

            st.setString(1, job.getJobId());
            st.setString(2, job.getCompanyId());
            st.setString(3, job.getTitle());
            st.setString(4, job.getUserCreated());
            st.setString(5, job.getSalary());
            st.setString(6, job.getLocation());
            st.setString(7, job.getExperience());
            st.setString(8, job.getLevel());
            st.setInt(9, job.getQuantity());

            st.setTimestamp(
                    10,
                    Timestamp.valueOf(job.getExpiredAt())
            );

            st.setString(11, job.getDescription());
            st.setString(12, job.getRequirements());
            st.setString(13, job.getBenefits());

            st.setString(
                    14,
                    job.getStatus().name()
            );

            if (job.getApproveAt() != null) {

                st.setTimestamp(
                        15,
                        Timestamp.valueOf(job.getApproveAt())
                );

            } else {

                st.setTimestamp(15, null);

            }

            st.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}
