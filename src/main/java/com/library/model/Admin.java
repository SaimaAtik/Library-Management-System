package com.library.model;

public class Admin extends User {
    private String username;

    public Admin(String id, String name, String username) {
        super(id, name);
        this.username = username;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String displayRole() { return "Administrator"; }
}
