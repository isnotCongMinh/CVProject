package dal.job;

import dal.DAO;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Job;

public class JobAnalyticsDAO extends DAO {

    public static final String EVENT_IMPRESSION = "impression";
    public static final String EVENT_VIEW = "view";
    public static final String EVENT_APPLY_CLICK = "apply_click";

    private static volatile boolean schemaReady;

    public JobAnalyticsDAO() {
        ensureSchema();
    }

    public void recordImpressions(List<Job> jobs, String visitorKey) {
        if (jobs == null || jobs.isEmpty()) {
            return;
        }
        List<String> jobIds = new ArrayList<>();
        for (Job job : jobs) {
            if (job != null && job.getJobId() != null && !job.getJobId().isBlank()) {
                jobIds.add(job.getJobId());
            }
        }
        recordEvents(jobIds, EVENT_IMPRESSION, visitorKey);
    }

    public void recordImpressionsByJobIds(List<String> jobIds, String visitorKey) {
        recordEvents(jobIds, EVENT_IMPRESSION, visitorKey);
    }

    public void recordEvent(String jobId, String eventType, String visitorKey) {
        if (jobId == null || jobId.isBlank() || !isSupportedEvent(eventType)) {
            return;
        }
        String sql = """
            INSERT INTO tb_job_analytics (job_id, event_type, visitor_key, occurred_at)
            SELECT ?, ?, ?, SYSUTCDATETIME()
            WHERE EXISTS (SELECT 1 FROM tb_jobs WHERE job_id = ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            ps.setString(2, eventType);
            ps.setString(3, visitorKey);
            ps.setString(4, jobId);
            ps.executeUpdate();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể ghi nhận thống kê tin tuyển dụng.", e);
        }
    }

    public List<Map<String, Object>> getJobPerformance(String recruiterId) {
        List<Map<String, Object>> rows = new ArrayList<>();
        String sql = """
            SELECT j.job_id,
                   j.title,
                   j.status,
                   COUNT_BIG(CASE WHEN a.event_type = 'impression' THEN 1 END) AS impression_count,
                   COUNT_BIG(CASE WHEN a.event_type = 'view' THEN 1 END) AS view_count,
                   COUNT(DISTINCT CASE WHEN a.event_type = 'apply_click' THEN a.visitor_key END) AS apply_click_count
            FROM tb_jobs j
            LEFT JOIN tb_job_analytics a ON a.job_id = j.job_id
            WHERE j.user_created = ?
            GROUP BY j.job_id, j.title, j.status, j.created_at
            ORDER BY j.created_at DESC, j.title ASC
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, recruiterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long viewCount = rs.getLong("view_count");
                    int applyClickCount = rs.getInt("apply_click_count");
                    double conversionRate = viewCount == 0
                            ? 0 : applyClickCount * 100.0 / viewCount;

                    Map<String, Object> row = new HashMap<>();
                    row.put("jobId", rs.getString("job_id"));
                    row.put("title", rs.getString("title"));
                    row.put("status", normalizeStatus(rs.getString("status")));
                    row.put("impressionCount", rs.getLong("impression_count"));
                    row.put("viewCount", viewCount);
                    row.put("applyClickCount", applyClickCount);
                    row.put("conversionRate", conversionRate);
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể tải hiệu quả tin tuyển dụng.", e);
        }
        return rows;
    }

    private void recordEvents(List<String> jobIds, String eventType, String visitorKey) {
        if (jobIds == null || jobIds.isEmpty() || !isSupportedEvent(eventType)) {
            return;
        }
        String sql = """
            INSERT INTO tb_job_analytics (job_id, event_type, visitor_key, occurred_at)
            SELECT ?, ?, ?, SYSUTCDATETIME()
            WHERE EXISTS (SELECT 1 FROM tb_jobs WHERE job_id = ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (String jobId : jobIds) {
                if (jobId == null || jobId.isBlank()) {
                    continue;
                }
                ps.setString(1, jobId);
                ps.setString(2, eventType);
                ps.setString(3, visitorKey);
                ps.setString(4, jobId);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể ghi nhận lượt hiển thị tin tuyển dụng.", e);
        }
    }

    private boolean isSupportedEvent(String eventType) {
        return EVENT_IMPRESSION.equals(eventType)
                || EVENT_VIEW.equals(eventType)
                || EVENT_APPLY_CLICK.equals(eventType);
    }

    private String normalizeStatus(String rawStatus) {
        return rawStatus == null ? "" : rawStatus.trim().toLowerCase();
    }

    private void ensureSchema() {
        if (schemaReady) {
            return;
        }
        synchronized (JobAnalyticsDAO.class) {
            if (schemaReady) {
                return;
            }
            String sql = """
                IF OBJECT_ID('dbo.tb_job_analytics', 'U') IS NULL
                BEGIN
                    CREATE TABLE dbo.tb_job_analytics (
                        analytics_id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                        job_id NVARCHAR(50) NOT NULL,
                        event_type VARCHAR(20) NOT NULL,
                        visitor_key VARCHAR(255) NULL,
                        occurred_at DATETIME2(0) NOT NULL CONSTRAINT DF_tb_job_analytics_occurred_at DEFAULT SYSUTCDATETIME(),
                        CONSTRAINT CK_tb_job_analytics_event_type CHECK (event_type IN ('impression', 'view', 'apply_click')),
                        CONSTRAINT FK_tb_job_analytics_job FOREIGN KEY (job_id)
                            REFERENCES dbo.tb_jobs(job_id)
                    );
                    CREATE INDEX IX_tb_job_analytics_job_event
                        ON dbo.tb_job_analytics(job_id, event_type)
                        INCLUDE(visitor_key, occurred_at);
                END
                """;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.execute();
                schemaReady = true;
            } catch (SQLException e) {
                status = e.getMessage();
                throw new IllegalArgumentException("Không thể khởi tạo thống kê tin tuyển dụng.", e);
            }
        }
    }
}
