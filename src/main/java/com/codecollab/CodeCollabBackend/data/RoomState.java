package com.codecollab.CodeCollabBackend.data;

import com.fasterxml.jackson.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS, include = JsonTypeInfo.As.PROPERTY, property = "@class")
@JsonIgnoreProperties(ignoreUnknown = true) // Add this for safer deserialization
public class RoomState implements Serializable {

    private static final long serialVersionUID = 1L; // Add version for Serializable

    private Long roomId;
    private String roomCode;
    private String roomName;

    // Code Editor State
    private String currentCode = ""; // Current code in the editor
    private String language = "java"; // Programming language

    // Execution State
    private Boolean codeRunning = false;
    private String lastExecutionResult = "";
    private String lastExecutionError = "";

    // User Management
    @JsonIgnore // Exclude from JSON to avoid serialization issues
    private Set<Long> activeUsers = ConcurrentHashMap.newKeySet(); // Currently active users

    @JsonIgnore // Exclude from JSON to avoid serialization issues
    private Map<Long, String> userCursors = new ConcurrentHashMap<>(); // User cursor positions (legacy)

    // For JSON serialization, use simple collections
    @JsonProperty("activeUsers")
    private List<Long> activeUsersList = new ArrayList<>();

    @JsonProperty("userCursors")
    private Map<String, String> userCursorsMap = new HashMap<>();

    // Whiteboard State (simplified - detailed data stored separately in Redis)
    private Map<String, Object> whiteboardData = new ConcurrentHashMap<>(); // Basic whiteboard metadata

    // Activity Tracking
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastActivity = LocalDateTime.now();

    // Room Settings
    private Boolean allowVoiceChat = true;
    private Boolean allowWhiteboard = true;
    private Boolean allowCodeExecution = true;

    private Integer activeUserCount = 0;

    public RoomState() {
    }

    public RoomState(Long roomId, String roomCode, String roomName, String currentCode, String language, Boolean codeRunning, String lastExecutionResult, String lastExecutionError, Set<Long> activeUsers, Map<Long, String> userCursors, List<Long> activeUsersList, Map<String, String> userCursorsMap, Map<String, Object> whiteboardData, LocalDateTime lastActivity, Boolean allowVoiceChat, Boolean allowWhiteboard, Boolean allowCodeExecution, Integer activeUserCount) {
        this.roomId = roomId;
        this.roomCode = roomCode;
        this.roomName = roomName;
        this.currentCode = currentCode;
        this.language = language;
        this.codeRunning = codeRunning;
        this.lastExecutionResult = lastExecutionResult;
        this.lastExecutionError = lastExecutionError;
        this.activeUsers = activeUsers;
        this.userCursors = userCursors;
        this.activeUsersList = activeUsersList;
        this.userCursorsMap = userCursorsMap;
        this.whiteboardData = whiteboardData;
        this.lastActivity = lastActivity;
        this.allowVoiceChat = allowVoiceChat;
        this.allowWhiteboard = allowWhiteboard;
        this.allowCodeExecution = allowCodeExecution;
        this.activeUserCount = activeUserCount;
    }

    @JsonIgnore
    public Set<Long> getActiveUsers() {
        return activeUsers;
    }

    @JsonIgnore
    public void setActiveUsers(Set<Long> activeUsers) {
        this.activeUsers = activeUsers;
        this.activeUsersList = new ArrayList<>(activeUsers);
    }

    public List<Long> getActiveUsersList() {
        return new ArrayList<>(activeUsers);
    }

    public void setActiveUsersList(List<Long> activeUsersList) {
        this.activeUsersList = activeUsersList;
        this.activeUsers = ConcurrentHashMap.newKeySet();
        this.activeUsers.addAll(activeUsersList);
    }

    @JsonIgnore
    public Map<Long, String> getUserCursors() {
        return userCursors;
    }

    @JsonIgnore
    public void setUserCursors(Map<Long, String> userCursors) {
        this.userCursors = userCursors;
        // Convert Long keys to String for JSON serialization
        this.userCursorsMap = new HashMap<>();
        for (Map.Entry<Long, String> entry : userCursors.entrySet()) {
            this.userCursorsMap.put(entry.getKey().toString(), entry.getValue());
        }
    }

