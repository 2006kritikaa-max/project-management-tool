package com.pmt;

import com.pmt.dao.ProjectDAO;
import com.pmt.dao.TaskDAO;
import com.pmt.dao.UserDAO;
import com.pmt.model.Project;
import com.pmt.model.Task;
import com.pmt.model.User;
import com.pmt.util.DBConnection;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Integration Tests — validates DB connection and DAO operations.
 * Requires a live MySQL connection with project_management_db schema loaded.
 *
 * Run with: mvn test
 * NOTE: These tests will INSERT and DELETE test records in the DB.
 */
public class DAOIntegrationTest {

    private static UserDAO    userDAO;
    private static ProjectDAO projectDAO;
    private static TaskDAO    taskDAO;

    @BeforeClass
    public static void setUp() throws SQLException {
        // Verify DB connection before running tests
        assertNotNull("DB connection must be available", DBConnection.getConnection());
        userDAO    = new UserDAO();
        projectDAO = new ProjectDAO();
        taskDAO    = new TaskDAO();
        System.out.println("[IntegrationTest] DB connection established.");
    }

    @AfterClass
    public static void tearDown() {
        DBConnection.closeConnection();
    }

    // ─── UserDAO Tests ────────────────────────────────────────────────────────

    @Test
    public void testGetAllUsers() throws SQLException {
        List<User> users = userDAO.getAllUsers();
        assertNotNull(users);
        assertTrue("At least one user should exist (from seed data)", users.size() > 0);
        System.out.println("[UserDAO] getAllUsers() returned " + users.size() + " users.");
    }

    @Test
    public void testAuthenticateAdmin() throws SQLException {
        User user = userDAO.authenticate("admin", "admin123");
        assertNotNull("Admin login should succeed", user);
        assertEquals("admin", user.getUsername());
        assertEquals(User.Role.ADMIN, user.getRole());
    }

    @Test
    public void testAuthenticateInvalidCredentials() throws SQLException {
        User user = userDAO.authenticate("admin", "wrongpassword");
        assertNull("Invalid login should return null", user);
    }

    @Test
    public void testAddAndDeleteUser() throws SQLException {
        // Create test user
        User u = new User();
        u.setUsername("testuser_junit");
        u.setPassword("testpass");
        u.setFullName("JUnit Test User");
        u.setEmail("junit_test@pmt.com");
        u.setRole(User.Role.DEVELOPER);

        boolean added = userDAO.addUser(u);
        assertTrue("User should be added successfully", added);

        // Verify retrieval
        User fetched = userDAO.getUserByUsername("testuser_junit");
        assertNotNull(fetched);
        assertEquals("JUnit Test User", fetched.getFullName());

        // Cleanup
        boolean deleted = userDAO.deleteUser(fetched.getUserId());
        assertTrue("Test user should be deleted", deleted);
        System.out.println("[UserDAO] addUser + deleteUser test passed.");
    }

    // ─── ProjectDAO Tests ─────────────────────────────────────────────────────

    @Test
    public void testGetAllProjects() throws SQLException {
        List<Project> projects = projectDAO.getAllProjects();
        assertNotNull(projects);
        System.out.println("[ProjectDAO] getAllProjects() returned " + projects.size() + " projects.");
    }

    @Test
    public void testAddAndDeleteProject() throws SQLException {
        Project p = new Project(
            "JUnit Test Project",
            "Auto-created by integration test",
            Project.Status.PENDING,
            Date.valueOf("2024-01-01"),
            Date.valueOf("2024-12-31"),
            1 // admin user
        );

        boolean added = projectDAO.addProject(p);
        assertTrue("Project should be added", added);
        assertTrue("Project should have generated ID", p.getProjectId() > 0);

        // Verify fetch
        Project fetched = projectDAO.getProjectById(p.getProjectId());
        assertNotNull(fetched);
        assertEquals("JUnit Test Project", fetched.getName());

        // Cleanup
        boolean deleted = projectDAO.deleteProject(p.getProjectId());
        assertTrue("Project should be deleted", deleted);
        System.out.println("[ProjectDAO] addProject + deleteProject test passed.");
    }

    // ─── TaskDAO Tests ────────────────────────────────────────────────────────

    @Test
    public void testAddAndDeleteTask() throws SQLException {
        // Use project #1 (from seed data)
        Task t = new Task(
            1,
            "JUnit Test Task",
            "Created by integration test",
            1,
            Task.Status.TODO,
            Task.Priority.LOW,
            Date.valueOf("2024-06-01")
        );

        boolean added = taskDAO.addTask(t);
        assertTrue("Task should be added", added);
        assertTrue("Task should have generated ID", t.getTaskId() > 0);

        // Verify status update
        boolean updated = taskDAO.updateTaskStatus(t.getTaskId(), Task.Status.IN_PROGRESS);
        assertTrue("Task status update should succeed", updated);

        Task fetched = taskDAO.getTaskById(t.getTaskId());
        assertNotNull(fetched);
        assertEquals(Task.Status.IN_PROGRESS, fetched.getStatus());

        // Cleanup
        boolean deleted = taskDAO.deleteTask(t.getTaskId());
        assertTrue("Task should be deleted", deleted);
        System.out.println("[TaskDAO] addTask + updateTaskStatus + deleteTask test passed.");
    }

    @Test
    public void testGetTasksByProject() throws SQLException {
        List<Task> tasks = taskDAO.getTasksByProject(1);
        assertNotNull(tasks);
        System.out.println("[TaskDAO] getTasksByProject(1) returned " + tasks.size() + " tasks.");
    }
}
