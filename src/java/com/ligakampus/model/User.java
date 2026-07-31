package com.ligakampus.model;

public class User {
    private int id;
    private String fullName;
    private String email;
    private String password;
    private String faculty;
    private String role;

    public User() {}

    public User(String fullName, String email, String password, String faculty, String role) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.faculty = faculty;
        this.role = role;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFaculty() { return faculty; }
    public void setFaculty(String faculty) { this.faculty = faculty; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}