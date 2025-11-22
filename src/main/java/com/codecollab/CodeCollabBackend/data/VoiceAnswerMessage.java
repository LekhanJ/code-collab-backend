package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class VoiceAnswerMessage {
    private Long fromUserId;
    private String fromUsername;
    private Long toUserId;
    private Map<String, Object> answer; // WebRTC answer

    public VoiceAnswerMessage() {
    }

    public VoiceAnswerMessage(Long fromUserId, String fromUsername, Long toUserId, Map<String, Object> answer) {
        this.fromUserId = fromUserId;
        this.fromUsername = fromUsername;
        this.toUserId = toUserId;
        this.answer = answer;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long fromUserId;
        private String fromUsername;
        private Long toUserId;
        private Map<String, Object> answer;

        public Builder fromUserId(Long fromUserId) {
            this.fromUserId = fromUserId;
            return this;
        }

        public Builder fromUsername(String fromUsername) {
            this.fromUsername = fromUsername;
            return this;
        }

        public Builder toUserId(Long toUserId) {
            this.toUserId = toUserId;
            return this;
        }

        public Builder answer(Map<String, Object> answer) {
            this.answer = answer;
            return this;
        }

        public VoiceAnswerMessage build() {
            return new VoiceAnswerMessage(fromUserId, fromUsername, toUserId, answer);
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

    public Map<String, Object> getAnswer() {
        return answer;
    }

    public void setAnswer(Map<String, Object> answer) {
        this.answer = answer;
    }
}
