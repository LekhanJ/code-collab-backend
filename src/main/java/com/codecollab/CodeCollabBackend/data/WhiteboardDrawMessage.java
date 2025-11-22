package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class WhiteboardDrawMessage {
    private Map<String, Object> drawData; // Contains drawing commands, coordinates, colors, etc.
    private Long userId;
    private String username;

    public WhiteboardDrawMessage() {
    }

    public WhiteboardDrawMessage(Map<String, Object> drawData, Long userId, String username) {
        this.drawData = drawData;
        this.userId = userId;
        this.username = username;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Map<String, Object> drawData;
        private Long userId;
        private String username;

        public Builder drawData(Map<String, Object> drawData) {
            this.drawData = drawData;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public WhiteboardDrawMessage build() {
            return new WhiteboardDrawMessage(drawData, userId, username);
        }
    }

    public Map<String, Object> getDrawData() {
        return drawData;
    }

    public void setDrawData(Map<String, Object> drawData) {
        this.drawData = drawData;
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
