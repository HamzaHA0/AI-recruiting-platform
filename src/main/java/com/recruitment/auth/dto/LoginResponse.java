package com.recruitment.auth.dto;

import com.recruitment.account.entity.Role;

public class LoginResponse {
    private String token;
    private String email;
    private Role role;
    private Long profileId;
    private String name;

    public LoginResponse(String token, String email, Role role, Long profileId, String name) {
        this.token = token;
        this.email = email;
        this.role = role;
        this.profileId = profileId;
        this.name = name;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