    public Map<String, String> getUserCursorsMap() {
        // Convert current userCursors to String keys for JSON
        Map<String, String> result = new HashMap<>();
        for (Map.Entry<Long, String> entry : userCursors.entrySet()) {
            result.put(entry.getKey().toString(), entry.getValue());
        }
        return result;
    }

    public void setUserCursorsMap(Map<String, String> userCursorsMap) {
        this.userCursorsMap = userCursorsMap;
        // Convert String keys back to Long for internal use
        this.userCursors = new ConcurrentHashMap<>();
        if (userCursorsMap != null) {
            for (Map.Entry<String, String> entry : userCursorsMap.entrySet()) {
                try {
                    Long userId = Long.parseLong(entry.getKey());
                    this.userCursors.put(userId, entry.getValue());
                } catch (NumberFormatException e) {
                    System.err.println("Invalid user ID in cursor map: " + entry.getKey());
                }
            }
        }
    }

    // Helper methods for manipulating cursors
    public void addUserCursor(Long userId, String cursorPosition) {
        this.userCursors.put(userId, cursorPosition);
    }

    public void removeUserCursor(Long userId) {
        this.userCursors.remove(userId);
    }

    public String getUserCursor(Long userId) {
        return this.userCursors.get(userId);
    }

    // Additional Methods for convenience
    public void addActiveUser(Long userId) {
        this.activeUsers.add(userId);
        this.lastActivity = LocalDateTime.now();
    }

    public void removeActiveUser(Long userId) {
        this.activeUsers.remove(userId);
        this.userCursors.remove(userId);
        this.lastActivity = LocalDateTime.now();
    }

    public boolean isUserActive(Long userId) {
        return this.activeUsers.contains(userId);
    }

    public int getActiveUserCount() {
        return this.activeUsers.size();
    }

    public void updateActivity() {
        this.lastActivity = LocalDateTime.now();
    }

    // Static method to get builder
    public static Builder builder() {
        return new Builder();
    }

    // Inner Builder class
    public static class Builder {
        private Long roomId;
        private String roomCode;
        private String roomName;
        private String currentCode = "";
        private String language = "java";
        private Boolean codeRunning = false;
        private String lastExecutionResult = "";
        private String lastExecutionError = "";
        private Set<Long> activeUsers = ConcurrentHashMap.newKeySet(); // Currently active users
        private Map<Long, String> userCursors = new ConcurrentHashMap<>(); // User cursor positions (legacy)
        private List<Long> activeUsersList = new ArrayList<>();
        private Map<String, String> userCursorsMap = new HashMap<>();
        private Map<String, Object> whiteboardData = new ConcurrentHashMap<>(); // Basic whiteboard metadata
        private LocalDateTime lastActivity = LocalDateTime.now();
        private Boolean allowVoiceChat = true;
        private Boolean allowWhiteboard = true;
        private Boolean allowCodeExecution = true;
        private Integer activeUserCount = 0;

        public Builder activeUserCount(Integer activeUserCount) {
            this.activeUserCount = activeUserCount;
            return this;
        }

        public Builder userCursorsMap(Map<String, String> userCursorsMap) {
            this.userCursors = userCursors;
            return this;
        }

        public Builder activeUsersList(List<Long> activeUsersList) {
            this.activeUsersList = activeUsersList;
            return this;
        }

        public Builder allowCodeExecution(Boolean allowCodeExecution) {
            this.allowCodeExecution = allowCodeExecution;
            return this;
        }

        public Builder allowWhiteBoard(Boolean allowWhiteboard) {
            this.allowWhiteboard = allowWhiteboard;
            return this;
        }

        public Builder allowVoiceChat(Boolean allowVoiceChat) {
            this.allowVoiceChat = allowVoiceChat;
            return this;
        }

        public Builder roomId(Long roomId) {
            this.roomId = roomId;
            return this;
        }

        public Builder roomCode(String roomCode) {
            this.roomCode = roomCode;
            return this;
        }

        public Builder roomName(String roomName) {
            this.roomName = roomName;
            return this;
        }

