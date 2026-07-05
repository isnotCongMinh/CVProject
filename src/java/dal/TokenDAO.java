//
//package dal;
//
//import dal.DBContext;
//import enums.Role;
//import enums.UserStatus;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.sql.Timestamp;
//import java.sql.Types;
//import java.time.LocalDateTime;
//import java.util.UUID;
//import model.Candidate;
//import model.Token;
//import model.User;
//
//public class TokenDAO extends DBContext {
//
//    public boolean insertToken(
//            String token,
//            String companyId,
//            String userId,
//            Timestamp expiredAt) {
//
//        String sql = """
//                 INSERT INTO tb_tokens
//                 (
//                    token,
//                    companyId,
//                    userId,
//                    expiredAt,
//                    used
//                 )
//                 VALUES
//                 (
//                    ?,?,?,?,0
//                 )
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, token);
//            ps.setString(2, companyId);
//            ps.setString(3, userId);
//            ps.setTimestamp(4, expiredAt);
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
//    public Token getToken(String tokenValue) {
//
//        String sql = """
//                 SELECT *
//                 FROM tb_tokens
//                 WHERE token = ?
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, tokenValue);
//
//            ResultSet rs
//                    = ps.executeQuery();
//
//            if (rs.next()) {
//
//                Token token
//                        = new Token();
//
//                token.setToken(
//                        rs.getString("token")
//                );
//
//                token.setCompanyId(
//                        rs.getString("companyId")
//                );
//
//                token.setUserId(
//                        rs.getString("userId")
//                );
//
//                token.setExpiredAt(
//                        rs.getTimestamp("expiredAt")
//                                .toLocalDateTime()
//                );
//
//                token.setUsed(
//                        rs.getBoolean("used")
//                );
//
//                return token;
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return null;
//    }
//
//    public void markUsed(String tokenValue) {
//
//        String sql = """
//                 UPDATE tb_tokens
//                 SET used = 1
//                 WHERE token = ?
//                 """;
//
//        try {
//
//            PreparedStatement ps
//                    = connection.prepareStatement(sql);
//
//            ps.setString(1, tokenValue);
//
//            ps.executeUpdate();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//}
