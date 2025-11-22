package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class ErrorMessage {
    private String error;
    private String message;
    private String details;

    public ErrorMessage() {
    }

    public ErrorMessage(String error, String message, String details) {
        this.error = error;
        this.message = message;
        this.details = details;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String error;
        private String message;
        private String details;

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder details(String details) {
            this.details = details;
            return this;
        }

        public ErrorMessage build() {
            return new ErrorMessage(error, message, details);
        }
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}
