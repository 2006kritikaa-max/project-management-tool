package com.pmt.ui;

import com.pmt.dao.ProjectDAO;
import com.pmt.model.Project;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;

/**
 * Dialog for creating or editing a Project.
 * OOP: Encapsulation, Abstraction
 */
public class ProjectDialog extends JDialog {

    private final Project    existing;
    private final int        createdBy;
    private final Runnable   onSuccess;
    private final ProjectDAO dao = new ProjectDAO();

    private JTextField nameField;
    private JTextArea  descArea;
    private JComboBox<Project.Status> statusBox;
    private JTextField startField;
    private JTextField endField;

    public ProjectDialog(Frame parent, Project existing, int createdBy, Runnable onSuccess) {
        super(parent, existing == null ? "New Project" : "Edit Project", true);
        this.existing   = existing;
        this.createdBy  = createdBy;
        this.onSuccess  = onSuccess;
        buildUI();
        if (existing != null) populate();
    }

    private void buildUI() {
        setSize(460, 380);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(new Color(30, 40, 60));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBackground(new Color(30, 40, 60));
        form.setBorder(new EmptyBorder(20, 24, 10, 24));

        nameField  = field();
        descArea   = new JTextArea(3, 20);
        descArea.setBackground(new Color(50, 62, 88));
        descArea.setForeground(Color.WHITE);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusBox  = new JComboBox<>(Project.Status.values());
        statusBox.setBackground(new Color(50, 62, 88));
        statusBox.setForeground(Color.WHITE);
        startField = field(); startField.setToolTipText("YYYY-MM-DD");
        endField   = field(); endField.setToolTipText("YYYY-MM-DD");

        form.add(label("Project Name:")); form.add(nameField);
        form.add(label("Description:"));  form.add(new JScrollPane(descArea));
        form.add(label("Status:"));       form.add(statusBox);
        form.add(label("Start Date:"));   form.add(startField);
        form.add(label("End Date:"));     form.add(endField);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(new Color(22, 30, 46));
        JButton save   = btn("Save",   new Color(0, 130, 80));
        JButton cancel = btn("Cancel", new Color(100, 100, 120));
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        buttons.add(save);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);
    }

    private void populate() {
        nameField.setText(existing.getName());
        descArea.setText(existing.getDescription());
        statusBox.setSelectedItem(existing.getStatus());
        if (existing.getStartDate() != null) startField.setText(existing.getStartDate().toString());
        if (existing.getEndDate()   != null) endField.setText(existing.getEndDate().toString());
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name is required."); return; }

        try {
            Project p = existing != null ? existing : new Project();
            p.setName(name);
            p.setDescription(descArea.getText().trim());
            p.setStatus((Project.Status) statusBox.getSelectedItem());
            p.setCreatedBy(createdBy);
            if (!startField.getText().isEmpty()) p.setStartDate(Date.valueOf(startField.getText().trim()));
            if (!endField.getText().isEmpty())   p.setEndDate(Date.valueOf(endField.getText().trim()));

            if (existing == null) dao.addProject(p);
            else                  dao.updateProject(p);

            onSuccess.run();
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setBackground(new Color(50, 62, 88));
        f.setForeground(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setCaretColor(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 100, 140), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(190, 210, 240));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));
        return b;
    }
}
