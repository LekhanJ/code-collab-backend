package com.codecollab.CodeCollabBackend.data;

public class CodeChangeMessage {
    private String code;
    private String language;
    private Long userId;
    private String username;

    public CodeChangeMessage() {
    }

    public CodeChangeMessage(String code, String language, Long userId, String username) {
        this.code = code;
        this.language = language;
        this.userId = userId;
        this.username = username;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String code;
        private String language;
        private Long userId;
        private String username;

        public Builder code(String code) {
            this.code = code;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public CodeChangeMessage build() {
            return new CodeChangeMessage(code, language, userId, username);
        }
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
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
