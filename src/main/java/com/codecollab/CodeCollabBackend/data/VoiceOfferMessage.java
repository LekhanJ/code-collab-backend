package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class VoiceOfferMessage {
    private Long fromUserId;
    private String fromUsername;
    private Long toUserId;
    private Map<String, Object> offer; // WebRTC offer

    public VoiceOfferMessage() {
    }

    public VoiceOfferMessage(Long fromUserId, String fromUsername, Long toUserId, Map<String, Object> offer) {
        this.fromUserId = fromUserId;
        this.fromUsername = fromUsername;
        this.toUserId = toUserId;
        this.offer = offer;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long fromUserId;
        private String fromUsername;
        private Long toUserId;
        private Map<String, Object> offer;

        public Builder fromUserId(Long fromUserId) {
            this.fromUserId = fromUserId;
            return this;
        }

        public Builder toUserId(Long toUserId) {
            this.toUserId = toUserId;
            return this;
        }

        public Builder fromUsername(String fromUsername) {
            this.fromUsername = fromUsername;
            return this;
        }

        public Builder offer(Map<String, Object> offer) {
            this.offer = offer;
            return this;
        }

        public VoiceOfferMessage build() {
            return new VoiceOfferMessage(fromUserId, fromUsername, toUserId, offer);
        }
    }

    public Long getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public String getFromUsername() {
        return fromUsername;
    }

    public void setFromUsername(String fromUsername) {
        this.fromUsername = fromUsername;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    public Map<String, Object> getOffer() {
        return offer;
    }

    public void setOffer(Map<String, Object> offer) {
        this.offer = offer;
    }
}
