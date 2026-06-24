package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import enums.AiPackageFeature;
import enums.AiPackageStatus;
import java.util.ArrayList;
import java.util.List;
import model.AiPackage;

public class PackageDAO extends DBContext {

    public List<AiPackage> getAllPackages() {
        return searchPackages(null, null, null, "newest");
    }

    public boolean existsPackageName(String name) {

        String sql = """
        SELECT 1
        FROM tb_ai_packages
        WHERE name = ?
    """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setString(1, name);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean existsPackageNameByFeature(String name, String feature) {
        String sql = """
        SELECT 1
        FROM tb_ai_packages
        WHERE LOWER(name) = LOWER(?)
          AND LOWER(features) = LOWER(?)
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, feature);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean existsPackageNameExceptId(
            String name,
            String packageId) {

        String sql = """
        SELECT 1
        FROM tb_ai_packages
        WHERE name = ?
        AND package_id <> ?
    """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, packageId);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean existsPackageNameByFeatureExceptId(
            String name,
            String feature,
            String packageId) {

        String sql = """
        SELECT 1
        FROM tb_ai_packages
        WHERE LOWER(name) = LOWER(?)
          AND LOWER(features) = LOWER(?)
          AND package_id <> ?
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, feature);
            ps.setString(3, packageId);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private AiPackage mapPackage(ResultSet rs)
            throws SQLException {

        AiPackage p = new AiPackage();

        p.setPackageId(rs.getString("package_id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getFloat("price"));
        p.setDurationMonths(rs.getInt("duration_months"));

        p.setFeatures(
                AiPackageFeature.valueOf(
                        rs.getString("features").toUpperCase()
                )
        );

        p.setPackageGroup(rs.getString("package_group"));

        p.setDescription(rs.getString("description"));

        p.setStatus(
                AiPackageStatus.valueOf(
                        rs.getString("status").toUpperCase()
                )
        );

        if (rs.getTimestamp("created_at") != null) {
            p.setCreatedAt(
                    rs.getTimestamp("created_at")
                            .toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            p.setUpdatedAt(
                    rs.getTimestamp("updated_at")
                            .toLocalDateTime()
            );
        }

        return p;
    }

    public List<AiPackage> searchPackages(
            String keyword,
            String feature,
            String status,
            String sort) {

        List<AiPackage> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
        SELECT *
        FROM tb_ai_packages
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        // Search theo tên
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }

        // Candidate / Recruiter
        if (feature != null && !feature.trim().isEmpty()) {
            sql.append(" AND features = ? ");
            params.add(feature.toLowerCase());
        }

        // Active / Inactive
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ? ");
            params.add(status.toLowerCase());
        }

        // Sort
        if (sort == null || sort.isEmpty()) {
            sort = "newest";
        }

        switch (sort) {

            case "oldest":
                sql.append(" ORDER BY created_at ASC ");
                break;

            case "nameAsc":
                sql.append(" ORDER BY name ASC ");
                break;

            case "nameDesc":
                sql.append(" ORDER BY name DESC ");
                break;

            case "priceAsc":
                sql.append(" ORDER BY price ASC ");
                break;

            case "priceDesc":
                sql.append(" ORDER BY price DESC ");
                break;

            default:
                sql.append(" ORDER BY created_at DESC ");
                break;
        }

        try (
                PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                list.add(mapPackage(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public AiPackage getPackageById(String packageId) {

        String sql = """
                 SELECT *
                 FROM tb_ai_packages
                 WHERE package_id = ?
                 """;

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, packageId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                AiPackage p = new AiPackage();

                p.setPackageId(rs.getString("package_id"));
                p.setName(rs.getString("name"));
                p.setPrice(rs.getFloat("price"));
                p.setDurationMonths(rs.getInt("duration_months"));

                p.setFeatures(
                        AiPackageFeature.valueOf(
                                rs.getString("features").toUpperCase()
                        )
                );

                p.setPackageGroup(rs.getString("package_group"));

                p.setDescription(rs.getString("description"));

                p.setStatus(
                        AiPackageStatus.valueOf(
                                rs.getString("status").toUpperCase()
                        )
                );

                return p;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean insertPackage(AiPackage p) {

        String sql = """
             INSERT INTO tb_ai_packages
             (
                 package_id,
                 name,
                 price,
                 duration_months,
                 features,
                 package_group,
                 description,
                 status,
                 created_at,
                 updated_at
             )
             VALUES
             (
                 ?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), GETDATE()
             )
             """;

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, p.getPackageId());
            ps.setString(2, p.getName());
            ps.setFloat(3, p.getPrice());
            ps.setInt(4, p.getDurationMonths());
            ps.setString(5, p.getFeatures().getValue());
            ps.setString(6, p.getPackageGroup());
            ps.setString(7, p.getDescription());
            ps.setString(8, p.getStatus().getValue());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updatePackage(AiPackage p) {

        String sql = """
                 UPDATE tb_ai_packages
                          SET
                              name = ?,
                              price = ?,
                              duration_months = ?,
                              features = ?,
                              package_group = ?,
                              description = ?,
                              status = ?,
                              updated_at = GETDATE()
                          WHERE package_id = ?
                 """;

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, p.getName());
            ps.setFloat(2, p.getPrice());
            ps.setInt(3, p.getDurationMonths());
            ps.setString(4, p.getFeatures().getValue());
            ps.setString(5, p.getPackageGroup());
            ps.setString(6, p.getDescription());
            ps.setString(7, p.getStatus().getValue());
            ps.setString(8, p.getPackageId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean isPackageBeingUsed(String packageId) {

        String sql = """
        SELECT 1
        FROM tb_candidate_package
        WHERE package_id = ?
          AND status = 'ACTIVE'
          AND expired_at > GETDATE()

        UNION

        SELECT 1
        FROM tb_recruiter_package
        WHERE package_id = ?
          AND status = 'ACTIVE'
          AND expired_at > GETDATE()
    """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, packageId);
            ps.setString(2, packageId);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deletePackage(String packageId) {

        String sql = """
                 UPDATE tb_ai_packages
                 SET status = 'inactive',
                     updated_at = GETDATE()
                 WHERE package_id = ?
                 """;

        try {
            PreparedStatement ps = connection.prepareStatement(sql);

            ps.setString(1, packageId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public int countPackages() {
        String sql = "SELECT COUNT(*) FROM tb_ai_packages";

        try {
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public boolean activatePackage(String packageId) {

        String sql = """
        UPDATE tb_ai_packages
        SET status = 'active',
            updated_at = GETDATE()
        WHERE package_id = ?
    """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setString(1, packageId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<AiPackage> getActivePackagesByFeature(
            AiPackageFeature feature) {

        List<AiPackage> list = new ArrayList<>();

        String sql = """
        SELECT *
        FROM tb_ai_packages
        WHERE status = ?
        AND features = ?
        ORDER BY price ASC
        """;

        try {

            PreparedStatement ps
                    = connection.prepareStatement(sql);

            ps.setString(
                    1,
                    AiPackageStatus.ACTIVE.getValue()
            );

            ps.setString(
                    2,
                    feature.getValue()
            );

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapPackage(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int countPackages(String keyword, String feature, String status) {

        StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*)
        FROM tb_ai_packages
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }

        if (feature != null && !feature.trim().isEmpty()) {
            sql.append(" AND features = ? ");
            params.add(feature.toLowerCase());
        }

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ? ");
            params.add(status.toLowerCase());
        }

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<AiPackage> searchPackages(
            String keyword,
            String feature,
            String status,
            String sort,
            int page,
            int pageSize) {

        List<AiPackage> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
        SELECT *
        FROM tb_ai_packages
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }

        if (feature != null && !feature.trim().isEmpty()) {
            sql.append(" AND features = ? ");
            params.add(feature.toLowerCase());
        }

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND status = ? ");
            params.add(status.toLowerCase());
        }

        if (sort == null || sort.isEmpty()) {
            sort = "newest";
        }

        switch (sort) {
            case "oldest":
                sql.append(" ORDER BY created_at ASC ");
                break;
            case "nameAsc":
                sql.append(" ORDER BY name ASC ");
                break;
            case "nameDesc":
                sql.append(" ORDER BY name DESC ");
                break;
            case "priceAsc":
                sql.append(" ORDER BY price ASC ");
                break;
            case "priceDesc":
                sql.append(" ORDER BY price DESC ");
                break;
            default:
                sql.append(" ORDER BY created_at DESC ");
                break;
        }

        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY ");

        try (PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            int index = 1;

            for (Object param : params) {
                ps.setObject(index++, param);
            }

            ps.setInt(index++, (page - 1) * pageSize);
            ps.setInt(index, pageSize);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapPackage(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

}
