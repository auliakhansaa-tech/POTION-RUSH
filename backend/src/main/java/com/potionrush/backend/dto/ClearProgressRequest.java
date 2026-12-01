package com.potionrush.backend.dto;

public class ClearProgressRequest {
    private String username;

    public ClearProgressRequest() {
    }

    public ClearProgressRequest(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
