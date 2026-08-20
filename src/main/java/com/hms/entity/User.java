package com.hms.entity;

import com.hms.security.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "USER")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int userId;

    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 50, message = "Username must contain 4 to 50 characters")
    private String userName;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;
    private String designation;

    @Enumerated(EnumType.STRING)
    private Role role;

    public User() { }
    public User(int userId, String userName, String fullName, String password, String email,
            String designation, Role role) {
        this.userId = userId;
        this.userName = userName;
        this.fullName = fullName;
        this.password = password;
        this.email = email;
        this.designation = designation;
        this.role = role;
    }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    /** Retains the project's original Thymeleaf/controller property spelling. */
    public String getfullName() {
        return fullName;
    }

    public void setfullName(String fullName) {
        this.fullName = fullName;
    }

    @Override public String toString() {
        return "User [userId=" + userId + ", userName=" + userName + ", fullName=" + fullName
                + ", email=" + email + ", designation=" + designation + ", role=" + role + "]";
    }
}
