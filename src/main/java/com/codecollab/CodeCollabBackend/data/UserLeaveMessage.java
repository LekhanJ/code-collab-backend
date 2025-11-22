package com.codecollab.CodeCollabBackend.data;

public class UserLeaveMessage {
    private Long userId;
    private String username;

    public UserLeaveMessage() {
    }

    public UserLeaveMessage(Long userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String username;

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public UserLeaveMessage build() {
            return new UserLeaveMessage(userId, username);
        }
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
