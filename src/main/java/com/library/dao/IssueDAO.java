package com.library.dao;

import com.library.database.DBConnection;
import com.library.model.IssueRecord;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class IssueDAO {
    public void issue(String studentId, String bookId, LocalDate dueDate) throws SQLException {
        String checkStudent = "SELECT student_id FROM students WHERE student_id=?";
        String checkBook = "SELECT available FROM books WHERE book_id=? FOR UPDATE";
        String insert = "INSERT INTO issue_records(student_id,book_id,issue_date,due_date,status) VALUES(?,?,?,?, 'ISSUED')";
        String update = "UPDATE books SET available=available-1 WHERE book_id=? AND available>0";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(checkStudent)) {
                    ps.setString(1, studentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next())
                            throw new SQLException("Student ID does not exist.");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(checkBook)) {
                    ps.setString(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next())
                            throw new SQLException("Book ID does not exist.");
                        if (rs.getInt("available") < 1)
                            throw new SQLException("No copies of this book are currently available.");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setString(1, bookId);
                    if (ps.executeUpdate() != 1)
                        throw new SQLException("Could not update book availability.");
                }
                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setString(1, studentId);
                    ps.setString(2, bookId);
                    ps.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setDate(4, java.sql.Date.valueOf(dueDate));
                    ps.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException se)
                    throw se;
                throw new SQLException(ex);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<IssueRecord> getRecords(String keyword, boolean activeOnly) throws SQLException {
        List<IssueRecord> list = new ArrayList<>();
        String sql = "SELECT i.*, s.name student_name, b.title book_title FROM issue_records i " +
                "JOIN students s ON i.student_id=s.student_id JOIN books b ON i.book_id=b.book_id " +
                "WHERE (i.student_id LIKE ? OR s.name LIKE ? OR i.book_id LIKE ? OR b.title LIKE ?) " +
                (activeOnly ? "AND i.status='ISSUED' " : "") + "ORDER BY i.issue_id DESC";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 4; i++)
                ps.setString(i, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date returned = rs.getDate("return_date");
                    list.add(new IssueRecord(rs.getInt("issue_id"), rs.getString("student_id"),
                            rs.getString("student_name"),
                            rs.getString("book_id"), rs.getString("book_title"), rs.getDate("issue_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(), returned == null ? null : returned.toLocalDate(),
                            rs.getString("status")));
                }
            }
        }
        return list;
    }

    public void returnBook(int issueId) throws SQLException {
        String select = "SELECT book_id FROM issue_records WHERE issue_id=? AND status='ISSUED' FOR UPDATE";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String bookId;
                try (PreparedStatement ps = con.prepareStatement(select)) {
                    ps.setInt(1, issueId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next())
                            throw new SQLException("Active issue record not found.");
                        bookId = rs.getString("book_id");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE issue_records SET status='RETURNED', return_date=? WHERE issue_id=?")) {
                    ps.setDate(1, java.sql.Date.valueOf(LocalDate.now()));
                    ps.setInt(2, issueId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con
                        .prepareStatement("UPDATE books SET available=available+1 WHERE book_id=?")) {
                    ps.setString(1, bookId);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException se)
                    throw se;
                throw new SQLException(ex);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public int countActive() throws SQLException {
        try (Connection con = DBConnection.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM issue_records WHERE status='ISSUED'")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
