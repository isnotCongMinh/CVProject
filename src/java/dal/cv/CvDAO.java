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

    public List<Cv> getListCvByCandidateId(String candidateId) {

        List<Cv> cvList = new ArrayList<>();
        try {
            String sql = """
                    SELECT *
                    FROM tb_cv c
                    WHERE c.[candidate_id] = ?
                    """;
            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, candidateId);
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
                cvList.add(cv);
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return cvList;
    }

    public int countCv(String keyword, String statusFilter, String candidateId) {
        int total = 0;
        try {
            String sql = """
            SELECT COUNT(*) AS total
            FROM tb_cv cv
            WHERE 1 = 1
            """;

            // filter theo user tạo CV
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
    
    
    

}
