package tech.guitar.auth.domain;

import java.util.UUID;

import tech.guitar.auth.enums.Role;

public class User {
    private Long id;
    private UUID externalId;
    private String username;
    private String email;
    private Role role;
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isPaidUser() {
        return isPaidUser;
    }

    public void setPaidUser(boolean isPaidUser) {
        this.isPaidUser = isPaidUser;
    }
}
