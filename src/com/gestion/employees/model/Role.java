package com.gestion.employees.model;

public class Role {
    private int id;
    private String title;
    private String description;
    
    // Constructors
    public Role() {}
    
    public Role(String title, String description) {
        this.title = title;
        this.description = description;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}