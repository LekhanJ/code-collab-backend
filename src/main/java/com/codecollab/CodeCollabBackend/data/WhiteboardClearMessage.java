package com.codecollab.CodeCollabBackend.data;

public class WhiteboardClearMessage {
    private Long clearedBy;
    private String clearedByUsername;

    public WhiteboardClearMessage() {
    }

    public WhiteboardClearMessage(Long clearedBy, String clearedByUsername) {
        this.clearedBy = clearedBy;
        this.clearedByUsername = clearedByUsername;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long clearedBy;
        private String clearedByUsername;

        public Builder clearedBy(Long clearedBy) {
            this.clearedBy = clearedBy;
            return this;
        }

        public Builder clearedByUsername(String clearedByUsername) {
            this.clearedByUsername = clearedByUsername;
            return this;
        }

        public WhiteboardClearMessage build() {
            return new WhiteboardClearMessage(clearedBy, clearedByUsername);
        }
    }

    public Long getClearedBy() {
        return clearedBy;
    }

    public void setClearedBy(Long clearedBy) {
        this.clearedBy = clearedBy;
    }

    public String getClearedByUsername() {
        return clearedByUsername;
    }

    public void setClearedByUsername(String clearedByUsername) {
        this.clearedByUsername = clearedByUsername;
    }
}
