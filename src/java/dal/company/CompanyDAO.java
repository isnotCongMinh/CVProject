package dal.company;

import dal.DAO;
import enums.CompanyStatus;
import java.sql.*;
import model.Company;

public class CompanyDAO extends DAO {

    public Company getDetailCompany(String companyId) {
        Company company = null;
        try {
            String sql = """
                    SELECT *
                    FROM [tb_companies] c
                    WHERE c.[company_id] = ?
                    """;

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setQueryTimeout(10);
            ps.setString(index++, companyId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                company = new Company();
                company.setCompanyId(rs.getString("company_id"));
                company.setUserCreated(rs.getString("user_created"));
                company.setCompanyName(rs.getString("company_name"));
                company.setTaxCode(rs.getString("tax_code"));
                company.setCompanySize(rs.getString("company_size"));
                company.setAddress(rs.getString("address"));
                company.setEmail(rs.getString("email"));
                company.setPhoneNumber(rs.getString("phone_number"));
                company.setDescription(rs.getString("description"));
                company.setLogoUrl(rs.getString("logo_url"));
                company.setWebsiteUrl(rs.getString("website_url"));
                company.setRejectReason(rs.getString("rejection_reason"));
                company.setBanReason(rs.getString("ban_reason"));
                company.setRegistrationCertificate(rs.getString("registration_certificate_url"));
                String status = rs.getString("status");
                if (status != null) {
                    company.setStatus(CompanyStatus.valueOf(status.toUpperCase()));
                }

                Timestamp approveAt = rs.getTimestamp("approve_at");
                if (approveAt != null) {
                    company.setApproveAt(approveAt.toLocalDateTime());
                }

                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    company.setCreatedAt(createdAt.toLocalDateTime());
                }

                Timestamp updatedAt = rs.getTimestamp("updated_at");
                if (updatedAt != null) {
                    company.setUpdatedAt(updatedAt.toLocalDateTime());
                }
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return company;
    }
    
    public static void main(String[] args) {
        System.out.println(new CompanyDAO().getDetailCompany("44E1C19D-89BD-404F-A64F-31EBBDC902B4").getCompanyName());
    }

    public Company getDetailCompanyByUserId(String userId) {
        Company company = new Company();
        try {
            String sql = """
                    SELECT *
                    FROM [tb_companies] c
                    WHERE c.[user_created] = ?
                    """;

            int index = 1;
            PreparedStatement ps = this.connection.prepareStatement(sql);
            ps.setString(index++, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                company.setCompanyId(rs.getString("company_id"));
                company.setUserCreated(rs.getString("user_created"));
                company.setCompanyName(rs.getString("company_name"));
                company.setTaxCode(rs.getString("tax_code"));
                company.setCompanySize(rs.getString("company_size"));
                company.setAddress(rs.getString("address"));
                company.setEmail(rs.getString("email"));
                company.setPhoneNumber(rs.getString("phone_number"));
                company.setDescription(rs.getString("description"));
                company.setLogoUrl(rs.getString("logo_url"));
                company.setWebsiteUrl(rs.getString("website_url"));
                company.setRejectReason(rs.getString("rejection_reason"));
                company.setBanReason(rs.getString("ban_reason"));
                company.setRegistrationCertificate(rs.getString("registration_certificate_url"));

                String status = rs.getString("status");
                if (status != null) {
                    company.setStatus(CompanyStatus.valueOf(status.toUpperCase()));
                }

                Timestamp approveAt = rs.getTimestamp("approve_at");
                if (approveAt != null) {
                    company.setApproveAt(approveAt.toLocalDateTime());
                }

                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    company.setCreatedAt(createdAt.toLocalDateTime());
                }

                Timestamp updatedAt = rs.getTimestamp("updated_at");
                if (updatedAt != null) {
                    company.setUpdatedAt(updatedAt.toLocalDateTime());
                }
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            this.status = e.getMessage();
            e.printStackTrace();
            throw new IllegalArgumentException("Hệ thống lỗi vui lòng thực hiện sau.");
        }
        return company;
        
    }
}
