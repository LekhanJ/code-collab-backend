package com.codecollab.CodeCollabBackend.data;

import java.util.Map;

public class RoomStateMessage {
    private String roomCode;
    private Map<String, Object> state;

    public RoomStateMessage() {
    }

    public RoomStateMessage(String roomCode, Map<String, Object> state) {
        this.roomCode = roomCode;
        this.state = state;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String roomCode;
        private Map<String, Object> state;

        public Builder roomCode(String roomCode) {
            this.roomCode = roomCode;
            return this;
        }

        public Builder state(Map<String, Object> state) {
            this.state = state;
            return this;
        }

        public RoomStateMessage build() {
            return new RoomStateMessage(roomCode, state);
        }
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public Map<String, Object> getState() {
        return state;
    }

    public void setState(Map<String, Object> state) {
        this.state = state;
    }
}
