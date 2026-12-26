package com.pmt.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model class representing a Project.
 * OOP Concepts: Encapsulation, Abstraction
 */
public class Project {

    public enum Status { PENDING, IN_PROGRESS, COMPLETED, ON_HOLD }

    private int       projectId;
    private String    name;
    private String    description;
    private Status    status;
    private Date      startDate;
    private Date      endDate;
    private int       createdBy;
    private Timestamp createdAt;

    // Constructors
    public Project() {}

    public Project(String name, String description, Status status, Date startDate, Date endDate, int createdBy) {
        this.name        = name;
        this.description = description;
        this.status      = status;
        this.startDate   = startDate;
        this.endDate     = endDate;
        this.createdBy   = createdBy;
    }

    // Getters and Setters
    public int       getProjectId()             { return projectId; }
    public void      setProjectId(int id)       { this.projectId = id; }

    public String    getName()                  { return name; }
    public void      setName(String n)          { this.name = n; }

    public String    getDescription()           { return description; }
    public void      setDescription(String d)   { this.description = d; }

    public Status    getStatus()                { return status; }
    public void      setStatus(Status s)        { this.status = s; }

    public Date      getStartDate()             { return startDate; }
    public void      setStartDate(Date d)       { this.startDate = d; }

    public Date      getEndDate()               { return endDate; }
    public void      setEndDate(Date d)         { this.endDate = d; }

    public int       getCreatedBy()             { return createdBy; }
    public void      setCreatedBy(int id)       { this.createdBy = id; }

    public Timestamp getCreatedAt()             { return createdAt; }
    public void      setCreatedAt(Timestamp t)  { this.createdAt = t; }

    @Override
    public String toString() {
        return "[" + projectId + "] " + name + " - " + status;
    }
}
