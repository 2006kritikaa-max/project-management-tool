package com.pmt;

import com.pmt.model.Task;
import com.pmt.model.User;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit Tests for Task and User model classes.
 * Tests individual class behavior as per project requirements.
 */
public class ModelTest {

    // ─── User Tests ───────────────────────────────────────────────────────────

    @Test
    public void testUserCreation() {
        User user = new User(1, "yuvraj", "Kritika", "y@pmt.com", User.Role.MANAGER);
        assertEquals(1, user.getUserId());
        assertEquals("yuvraj", user.getUsername());
        assertEquals("Kritika", user.getFullName());
        assertEquals(User.Role.MANAGER, user.getRole());
    }

    @Test
    public void testUserSetters() {
        User user = new User();
        user.setUserId(5);
        user.setUsername("dev1");
        user.setRole(User.Role.DEVELOPER);
        assertEquals(5, user.getUserId());
        assertEquals("dev1", user.getUsername());
        assertEquals(User.Role.DEVELOPER, user.getRole());
    }

    @Test
    public void testUserToString() {
        User user = new User(2, "admin", "Admin User", "a@pmt.com", User.Role.ADMIN);
        String str = user.toString();
        assertTrue(str.contains("Admin User"));
        assertTrue(str.contains("admin"));
        assertTrue(str.contains("ADMIN"));
    }

    // ─── Task Tests ───────────────────────────────────────────────────────────

    @Test
    public void testTaskCreation() {
        Task task = new Task();
        task.setTaskId(10);
        task.setTitle("Fix Bug #42");
        task.setStatus(Task.Status.IN_PROGRESS);
        task.setPriority(Task.Priority.HIGH);
        task.setProjectId(1);
        task.setAssignedTo(2);

        assertEquals(10, task.getTaskId());
        assertEquals("Fix Bug #42", task.getTitle());
        assertEquals(Task.Status.IN_PROGRESS, task.getStatus());
        assertEquals(Task.Priority.HIGH, task.getPriority());
    }

    @Test
    public void testTaskStatusTransitions() {
        Task task = new Task();
        task.setStatus(Task.Status.TODO);
        assertEquals(Task.Status.TODO, task.getStatus());

        task.setStatus(Task.Status.IN_PROGRESS);
        assertEquals(Task.Status.IN_PROGRESS, task.getStatus());

        task.setStatus(Task.Status.DONE);
        assertEquals(Task.Status.DONE, task.getStatus());
    }

    @Test
    public void testTaskPriorityValues() {
        Task t = new Task();
        t.setPriority(Task.Priority.LOW);    assertEquals(Task.Priority.LOW,    t.getPriority());
        t.setPriority(Task.Priority.MEDIUM); assertEquals(Task.Priority.MEDIUM, t.getPriority());
        t.setPriority(Task.Priority.HIGH);   assertEquals(Task.Priority.HIGH,   t.getPriority());
    }

    @Test
    public void testTaskToString() {
        Task t = new Task();
        t.setTaskId(3);
        t.setTitle("Deploy App");
        t.setStatus(Task.Status.REVIEW);
        t.setPriority(Task.Priority.HIGH);
        String s = t.toString();
        assertTrue(s.contains("Deploy App"));
        assertTrue(s.contains("HIGH"));
        assertTrue(s.contains("REVIEW"));
    }

    // ─── Enum Tests ───────────────────────────────────────────────────────────

    @Test
    public void testUserRoleEnum() {
        assertEquals("ADMIN",     User.Role.ADMIN.name());
        assertEquals("MANAGER",   User.Role.MANAGER.name());
        assertEquals("DEVELOPER", User.Role.DEVELOPER.name());
    }

    @Test
    public void testTaskStatusEnum() {
        assertEquals(4, Task.Status.values().length);
    }

    @Test
    public void testTaskPriorityEnum() {
        assertEquals(3, Task.Priority.values().length);
    }
}
