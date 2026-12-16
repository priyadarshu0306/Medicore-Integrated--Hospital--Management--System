package dao;

import java.sql.*;
import model.User;
import util.DBConnection;
import util.PasswordUtil;

/** Database operations for the `users` table. */
public class UserDAO {

    /** Returns the User if username/password match, otherwise null. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, role FROM users WHERE username = ? AND password_hash = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new User(rs.getInt(1), rs.getString(2), rs.getString(3));
            }
        }
        return null;
    }
}