        public Builder currentCode(String currentCode) {
            this.currentCode = currentCode;
            return this;
        }

        public Builder language(String language) {
            this.language = language;
            return this;
        }

        public Builder whiteboardData(Map<String, Object> whiteboardData) {
            this.whiteboardData = whiteboardData;
            return this;
        }

        public Builder activeUsers(Set<Long> activeUsers) {
            this.activeUsers = activeUsers;
            return this;
        }

        public Builder userCursors(Map<Long, String> userCursors) {
            this.userCursors = userCursors;
            return this;
        }

        public Builder lastActivity(LocalDateTime lastActivity) {
            this.lastActivity = lastActivity;
            return this;
        }

        public Builder codeRunning(Boolean codeRunning) {
            this.codeRunning = codeRunning;
            return this;
        }

        public Builder lastExecutionResult(String lastExecutionResult) {
            this.lastExecutionResult = lastExecutionResult;
            return this;
        }

        public Builder lastExecutionError(String lastExecutionError) {
            this.lastExecutionError = lastExecutionError;
            return this;
        }

        public RoomState build() {
            return new RoomState(roomId, roomCode, roomName, currentCode, language, codeRunning,
                    lastExecutionResult, lastExecutionError, activeUsers, userCursors, activeUsersList,
                    userCursorsMap, whiteboardData, lastActivity, allowVoiceChat, allowWhiteboard,
                    allowCodeExecution, activeUserCount);
        }
    }

    // All existing getters and setters remain the same
    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getCurrentCode() {
        return currentCode;
    }

    public void setCurrentCode(String currentCode) {
        this.currentCode = currentCode;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Map<String, Object> getWhiteboardData() {
        return whiteboardData;
    }

    public void setWhiteboardData(Map<String, Object> whiteboardData) {
        this.whiteboardData = whiteboardData;
    }

    public LocalDateTime getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(LocalDateTime lastActivity) {
        this.lastActivity = lastActivity;
    }

    public Boolean getCodeRunning() {
        return codeRunning;
    }

    public void setCodeRunning(Boolean codeRunning) {
        this.codeRunning = codeRunning;
    }

    public String getLastExecutionResult() {
        return lastExecutionResult;
    }

    public void setLastExecutionResult(String lastExecutionResult) {
        this.lastExecutionResult = lastExecutionResult;
    }

    public String getLastExecutionError() {
        return lastExecutionError;
    }

    public void setLastExecutionError(String lastExecutionError) {
        this.lastExecutionError = lastExecutionError;
    }

    public Boolean getAllowVoiceChat() {
        return allowVoiceChat;
    }

    public void setAllowVoiceChat(Boolean allowVoiceChat) {
        this.allowVoiceChat = allowVoiceChat;
    }

    public Boolean getAllowWhiteboard() {
        return allowWhiteboard;
    }

    public void setAllowWhiteboard(Boolean allowWhiteboard) {
        this.allowWhiteboard = allowWhiteboard;
    }

    public Boolean getAllowCodeExecution() {
        return allowCodeExecution;
    }

    public void setAllowCodeExecution(Boolean allowCodeExecution) {
        this.allowCodeExecution = allowCodeExecution;
    }

    public void setActiveUserCount(Integer activeUserCount) {
        this.activeUserCount = activeUserCount;
    }

    @Override
    public String toString() {
        return "RoomState{" +
                "roomId=" + roomId +
                ", roomCode='" + roomCode + '\'' +
                ", roomName='" + roomName + '\'' +
                ", currentCode='" + currentCode + '\'' +
                ", language='" + language + '\'' +
                ", codeRunning=" + codeRunning +
                ", lastExecutionResult='" + lastExecutionResult + '\'' +
                ", lastExecutionError='" + lastExecutionError + '\'' +
                ", activeUsers=" + activeUsers +
                ", userCursors=" + userCursors +
                ", whiteboardData=" + whiteboardData +
                ", lastActivity=" + lastActivity +
                ", allowVoiceChat=" + allowVoiceChat +
                ", allowWhiteboard=" + allowWhiteboard +
                ", allowCodeExecution=" + allowCodeExecution +
                '}';
    }
}