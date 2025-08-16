package dao;

import database.DatabaseHelper;
import utils.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public boolean usernameExists(String username) throws Exception {
        String sql = "SELECT 1 FROM Users WHERE username = ?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean createUser(String username, String rawPassword) throws Exception {
        String sql = "INSERT INTO Users(username, passwordHash) VALUES (?, ?)";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, PasswordUtil.sha256(rawPassword));
            return ps.executeUpdate() > 0;
        }
    }

    /** Return true if login successfully */ 
    public boolean checkLogin(String username, String rawPassword) throws Exception {
        String sql = "SELECT passwordHash FROM Users WHERE username = ?";
        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String stored = rs.getString("passwordHash");
                return PasswordUtil.match(rawPassword, stored);
            }
        }
    }
}