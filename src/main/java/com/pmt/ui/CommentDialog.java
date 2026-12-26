package com.pmt.ui;

import com.pmt.dao.CommentDAO;
import com.pmt.model.Comment;
import com.pmt.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Dialog for viewing and adding comments on a task.
 * Enables team collaboration feature.
 */
public class CommentDialog extends JDialog {

    private final int        taskId;
    private final User       currentUser;
    private final CommentDAO dao = new CommentDAO();

    private JTextArea commentsArea;
    private JTextField inputField;

    public CommentDialog(Frame parent, int taskId, User currentUser) {
        super(parent, "💬 Task Comments – Task #" + taskId, true);
        this.taskId      = taskId;
        this.currentUser = currentUser;
        buildUI();
        loadComments();
    }

    private void buildUI() {
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(0, 8));
        getContentPane().setBackground(new Color(30, 40, 60));

        // Comments display
        commentsArea = new JTextArea();
        commentsArea.setEditable(false);
        commentsArea.setBackground(new Color(22, 30, 46));
        commentsArea.setForeground(new Color(210, 225, 245));
        commentsArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        commentsArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(commentsArea);
        add(scroll, BorderLayout.CENTER);

        // Input area
        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBackground(new Color(22, 30, 46));
        inputPanel.setBorder(new EmptyBorder(8, 12, 12, 12));

        inputField = new JTextField();
        inputField.setBackground(new Color(50, 62, 88));
        inputField.setForeground(Color.WHITE);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 100, 140)),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        inputField.setToolTipText("Type a comment and press Enter or click Post");

        JButton postBtn = new JButton("Post");
        postBtn.setBackground(new Color(0, 122, 200));
        postBtn.setForeground(Color.WHITE);
        postBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        postBtn.setFocusPainted(false);
        postBtn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(postBtn,    BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        // Actions
        postBtn.addActionListener(e -> postComment());
        inputField.addActionListener(e -> postComment());
    }

    private void loadComments() {
        try {
            List<Comment> comments = dao.getCommentsByTask(taskId);
            StringBuilder sb = new StringBuilder();
            if (comments.isEmpty()) {
                sb.append("No comments yet. Be the first to comment!");
            } else {
                for (Comment c : comments) {
                    sb.append("@").append(c.getUsername())
                      .append("  ").append(c.getCreatedAt()).append("\n")
                      .append(c.getContent()).append("\n")
                      .append("─────────────────────────────────────\n");
                }
            }
            commentsArea.setText(sb.toString());
            commentsArea.setCaretPosition(commentsArea.getDocument().getLength());
        } catch (SQLException ex) {
            commentsArea.setText("Error loading comments: " + ex.getMessage());
        }
    }

    private void postComment() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        try {
            Comment c = new Comment(taskId, currentUser.getUserId(), text);
            dao.addComment(c);
            inputField.setText("");
            loadComments();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error posting comment: " + ex.getMessage());
        }
    }
}
