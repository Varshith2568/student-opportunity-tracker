package com.opportunitytracker.studentopportunitytracker.dto;

import com.opportunitytracker.studentopportunitytracker.entity.User;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private String skills;

    public UserResponse() {
    }

    public UserResponse(Long id, String name, String email, String role, String skills) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.skills = skills;
    }

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getSkills());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }
}
