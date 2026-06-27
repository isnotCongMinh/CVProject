package dal.wishlist;

import dal.DAO;
import java.sql.*;
import java.util.UUID;
import model.User;

public class WishListDAO extends DAO {

    public boolean checkAddToWishlist(User user, String jobId) {
        boolean added = false;
        if (user == null || jobId == null || jobId.isBlank()) {
            return false;
        }
        String sql = """
                    select count(*) as added 
                    from tb_wishlists w 
                    where w.user_id = ? and w.job_id = ?;
                """;

        try {
            int index = 1;
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(index++, user.getUserId());
            ps.setString(index++, jobId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                if (rs.getInt("added") > 0) {
                    added = true;
                }
            }
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Kiểm tra giữ liệu", e);
        }
        return added;
    }

    public void removeWishList(String userId, String jobId) {
        String sql = """
                    DELETE FROM [tb_wishlists] WHERE [user_id] = ? and [job_id] = ?
                """;

        try {
            int index = 1;
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(index++, userId);
            ps.setString(index++, jobId);
            ps.execute();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể xóa khỏi wishlist", e);
        }
    }

    public void addWishList(String userId, String jobId) {
        String sql = """
                    INSERT INTO [tb_wishlists]
                               ([wishlist_id]
                               ,[user_id]
                               ,[job_id])
                         VALUES (?, ?, ?)
                """;

        try {
            int index = 1;
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(index++, UUID.randomUUID().toString());
            ps.setString(index++, userId);
            ps.setString(index++, jobId);
            ps.execute();
        } catch (SQLException e) {
            status = e.getMessage();
            throw new IllegalArgumentException("Không thể thêm vào wishlist", e);
        }
    }

}
