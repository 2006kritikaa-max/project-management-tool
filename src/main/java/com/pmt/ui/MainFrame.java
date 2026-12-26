package com.pmt.ui;

import com.pmt.dao.ProjectDAO;
import com.pmt.dao.TaskDAO;
import com.pmt.dao.UserDAO;
import com.pmt.model.Project;
import com.pmt.model.Task;
import com.pmt.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Main Application Window - Dashboard with tabbed panels.
 * OOP: Inheritance, Encapsulation, Composition
 */
public class MainFrame extends JFrame {

    private final User       currentUser;
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final TaskDAO    taskDAO    = new TaskDAO();
    private final UserDAO    userDAO    = new UserDAO();

    private JTable  projectTable;
    private JTable  taskTable;
    private JLabel  welcomeLabel;

    public MainFrame(User user) {
        this.currentUser = user;
        initUI();
        loadData();
    }

    private void initUI() {
        setTitle("Project Management Tool – " + currentUser.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(22, 30, 46));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18, 24, 40));
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        welcomeLabel = new JLabel("🗂  Project Management Tool  |  " +
                currentUser.getFullName() + "  [" + currentUser.getRole() + "]");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(new Color(100, 200, 255));
        header.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        styleButton(logoutBtn, new Color(180, 60, 60));
        logoutBtn.addActionListener(e -> logout());
        header.add(logoutBtn, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // ── Tabbed Pane ───────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(30, 40, 60));
        tabs.setForeground(Color.WHITE);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabs.addTab("📁  Projects",    buildProjectsPanel());
        tabs.addTab("✅  My Tasks",    buildTasksPanel());
        tabs.addTab("👥  Team",        buildTeamPanel());

        add(tabs, BorderLayout.CENTER);

        // ── Status Bar ────────────────────────────────────────────────────────
        JLabel statusBar = new JLabel("  Connected to MySQL  |  PMT v1.0");
        statusBar.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusBar.setForeground(new Color(120, 140, 170));
        statusBar.setBackground(new Color(18, 24, 40));
        statusBar.setOpaque(true);
        statusBar.setBorder(new EmptyBorder(4, 12, 4, 12));
        add(statusBar, BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Projects Panel ────────────────────────────────────────────────────────

    private JPanel buildProjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(30, 40, 60));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(new Color(30, 40, 60));

        JButton addBtn    = new JButton("+ New Project");
        JButton editBtn   = new JButton("✏ Edit");
        JButton deleteBtn = new JButton("🗑 Delete");
        JButton refreshBtn = new JButton("↻ Refresh");

        styleButton(addBtn,    new Color(0, 140, 80));
        styleButton(editBtn,   new Color(60, 100, 180));
        styleButton(deleteBtn, new Color(180, 60, 60));
        styleButton(refreshBtn, new Color(80, 80, 100));

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Project Name", "Status", "Start Date", "End Date", "Created"};
        projectTable = buildTable(cols);
        JScrollPane scroll = new JScrollPane(projectTable);
        scroll.getViewport().setBackground(new Color(38, 50, 70));
        panel.add(scroll, BorderLayout.CENTER);

        // Actions
        addBtn.addActionListener(e -> showProjectDialog(null));
        editBtn.addActionListener(e -> {
            int row = projectTable.getSelectedRow();
            if (row < 0) { showInfo("Select a project to edit."); return; }
            int id = (int) projectTable.getValueAt(row, 0);
            try { showProjectDialog(projectDAO.getProjectById(id)); }
            catch (SQLException ex) { showError(ex); }
        });
        deleteBtn.addActionListener(e -> {
            int row = projectTable.getSelectedRow();
            if (row < 0) { showInfo("Select a project to delete."); return; }
            int id = (int) projectTable.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete this project and all its tasks?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { projectDAO.deleteProject(id); loadProjects(); }
                catch (SQLException ex) { showError(ex); }
            }
        });
        refreshBtn.addActionListener(e -> loadProjects());

        return panel;
    }

    // ── Tasks Panel ───────────────────────────────────────────────────────────

    private JPanel buildTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(30, 40, 60));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(new Color(30, 40, 60));

        JButton addBtn     = new JButton("+ New Task");
        JButton editBtn    = new JButton("✏ Edit");
        JButton statusBtn  = new JButton("⟳ Update Status");
        JButton commentBtn = new JButton("💬 Comments");
        JButton deleteBtn  = new JButton("🗑 Delete");

        styleButton(addBtn,     new Color(0, 140, 80));
        styleButton(editBtn,    new Color(60, 100, 180));
        styleButton(statusBtn,  new Color(120, 80, 180));
        styleButton(commentBtn, new Color(30, 130, 160));
        styleButton(deleteBtn,  new Color(180, 60, 60));

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(statusBtn);
        toolbar.add(commentBtn);
        toolbar.add(deleteBtn);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Project ID", "Title", "Assigned To", "Priority", "Status", "Due Date"};
        taskTable = buildTable(cols);
        JScrollPane scroll = new JScrollPane(taskTable);
        scroll.getViewport().setBackground(new Color(38, 50, 70));
        panel.add(scroll, BorderLayout.CENTER);

        // Actions
        addBtn.addActionListener(e -> showTaskDialog(null));
        editBtn.addActionListener(e -> {
            int row = taskTable.getSelectedRow();
            if (row < 0) { showInfo("Select a task to edit."); return; }
            int id = (int) taskTable.getValueAt(row, 0);
            try { showTaskDialog(taskDAO.getTaskById(id)); }
            catch (SQLException ex) { showError(ex); }
        });
        statusBtn.addActionListener(e -> updateTaskStatus());
        commentBtn.addActionListener(e -> openComments());
        deleteBtn.addActionListener(e -> {
            int row = taskTable.getSelectedRow();
            if (row < 0) { showInfo("Select a task to delete."); return; }
            int id = (int) taskTable.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete this task?",
                    "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try { taskDAO.deleteTask(id); loadTasks(); }
                catch (SQLException ex) { showError(ex); }
            }
        });

        return panel;
    }

    // ── Team Panel ────────────────────────────────────────────────────────────

    private JPanel buildTeamPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(30, 40, 60));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] cols = {"ID", "Full Name", "Username", "Email", "Role", "Joined"};
        JTable teamTable = buildTable(cols);

        try {
            List<User> users = userDAO.getAllUsers();
            DefaultTableModel model = (DefaultTableModel) teamTable.getModel();
            model.setRowCount(0);
            for (User u : users) {
                model.addRow(new Object[]{
                    u.getUserId(), u.getFullName(), u.getUsername(),
                    u.getEmail(), u.getRole(), u.getCreatedAt()
                });
            }
        } catch (SQLException ex) { showError(ex); }

        JScrollPane scroll = new JScrollPane(teamTable);
        scroll.getViewport().setBackground(new Color(38, 50, 70));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Dialogs ───────────────────────────────────────────────────────────────

    private void showProjectDialog(Project existing) {
        new ProjectDialog(this, existing, currentUser.getUserId(), () -> loadProjects()).setVisible(true);
    }

    private void showTaskDialog(Task existing) {
        try {
            List<Project> projects = projectDAO.getAllProjects();
            List<User>    users    = userDAO.getAllUsers();
            new TaskDialog(this, existing, projects, users, currentUser.getUserId(), () -> loadTasks())
                    .setVisible(true);
        } catch (SQLException ex) { showError(ex); }
    }

    private void updateTaskStatus() {
        int row = taskTable.getSelectedRow();
        if (row < 0) { showInfo("Select a task first."); return; }
        int taskId = (int) taskTable.getValueAt(row, 0);
        Task.Status[] statuses = Task.Status.values();
        Task.Status selected = (Task.Status) JOptionPane.showInputDialog(this,
                "Select new status:", "Update Status",
                JOptionPane.PLAIN_MESSAGE, null, statuses, statuses[0]);
        if (selected != null) {
            try { taskDAO.updateTaskStatus(taskId, selected); loadTasks(); }
            catch (SQLException ex) { showError(ex); }
        }
    }

    private void openComments() {
        int row = taskTable.getSelectedRow();
        if (row < 0) { showInfo("Select a task first."); return; }
        int taskId = (int) taskTable.getValueAt(row, 0);
        new CommentDialog(this, taskId, currentUser).setVisible(true);
    }

    // ── Data Loaders ──────────────────────────────────────────────────────────

    private void loadData() {
        loadProjects();
        loadTasks();
    }

    private void loadProjects() {
        try {
            List<Project> projects = currentUser.getRole() == User.Role.ADMIN
                    ? projectDAO.getAllProjects()
                    : projectDAO.getProjectsByUser(currentUser.getUserId());
            DefaultTableModel model = (DefaultTableModel) projectTable.getModel();
            model.setRowCount(0);
            for (Project p : projects) {
                model.addRow(new Object[]{
                    p.getProjectId(), p.getName(), p.getStatus(),
                    p.getStartDate(), p.getEndDate(), p.getCreatedAt()
                });
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void loadTasks() {
        try {
            List<Task> tasks = currentUser.getRole() == User.Role.ADMIN
                    ? taskDAO.getAllTasks()
                    : taskDAO.getTasksByUser(currentUser.getUserId());
            DefaultTableModel model = (DefaultTableModel) taskTable.getModel();
            model.setRowCount(0);
            for (Task t : tasks) {
                model.addRow(new Object[]{
                    t.getTaskId(), t.getProjectId(), t.getTitle(),
                    t.getAssignedTo(), t.getPriority(), t.getStatus(), t.getDueDate()
                });
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void logout() {
        dispose();
        SwingUtilities.invokeLater(LoginFrame::new);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private JTable buildTable(String[] cols) {
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setBackground(new Color(38, 50, 70));
        table.setForeground(new Color(220, 230, 245));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(26);
        table.setSelectionBackground(new Color(0, 100, 200));
        table.setGridColor(new Color(60, 75, 100));
        table.getTableHeader().setBackground(new Color(22, 30, 50));
        table.getTableHeader().setForeground(new Color(150, 200, 255));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setFillsViewportHeight(true);
        return table;
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
