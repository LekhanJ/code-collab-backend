package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class CodeSelectionMessage {
    private Long userId;
    private String username;
    private Map<String, Object> selection; // Contains start, end positions

    public CodeSelectionMessage() {
    }

    public CodeSelectionMessage(Long userId, String username, Map<String, Object> selection) {
        this.userId = userId;
        this.username = username;
        this.selection = selection;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String username;
        private Map<String, Object> selection;

        public Builder selection(Map<String, Object> selection) {
            this.selection = selection;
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

        public CodeSelectionMessage build() {
            return new CodeSelectionMessage(userId, username, selection);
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

    public Map<String, Object> getSelection() {
        return selection;
    }

    public void setSelection(Map<String, Object> selection) {
        this.selection = selection;
    }
}
