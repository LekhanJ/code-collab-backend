package com.codecollab.CodeCollabBackend.dto;

import jakarta.validation.constraints.NotBlank;

public class JoinRoomRequest {
    @NotBlank(message = "Room name is required")
    private String roomName;

    @NotBlank(message = "Password is required")
    private String password;

    public JoinRoomRequest() {
    }

    public JoinRoomRequest(String roomName, String password) {
        this.roomName = roomName;
        this.password = password;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String roomName;
        private String password;

        public Builder roomName(String roomName) {
            this.roomName = roomName;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public JoinRoomRequest build() {
            return new JoinRoomRequest(roomName, password);
        }
    }

    // Getters and setters remain the same...
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}