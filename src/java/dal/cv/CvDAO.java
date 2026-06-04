/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal.cv;

import dal.DAO;
import enums.CvStatus;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.cv.Cv;

public class CvDAO extends DAO{

    public List<Cv> getListCvByCandidateId(String candidateId) {
 
        List<Cv> cvList = new ArrayList<>();
        try{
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
        
    }catch(Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
    return cvList;
    }
    }

    
    

