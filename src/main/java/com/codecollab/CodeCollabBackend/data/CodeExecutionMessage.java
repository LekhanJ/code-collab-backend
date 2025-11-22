package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class CodeExecutionMessage {
    private Boolean isRunning;
    private String result;
    private String error;
    private Long executedBy;
    private String executedByUsername;

    public CodeExecutionMessage() {
    }

    public CodeExecutionMessage(Boolean isRunning, String result, String error, Long executedBy, String executedByUsername) {
        this.isRunning = isRunning;
        this.result = result;
        this.error = error;
        this.executedBy = executedBy;
        this.executedByUsername = executedByUsername;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Boolean isRunning;
        private String result;
        private String error;
        private Long executedBy;
        private String executedByUsername;

        public Builder executedByUsername(String executedByUsername) {
            this.executedByUsername = executedByUsername;
            return this;
        }

        public Builder executedBy(Long executedBy) {
            this.executedBy = executedBy;
            return this;
        }

        public Builder isRunning(Boolean isRunning) {
            this.isRunning = isRunning;
            return this;
        }

        public Builder result(String result) {
            this.result = result;
            return this;
        }

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public CodeExecutionMessage build() {
            return new CodeExecutionMessage(isRunning, result, error, executedBy, executedByUsername);
        }
    }

    public Boolean getRunning() {
        return isRunning;
    }

    public void setRunning(Boolean running) {
        isRunning = running;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Long getExecutedBy() {
        return executedBy;
    }

    public void setExecutedBy(Long executedBy) {
        this.executedBy = executedBy;
    }

    public String getExecutedByUsername() {
        return executedByUsername;
    }

    public void setExecutedByUsername(String executedByUsername) {
        this.executedByUsername = executedByUsername;
    }
}
