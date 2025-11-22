package com.codecollab.CodeCollabBackend.dto;

import java.time.LocalDateTime;

public class RoomParticipantResponse {
    private Long userId;
    private String username;
    private String fullName;
    private LocalDateTime joinedAt;
    private Boolean isActive;

    public RoomParticipantResponse() {
    }

    public RoomParticipantResponse(Long userId, String username, String fullName, LocalDateTime joinedAt, Boolean isActive) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.joinedAt = joinedAt;
        this.isActive = isActive;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String username;
        private String fullName;
        private LocalDateTime joinedAt;
        private Boolean isActive;

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder joinedAt(LocalDateTime joinedAt) {
            this.joinedAt = joinedAt;
            return this;
        }

        public Builder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public RoomParticipantResponse build() {
            return new RoomParticipantResponse(userId, username, fullName, joinedAt, isActive);
        }
    }

    // Getters and setters remain the same...
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDateTime joinedAt) { this.joinedAt = joinedAt; }
    public Boolean getActive() { return isActive; }
    public void setActive(Boolean active) { isActive = active; }
}