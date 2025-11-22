package com.codecollab.CodeCollabBackend.dto;

public class UpdateUserRequest {
    private String fullName;
    private String profilePicture;

    public UpdateUserRequest() {
    }

    public UpdateUserRequest(String fullName, String profilePicture) {
        this.fullName = fullName;
        this.profilePicture = profilePicture;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String fullName;
        private String profilePicture;

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder profilePicture(String profilePicture) {
            this.profilePicture = profilePicture;
            return this;
        }

        public UpdateUserRequest build() {
            return new UpdateUserRequest(fullName, profilePicture);
        }
    }

    // Getters and setters remain the same...
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getProfilePicture() { return profilePicture; }
    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
}