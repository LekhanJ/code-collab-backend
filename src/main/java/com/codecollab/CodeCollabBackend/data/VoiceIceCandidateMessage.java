package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class VoiceIceCandidateMessage {
    private Long fromUserId;
    private Long toUserId;
    private Map<String, Object> candidate; // ICE candidate

    public VoiceIceCandidateMessage() {
    }

    public VoiceIceCandidateMessage(Long fromUserId, Long toUserId, Map<String, Object> candidate) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.candidate = candidate;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long fromUserId;
        private Long toUserId;
        private Map<String, Object> candidate;

        public Builder fromUserId(Long fromUserId) {
            this.fromUserId = fromUserId;
            return this;
        }

        public Builder toUserId(Long toUserId) {
            this.toUserId = toUserId;
            return this;
        }

        public Builder candidate(Map<String, Object> candidate) {
            this.candidate = candidate;
            return this;
        }

        public VoiceIceCandidateMessage build() {
            return new VoiceIceCandidateMessage(fromUserId, toUserId, candidate);
        }
    }

    public Long getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public Long getToUserId() {
        return toUserId;
    }

    public void setToUserId(Long toUserId) {
        this.toUserId = toUserId;
    }

    public Map<String, Object> getCandidate() {
        return candidate;
    }

    public void setCandidate(Map<String, Object> candidate) {
        this.candidate = candidate;
    }
}
