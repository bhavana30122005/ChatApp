package com.example.Backend.DTO;

import java.util.Date;

public class UserStatusDTO {
    private Long userId;
    private boolean isOnline;
    private Date lastActive;

    public UserStatusDTO() {}

    public UserStatusDTO(Long userId, boolean isOnline, Date lastActive) {
        this.userId = userId;
        this.isOnline = isOnline;
        this.lastActive = lastActive;
    }

    // Getters and setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }

    public Date getLastActive() { return lastActive; }
    public void setLastActive(Date lastActive) { this.lastActive = lastActive; }
}