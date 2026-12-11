package com.library.dao;

import com.library.database.DBConnection;
import java.sql.*;

public class DashboardDAO {
    public int count(String table, String condition) throws SQLException {
        // Table and condition are internal fixed values supplied by this class only.
        String sql = "SELECT COUNT(*) FROM " + table + (condition == null ? "" : " WHERE " + condition);
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next(); return rs.getInt(1);
        }
    }
    public int totalAvailableCopies() throws SQLException {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(available),0) FROM books")) {
            rs.next(); return rs.getInt(1);
        }
    }
}
