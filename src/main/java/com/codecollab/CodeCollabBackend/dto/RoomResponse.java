package com.codecollab.CodeCollabBackend.dto;

import java.time.LocalDateTime;

public class RoomResponse {
    private Long id;
    private String roomName;
    private String roomCode;
    private Long createdBy;
    private String createdByUsername;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private Boolean isActive;
    private LocalDateTime createdAt;

    public RoomResponse() {
    }

    public RoomResponse(Long id, String roomName, String roomCode, Long createdBy, String createdByUsername, Integer maxParticipants, Integer currentParticipants, Boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.roomName = roomName;
        this.roomCode = roomCode;
        this.createdBy = createdBy;
        this.createdByUsername = createdByUsername;
        this.maxParticipants = maxParticipants;
        this.currentParticipants = currentParticipants;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String roomName;
        private String roomCode;
        private Long createdBy;
        private String createdByUsername;
        private Integer maxParticipants;
        private Integer currentParticipants;
        private Boolean isActive;
        private LocalDateTime createdAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder roomName(String roomName) {
            this.roomName = roomName;
            return this;
        }

        public Builder roomCode(String roomCode) {
            this.roomCode = roomCode;
            return this;
        }

        public Builder createdBy(Long createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public Builder createdByUsername(String createdByUsername) {
            this.createdByUsername = createdByUsername;
            return this;
        }

        public Builder maxParticipants(Integer maxParticipants) {
            this.maxParticipants = maxParticipants;
            return this;
        }

        public Builder currentParticipants(Integer currentParticipants) {
            this.currentParticipants = currentParticipants;
            return this;
        }

        public Builder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public RoomResponse build() {
            return new RoomResponse(id, roomName, roomCode, createdBy, createdByUsername, maxParticipants, currentParticipants, isActive, createdAt);
        }
    }

    // Getters and setters remain the same...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    public String getCreatedByUsername() { return createdByUsername; }
    public void setCreatedByUsername(String createdByUsername) { this.createdByUsername = createdByUsername; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }
    public Integer getCurrentParticipants() { return currentParticipants; }
    public void setCurrentParticipants(Integer currentParticipants) { this.currentParticipants = currentParticipants; }
    public Boolean getActive() { return isActive; }
    public void setActive(Boolean active) { isActive = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}