package com.codecollab.CodeCollabBackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateRoomRequest {
    @NotBlank(message = "Room name is required")
    @Size(min = 3, max = 50, message = "Room name must be between 3 and 50 characters")
    private String roomName;

    @NotBlank(message = "Password is required")
    @Size(min = 4, max = 20, message = "Password must be between 4 and 20 characters")
    private String password;

    private Integer maxParticipants = 10;

    public CreateRoomRequest() {
    }

    public CreateRoomRequest(String roomName, String password, Integer maxParticipants) {
        this.roomName = roomName;
        this.password = password;
        this.maxParticipants = maxParticipants;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String roomName;
        private String password;
        private Integer maxParticipants = 10;

        public Builder roomName(String roomName) {
            this.roomName = roomName;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder maxParticipants(Integer maxParticipants) {
            this.maxParticipants = maxParticipants;
            return this;
        }

        public CreateRoomRequest build() {
            return new CreateRoomRequest(roomName, password, maxParticipants);
        }
    }

    // Getters and setters remain the same...
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }
}