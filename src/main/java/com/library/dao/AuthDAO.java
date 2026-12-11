package com.library.dao;

import com.library.database.DBConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public class AuthDAO {
    public boolean login(String username, String password) throws Exception {
        String sql = "SELECT password_hash FROM admin WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                return MessageDigest.isEqual(
                    rs.getString("password_hash").getBytes(StandardCharsets.UTF_8),
                    sha256(password).getBytes(StandardCharsets.UTF_8)
                );
            }
        }
    }

    private String sha256(String value) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8));
        StringBuilder out = new StringBuilder();
        for (byte b : hash) out.append(String.format("%02x", b));
        return out.toString();
    }
}
