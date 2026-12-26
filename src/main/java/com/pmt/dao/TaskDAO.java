package com.pmt.dao;

import com.pmt.model.Task;
import com.pmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Task CRUD operations.
 */
public class TaskDAO {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    public boolean addTask(Task task) throws SQLException {
        String sql = "INSERT INTO Tasks (project_id, title, description, assigned_to, status, priority, due_date) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql,
                                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, task.getProjectId());
            ps.setString(2, task.getTitle());
            ps.setString(3, task.getDescription());
            ps.setInt(4, task.getAssignedTo());
            ps.setString(5, task.getStatus().name());
            ps.setString(6, task.getPriority().name());
            ps.setDate(7, task.getDueDate());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) task.setTaskId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public Task getTaskById(int taskId) throws SQLException {
        String sql = "SELECT * FROM Tasks WHERE task_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, taskId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Task> getTasksByProject(int projectId) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM Tasks WHERE project_id = ? ORDER BY priority DESC, due_date ASC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tasks.add(mapRow(rs));
            }
        }
        return tasks;
    }

    public List<Task> getTasksByUser(int userId) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM Tasks WHERE assigned_to = ? ORDER BY due_date ASC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) tasks.add(mapRow(rs));
            }
        }
        return tasks;
    }

    public List<Task> getAllTasks() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM Tasks ORDER BY created_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) tasks.add(mapRow(rs));
        }
        return tasks;
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public boolean updateTask(Task task) throws SQLException {
        String sql = "UPDATE Tasks SET title=?, description=?, assigned_to=?, status=?, priority=?, due_date=? "
                   + "WHERE task_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, task.getTitle());
            ps.setString(2, task.getDescription());
            ps.setInt(3, task.getAssignedTo());
            ps.setString(4, task.getStatus().name());
            ps.setString(5, task.getPriority().name());
            ps.setDate(6, task.getDueDate());
            ps.setInt(7, task.getTaskId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTaskStatus(int taskId, Task.Status newStatus) throws SQLException {
        String sql = "UPDATE Tasks SET status=? WHERE task_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, newStatus.name());
            ps.setInt(2, taskId);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteTask(int taskId) throws SQLException {
        String sql = "DELETE FROM Tasks WHERE task_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, taskId);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── HELPER ───────────────────────────────────────────────────────────────

    private Task mapRow(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setTaskId(rs.getInt("task_id"));
        t.setProjectId(rs.getInt("project_id"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setAssignedTo(rs.getInt("assigned_to"));
        t.setStatus(Task.Status.valueOf(rs.getString("status")));
        t.setPriority(Task.Priority.valueOf(rs.getString("priority")));
        t.setDueDate(rs.getDate("due_date"));
        t.setCreatedAt(rs.getTimestamp("created_at"));
        return t;
    }
}
