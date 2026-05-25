package com.example.money_manager.dto;

public class AuthenticationResponse {
    private String token;
    private String fullName;
    private String email;
    private String role;

    public AuthenticationResponse() {}

    public AuthenticationResponse(String token, String fullName, String email, String role) {
        this.token = token;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public static AuthenticationResponseBuilder builder() {
        return new AuthenticationResponseBuilder();
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public static class AuthenticationResponseBuilder {
        private String token;
        private String fullName;
        private String email;
        private String role;

        public AuthenticationResponseBuilder token(String token) { this.token = token; return this; }
        public AuthenticationResponseBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public AuthenticationResponseBuilder email(String email) { this.email = email; return this; }
        public AuthenticationResponseBuilder role(String role) { this.role = role; return this; }
        public AuthenticationResponse build() { return new AuthenticationResponse(token, fullName, email, role); }
    }
}
