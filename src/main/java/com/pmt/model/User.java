package com.pmt.model;

import java.sql.Timestamp;

/**
 * Model class representing a system User.
 * OOP Concepts: Encapsulation, Abstraction
 */
public class User {

    public enum Role { ADMIN, MANAGER, DEVELOPER }

    private int       userId;
    private String    username;
    private String    password;
    private String    fullName;
    private String    email;
    private Role      role;
    private Timestamp createdAt;

    // Constructors
    public User() {}

    public User(int userId, String username, String fullName, String email, Role role) {
        this.userId   = userId;
        this.username = username;
        this.fullName = fullName;
        this.email    = email;
        this.role     = role;
    }

    // Getters and Setters (Encapsulation)
    public int       getUserId()               { return userId; }
    public void      setUserId(int id)         { this.userId = id; }

    public String    getUsername()             { return username; }
    public void      setUsername(String u)     { this.username = u; }

    public String    getPassword()             { return password; }
    public void      setPassword(String p)     { this.password = p; }

    public String    getFullName()             { return fullName; }
    public void      setFullName(String n)     { this.fullName = n; }

    public String    getEmail()                { return email; }
    public void      setEmail(String e)        { this.email = e; }

    public Role      getRole()                 { return role; }
    public void      setRole(Role r)           { this.role = r; }

    public Timestamp getCreatedAt()            { return createdAt; }
    public void      setCreatedAt(Timestamp t) { this.createdAt = t; }

    @Override
    public String toString() {
        return fullName + " (" + username + ") [" + role + "]";
    }
}
