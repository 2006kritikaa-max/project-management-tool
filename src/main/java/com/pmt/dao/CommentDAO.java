package com.pmt.dao;

import com.pmt.model.Comment;
import com.pmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Comment CRUD operations.
 */
public class CommentDAO {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    public boolean addComment(Comment comment) throws SQLException {
        String sql = "INSERT INTO Comments (task_id, user_id, content) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, comment.getTaskId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());
            return ps.executeUpdate() > 0;
        }
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public List<Comment> getCommentsByTask(int taskId) throws SQLException {
        List<Comment> comments = new ArrayList<>();
        String sql = "SELECT c.*, u.username FROM Comments c "
                   + "JOIN Users u ON c.user_id = u.user_id "
                   + "WHERE c.task_id = ? ORDER BY c.created_at ASC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comment c = new Comment();
                    c.setCommentId(rs.getInt("comment_id"));
                    c.setTaskId(rs.getInt("task_id"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setContent(rs.getString("content"));
                    c.setCreatedAt(rs.getTimestamp("created_at"));
                    c.setUsername(rs.getString("username"));
                    comments.add(c);
                }
            }
        }
        return comments;
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteComment(int commentId) throws SQLException {
        String sql = "DELETE FROM Comments WHERE comment_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, commentId);
            return ps.executeUpdate() > 0;
        }
    }
}
