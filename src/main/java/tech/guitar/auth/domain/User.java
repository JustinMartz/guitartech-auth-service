package tech.guitar.auth.domain;

import java.util.UUID;

public class User {
    private Long id;
    private UUID externalId;
    private String username;
    private String email;
    private String role;
    private boolean isPaidUser;

    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getExternalId() {
        return externalId;
    }

    public void setExternalId(UUID externalId) {
        this.externalId = externalId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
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

    public boolean isPaidUser() {
        return isPaidUser;
    }

    public void setPaidUser(boolean isPaidUser) {
        this.isPaidUser = isPaidUser;
    }
}
