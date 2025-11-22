package com.codecollab.CodeCollabBackend.data;

public class WebSocketMessage {
    private String type;
    private Long userId;
    private String username;
    private String roomCode;
    private Object data;
    private Long timestamp;

    public WebSocketMessage() {
    }

    public WebSocketMessage(String type, Long userId, String username, String roomCode, Object data, Long timestamp) {
        this.type = type;
        this.userId = userId;
        this.username = username;
        this.roomCode = roomCode;
        this.data = data;
        this.timestamp = timestamp;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String type;
        private Long userId;
        private String username;
        private String roomCode;
        private Object data;
        private Long timestamp;

        public Builder timestamp(Long timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder data(Object data) {
            this.data = data;
            return this;
        }

        public Builder type(String type) {
            this.type = type;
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

        public Builder roomCode(String roomCode) {
            this.roomCode = roomCode;
            return this;
        }

        public WebSocketMessage build() {
            return new WebSocketMessage(type, userId, username, roomCode, data, timestamp);
        }
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}
