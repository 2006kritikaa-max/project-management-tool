package com.pmt.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model class representing a Task within a Project.
 * OOP Concepts: Encapsulation, Abstraction
 */
public class Task {

    public enum Status   { TODO, IN_PROGRESS, REVIEW, DONE }
    public enum Priority { LOW, MEDIUM, HIGH }

    private int       taskId;
    private int       projectId;
    private String    title;
    private String    description;
    private int       assignedTo;
    private Status    status;
    private Priority  priority;
    private Date      dueDate;
    private Timestamp createdAt;

    // Constructors
    public Task() {}

    public Task(int projectId, String title, String description,
                int assignedTo, Status status, Priority priority, Date dueDate) {
        this.projectId   = projectId;
        this.title       = title;
        this.description = description;
        this.assignedTo  = assignedTo;
        this.status      = status;
        this.priority    = priority;
        this.dueDate     = dueDate;
    }

    // Getters and Setters
    public int       getTaskId()                { return taskId; }
    public void      setTaskId(int id)          { this.taskId = id; }

    public int       getProjectId()             { return projectId; }
    public void      setProjectId(int id)       { this.projectId = id; }

    public String    getTitle()                 { return title; }
    public void      setTitle(String t)         { this.title = t; }

    public String    getDescription()           { return description; }
    public void      setDescription(String d)   { this.description = d; }

    public int       getAssignedTo()            { return assignedTo; }
    public void      setAssignedTo(int id)      { this.assignedTo = id; }

    public Status    getStatus()                { return status; }
    public void      setStatus(Status s)        { this.status = s; }

    public Priority  getPriority()              { return priority; }
    public void      setPriority(Priority p)    { this.priority = p; }

    public Date      getDueDate()               { return dueDate; }
    public void      setDueDate(Date d)         { this.dueDate = d; }

    public Timestamp getCreatedAt()             { return createdAt; }
    public void      setCreatedAt(Timestamp t)  { this.createdAt = t; }

    @Override
    public String toString() {
        return "[" + taskId + "] " + title + " [" + priority + "] - " + status;
    }
}
