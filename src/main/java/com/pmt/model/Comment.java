package com.pmt.model;

import java.sql.Timestamp;

/**
 * Model class representing a Comment on a Task.
 * OOP Concepts: Encapsulation
 */
public class Comment {

    private int       commentId;
    private int       taskId;
    private int       userId;
    private String    content;
    private Timestamp createdAt;

    // Optional display fields (joined from other tables)
    private String    username;

    // Constructors
    public Comment() {}

    public Comment(int taskId, int userId, String content) {
        this.taskId  = taskId;
        this.userId  = userId;
        this.content = content;
    }

    // Getters and Setters
    public int       getCommentId()             { return commentId; }
    public void      setCommentId(int id)       { this.commentId = id; }

    public int       getTaskId()                { return taskId; }
    public void      setTaskId(int id)          { this.taskId = id; }

    public int       getUserId()                { return userId; }
    public void      setUserId(int id)          { this.userId = id; }

    public String    getContent()               { return content; }
    public void      setContent(String c)       { this.content = c; }

    public Timestamp getCreatedAt()             { return createdAt; }
    public void      setCreatedAt(Timestamp t)  { this.createdAt = t; }

    public String    getUsername()              { return username; }
    public void      setUsername(String u)      { this.username = u; }

    @Override
    public String toString() {
        return "[" + username + "]: " + content;
    }
}
