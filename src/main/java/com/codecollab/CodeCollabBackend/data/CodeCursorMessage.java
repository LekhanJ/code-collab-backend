package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class CodeCursorMessage {
    private Long userId;
    private String username;
    private Map<String, Object> cursor; // Contains line, column, etc.

    public CodeCursorMessage() {
    }

    public CodeCursorMessage(Long userId, String username, Map<String, Object> cursor) {
        this.userId = userId;
        this.username = username;
        this.cursor = cursor;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String username;
        private Map<String, Object> cursor;

        public Builder cursor(Map<String, Object> cursor) {
            this.cursor = cursor;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public CodeCursorMessage build() {
            return new CodeCursorMessage(userId, username, cursor);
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

    public Map<String, Object> getCursor() {
        return cursor;
    }

    public void setCursor(Map<String, Object> cursor) {
        this.cursor = cursor;
    }
}
