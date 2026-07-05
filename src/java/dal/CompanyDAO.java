//<<<<<<< HEAD
////package dal;
////
////import enums.Role;
////import enums.CompanyStatus;
////import java.sql.PreparedStatement;
////import java.sql.ResultSet;
////import java.sql.SQLException;
////import java.util.UUID;
////import model.Company;
////import dal.DBContext;
////import java.util.UUID;
////import java.sql.Timestamp;
////import java.time.LocalDateTime;
////import dal.UserDAO;
////import java.sql.Time;
////import java.util.ArrayList;
////import java.util.List;
////import model.User;
////import utils.ValidationUtils;
////
////public class CompanyDAO extends DBContext {
////
////    public Company getCompanyByUserID(String userID) {
////        String sql = """
////                 SELECT *
////                 FROM tb_companies
////                 WHERE user_created = ?
////                 """;
////        try {
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(1, userID);
////
////            ResultSet rs = ps.executeQuery();
////
////            if (rs.next()) {
////                return mapCompany(rs);
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return null;
////
////    }
////
////    public Company getCompanyByUserCreated(String userId) {
////        return getCompanyByUserID(userId);
////    }
////
////    private Company mapCompany(ResultSet rs)
////            throws SQLException {
////
////        Company company = new Company();
////
////        company.setCompanyId(
////                rs.getString("company_id"));
////
////        company.setUserCreated(
////                rs.getString("user_created"));
////
////        company.setCompanyName(
////                rs.getString("company_name"));
////
////        company.setTaxCode(
////                rs.getString("tax_code"));
////
////        company.setCompanySize(
////                rs.getString("company_size"));
////
////        company.setAddress(
////                rs.getString("address"));
////
////        company.setEmail(
////                rs.getString("email"));
////
////        company.setPhoneNumber(
////                rs.getString("phone_number"));
////
////        company.setDescription(
////                rs.getString("description"));
////
////        company.setLogoUrl(
////                rs.getString("logo_url"));
////
////        company.setWebsiteUrl(
////                rs.getString("website_url"));
////
////        company.setRegistrationCertificate(rs.getString("registration_certificate_url"));
////
////        company.setStatus(
////                CompanyStatus.valueOf(
////                        rs.getString("status")));
////
////        if (rs.getTimestamp("approve_at") != null) {
////            company.setApproveAt(
////                    rs.getTimestamp("approve_at")
////                            .toLocalDateTime());
////        }
////
////        if (rs.getTimestamp("created_at") != null) {
////            company.setCreatedAt(
////                    rs.getTimestamp("created_at")
////                            .toLocalDateTime());
////        }
////
////        if (rs.getTimestamp("updated_at") != null) {
////            company.setUpdatedAt(
////                    rs.getTimestamp("updated_at")
////                            .toLocalDateTime());
////        }
////
////        company.setRejectReason(
////                rs.getString("rejection_reason"));
////        company.setBanReason(
////                rs.getString("ban_reason"));
////        return company;
////    }
////
////    public boolean insertCompany(String userCreated, String companyName, String taxCode, String companySize, String address, String email, String phoneNumber, String websiteUrl, String description) {
////        String sql = """
////                     INSERT INTO tb_companies(
////                         company_id,
////                         user_created,
////                         company_name,
////                         tax_code,
////                         company_size,
////                         address,
////                         email,
////                         phone_number,
////                         description,
////                         website_url,
////                         status,
////                         created_at
////                     )
////                     VALUES(
////                         ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
////                     )
////                     """;
////        try {
////            String company_id = UUID.randomUUID().toString();
////
////            String status = "PENDING";
////
////            PreparedStatement ps = connection.prepareStatement(sql);
////            ps.setString(1, company_id);
////            ps.setString(2, userCreated);
////            ps.setString(3, companyName);
////            ps.setString(4, taxCode);
////            ps.setString(5, companySize);
////            ps.setString(6, address);
////            ps.setString(7, email);
////            ps.setString(8, phoneNumber);
////            ps.setString(9, description);
////            ps.setString(10, websiteUrl);
////            ps.setString(11, status);
////            ps.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
////            return ps.executeUpdate() > 0;
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////        return false;
////    }
////
////    public boolean updateCompany(
////            String companyId,
////            String companyName,
////            String taxCode,
////            String companySize,
////            String address,
////            String email,
////            String phoneNumber,
////            String websiteUrl,
////            String description) {
////
////        String sql = """
////                 UPDATE tb_companies
////                 SET
////                     company_name = ?,
////                     tax_code = ?,
////                     company_size = ?,
////                     address = ?,
////                     email = ?,
////                     phone_number = ?,
////                     description = ?,
////                     website_url = ?,
////                     status = ?,
////                     updated_at = ?
////                 WHERE company_id = ?
////                 """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(1, companyName);
////            ps.setString(2, taxCode);
////            ps.setString(3, companySize);
////            ps.setString(4, address);
////            ps.setString(5, email);
////            ps.setString(6, phoneNumber);
////            ps.setString(7, description);
////            ps.setString(8, websiteUrl);
////
////            // gửi duyệt lại
////            ps.setString(9, "PENDING");
////
////            ps.setTimestamp(
////                    10,
////                    Timestamp.valueOf(LocalDateTime.now())
////            );
////
////            ps.setString(11, companyId);
////
////            return ps.executeUpdate() > 0;
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public boolean updateRecruiterCompanyProfile(
////            String companyId,
////            String companyName,
////            String taxCode,
////            String companySize,
////            String address,
////            String email,
////            String phoneNumber,
////            String description,
////            String logoUrl,
////            String websiteUrl) {
////
////        String sql = """
////                 UPDATE tb_companies
////                 SET
////                     company_name = ?,
////                     tax_code = ?,
////                     company_size = ?,
////                     address = ?,
////                     email = ?,
////                     phone_number = ?,
////                     description = ?,
////                     logo_url = ?,
////                     website_url = ?,
////                     updated_at = GETDATE()
////                 WHERE company_id = ?
////                 """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(1, companyName);
////            ps.setString(2, taxCode);
////            ps.setString(3, companySize);
////            ps.setString(4, address);
////            ps.setString(5, email);
////            ps.setString(6, phoneNumber);
////            ps.setString(7, description);
////            ps.setString(8, logoUrl);
////            ps.setString(9, websiteUrl);
////            ps.setString(10, companyId);
////
////            return ps.executeUpdate() > 0;
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public List<Company> getPendingCompanies() {
////
////        List<Company> list = new ArrayList<>();
////
////        String sql = """
////                 SELECT *
////                 FROM tb_companies
////                 WHERE status = ?
////                 ORDER BY created_at DESC
////                 """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(1, CompanyStatus.PENDING.name());
////
////            ResultSet rs = ps.executeQuery();
////
////            while (rs.next()) {
////                list.add(mapCompany(rs));
////            }
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return list;
////    }
////
////    public boolean updateCompanyStatus(
////            String companyId,
////            CompanyStatus status) {
////
////        String sql = """
////                 UPDATE tb_companies
////                 SET
////                     status = ?,
////                     updated_at = ?,
////                     approve_at = ?
////                 WHERE company_id = ?
////                 """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            Timestamp now
////                    = Timestamp.valueOf(LocalDateTime.now());
////
////            ps.setString(1, status.name());
////            ps.setTimestamp(2, now);
////
////            if (status == CompanyStatus.APPROVED) {
////                ps.setTimestamp(3, now);
////            } else {
////                ps.setTimestamp(3, null);
////            }
////
////            ps.setString(4, companyId);
////
////            return ps.executeUpdate() > 0;
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public List<Company> getCompanies(
////            CompanyStatus status) {
////
////        List<Company> list = new ArrayList<>();
////
////        String sql;
////
////        if (status == null) {
////
////            sql = """
////              SELECT *
////              FROM tb_companies
////              ORDER BY created_at DESC
////              """;
////
////            try {
////
////                PreparedStatement ps
////                        = connection.prepareStatement(sql);
////
////                ResultSet rs = ps.executeQuery();
////
////                while (rs.next()) {
////                    list.add(mapCompany(rs));
////                }
////
////            } catch (SQLException e) {
////                e.printStackTrace();
////            }
////
////        } else {
////
////            sql = """
////              SELECT *
////              FROM tb_companies
////              WHERE status = ?
////              ORDER BY created_at DESC
////              """;
////
////            try {
////
////                PreparedStatement ps
////                        = connection.prepareStatement(sql);
////
////                ps.setString(1, status.name());
////
////                ResultSet rs = ps.executeQuery();
////
////                while (rs.next()) {
////                    list.add(mapCompany(rs));
////                }
////
////            } catch (SQLException e) {
////                e.printStackTrace();
////            }
////
////        }
////
////        return list;
////    }
////
////    public Company getCompanyById(String companyId) {
////
////        String sql = """
////                 SELECT *
////                 FROM tb_companies
////                 WHERE company_id = ?
////                 """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(1, companyId);
////
////            ResultSet rs = ps.executeQuery();
////
////            if (rs.next()) {
////                return mapCompany(rs);
////            }
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return null;
////    }
////
////    public boolean registerCompany(
////            String userId,
////            String companyName,
////            String taxCode,
////            String companySize,
////            String address,
////            String email,
////            String phoneNumber,
////            String websiteUrl,
////            String description,
////            String registrationCertificate) {
////
////        String sql = """
////        INSERT INTO tb_companies
////        (
////            company_id,
////            user_created,
////            company_name,
////            tax_code,
////            company_size,
////            address,
////            email,
////            phone_number,
////            description,
////            website_url,
////            registration_certificate_url,
////            status,
////            created_at
////        )
////        VALUES
////        (
////            ?,?,?,?,?,?,?,?,?,?,?,?,?
////        )
////        """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(1, UUID.randomUUID().toString());
////            ps.setString(2, userId);
////
////            ps.setString(3, companyName);
////            ps.setString(4, taxCode);
////            ps.setString(5, companySize);
////            ps.setString(6, address);
////
////            ps.setString(7, email);
////            ps.setString(8, phoneNumber);
////            ps.setString(9, description);
////
////            ps.setString(10, websiteUrl);
////            ps.setString(11, registrationCertificate);
////
////            ps.setString(12, "PENDING");
////
////            ps.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now())
////            );
////
////            return ps.executeUpdate() > 0;
////
////        } catch (SQLException e) {
////
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public boolean resubmitCompany(Company company) {
////
////        String sql = """
////    UPDATE tb_companies
////    SET
////        company_name = ?,
////        tax_code = ?,
////        email = ?,
////        phone_number = ?,
////        company_size = ?,
////        website_url = ?,
////        address = ?,
////        description = ?,
////        registration_certificate_url = ?,
////        status = ?,
////        rejection_reason = NULL,
////        updated_at = ?
////    WHERE company_id = ?
////    """;
////
////        try {
////
////            PreparedStatement ps = connection.prepareStatement(sql);
////
////            ps.setString(1, company.getCompanyName());
////            ps.setString(2, company.getTaxCode());
////            ps.setString(3, company.getEmail());
////            ps.setString(4, company.getPhoneNumber());
////            ps.setString(5, company.getCompanySize());
////            ps.setString(6, company.getWebsiteUrl());
////            ps.setString(7, company.getAddress());
////            ps.setString(8, company.getDescription());
////
////            ps.setString(9, company.getRegistrationCertificate());
////
////            ps.setString(10, CompanyStatus.PENDING.name());
////
////            ps.setTimestamp(
////                    11,
////                    Timestamp.valueOf(LocalDateTime.now())
////            );
////
////            ps.setString(
////                    12,
////                    company.getCompanyId()
////            );
////
////            return ps.executeUpdate() > 0;
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public boolean rejectCompany(
////            String companyId,
////            String reason) {
////
////        String sql = """
////        UPDATE tb_companies
////        SET
////            status = ?,
////            rejection_reason = ?,
////            updated_at = ?
////        WHERE company_id = ?
////        """;
////
////        try {
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(
////                    1,
////                    CompanyStatus.REJECTED.name()
////            );
////
////            ps.setString(2, reason);
////
////            ps.setTimestamp(
////                    3,
////                    Timestamp.valueOf(LocalDateTime.now())
////            );
////
////            ps.setString(4, companyId);
////
////            return ps.executeUpdate() > 0;
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public List<Company> getApprovedCompanies() {
////
////        List<Company> list = new ArrayList<>();
////
////        String sql = """
////        SELECT *
////        FROM tb_companies
////        WHERE status = ?
////        ORDER BY company_name
////        """;
////
////        try {
////            PreparedStatement ps = connection.prepareStatement(sql);
////
////            ps.setString(1, CompanyStatus.APPROVED.name());
////
////            ResultSet rs = ps.executeQuery();
////
////            while (rs.next()) {
////                list.add(mapCompany(rs));
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return list;
////    }
////
////    public boolean banCompany(
////            String companyId,
////            String reason) {
////
////        String sql = """
////        UPDATE tb_companies
////        SET status = ?,
////            ban_reason = ?
////        WHERE company_id = ?
////        """;
////
////        try {
////
////            PreparedStatement st
////                    = connection.prepareStatement(sql);
////
////            st.setString(
////                    1,
////                    CompanyStatus.LOCKED.name());
////
////            st.setString(
////                    2,
////                    reason);
////
////            st.setString(
////                    3,
////                    companyId);
////
////            return st.executeUpdate() > 0;
////
////        } catch (Exception e) {
////
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public boolean unbanCompany(
////            String companyId) {
////
////        String sql = """
////        UPDATE tb_companies
////        SET status = ?,
////            ban_reason = NULL
////        WHERE company_id = ?
////        """;
////
////        try {
////
////            PreparedStatement st
////                    = connection.prepareStatement(sql);
////
////            st.setString(
////                    1,
////                    CompanyStatus.APPROVED.name());
////
////            st.setString(
////                    2,
////                    companyId);
////
////            return st.executeUpdate() > 0;
////
////        } catch (Exception e) {
////
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public boolean checkExistNameCompany(String companyName) {
////
////        String sql = """
////                 SELECT company_name
////                 FROM tb_companies
////                 """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ResultSet rs = ps.executeQuery();
////
////            String inputName
////                    = ValidationUtils.normalizeCompanyName(
////                            companyName);
////
////            while (rs.next()) {
////
////                String dbName
////                        = ValidationUtils.normalizeCompanyName(
////                                rs.getString("company_name"));
////
////                if (dbName.equals(inputName)) {
////                    return true;
////                }
////            }
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    //check email tồn tại
////    public boolean checkExistEmailCompany(String email) {
////
////        String sql = """
////        SELECT 1
////        FROM tb_companies
////        WHERE email = ?
////        """;
////
////        try (PreparedStatement ps = connection.prepareStatement(sql)) {
////
////            ps.setString(1, email);
////
////            ResultSet rs = ps.executeQuery();
////            return rs.next();
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    //Check tax code tồn tại
////    public boolean checkExistTaxCodeCompany(String taxCode) {
////
////        String sql = """
////        SELECT 1
////        FROM tb_companies
////        WHERE tax_code = ?
////        """;
////
////        try (PreparedStatement ps = connection.prepareStatement(sql)) {
////
////            ps.setString(1, taxCode);
////
////            ResultSet rs = ps.executeQuery();
////            return rs.next();
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    //Check phone number tồn tại
////    public boolean checkExistPhoneNumberCompany(String phoneNumber) {
////
////        String sql = """
////        SELECT 1
////        FROM tb_companies
////        WHERE phone_number = ?
////        """;
////
////        try (PreparedStatement ps = connection.prepareStatement(sql)) {
////
////            ps.setString(1, phoneNumber);
////
////            ResultSet rs = ps.executeQuery();
////            return rs.next();
////
////        } catch (SQLException e) {
////            e.printStackTrace();
////        }
////
////        return false;
////    }
////
////    public List<Company> searchCompanies(String keyword) {
////
////        List<Company> list = new ArrayList<>();
////
////        String sql = """
////        SELECT *
////        FROM tb_companies
////        WHERE company_name LIKE ?
////        ORDER BY created_at DESC
////        """;
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(sql);
////
////            ps.setString(
////                    1,
////                    "%" + keyword + "%"
////            );
////
////            ResultSet rs = ps.executeQuery();
////
////            while (rs.next()) {
////                list.add(mapCompany(rs));
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return list;
////    }
////
////    public List<Company> searchCompanies(
////            String keyword,
////            CompanyStatus status,
////            String sort) {
////
////        List<Company> list = new ArrayList<>();
////
////        StringBuilder sql = new StringBuilder("""
////        SELECT *
////        FROM tb_companies
////        WHERE company_name LIKE ?
////        """);
////
////        if (status != null) {
////            sql.append(" AND status = ?");
////        }
////
////        switch (sort) {
////
////            case "oldest":
////
////                sql.append("""
////            ORDER BY created_at ASC
////        """);
////                break;
////
////            case "nameAsc":
////
////                sql.append("""
////            ORDER BY company_name ASC
////        """);
////                break;
////
////            case "nameDesc":
////
////                sql.append("""
////            ORDER BY company_name DESC
////        """);
////                break;
////
////            default:
////
////                sql.append("""
////            ORDER BY created_at DESC
////        """);
////        }
////
////        try {
////
////            PreparedStatement ps
////                    = connection.prepareStatement(
////                            sql.toString());
////
////            ps.setString(
////                    1,
////                    "%" + keyword + "%"
////            );
////
////            if (status != null) {
////                ps.setString(
////                        2,
////                        status.name()
////                );
////            }
////
////            ResultSet rs = ps.executeQuery();
////
////            while (rs.next()) {
////                list.add(mapCompany(rs));
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return list;
////    }
////
////    public int countCompanies(String keyword, CompanyStatus status) {
////
////        StringBuilder sql = new StringBuilder("""
////        SELECT COUNT(*)
////        FROM tb_companies
////        WHERE company_name LIKE ?
////    """);
////
////        if (status != null) {
////            sql.append(" AND status = ?");
////        }
////
////        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
////
////            ps.setString(1, "%" + keyword + "%");
////
////            if (status != null) {
////                ps.setString(2, status.name());
////            }
////
////            ResultSet rs = ps.executeQuery();
////
////            if (rs.next()) {
////                return rs.getInt(1);
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return 0;
////    }
////
////    public List<Company> searchCompanies(
////            String keyword,
////            CompanyStatus status,
////            String sort,
////            int page,
////            int pageSize) {
////
////        List<Company> list = new ArrayList<>();
////
////        StringBuilder sql = new StringBuilder("""
////        SELECT *
////        FROM tb_companies
////        WHERE company_name LIKE ?
////    """);
////
////        if (status != null) {
////            sql.append(" AND status = ?");
////        }
////
////        switch (sort) {
////            case "oldest":
////                sql.append(" ORDER BY created_at ASC ");
////                break;
////            case "nameAsc":
////                sql.append(" ORDER BY company_name ASC ");
////                break;
////            case "nameDesc":
////                sql.append(" ORDER BY company_name DESC ");
////                break;
////            default:
////                sql.append(" ORDER BY created_at DESC ");
////                break;
////        }
////
////        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ");
////
////        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
////
////            int index = 1;
////
////            ps.setString(index++, "%" + keyword + "%");
////
////            if (status != null) {
////                ps.setString(index++, status.name());
////            }
////
////            ps.setInt(index++, (page - 1) * pageSize);
////            ps.setInt(index, pageSize);
////
////            ResultSet rs = ps.executeQuery();
////
////            while (rs.next()) {
////                list.add(mapCompany(rs));
////            }
////
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////
////        return list;
////    }
////
////}
//
//package dal;
//
//import enums.Role;
//import enums.CompanyStatus;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.util.UUID;
//import model.Company;
//import dal.DBContext;
//import java.util.UUID;
//import java.sql.Timestamp;
//import java.time.LocalDateTime;
//import dal.UserDAO;
//import java.sql.Time;
//import java.util.ArrayList;
//import java.util.List;
//import model.User;
//import utils.ValidationUtils;
//
//public class CompanyDAO extends DBContext {
//
//    public Company getCompanyByUserID(String userID) {
//        String sql = """
//                 SELECT *
//                 FROM tb_companies
//                 WHERE user_created = ?
//                 """;
//        try {
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, userID);
//
//            ResultSet rs = ps.executeQuery();
//
//            if (rs.next()) {
//                return mapCompany(rs);
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return null;
//
//    }
//
//    public Company getCompanyByUserCreated(String userId) {
//        return getCompanyByUserID(userId);
//    }
//
//    private Company mapCompany(ResultSet rs)
//            throws SQLException {
//
//        Company company = new Company();
//
//        company.setCompanyId(
//                rs.getString("company_id"));
//
//        company.setUserCreated(
//                rs.getString("user_created"));
//
//        company.setCompanyName(
//                rs.getString("company_name"));
//
//        company.setTaxCode(
//                rs.getString("tax_code"));
//
//        company.setCompanySize(
//                rs.getString("company_size"));
//
//        company.setAddress(
//                rs.getString("address"));
//
//        company.setEmail(
//                rs.getString("email"));
//
//        company.setPhoneNumber(
//                rs.getString("phone_number"));
//
//        company.setDescription(
//                rs.getString("description"));
//
//        company.setLogoUrl(
//                rs.getString("logo_url"));
//
//        company.setWebsiteUrl(
//                rs.getString("website_url"));
//
//        company.setRegistrationCertificate(rs.getString("registration_certificate_url"));
//
//        company.setStatus(
//                CompanyStatus.valueOf(
//                        rs.getString("status")));
//
//        if (rs.getTimestamp("approve_at") != null) {
//            company.setApproveAt(
//                    rs.getTimestamp("approve_at")
//                            .toLocalDateTime());
//        }
//
//        if (rs.getTimestamp("created_at") != null) {
//            company.setCreatedAt(
//                    rs.getTimestamp("created_at")
//                            .toLocalDateTime());
//        }
//
//        if (rs.getTimestamp("updated_at") != null) {
//            company.setUpdatedAt(
//                    rs.getTimestamp("updated_at")
//                            .toLocalDateTime());
//        }
//
//        company.setRejectReason(
//                rs.getString("rejection_reason"));
//        company.setBanReason(
//                rs.getString("ban_reason"));
//        return company;
//    }
//
//    public boolean insertCompany(String userCreated, String companyName, String taxCode, String companySize, String address, String email, String phoneNumber, String websiteUrl, String description) {
//        String sql = """
//                     INSERT INTO tb_companies(
//                         company_id,
//                         user_created,
//                         company_name,
//                         tax_code,
//                         company_size,
//                         address,
//                         email,
//                         phone_number,
//                         description,
//                         website_url,
//                         status,
//                         created_at
//                     )
//                     VALUES(
//                         ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
//                     )
//                     """;
//        try {
//            String company_id = UUID.randomUUID().toString();
//
//            String status = "PENDING";
//
//            PreparedStatement ps = connection.prepareStatement(sql);
//            ps.setString(1, company_id);
//            ps.setString(2, userCreated);
//            ps.setString(3, companyName);
//            ps.setString(4, taxCode);
//            ps.setString(5, companySize);
//            ps.setString(6, address);
//            ps.setString(7, email);
//            ps.setString(8, phoneNumber);
//            ps.setString(9, description);
//            ps.setString(10, websiteUrl);
//            ps.setString(11, status);
//            ps.setTimestamp(12, Timestamp.valueOf(LocalDateTime.now()));
//            return ps.executeUpdate() > 0;
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
//
//    public boolean updateCompany(
//            String companyId,
//            String companyName,
//            String taxCode,
//            String companySize,
//            String address,
//            String email,
//            String phoneNumber,
//            String websiteUrl,
//            String description) {
//
//        String sql = """
//                 UPDATE tb_companies
//                 SET
//                     company_name = ?,
//                     tax_code = ?,
//                     company_size = ?,
//                     address = ?,
//                     email = ?,
//                     phone_number = ?,
//                     description = ?,
//                     website_url = ?,
//                     status = ?,
//                     updated_at = ?
//                 WHERE company_id = ?
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, companyName);
//            ps.setString(2, taxCode);
//            ps.setString(3, companySize);
//            ps.setString(4, address);
//            ps.setString(5, email);
//            ps.setString(6, phoneNumber);
//            ps.setString(7, description);
//            ps.setString(8, websiteUrl);
//
//            // gửi duyệt lại
//            ps.setString(9, "PENDING");
//
//            ps.setTimestamp(
//                    10,
//                    Timestamp.valueOf(LocalDateTime.now())
//            );
//
//            ps.setString(11, companyId);
//
//            return ps.executeUpdate() > 0;
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public boolean updateRecruiterCompanyProfile(
//            String companyId,
//            String companyName,
//            String taxCode,
//            String companySize,
//            String address,
//            String email,
//            String phoneNumber,
//            String description,
//            String logoUrl,
//            String websiteUrl,
//            String registrationCertificateUrl) {
//
//        String sql = """
//                 UPDATE tb_companies
//                 SET
//                     company_name = ?,
//                     tax_code = ?,
//                     company_size = ?,
//                     address = ?,
//                     email = ?,
//                     phone_number = ?,
//                     description = ?,
//                     logo_url = ?,
//                     website_url = ?,
//                     registration_certificate_url = ?,
//                     updated_at = GETDATE()
//                 WHERE company_id = ?
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, companyName);
//            ps.setString(2, taxCode);
//            ps.setString(3, companySize);
//            ps.setString(4, address);
//            ps.setString(5, email);
//            ps.setString(6, phoneNumber);
//            ps.setString(7, description);
//            ps.setString(8, logoUrl);
//            ps.setString(9, websiteUrl);
//            ps.setString(10, registrationCertificateUrl);
//            ps.setString(11, companyId);
//
//            return ps.executeUpdate() > 0;
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public List<Company> getPendingCompanies() {
//
//        List<Company> list = new ArrayList<>();
//
//        String sql = """
//                 SELECT *
//                 FROM tb_companies
//                 WHERE status = ?
//                 ORDER BY created_at DESC
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, CompanyStatus.PENDING.name());
//
//            ResultSet rs = ps.executeQuery();
//
//            while (rs.next()) {
//                list.add(mapCompany(rs));
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//    public boolean updateCompanyStatus(
//            String companyId,
//            CompanyStatus status) {
//
//        String sql = """
//                 UPDATE tb_companies
//                 SET
//                     status = ?,
//                     updated_at = ?,
//                     approve_at = ?
//                 WHERE company_id = ?
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            Timestamp now
//                    = Timestamp.valueOf(LocalDateTime.now());
//
//            ps.setString(1, status.name());
//            ps.setTimestamp(2, now);
//
//            if (status == CompanyStatus.APPROVED) {
//                ps.setTimestamp(3, now);
//            } else {
//                ps.setTimestamp(3, null);
//            }
//
//            ps.setString(4, companyId);
//
//            return ps.executeUpdate() > 0;
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public List<Company> getCompanies(
//            CompanyStatus status) {
//
//        List<Company> list = new ArrayList<>();
//
//        String sql;
//
//        if (status == null) {
//
//            sql = """
//              SELECT *
//              FROM tb_companies
//              ORDER BY created_at DESC
//              """;
//
//            try {
//
//                PreparedStatement ps
//                        = connection.prepareStatement(sql);
//
//                ResultSet rs = ps.executeQuery();
//
//                while (rs.next()) {
//                    list.add(mapCompany(rs));
//                }
//
//            } catch (SQLException e) {
//                e.printStackTrace();
//            }
//
//        } else {
//
//            sql = """
//              SELECT *
//              FROM tb_companies
//              WHERE status = ?
//              ORDER BY created_at DESC
//              """;
//
//            try {
//
//                PreparedStatement ps
//                        = connection.prepareStatement(sql);
//
//                ps.setString(1, status.name());
//
//                ResultSet rs = ps.executeQuery();
//
//                while (rs.next()) {
//                    list.add(mapCompany(rs));
//                }
//
//            } catch (SQLException e) {
//                e.printStackTrace();
//            }
//
//        }
//
//        return list;
//    }
//
//    public Company getCompanyById(String companyId) {
//
//        String sql = """
//                 SELECT *
//                 FROM tb_companies
//                 WHERE company_id = ?
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, companyId);
//
//            ResultSet rs = ps.executeQuery();
//
//            if (rs.next()) {
//                return mapCompany(rs);
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return null;
//    }
//
//    public boolean registerCompany(
//            String userId,
//            String companyName,
//            String taxCode,
//            String companySize,
//            String address,
//            String email,
//            String phoneNumber,
//            String websiteUrl,
//            String description,
//            String registrationCertificate) {
//
//        String sql = """
//        INSERT INTO tb_companies
//        (
//            company_id,
//            user_created,
//            company_name,
//            tax_code,
//            company_size,
//            address,
//            email,
//            phone_number,
//            description,
//            website_url,
//            registration_certificate_url,
//            status,
//            created_at
//        )
//        VALUES
//        (
//            ?,?,?,?,?,?,?,?,?,?,?,?,?
//        )
//        """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, UUID.randomUUID().toString());
//            ps.setString(2, userId);
//
//            ps.setString(3, companyName);
//            ps.setString(4, taxCode);
//            ps.setString(5, companySize);
//            ps.setString(6, address);
//
//            ps.setString(7, email);
//            ps.setString(8, phoneNumber);
//            ps.setString(9, description);
//
//            ps.setString(10, websiteUrl);
//            ps.setString(11, registrationCertificate);
//
//            ps.setString(12, "PENDING");
//
//            ps.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now())
//            );
//
//            return ps.executeUpdate() > 0;
//
//        } catch (SQLException e) {
//
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public boolean resubmitCompany(Company company) {
//
//        String sql = """
//    UPDATE tb_companies
//    SET
//        company_name = ?,
//        tax_code = ?,
//        email = ?,
//        phone_number = ?,
//        company_size = ?,
//        website_url = ?,
//        address = ?,
//        description = ?,
//        registration_certificate_url = ?,
//        status = ?,
//        rejection_reason = NULL,
//        updated_at = ?
//    WHERE company_id = ?
//    """;
//
//        try {
//
//            PreparedStatement ps = connection.prepareStatement(sql);
//
//            ps.setString(1, company.getCompanyName());
//            ps.setString(2, company.getTaxCode());
//            ps.setString(3, company.getEmail());
//            ps.setString(4, company.getPhoneNumber());
//            ps.setString(5, company.getCompanySize());
//            ps.setString(6, company.getWebsiteUrl());
//            ps.setString(7, company.getAddress());
//            ps.setString(8, company.getDescription());
//
//            ps.setString(9, company.getRegistrationCertificate());
//
//            ps.setString(10, CompanyStatus.PENDING.name());
//
//            ps.setTimestamp(
//                    11,
//                    Timestamp.valueOf(LocalDateTime.now())
//            );
//
//            ps.setString(
//                    12,
//                    company.getCompanyId()
//            );
//
//            return ps.executeUpdate() > 0;
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public boolean rejectCompany(
//            String companyId,
//            String reason) {
//
//        String sql = """
//        UPDATE tb_companies
//        SET
//            status = ?,
//            rejection_reason = ?,
//            updated_at = ?
//        WHERE company_id = ?
//        """;
//
//        try {
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(
//                    1,
//                    CompanyStatus.REJECTED.name()
//            );
//
//            ps.setString(2, reason);
//
//            ps.setTimestamp(
//                    3,
//                    Timestamp.valueOf(LocalDateTime.now())
//            );
//
//            ps.setString(4, companyId);
//
//            return ps.executeUpdate() > 0;
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public List<Company> getApprovedCompanies() {
//
//        List<Company> list = new ArrayList<>();
//
//        String sql = """
//        SELECT *
//        FROM tb_companies
//        WHERE status = ?
//        ORDER BY company_name
//        """;
//
//        try {
//            PreparedStatement ps = connection.prepareStatement(sql);
//
//            ps.setString(1, CompanyStatus.APPROVED.name());
//
//            ResultSet rs = ps.executeQuery();
//
//            while (rs.next()) {
//                list.add(mapCompany(rs));
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//    public boolean banCompany(
//            String companyId,
//            String reason) {
//
//        String sql = """
//        UPDATE tb_companies
//        SET status = ?,
//            ban_reason = ?
//        WHERE company_id = ?
//        """;
//
//        try {
//
//            PreparedStatement st
//                    = connection.prepareStatement(sql);
//
//            st.setString(
//                    1,
//                    CompanyStatus.LOCKED.name());
//
//            st.setString(
//                    2,
//                    reason);
//
//            st.setString(
//                    3,
//                    companyId);
//
//            return st.executeUpdate() > 0;
//
//        } catch (Exception e) {
//
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public boolean unbanCompany(
//            String companyId) {
//
//        String sql = """
//        UPDATE tb_companies
//        SET status = ?,
//            ban_reason = NULL
//        WHERE company_id = ?
//        """;
//
//        try {
//
//            PreparedStatement st
//                    = connection.prepareStatement(sql);
//
//            st.setString(
//                    1,
//                    CompanyStatus.APPROVED.name());
//
//            st.setString(
//                    2,
//                    companyId);
//
//            return st.executeUpdate() > 0;
//
//        } catch (Exception e) {
//
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public boolean checkExistNameCompany(String companyName) {
//
//        String sql = """
//                 SELECT company_name
//                 FROM tb_companies
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ResultSet rs = ps.executeQuery();
//
//            String inputName
//                    = ValidationUtils.normalizeCompanyName(
//                            companyName);
//
//            while (rs.next()) {
//
//                String dbName
//                        = ValidationUtils.normalizeCompanyName(
//                                rs.getString("company_name"));
//
//                if (dbName.equals(inputName)) {
//                    return true;
//                }
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    //check email tồn tại
//    public boolean checkExistEmailCompany(String email) {
//
//        String sql = """
//        SELECT 1
//        FROM tb_companies
//        WHERE email = ?
//        """;
//
//        try (PreparedStatement ps = connection.prepareStatement(sql)) {
//
//            ps.setString(1, email);
//
//            ResultSet rs = ps.executeQuery();
//            return rs.next();
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    //Check tax code tồn tại
//    public boolean checkExistTaxCodeCompany(String taxCode) {
//
//        String sql = """
//        SELECT 1
//        FROM tb_companies
//        WHERE tax_code = ?
//        """;
//
//        try (PreparedStatement ps = connection.prepareStatement(sql)) {
//
//            ps.setString(1, taxCode);
//
//            ResultSet rs = ps.executeQuery();
//            return rs.next();
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    //Check phone number tồn tại
//    public boolean checkExistPhoneNumberCompany(String phoneNumber) {
//
//        String sql = """
//        SELECT 1
//        FROM tb_companies
//        WHERE phone_number = ?
//        """;
//
//        try (PreparedStatement ps = connection.prepareStatement(sql)) {
//
//            ps.setString(1, phoneNumber);
//
//            ResultSet rs = ps.executeQuery();
//            return rs.next();
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return false;
//    }
//
//    public List<Company> searchCompanies(String keyword) {
//
//        List<Company> list = new ArrayList<>();
//
//        String sql = """
//        SELECT *
//        FROM tb_companies
//        WHERE company_name LIKE ?
//        ORDER BY created_at DESC
//        """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(
//                    1,
//                    "%" + keyword + "%"
//            );
//
//            ResultSet rs = ps.executeQuery();
//
//            while (rs.next()) {
//                list.add(mapCompany(rs));
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//    public List<Company> searchCompanies(
//            String keyword,
//            CompanyStatus status,
//            String sort) {
//
//        List<Company> list = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//        SELECT *
//        FROM tb_companies
//        WHERE company_name LIKE ?
//        """);
//
//        if (status != null) {
//            sql.append(" AND status = ?");
//        }
//
//        switch (sort) {
//
//            case "oldest":
//
//                sql.append("""
//            ORDER BY created_at ASC
//        """);
//                break;
//
//            case "nameAsc":
//
//                sql.append("""
//            ORDER BY company_name ASC
//        """);
//                break;
//
//            case "nameDesc":
//
//                sql.append("""
//            ORDER BY company_name DESC
//        """);
//                break;
//
//            default:
//
//                sql.append("""
//            ORDER BY created_at DESC
//        """);
//        }
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(
//                            sql.toString());
//
//            ps.setString(
//                    1,
//                    "%" + keyword + "%"
//            );
//
//            if (status != null) {
//                ps.setString(
//                        2,
//                        status.name()
//                );
//            }
//
//            ResultSet rs = ps.executeQuery();
//
//            while (rs.next()) {
//                list.add(mapCompany(rs));
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//    public int countCompanies(String keyword, CompanyStatus status) {
//
//        StringBuilder sql = new StringBuilder("""
//        SELECT COUNT(*)
//        FROM tb_companies
//        WHERE company_name LIKE ?
//    """);
//
//        if (status != null) {
//            sql.append(" AND status = ?");
//        }
//
//        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
//
//            ps.setString(1, "%" + keyword + "%");
//
//            if (status != null) {
//                ps.setString(2, status.name());
//            }
//
//            ResultSet rs = ps.executeQuery();
//
//            if (rs.next()) {
//                return rs.getInt(1);
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return 0;
//    }
//
//    public List<Company> searchCompanies(
//            String keyword,
//            CompanyStatus status,
//            String sort,
//            int page,
//            int pageSize) {
//
//        List<Company> list = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//        SELECT *
//        FROM tb_companies
//        WHERE company_name LIKE ?
//    """);
//
//        if (status != null) {
//            sql.append(" AND status = ?");
//        }
//
//        switch (sort) {
//            case "oldest":
//                sql.append(" ORDER BY created_at ASC ");
//                break;
//            case "nameAsc":
//                sql.append(" ORDER BY company_name ASC ");
//                break;
//            case "nameDesc":
//                sql.append(" ORDER BY company_name DESC ");
//                break;
//            default:
//                sql.append(" ORDER BY created_at DESC ");
//                break;
//        }
//
//        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ");
//
//        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {
//
//            int index = 1;
//
//            ps.setString(index++, "%" + keyword + "%");
//
//            if (status != null) {
//                ps.setString(index++, status.name());
//            }
//
//            ps.setInt(index++, (page - 1) * pageSize);
//            ps.setInt(index, pageSize);
//
//            ResultSet rs = ps.executeQuery();
//
//            while (rs.next()) {
//                list.add(mapCompany(rs));
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return list;
//    }
//
//}
//>>>>>>> 125dab9beccba3885d9f7d488e10a8913eaef359
