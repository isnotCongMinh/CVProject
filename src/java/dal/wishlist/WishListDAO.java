package dal.wishlist;

import dal.DAO;
import enums.JobStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import model.Job;
import model.User;

public class WishListDAO extends DAO {

    public boolean checkAddToWishlist(User user, String jobId) {
        boolean added = false;
        if (user == null || jobId == null || jobId.isBlank()) {
            return false;
        }
        String sql = """
                    select count(*) as added 
                    from tb_wishlists w 
                    where w.user_id = ? and w.job_id = ?;
                """;

        try {
            int index = 1;
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(index++, user.getUserId());
            ps.setString(index++, jobId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                if (rs.getInt("added") > 0) {
                    added = true;
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Kiểm tra giữ liệu", e);
        }
        return added;
    }

    public void removeWishList(String userId, String jobId) {
        String sql = """
                    DELETE FROM [tb_wishlists] WHERE [user_id] = ? and [job_id] = ?
                """;

        try {
            int index = 1;
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(index++, userId);
            ps.setString(index++, jobId);
            ps.execute();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể xóa khỏi wishlist", e);
        }
    }

    public void addWishList(String userId, String jobId) {
        String sql = """
                    INSERT INTO [tb_wishlists]
                               ([wishlist_id]
                               ,[user_id]
                               ,[job_id])
                         VALUES (?, ?, ?)
                """;

        try {
            int index = 1;
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(index++, UUID.randomUUID().toString());
            ps.setString(index++, userId);
            ps.setString(index++, jobId);
            ps.execute();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể thêm vào wishlist", e);
        }
    }

    public List<Job> getUnavailableSavedJobs(String userId) {
        List<Job> jobs = new ArrayList<>();
        if (userId == null || userId.isBlank()) {
            return jobs;
        }

        String sql = """
            SELECT DISTINCT j.job_id, j.title, j.status, j.expired_at
            FROM tb_jobs j
            INNER JOIN tb_wishlists w ON w.job_id = j.job_id
            WHERE w.user_id = ?
              AND (
                    UPPER(j.status) IN ('EXPIRED', 'DELETED')
                    OR (j.expired_at IS NOT NULL AND j.expired_at < GETDATE())
                  )
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Job job = new Job();
                    job.setJobId(rs.getString("job_id"));
                    job.setTitle(rs.getString("title"));
                    String jobStatus = rs.getString("status");
                    if (jobStatus != null) {
                        job.setStatus(JobStatus.valueOf(jobStatus.toUpperCase()));
                    }
                    Timestamp expiredAt = rs.getTimestamp("expired_at");
                    if (expiredAt != null) {
                        job.setExpiredAt(expiredAt.toLocalDateTime());
                    }
                    jobs.add(job);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Khong the lay wishlist het han", e);
        }
        return jobs;
    }
}
