package dal.job;

import dal.DAO;
import enums.JobExperience;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import java.util.ArrayList;
import java.util.List;
import model.Job;
import java.sql.*;
import java.time.LocalDateTime;

public class JobDAO extends DAO {

    public int countJobs(String keyword, String statusFilter, String userId) {
        int total = 0;
        try {
            String sql = """
                SELECT COUNT(*) AS total
                FROM tb_jobs j where 1 = 1 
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
                    
                    """;
            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and j.title like ?";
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
                mapImportanceFlags(job, rs);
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
                job.setSalary(JobSalary.valueOf(rs.getString("salary")));
                job.setLocation(rs.getString("location"));
                job.setExperience(JobExperience.valueOf(rs.getString("experience")));
                job.setLevel(JobLevel.valueOf(rs.getString("level")));
                job.setQuantity(rs.getInt("quantity"));
                job.setCompanyId(rs.getString("company_id"));
                job.setUserCreated(rs.getString("user_created"));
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
                mapImportanceFlags(job, rs);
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
                SELECT COUNT(DISTINCT j.job_id) AS total
                FROM tb_jobs j 
                inner join tb_job_skill tjs on tjs.job_id = j.job_id 
                inner join tb_skills ts on ts.skill_id = tjs.skill_id
                inner join tb_job_categories tjc on tjc.job_category_id = ts.job_category_id
                where 1 = 1 
                """;

            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and (j.title like ? or j.job_id = ?)";
            }
            if (categoryId != null && !categoryId.isBlank()) {
                sql += " and tjc.job_category_id = ?";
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
                    SELECT DISTINCT j.*
                    FROM tb_jobs j
                    inner join tb_job_skill tjs on tjs.job_id = j.job_id 
                    inner join tb_skills ts on ts.skill_id = tjs.skill_id
                    inner join tb_job_categories tjc on tjc.job_category_id = ts.job_category_id
                    where 1 = 1 
                    """;
            if (userId != null && !userId.isBlank()) {
                sql += " and j.user_created = ? ";
            }
            if (keyword != null && !keyword.isBlank()) {
                sql += " and j.title like ?";
            }
            if (categoryId != null && !categoryId.isBlank()) {
                sql += " and tjc.job_category_id = ?";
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
                mapImportanceFlags(job, rs);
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
        String sql = """
                SELECT COUNT(*)
                FROM tb_jobs
                WHERE job_id = ?
                  AND (user_created = ? OR company_id = ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, jobId);
            ps.setString(2, userId == null ? "" : userId);
            ps.setString(3, companyId == null ? "" : companyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException(
                    "Không thể kiểm tra quyền quản lý tin tuyển dụng.", e);
        }
    }

    public boolean insertJob(Job job) {

    String sql = """
        INSERT INTO tb_jobs (
            job_id,
            company_id,
            user_created,
            title,
            salary,
            location,
            experience,
            level,
            education,
            quantity,
            expired_at,
            description,
            requirements,
            benefits,
            is_technical_important,
            is_experience_important,
            is_project_important,
            is_education_important,
            is_language_important,
            status,
            created_at,
            updated_at
        )
        VALUES (
            ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
            ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
            GETDATE(), GETDATE()
        )
        """;

    try (PreparedStatement st = connection.prepareStatement(sql)) {

        int index = 1;

        st.setString(index++, job.getJobId());
        st.setString(index++, job.getCompanyId());
        st.setString(index++, job.getUserCreated());

        st.setString(index++, job.getTitle());

        st.setString(
                index++,
                job.getSalary().name()
        );

        st.setString(
                index++,
                job.getLocation()
        );

        st.setString(
                index++,
                job.getExperience().name()
        );

        st.setString(
                index++,
                job.getLevel().name()
        );

        st.setString(
                index++,
                job.getEducation().name()
        );

        st.setInt(
                index++,
                job.getQuantity()
        );

        st.setTimestamp(
                index++,
                java.sql.Timestamp.valueOf(
                        job.getExpiredAt()
                )
        );

        st.setString(
                index++,
                job.getDescription()
        );

        st.setString(
                index++,
                job.getRequirements()
        );

        st.setString(
                index++,
                job.getBenefits()
        );

        st.setBoolean(
                index++,
                job.isTechnicalImportant()
        );

        st.setBoolean(
                index++,
                job.isExperienceImportant()
        );

        st.setBoolean(
                index++,
                job.isProjectImportant()
        );

        st.setBoolean(
                index++,
                job.isEducationImportant()
        );

        st.setBoolean(
                index++,
                job.isLanguageImportant()
        );

        st.setString(
                index++,
                job.getStatus().getValue()
        );

        return st.executeUpdate() > 0;

    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
}

    public boolean deleteJob(String jobId) {

        String sql = """
        UPDATE tb_jobs
        SET status = ?,
            updated_at = GETDATE()
        WHERE job_id = ?
        """;

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(
                    1,
                    JobStatus.DELETED.name()
            );

            st.setString(
                    2,
                    jobId
            );

            return st.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    public Job getJobById(String jobId) {

        String sql
                = "SELECT * FROM tb_jobs WHERE job_id = ?";

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(1, jobId);

            ResultSet rs
                    = st.executeQuery();

            if (rs.next()) {

                Job job = new Job();

                job.setJobId(
                        rs.getString("job_id")
                );

                job.setCompanyId(
                        rs.getString("company_id")
                );

                job.setUserCreated(
                        rs.getString("user_created")
                );

                job.setTitle(
                        rs.getString("title")
                );

                job.setSalary(
                        JobSalary.valueOf(
                                rs.getString("salary")
                        )
                );

                job.setLocation(
                        rs.getString("location")
                );

                job.setExperience(
                        JobExperience.valueOf(
                                rs.getString("experience")
                        )
                );

                job.setLevel(
                        JobLevel.valueOf(
                                rs.getString("level")
                        )
                );

                job.setQuantity(
                        rs.getInt("quantity")
                );

                if (rs.getTimestamp("expired_at") != null) {

                    job.setExpiredAt(
                            rs.getTimestamp("expired_at")
                                    .toLocalDateTime()
                    );

                }
                Timestamp createdAt
                        = rs.getTimestamp("created_at");

                if (createdAt != null) {
                    job.setCreatedAt(
                            createdAt.toLocalDateTime()
                    );
                }
                job.setDescription(
                        rs.getString("description")
                );

                job.setRequirements(
                        rs.getString("requirements")
                );

                job.setBenefits(
                        rs.getString("benefits")
                );

                job.setStatus(
                        JobStatus.fromValue(
                                rs.getString("status")
                        )
                );

                mapImportanceFlags(job, rs);

                return job;
            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return null;
    }

    public boolean updateJob(Job job) {

        String sql = """
        UPDATE tb_jobs
        SET
            title = ?,
            salary = ?,
            location = ?,
            experience = ?,
            level = ?,
            quantity = ?,
            expired_at = ?,
            description = ?,
            requirements = ?,
            benefits = ?,
            is_technical_important = ?,
            is_experience_important = ?,
            is_project_important = ?,
            is_education_important = ?,
            is_language_important = ?,
            status = ?,
            updated_at = GETDATE()
        WHERE job_id = ?
        """;

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(1,
                    job.getTitle());

            st.setString(2,
                    job.getSalary().name());

            st.setString(3,
                    job.getLocation());

            st.setString(4,
                    job.getExperience().name());

            st.setString(5,
                    job.getLevel().name());

            st.setInt(6,
                    job.getQuantity());

            st.setTimestamp(
                    7,
                    java.sql.Timestamp.valueOf(
                            job.getExpiredAt()
                    )
            );

            st.setString(8,
                    job.getDescription());

            st.setString(9,
                    job.getRequirements());

            st.setString(10,
                    job.getBenefits());

            st.setBoolean(11, job.isTechnicalImportant());
            st.setBoolean(12, job.isExperienceImportant());
            st.setBoolean(13, job.isProjectImportant());
            st.setBoolean(14, job.isEducationImportant());
            st.setBoolean(15, job.isLanguageImportant());

            // STATUS
            st.setString(16,
                    job.getStatus().name());

            st.setString(17,
                    job.getJobId());

            return st.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean approveJob(String jobId) {

        String sql = """
             UPDATE tb_jobs
             SET status = ?,
                 approve_at = GETDATE(),
                 updated_at = GETDATE()
             WHERE job_id = ?
             """;

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(1, "APPROVE");
            st.setString(2, jobId);

            return st.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean rejectJob(String jobId, String reason) {

        String sql = """
                 UPDATE tb_jobs
                 SET status = 'reject',
                     reject_reason = ?,
                     updated_at = GETDATE()
                 WHERE job_id = ?
                 """;

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(1, reason);
            st.setString(2, jobId);

            return st.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    public void updateExpiredJobs() {

        String sql = """
        UPDATE tb_jobs
        SET status = 'EXPIRED',
            updated_at = GETDATE()
        WHERE status = 'APPROVE'
          AND approve_at IS NOT NULL
          AND DATEADD(DAY, 30, approve_at) < GETDATE()
        """;

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int countJobsWishlist(String userId) {
        int total = 0;
        try {
            String sql = """
                SELECT COUNT(DISTINCT j.job_id) AS total
                FROM tb_jobs j 
                inner join tb_wishlists w on w.job_id = j.job_id 
                where 1 = 1 
                """;

            if (userId != null && !userId.isBlank()) {
                sql += " and w.user_id = ? ";
            }

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            if (userId != null && !userId.isBlank()) {
                ps.setString(index++, userId);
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

    public List<Job> getAllJobsWishlist(String userId, String sortBy, int pageNo, int pageSize) {
        int offset = (pageNo - 1) * pageSize;
        List<Job> jobs = new ArrayList<>();
        try {
            String sql = """
                    SELECT DISTINCT j.*
                    FROM tb_jobs j
                    inner join tb_wishlists w on w.job_id = j.job_id
                    where 1 = 1 
                    """;
            if (userId != null && !userId.isBlank()) {
                sql += " and w.user_id = ? ";
            }

            sql += " ORDER BY " + sortBy + "  DESC "
                    + " OFFSET ? ROWS "
                    + " FETCH NEXT ? ROWS ONLY";
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            if (userId != null && !userId.isBlank()) {
                ps.setString(index++, userId);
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
                mapImportanceFlags(job, rs);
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

    private void mapImportanceFlags(Job job, ResultSet rs)
            throws SQLException {
        job.setTechnicalImportant(rs.getBoolean("is_technical_important"));
        job.setExperienceImportant(rs.getBoolean("is_experience_important"));
        job.setProjectImportant(rs.getBoolean("is_project_important"));
        job.setEducationImportant(rs.getBoolean("is_education_important"));
        job.setLanguageImportant(rs.getBoolean("is_language_important"));
    }

    public boolean renewJob(String jobId) {

        String sql = """
        UPDATE tb_jobs
        SET
            status = ?,
            approve_at = NULL,
            updated_at = GETDATE()
        WHERE job_id = ?
        """;

        try {

            PreparedStatement st
                    = connection.prepareStatement(sql);

            st.setString(
                    1,
                    JobStatus.PENDING.name()
            );

            st.setString(
                    2,
                    jobId
            );

            return st.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    public boolean isDuplicateJobTitle(String companyId, String title) {

        String sql = """
        SELECT 1
        FROM tb_jobs
        WHERE company_id = ?
          AND LOWER(LTRIM(RTRIM(title))) = LOWER(LTRIM(RTRIM(?)))
          AND status <> 'DELETED'
        """;

        try {

            PreparedStatement st = connection.prepareStatement(sql);

            st.setString(1, companyId);
            st.setString(2, title);

            ResultSet rs = st.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean isDuplicateJobTitleExceptCurrent(String companyId,
            String title,
            String jobId) {

        String sql = """
        SELECT 1
        FROM tb_jobs
        WHERE company_id = ?
          AND LOWER(LTRIM(RTRIM(title))) = LOWER(LTRIM(RTRIM(?)))
          AND job_id <> ?
          AND status <> 'DELETED'
        """;

        try {
            PreparedStatement st = connection.prepareStatement(sql);

            st.setString(1, companyId);
            st.setString(2, title);
            st.setString(3, jobId);

            ResultSet rs = st.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
