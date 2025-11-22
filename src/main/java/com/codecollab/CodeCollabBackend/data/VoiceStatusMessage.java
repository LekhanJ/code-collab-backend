package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class VoiceStatusMessage {
    private Long userId;
    private String username;
    private Boolean isMuted;
    private Boolean isDeafened;

    public VoiceStatusMessage() {
    }

    public VoiceStatusMessage(Long userId, String username, Boolean isMuted, Boolean isDeafened) {
        this.userId = userId;
        this.username = username;
        this.isMuted = isMuted;
        this.isDeafened = isDeafened;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String username;
        private Boolean isMuted;
        private Boolean isDeafened;

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder isMuted(Boolean isMuted) {
            this.isMuted = isMuted;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder isDeafened(Boolean isDeafened) {
            this.isDeafened = isDeafened;
            return this;
        }

        public VoiceStatusMessage build() {
            return new VoiceStatusMessage(userId, username, isMuted, isDeafened);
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

    public Boolean getMuted() {
        return isMuted;
    }

    public void setMuted(Boolean muted) {
        isMuted = muted;
    }

    public Boolean getDeafened() {
        return isDeafened;
    }

    public void setDeafened(Boolean deafened) {
        isDeafened = deafened;
    }
}
