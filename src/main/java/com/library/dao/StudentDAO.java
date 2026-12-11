package com.library.dao;

import com.library.database.DBConnection;
import com.library.model.Student;
import java.sql.*;
import java.util.*;

public class StudentDAO {
    public List<Student> getAll(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE student_id LIKE ? OR name LIKE ? OR department LIKE ? OR phone LIKE ? ORDER BY name";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Student(rs.getString("student_id"), rs.getString("name"),
                    rs.getString("department"), rs.getString("phone"), rs.getString("email")));
            }
        }
        return list;
    }

    public void save(Student s, boolean update) throws SQLException {
        String sql = update
            ? "UPDATE students SET name=?, department=?, phone=?, email=? WHERE student_id=?"
            : "INSERT INTO students(name,department,phone,email,student_id) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName()); ps.setString(2, s.getDepartment());
            ps.setString(3, s.getPhone()); ps.setString(4, s.getEmail()); ps.setString(5, s.getId());
            if (ps.executeUpdate() == 0 && update) throw new SQLException("Student ID not found.");
        }
    }

    public void delete(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE student_id=?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Student not found.");
        }
    }
}
