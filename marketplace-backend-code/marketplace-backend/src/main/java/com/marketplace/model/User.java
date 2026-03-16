package com.marketplace.model;

import java.time.LocalDateTime;

public class User {

    public enum Role { CUSTOMER, SELLER }

    private int userId;
    private String name;
    private String email;
    private String password;   // hashed
    private Role role;
    private String address;
    private String phone;
    private LocalDateTime createdAt;

    public User() {}

    public User(String name, String email, String password, Role role, String address, String phone) {
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.role     = role;
        this.address  = address;
        this.phone    = phone;
    }

    // Getters & Setters
    public int getUserId()                      { return userId; }
    public void setUserId(int userId)           { this.userId = userId; }
    public String getName()                     { return name; }
    public void setName(String name)            { this.name = name; }
    public String getEmail()                    { return email; }
    public void setEmail(String email)          { this.email = email; }
    public String getPassword()                 { return password; }
    public void setPassword(String password)    { this.password = password; }
    public Role getRole()                       { return role; }
    public void setRole(Role role)              { this.role = role; }
    public String getAddress()                  { return address; }
    public void setAddress(String address)      { this.address = address; }
    public String getPhone()                    { return phone; }
    public void setPhone(String phone)          { this.phone = phone; }
    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime t)   { this.createdAt = t; }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", name='" + name + "', role=" + role + "}";
    }
}
