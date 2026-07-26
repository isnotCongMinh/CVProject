/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal.cv;

import dal.DAO;
import enums.CvStatus;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.cv.Cv;

public class CvDAO extends DAO {

    public int countCv(String keyword, String statusFilter, String candidateId) {
        int total = 0;
        try {
            String sql = """
            SELECT COUNT(*) AS total
            FROM tb_cv cv
            WHERE 1 = 1
            """;

            
            if (candidateId != null && !candidateId.isBlank()) {
                sql += " AND cv.candidate_id = ? ";
            }

            // search keyword
            if (keyword != null && !keyword.isBlank()) {
                sql += """
                AND (
                    cv.full_name LIKE ?
                    OR cv.expected_job_title LIKE ?
                    
                )
                """;
            }

            // filter status
            if (statusFilter != null && !statusFilter.isBlank()) {
                sql += " AND cv.status = ? ";
            }

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);

            // set userId
            if (candidateId != null && !candidateId.isBlank()) {
                ps.setString(index++, candidateId);
            }

            // set keyword
            if (keyword != null && !keyword.isBlank()) {
                String searchKeyword = "%" + keyword + "%";

                ps.setString(index++, searchKeyword); // full_name
                ps.setString(index++, searchKeyword); // expected_job_title
            }

            // set status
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

    public List<Cv> getAllCV(String keyword, String statusFilter, int page, int pageSize, String candidateId) {

        int offset = (page - 1) * pageSize;
        List<Cv> cvs = new ArrayList<>();

        try {

            String sql = """
                SELECT *
                FROM tb_cv cv
                WHERE 1 = 1 
                """;

            // filter user
            if (candidateId != null && !candidateId.isBlank()) {
                sql += " AND cv.candidate_id = ? ";
            }

            // search keyword
            if (keyword != null && !keyword.isBlank()) {
                sql += """
                    AND (
                        cv.full_name LIKE ?
                        OR cv.expected_job_title LIKE ?
                        
                    )
                    """;
            }

            // filter status
            if (statusFilter != null && !statusFilter.isBlank()) {
                sql += " AND cv.status = ? ";
            }

            // phân trang
            sql += """
                ORDER BY cv.updated_at DESC
                OFFSET ? ROWS
                FETCH NEXT ? ROWS ONLY
                """;

            int index = 1;

            PreparedStatement ps
                    = this.connection.prepareStatement(sql);

            // set userId
            if (candidateId != null && !candidateId.isBlank()) {
                ps.setString(index++, candidateId);
            }

            // set keyword
            if (keyword != null && !keyword.isBlank()) {

                String searchKeyword = "%" + keyword + "%";

                ps.setString(index++, searchKeyword); // full_name
                ps.setString(index++, searchKeyword); // expected_job_title

            }

            // set status
            if (statusFilter != null && !statusFilter.isBlank()) {
                ps.setString(index++, statusFilter);
            }

            // paging
            ps.setInt(index++, offset);
            ps.setInt(index++, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Cv cv = new Cv();
                cv.setAddress(rs.getString("address"));
                cv.setAvatarUrl(rs.getString("avatar_url"));
                cv.setCandidateId(rs.getString("candidate_id"));
                cv.setCareerObjective(rs.getString("career_objective"));
                cv.setCreatedAt((rs.getTimestamp("created_at").toLocalDateTime()));
                cv.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
                cv.setCvId(rs.getString("cv_id"));
                Timestamp dateOfBirth = rs.getTimestamp("date_of_birth");
                cv.setDateOfBirth(dateOfBirth != null ? dateOfBirth.toLocalDateTime() : null);
                cv.setEmail(rs.getString("email"));
                cv.setFullName(rs.getString("full_name"));
                cv.setGender(rs.getBoolean("gender"));
                cv.setHobby(rs.getString("hobby"));
                cv.setPhoneNumber(rs.getString("phone_number"));
                cv.setWebsite(rs.getString("website"));
                String status = rs.getString("status");
                if (status != null) {
                    cv.setStatus(CvStatus.valueOf(status.toUpperCase()));
                }

                cv.setExpectedJobTitle(rs.getString("expected_job_title"));
                cvs.add(cv);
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

        return cvs;
    }

    public int countPublicCvForRecruiter(String keyword, String categoryId) {
        int total = 0;
        try {
            String sql = """
                    SELECT COUNT(DISTINCT cv.cv_id) AS total
                    FROM tb_cv cv
                """;
            
            if (categoryId != null && !categoryId.isBlank()) {
                sql += """
                        inner join tb_cv_skill tcs on cv.cv_id = tcs.cv_id
                        inner join tb_skills s on tcs.skill_id = s.skill_id
                        inner join tb_job_categories c on s.job_category_id = c.job_category_id
                       """;
            }
            
            sql += " where cv.status = ?";
            
            // search keyword
            if (keyword != null && !keyword.isBlank()) {
                sql += " AND cv.expected_job_title LIKE ? ";
            }
            
            if (categoryId != null && !categoryId.isBlank()) {
                sql += " and c.job_category_id = ? ";
            }

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            
            ps.setString(index++, CvStatus.PUBLIC.name());
            
            // set keyword
            if (keyword != null && !keyword.isBlank()) {
                String searchKeyword = "%" + keyword + "%";
                ps.setString(index++, searchKeyword); 
            }
            // set userId
            if (categoryId != null && !categoryId.isBlank()) {
                ps.setString(index++, categoryId);
            }
            

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getInt("total");
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("Error at countPublicCvForRecruiter: " + e.getMessage());
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return total;
    }

    public List<Cv> getPublicCvForRecruiter(String keyword, String categoryId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Cv> cvs = new ArrayList<>();

        try {
            String sql = """
                select DISTINCT cv.*
                from tb_cv cv  
                """;

            if (categoryId != null && !categoryId.isBlank()) {
                sql += """
                        inner join tb_cv_skill tcs on cv.cv_id = tcs.cv_id
                        inner join tb_skills s on tcs.skill_id = s.skill_id
                        inner join tb_job_categories c on s.job_category_id = c.job_category_id
                       """;
            }
            
            sql += " where cv.status = ?";
            
            if (keyword != null && !keyword.isBlank()) {
                sql += " and cv.expected_job_title LIKE ?";
            }

            if (categoryId != null && !categoryId.isBlank()) {
                sql += " and c.job_category_id = ? ";
            }

            sql += """
                 ORDER BY cv.updated_at DESC
                OFFSET ? ROWS
                FETCH NEXT ? ROWS ONLY
                """;

            PreparedStatement ps = this.connection.prepareStatement(sql);
            int index = 1;
            
            ps.setString(index++, CvStatus.PUBLIC.name());

            if (keyword != null && !keyword.isBlank()) {
                ps.setString(index++, "%" + keyword.trim() + "%");
            }

            if (categoryId != null && !categoryId.isBlank()) {
                ps.setString(index++, categoryId.trim());
            }

            ps.setInt(index++, offset);
            ps.setInt(index++, pageSize);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cv cv = new Cv();
                cv.setAddress(rs.getString("address"));
                cv.setAvatarUrl(rs.getString("avatar_url"));
                cv.setCandidateId(rs.getString("candidate_id"));
                cv.setCareerObjective(rs.getString("career_objective"));
                Timestamp createdAt = rs.getTimestamp("created_at");
                Timestamp updatedAt = rs.getTimestamp("updated_at");
                Timestamp dateOfBirth = rs.getTimestamp("date_of_birth");
                cv.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
                cv.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);
                cv.setDateOfBirth(dateOfBirth != null ? dateOfBirth.toLocalDateTime() : null);
                cv.setCvId(rs.getString("cv_id"));
                cv.setEmail(rs.getString("email"));
                cv.setFullName(rs.getString("full_name"));
                cv.setGender(rs.getBoolean("gender"));
                cv.setHobby(rs.getString("hobby"));
                cv.setPhoneNumber(rs.getString("phone_number"));
                cv.setWebsite(rs.getString("website"));
                String status = rs.getString("status");
                if (status != null) {
                    cv.setStatus(CvStatus.valueOf(status.toUpperCase()));
                }
                cv.setExpectedJobTitle(rs.getString("expected_job_title"));
                cvs.add(cv);
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            System.err.println("Error at getPublicCvForRecruiter: " + e.getMessage());
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }

        return cvs;
    }

    public Cv getDetailCv(String id) {
        Cv cv = null;
        try {
            String sql = """
                    SELECT *
                    FROM tb_cv c
                    WHERE c.[cv_id] = ?
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                cv = new Cv();
                cv.setAddress(rs.getString("address"));
                Timestamp dateOfBirth = rs.getTimestamp("date_of_birth");
                cv.setDateOfBirth(dateOfBirth != null ? dateOfBirth.toLocalDateTime() : null);
                cv.setAvatarUrl(rs.getString("avatar_url"));
                cv.setCandidateId(rs.getString("candidate_id"));
                cv.setCareerObjective(rs.getString("career_objective"));
                Timestamp createdAt = rs.getTimestamp("created_at");
                Timestamp updatedAt = rs.getTimestamp("updated_at");
                cv.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);
                cv.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);
                cv.setCvId(rs.getString("cv_id"));
                cv.setEmail(rs.getString("email"));
                cv.setFullName(rs.getString("full_name"));
                cv.setGender(rs.getBoolean("gender"));
                cv.setHobby(rs.getString("hobby"));
                cv.setPhoneNumber(rs.getString("phone_number"));
                cv.setWebsite(rs.getString("website"));
                String status = rs.getString("status");
                if (status != null) {
                    cv.setStatus(CvStatus.valueOf(status.toUpperCase()));
                }

                cv.setExpectedJobTitle(rs.getString("expected_job_title"));

            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return cv;
    }

    public void deleteByCvId(String id) {
        try {
            String sql = """
                    delete from tb_cv where cv_id = ?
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

    public void createCv(Cv cv) {
        try {
            String sql = """
                    INSERT INTO [dbo].[tb_cv]
                               ([cv_id]
                               ,[candidate_id]
                               ,[full_name]
                               ,[expected_job_title]
                               ,[avatar_url]
                               ,[gender]
                               ,[phone_number]
                               ,[email]
                               ,[website]
                               ,[address]
                               ,[career_objective]
                               ,[hobby]
                               ,[created_at]
                               ,[updated_at]
                               ,[status]
                               ,[date_of_birth])
                         VALUES 
                         (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, cv.getCvId());
            ps.setString(index++, cv.getCandidateId());
            ps.setString(index++, cv.getFullName());
            ps.setString(index++, cv.getExpectedJobTitle());
            ps.setString(index++, cv.getAvatarUrl());
            ps.setBoolean(index++, cv.getGender());
            ps.setString(index++, cv.getPhoneNumber());
            ps.setString(index++, cv.getEmail());
            ps.setString(index++, cv.getWebsite());
            ps.setString(index++, cv.getAddress());
            ps.setString(index++, cv.getCareerObjective());
            ps.setString(index++, cv.getHobby());
            ps.setTimestamp(index++, Timestamp.valueOf(cv.getCreatedAt()));
            ps.setTimestamp(index++, Timestamp.valueOf(cv.getUpdatedAt()));
            ps.setString(index++, cv.getStatus().name());
            ps.setTimestamp(index++, Timestamp.valueOf(cv.getDateOfBirth()));
            ps.execute();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    }

}
