package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class GlobalCursorMessage {
    private Long userId;
    private String username;
    private Map<String, Object> position; // Contains x, y coordinates and element info

    public GlobalCursorMessage() {
    }

    public GlobalCursorMessage(Long userId, String username, Map<String, Object> position) {
        this.userId = userId;
        this.username = username;
        this.position = position;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String username;
        private Map<String, Object> position;

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder position(Map<String, Object> position) {
            this.position = position;
            return this;
        }

        public GlobalCursorMessage build() {
            return new GlobalCursorMessage(userId, username, position);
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

    public Map<String, Object> getPosition() {
        return position;
    }

    public void setPosition(Map<String, Object> position) {
        this.position = position;
    }
}
