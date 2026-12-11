package com.library.dao;

import com.library.database.DBConnection;
import com.library.model.Book;
import java.sql.*;
import java.util.*;

public class BookDAO {
    public List<Book> getAll(String keyword) throws SQLException {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE book_id LIKE ? OR title LIKE ? OR author LIKE ? OR category LIKE ? ORDER BY title";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String k = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Book(rs.getString("book_id"), rs.getString("title"),
                    rs.getString("author"), rs.getString("category"), rs.getInt("quantity"), rs.getInt("available")));
            }
        }
        return list;
    }

    public void save(Book b, boolean update) throws SQLException {
        String sql = update
            ? "UPDATE books SET title=?, author=?, category=?, quantity=?, available=? WHERE book_id=?"
            : "INSERT INTO books(title,author,category,quantity,available,book_id) VALUES(?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            int borrowed = b.getQuantity() - b.getAvailable();
            ps.setString(1, b.getTitle()); ps.setString(2, b.getAuthor());
            ps.setString(3, b.getCategory()); ps.setInt(4, b.getQuantity());
            ps.setInt(5, b.getQuantity() - borrowed); ps.setString(6, b.getBookId());
            if (update) {
                // Preserve the number of copies currently on loan.
                ps.setInt(5, b.getAvailable());
                if (b.getQuantity() < borrowed) throw new SQLException("Quantity cannot be less than the number of issued copies.");
            }
            if (ps.executeUpdate() == 0 && update) throw new SQLException("Book ID not found.");
        }
    }

    public void delete(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM books WHERE book_id=?")) {
            ps.setString(1, id);
            if (ps.executeUpdate() == 0) throw new SQLException("Book not found.");
        }
    }
}
