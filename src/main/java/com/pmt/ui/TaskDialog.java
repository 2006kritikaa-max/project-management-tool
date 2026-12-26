package com.pmt.ui;

import com.pmt.dao.TaskDAO;
import com.pmt.model.Project;
import com.pmt.model.Task;
import com.pmt.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Dialog for creating or editing a Task.
 */
public class TaskDialog extends JDialog {

    private final Task         existing;
    private final List<Project> projects;
    private final List<User>    users;
    private final int          createdBy;
    private final Runnable     onSuccess;
    private final TaskDAO      dao = new TaskDAO();

    private JTextField titleField;
    private JTextArea  descArea;
    private JComboBox<String> projectBox;
    private JComboBox<String> userBox;
    private JComboBox<Task.Status>   statusBox;
    private JComboBox<Task.Priority> priorityBox;
    private JTextField dueDateField;

    public TaskDialog(Frame parent, Task existing, List<Project> projects,
                      List<User> users, int createdBy, Runnable onSuccess) {
        super(parent, existing == null ? "New Task" : "Edit Task", true);
        this.existing   = existing;
        this.projects   = projects;
        this.users      = users;
        this.createdBy  = createdBy;
        this.onSuccess  = onSuccess;
        buildUI();
        if (existing != null) populate();
    }

    private void buildUI() {
        setSize(480, 430);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(new Color(30, 40, 60));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBackground(new Color(30, 40, 60));
        form.setBorder(new EmptyBorder(20, 24, 10, 24));

        titleField   = field();
        descArea     = textArea();
        projectBox   = combo(projects.stream().map(p -> p.getProjectId() + " - " + p.getName()).toArray(String[]::new));
        userBox      = combo(users.stream().map(u -> u.getUserId() + " - " + u.getFullName()).toArray(String[]::new));
        statusBox    = new JComboBox<>(Task.Status.values());   styleCombo(statusBox);
        priorityBox  = new JComboBox<>(Task.Priority.values()); styleCombo(priorityBox);
        dueDateField = field(); dueDateField.setToolTipText("YYYY-MM-DD");

        form.add(label("Title:"));       form.add(titleField);
        form.add(label("Description:")); form.add(new JScrollPane(descArea));
        form.add(label("Project:"));     form.add(projectBox);
        form.add(label("Assign To:"));   form.add(userBox);
        form.add(label("Priority:"));    form.add(priorityBox);
        form.add(label("Status:"));      form.add(statusBox);
        form.add(label("Due Date:"));    form.add(dueDateField);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(new Color(22, 30, 46));
        JButton save   = btn("Save",   new Color(0, 130, 80));
        JButton cancel = btn("Cancel", new Color(100, 100, 120));
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        buttons.add(save); buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);
    }

    private void populate() {
        titleField.setText(existing.getTitle());
        descArea.setText(existing.getDescription());
        statusBox.setSelectedItem(existing.getStatus());
        priorityBox.setSelectedItem(existing.getPriority());
        if (existing.getDueDate() != null) dueDateField.setText(existing.getDueDate().toString());

        for (int i = 0; i < projects.size(); i++)
            if (projects.get(i).getProjectId() == existing.getProjectId()) { projectBox.setSelectedIndex(i); break; }
        for (int i = 0; i < users.size(); i++)
            if (users.get(i).getUserId() == existing.getAssignedTo()) { userBox.setSelectedIndex(i); break; }
    }

    private void save() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Title is required."); return; }
        if (projectBox.getItemCount() == 0 || userBox.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No projects or users available.");
            return;
        }
        try {
            Task t = existing != null ? existing : new Task();
            t.setTitle(title);
            t.setDescription(descArea.getText().trim());
            t.setStatus((Task.Status)    statusBox.getSelectedItem());
            t.setPriority((Task.Priority) priorityBox.getSelectedItem());
            t.setProjectId(projects.get(projectBox.getSelectedIndex()).getProjectId());
            t.setAssignedTo(users.get(userBox.getSelectedIndex()).getUserId());
            if (!dueDateField.getText().isEmpty()) t.setDueDate(Date.valueOf(dueDateField.getText().trim()));

            if (existing == null) dao.addTask(t);
            else                  dao.updateTask(t);

            onSuccess.run();
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    // ── Style helpers ─────────────────────────────────────────────────────────

    private JTextField field() {
        JTextField f = new JTextField();
        f.setBackground(new Color(50,62,88)); f.setForeground(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13)); f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80,100,140),1),
            BorderFactory.createEmptyBorder(4,8,4,8)));
        return f;
    }

    private JTextArea textArea() {
        JTextArea a = new JTextArea(3, 20);
        a.setBackground(new Color(50,62,88)); a.setForeground(Color.WHITE);
        a.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return a;
    }

    private JComboBox<String> combo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(new Color(50,62,88)); cb.setForeground(Color.WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return cb;
    }

    private <T> void styleCombo(JComboBox<T> cb) {
        cb.setBackground(new Color(50,62,88)); cb.setForeground(Color.WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t); l.setForeground(new Color(190,210,240));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13)); return l;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text); b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(7,18,7,18)); return b;
    }
}
