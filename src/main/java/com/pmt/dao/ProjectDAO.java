package com.pmt.dao;

import com.pmt.model.Project;
import com.pmt.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Project CRUD operations using JDBC PreparedStatement.
 */
public class ProjectDAO {

    // ─── CREATE ──────────────────────────────────────────────────────────────

    public boolean addProject(Project project) throws SQLException {
        String sql = "INSERT INTO Projects (name, description, status, start_date, end_date, created_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql,
                                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, project.getName());
            ps.setString(2, project.getDescription());
            ps.setString(3, project.getStatus().name());
            ps.setDate(4, project.getStartDate());
            ps.setDate(5, project.getEndDate());
            ps.setInt(6, project.getCreatedBy());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) project.setProjectId(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public Project getProjectById(int projectId) throws SQLException {
        String sql = "SELECT * FROM Projects WHERE project_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Project> getAllProjects() throws SQLException {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM Projects ORDER BY created_at DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) projects.add(mapRow(rs));
        }
        return projects;
    }

    public List<Project> getProjectsByUser(int userId) throws SQLException {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT DISTINCT p.* FROM Projects p "
                   + "LEFT JOIN Tasks t ON p.project_id = t.project_id "
                   + "WHERE p.created_by = ? OR t.assigned_to = ? "
                   + "ORDER BY p.created_at DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) projects.add(mapRow(rs));
            }
        }
        return projects;
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public boolean updateProject(Project project) throws SQLException {
        String sql = "UPDATE Projects SET name=?, description=?, status=?, start_date=?, end_date=? "
                   + "WHERE project_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, project.getName());
            ps.setString(2, project.getDescription());
            ps.setString(3, project.getStatus().name());
            ps.setDate(4, project.getStartDate());
            ps.setDate(5, project.getEndDate());
            ps.setInt(6, project.getProjectId());
            return ps.executeUpdate() > 0;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteProject(int projectId) throws SQLException {
        String sql = "DELETE FROM Projects WHERE project_id = ?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, projectId);
            return ps.executeUpdate() > 0;
        }
    }

    // ─── HELPER ───────────────────────────────────────────────────────────────

    private Project mapRow(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setProjectId(rs.getInt("project_id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setStatus(Project.Status.valueOf(rs.getString("status")));
        p.setStartDate(rs.getDate("start_date"));
        p.setEndDate(rs.getDate("end_date"));
        p.setCreatedBy(rs.getInt("created_by"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
