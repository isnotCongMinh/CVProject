package dal.job;

import dal.DAO;
import enums.JobStatus;
import java.util.ArrayList;
import java.util.List;
import model.Job;
import java.sql.*;

<<<<<<< Updated upstream
public class JobDAO extends DAO{
    public int getTotalJobCount() {
    int total = 0;
    try {
=======
public class JobDAO extends DAO {

    public int countJobs(String keyword, String statusFilter, String userId) {
        int total = 0;
        try {
            String sql = """
                SELECT COUNT(*) AS total
                FROM tb_jobs j where 1 = 1 AND j.status <> 'DELETED'
                """;
            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and (j.title like ? or j.job_id = ?)";
            }
            if (statusFilter != null && !statusFilter.isBlank()) {
                sql += " and j.status = ?";
            }

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            if (userId != null && !userId.isBlank()) {
                ps.setString(index++, userId);
            }
            if (keyword != null && !keyword.isBlank()) {
                ps.setString(index++, "%" + keyword + "%");
                ps.setString(index++, keyword);
            }
            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(index++, statusFilter);
            }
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

    public List<Job> getAllJobs(String keyword, String statusFilter, String sortBy, int pageNo, int pageSize, String userId) {
        int offset = (pageNo - 1) * pageSize;
        List<Job> jobs = new ArrayList<>();
        try {
            String sql = """
                    SELECT *
                    FROM tb_jobs j
                    where 1 = 1
                    AND j.status <> 'DELETED'
                    """;
            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and (j.title like ? or j.job_id = ?)";
            }
            if (statusFilter != null && !statusFilter.isBlank()) {
                sql += " and j.status = ? ";
            }

            sql += " ORDER BY " + sortBy + "  DESC "
                    + " OFFSET ? ROWS "
                    + " FETCH NEXT ? ROWS ONLY";
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            if (userId != null && !userId.isBlank()) {
                ps.setString(index++, userId);
            }
            if (keyword != null && !keyword.isBlank()) {
                ps.setString(index++, "%" + keyword + "%");
                ps.setString(index++, keyword);
            }
            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(index++, statusFilter);
            }
            ps.setInt(index++, offset);
            ps.setInt(index++, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Job job = new Job();

                job.setJobId(rs.getString("job_id"));
                job.setTitle(rs.getString("title"));
                job.setUserCreated(rs.getString("user_created"));
                job.setSalary(JobSalary.valueOf(rs.getString("salary")));
                job.setLocation(rs.getString("location"));
                job.setExperience(JobExperience.valueOf(rs.getString("experience")));
                job.setLevel(JobLevel.valueOf(rs.getString("level")));
                job.setQuantity(rs.getInt("quantity"));
                job.setCompanyId(rs.getString("company_id"));
                job.setRejectReason(rs.getString("reject_reason"));
                Timestamp expiredAt = rs.getTimestamp("expired_at");
                if (expiredAt != null) {
                    job.setExpiredAt(expiredAt.toLocalDateTime());
                }
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setJobCategoryId(rs.getString("job_category_id"));
                job.setBenefits(rs.getString("benefits"));
                String status = rs.getString("status");
                if (status != null) {
                    job.setStatus(JobStatus.valueOf(status.toUpperCase()));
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
                    job.setUpdatedAt(updatedAt.toLocalDateTime());
                }
                jobs.add(job);
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return jobs;
    }

    public Job getJobDetail(String id) {
        Job job = null;
        try {
            String sql = """
                    SELECT *
                    FROM tb_jobs j
                    where j.job_id = ?
                    """;

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                job = new Job();

                job.setJobId(rs.getString("job_id"));
                job.setTitle(rs.getString("title"));
                job.setUserCreated(rs.getString("user_created"));
                job.setSalary(JobSalary.valueOf(rs.getString("salary")));
                job.setLocation(rs.getString("location"));
                job.setExperience(JobExperience.valueOf(rs.getString("experience")));
                job.setLevel(JobLevel.valueOf(rs.getString("level")));
                job.setQuantity(rs.getInt("quantity"));
                job.setCompanyId(rs.getString("company_id"));
                Timestamp expiredAt = rs.getTimestamp("expired_at");
                job.setRejectReason(rs.getString("reject_reason"));
                job.setJobCategoryId(rs.getString("job_category_id"));
                if (expiredAt != null) {
                    job.setExpiredAt(expiredAt.toLocalDateTime());
                }
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setBenefits(rs.getString("benefits"));
                String status = rs.getString("status");
                if (status != null) {
                    job.setStatus(JobStatus.valueOf(status.toUpperCase()));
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
                    job.setUpdatedAt(updatedAt.toLocalDateTime());
                }
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("time error at: " + LocalDateTime.now());
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return job;
    }

    public int countJobs(String keyword, String categoryId, String location, String experience, String level, String salary, String statusFilter, String userId) {
        int total = 0;
        try {
            String sql = """
                SELECT COUNT(*) AS total
                FROM tb_jobs j where 1 = 1 AND j.status <> 'DELETED'
                """;

            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and (j.title like ? or j.job_id = ?)";
            }
            if (categoryId != null && !categoryId.isBlank()) {
                sql += " and j.job_category_id = ?";
            }
            if (location != null && !location.isBlank()) {
                sql += " and j.location = ?";
            }
            if (experience != null && !experience.isBlank()) {
                sql += " and j.experience = ?";
            }
            if (level != null && !level.isBlank()) {
                sql += " and j.level = ?";
            }
            if (salary != null && !salary.isBlank()) {
                sql += " and j.salary = ?";
            }
            if (statusFilter != null && !statusFilter.isBlank()) {
                sql += " and j.status = ?";
            }

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            if (userId != null && !userId.isBlank()) {
                ps.setString(index++, userId);
            }
            if (keyword != null && !keyword.isBlank()) {
                ps.setString(index++, "%" + keyword + "%");
                ps.setString(index++, keyword);
            }
            if (categoryId != null && !categoryId.isBlank()) {
                ps.setString(index++, categoryId);
            }

            if (location != null && !location.isBlank()) {
                ps.setString(index++, location);
            }
            if (experience != null && !experience.isBlank()) {
                ps.setString(index++, experience);
            }
            if (level != null && !level.isBlank()) {
                ps.setString(index++, level);
            }
            if (salary != null && !salary.isBlank()) {
                ps.setString(index++, salary);
            }

            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(index++, statusFilter);
            }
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

    public List<Job> getAllJobs(String keyword, String categoryId, String location, String experience, String level, String salary, String statusFilter, String sortBy, int pageNo, int pageSize, String userId) {
        int offset = (pageNo - 1) * pageSize;
        List<Job> jobs = new ArrayList<>();
        try {
            String sql = """
                    SELECT *
                    FROM tb_jobs j
                    where 1 = 1 AND j.status <> 'DELETED'
                    """;
            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and (j.title like ? or j.job_id = ?)";
            }
            if (categoryId != null && !categoryId.isBlank()) {
                sql += " and j.job_category_id = ?";
            }
            if (location != null && !location.isBlank()) {
                sql += " and j.location = ?";
            }
            if (experience != null && !experience.isBlank()) {
                sql += " and j.experience = ?";
            }
            if (level != null && !level.isBlank()) {
                sql += " and j.level = ?";
            }
            if (salary != null && !salary.isBlank()) {
                sql += " and j.salary = ?";
            }
            if (statusFilter != null && !statusFilter.isBlank()) {
                sql += " and j.status = ? ";
            }

            sql += " ORDER BY " + sortBy + "  DESC "
                    + " OFFSET ? ROWS "
                    + " FETCH NEXT ? ROWS ONLY";
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            if (userId != null && !userId.isBlank()) {
                ps.setString(index++, userId);
            }
            if (keyword != null && !keyword.isBlank()) {
                ps.setString(index++, "%" + keyword + "%");
                ps.setString(index++, keyword);
            }
            if (categoryId != null && !categoryId.isBlank()) {
                ps.setString(index++, categoryId);
            }
            if (location != null && !location.isBlank()) {
                ps.setString(index++, location);
            }
            if (experience != null && !experience.isBlank()) {
                ps.setString(index++, experience);
            }
            if (level != null && !level.isBlank()) {
                ps.setString(index++, level);
            }
            if (salary != null && !salary.isBlank()) {
                ps.setString(index++, salary);
            }

            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(index++, statusFilter);
            }
            ps.setInt(index++, offset);
            ps.setInt(index++, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Job job = new Job();

                job.setJobId(rs.getString("job_id"));
                job.setTitle(rs.getString("title"));
                job.setSalary(JobSalary.valueOf(rs.getString("salary")));
                job.setLocation(rs.getString("location"));
                job.setExperience(JobExperience.valueOf(rs.getString("experience")));
                job.setLevel(JobLevel.valueOf(rs.getString("level")));
                job.setQuantity(rs.getInt("quantity"));
                job.setCompanyId(rs.getString("company_id"));
                job.setRejectReason(rs.getString("reject_reason"));
                Timestamp expiredAt = rs.getTimestamp("expired_at");
                if (expiredAt != null) {
                    job.setExpiredAt(expiredAt.toLocalDateTime());
                }
                job.setDescription(rs.getString("description"));
                job.setRequirements(rs.getString("requirements"));
                job.setBenefits(rs.getString("benefits"));
                job.setJobCategoryId(rs.getString("job_category_id"));
                String status = rs.getString("status");
                if (status != null) {
                    job.setStatus(JobStatus.valueOf(status.toUpperCase()));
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
                    job.setUpdatedAt(updatedAt.toLocalDateTime());
                }
                jobs.add(job);
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return jobs;
    }

    public int countJobCvApply(String jobId) {
        int total = 0;
        try {
            String sql = """
                         select count(*) AS total_apply 
                         from tb_cv_apply 
                         where job_id = ?
                
                """;

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, jobId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                total = rs.getInt("total_apply");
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

    public boolean canRecruiterManageJob(String jobId, String userId,
            String companyId) {
>>>>>>> Stashed changes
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
}
