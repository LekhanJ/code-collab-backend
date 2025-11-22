package com.codecollab.CodeCollabBackend.service;

import com.codecollab.CodeCollabBackend.data.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class WebSocketMessageService {

    private final SimpMessagingTemplate messagingTemplate;
    private final Logger log = LoggerFactory.getLogger(WebSocketMessageService.class);

    public WebSocketMessageService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // ============ ROOM-WIDE BROADCASTS ============

    public void broadcastCodeChange(String roomCode, CodeChangeMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/code",
                    createWebSocketMessage("code-change", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting code change to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastCodeCursor(String roomCode, CodeCursorMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/code-cursors",
                    createWebSocketMessage("code-cursor", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting code cursor to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastCodeSelection(String roomCode, CodeSelectionMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/code-selections",
                    createWebSocketMessage("code-selection", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting code selection to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastCodeExecution(String roomCode, CodeExecutionMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/execution",
                    createWebSocketMessage("code-execution", message.getExecutedBy(), message.getExecutedByUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting code execution to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastWhiteboardDraw(String roomCode, WhiteboardDrawMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/whiteboard",
                    createWebSocketMessage("whiteboard-draw", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting whiteboard draw to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastWhiteboardClear(String roomCode, WhiteboardClearMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/whiteboard",
                    createWebSocketMessage("whiteboard-clear", message.getClearedBy(), message.getClearedByUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting whiteboard clear to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastGlobalCursor(String roomCode, GlobalCursorMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/global-cursors",
                    createWebSocketMessage("global-cursor", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting global cursor to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastChatMessage(String roomCode, ChatMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/chat",
                    createWebSocketMessage("chat-message", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting chat message to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastVoiceStatus(String roomCode, VoiceStatusMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/voice-status",
                    createWebSocketMessage("voice-status", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting voice status to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastUserJoin(String roomCode, UserJoinMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/users",
                    createWebSocketMessage("user-joined", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting user join to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastUserLeave(String roomCode, UserLeaveMessage message) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/users",
                    createWebSocketMessage("user-left", message.getUserId(), message.getUsername(), roomCode, message)
            );
        } catch (Exception e) {
            log.error("Error broadcasting user leave to room {}: {}", roomCode, e.getMessage());
        }
    }

    // ============ USER-SPECIFIC MESSAGES ============

    public void sendToUser(Long userId, String destination, Object message) {
        try {
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    destination,
                    message
            );
            log.debug("Sent message to user {} at destination {}", userId, destination);
        } catch (Exception e) {
            log.error("Error sending message to user {}: {}", userId, e.getMessage());
        }
    }

    public void sendVoiceOffer(Long toUserId, VoiceOfferMessage message) {
        try {
            sendToUser(toUserId, "/queue/voice-offer",
                    createWebSocketMessage("voice-offer", message.getFromUserId(), message.getFromUsername(), null, message));
            log.debug("Sent voice offer from user {} to user {}", message.getFromUserId(), toUserId);
        } catch (Exception e) {
            log.error("Error sending voice offer to user {}: {}", toUserId, e.getMessage());
        }
    }

    public void sendVoiceAnswer(Long toUserId, VoiceAnswerMessage message) {
        try {
            sendToUser(toUserId, "/queue/voice-answer",
                    createWebSocketMessage("voice-answer", message.getFromUserId(), message.getFromUsername(), null, message));
            log.debug("Sent voice answer from user {} to user {}", message.getFromUserId(), toUserId);
        } catch (Exception e) {
            log.error("Error sending voice answer to user {}: {}", toUserId, e.getMessage());
        }
    }

    public void sendVoiceIceCandidate(Long toUserId, VoiceIceCandidateMessage message) {
        try {
            sendToUser(toUserId, "/queue/voice-ice-candidate",
                    createWebSocketMessage("voice-ice-candidate", message.getFromUserId(), null, null, message));
            log.debug("Sent ICE candidate from user {} to user {}", message.getFromUserId(), toUserId);
        } catch (Exception e) {
            log.error("Error sending ICE candidate to user {}: {}", toUserId, e.getMessage());
        }
    }

    public void sendRoomState(Long userId, RoomStateMessage message) {
        try {
            sendToUser(userId, "/queue/room-state",
                    createWebSocketMessage("room-state", null, null, message.getRoomCode(), message));
            log.debug("Sent room state for room {} to user {}", message.getRoomCode(), userId);
        } catch (Exception e) {
            log.error("Error sending room state to user {}: {}", userId, e.getMessage());
        }
    }

    public void sendError(Long userId, String error, String details) {
        try {
            ErrorMessage errorMessage = ErrorMessage.builder()
                    .error("WebSocket Error")
                    .message(error)
                    .details(details)
                    .build();

            sendToUser(userId, "/queue/error",
                    createWebSocketMessage("error", null, null, null, errorMessage));
            log.warn("Sent error message to user {}: {}", userId, error);
        } catch (Exception e) {
            log.error("Error sending error message to user {}: {}", userId, e.getMessage());
        }
    }

    // ============ BULK OPERATIONS ============

    public void notifyRoomParticipants(String roomCode, String eventType, Map<String, Object> eventData) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/events",
                    createWebSocketMessage(eventType, null, null, roomCode, eventData)
            );
            log.debug("Notified room {} participants about event: {}", roomCode, eventType);
        } catch (Exception e) {
            log.error("Error notifying room participants for room {}: {}", roomCode, e.getMessage());
        }
    }

    public void sendSystemMessage(String roomCode, String message) {
        try {
            Map<String, Object> systemMessage = Map.of(
                    "type", "system",
                    "message", message,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/system",
                    createWebSocketMessage("system-message", null, "System", roomCode, systemMessage)
            );
            log.debug("Sent system message to room {}: {}", roomCode, message);
        } catch (Exception e) {
            log.error("Error sending system message to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void sendSystemMessageToUser(Long userId, String message) {
        try {
            Map<String, Object> systemMessage = Map.of(
                    "type", "system",
                    "message", message,
                    "timestamp", System.currentTimeMillis()
            );

            sendToUser(userId, "/queue/system",
                    createWebSocketMessage("system-message", null, "System", null, systemMessage));
            log.debug("Sent system message to user {}: {}", userId, message);
        } catch (Exception e) {
            log.error("Error sending system message to user {}: {}", userId, e.getMessage());
        }
    }

    public void broadcastToMultipleUsers(List<Long> userIds, String destination, Object message) {
        try {
            for (Long userId : userIds) {
                sendToUser(userId, destination, message);
            }
            log.debug("Broadcasted message to {} users", userIds.size());
        } catch (Exception e) {
            log.error("Error broadcasting to multiple users: {}", e.getMessage());
        }
    }

    // ============ ROOM MANAGEMENT BROADCASTS ============

    public void broadcastRoomSettingsUpdate(String roomCode, Map<String, Object> settings) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/settings",
                    createWebSocketMessage("room-settings-update", null, null, roomCode, settings)
            );
            log.debug("Broadcasted room settings update to room {}", roomCode);
        } catch (Exception e) {
            log.error("Error broadcasting room settings update to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastRoomStateSync(String roomCode, Map<String, Object> fullState) {
        try {
            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/sync",
                    createWebSocketMessage("room-sync", null, null, roomCode, fullState)
            );
            log.debug("Broadcasted room state sync to room {}", roomCode);
        } catch (Exception e) {
            log.error("Error broadcasting room state sync to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void broadcastConnectionStatus(String roomCode, Long userId, String username, boolean isConnected) {
        try {
            Map<String, Object> statusData = Map.of(
                    "userId", userId,
                    "username", username,
                    "isConnected", isConnected,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/connection-status",
                    createWebSocketMessage("connection-status", userId, username, roomCode, statusData)
            );
            log.debug("Broadcasted connection status for user {} in room {}: {}", username, roomCode, isConnected);
        } catch (Exception e) {
            log.error("Error broadcasting connection status to room {}: {}", roomCode, e.getMessage());
        }
    }

    // ============ ACTIVITY NOTIFICATIONS ============

    public void notifyUserActivity(String roomCode, Long userId, String username, String activity) {
        try {
            Map<String, Object> activityData = Map.of(
                    "userId", userId,
                    "username", username,
                    "activity", activity,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/activity",
                    createWebSocketMessage("user-activity", userId, username, roomCode, activityData)
            );
            log.debug("Notified user activity for user {} in room {}: {}", username, roomCode, activity);
        } catch (Exception e) {
            log.error("Error notifying user activity to room {}: {}", roomCode, e.getMessage());
        }
    }

    public void sendTypingIndicator(String roomCode, Long userId, String username, boolean isTyping) {
        try {
            Map<String, Object> typingData = Map.of(
                    "userId", userId,
                    "username", username,
                    "isTyping", isTyping,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/typing",
                    createWebSocketMessage("typing-indicator", userId, username, roomCode, typingData)
            );
        } catch (Exception e) {
            log.error("Error sending typing indicator to room {}: {}", roomCode, e.getMessage());
        }
    }

    // ============ UTILITY METHODS ============

    private WebSocketMessage createWebSocketMessage(String type, Long userId, String username, String roomCode, Object data) {
        return WebSocketMessage.builder()
                .type(type)
                .userId(userId)
                .username(username)
                .roomCode(roomCode)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    public boolean isUserConnected(Long userId) {
        try {
            // This is a basic check - you might want to implement more sophisticated presence detection
            return messagingTemplate.getMessageChannel() != null;
        } catch (Exception e) {
            log.error("Error checking user connection status for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    // ============ ROOM CLEANUP AND MAINTENANCE ============

    public void notifyRoomCleanup(String roomCode, String reason) {
        try {
            Map<String, Object> cleanupData = Map.of(
                    "reason", reason,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/cleanup",
                    createWebSocketMessage("room-cleanup", null, null, roomCode, cleanupData)
            );
            log.info("Notified room cleanup for room {}: {}", roomCode, reason);
        } catch (Exception e) {
            log.error("Error notifying room cleanup for room {}: {}", roomCode, e.getMessage());
        }
    }

    public void sendHeartbeat(String roomCode) {
        try {
            Map<String, Object> heartbeatData = Map.of(
                    "timestamp", System.currentTimeMillis(),
                    "status", "alive"
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/heartbeat",
                    createWebSocketMessage("heartbeat", null, null, roomCode, heartbeatData)
            );
        } catch (Exception e) {
            log.debug("Error sending heartbeat to room {}: {}", roomCode, e.getMessage());
        }
    }

    // ============ PERMISSION AND ROLE MANAGEMENT ============

    public void broadcastPermissionUpdate(String roomCode, Long userId, String username, Map<String, Boolean> permissions) {
        try {
            Map<String, Object> permissionData = Map.of(
                    "userId", userId,
                    "username", username,
                    "permissions", permissions,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/permissions",
                    createWebSocketMessage("permission-update", userId, username, roomCode, permissionData)
            );
            log.debug("Broadcasted permission update for user {} in room {}", username, roomCode);
        } catch (Exception e) {
            log.error("Error broadcasting permission update to room {}: {}", roomCode, e.getMessage());
        }
    }

    // ============ FILE SHARING NOTIFICATIONS ============

    public void notifyFileShare(String roomCode, Long userId, String username, Map<String, Object> fileInfo) {
        try {
            Map<String, Object> fileData = Map.of(
                    "userId", userId,
                    "username", username,
                    "fileInfo", fileInfo,
                    "timestamp", System.currentTimeMillis()
            );

            messagingTemplate.convertAndSend(
                    "/topic/room/" + roomCode + "/file-share",
                    createWebSocketMessage("file-share", userId, username, roomCode, fileData)
            );
            log.debug("Notified file share in room {} by user {}", roomCode, username);
        } catch (Exception e) {
            log.error("Error notifying file share to room {}: {}", roomCode, e.getMessage());
        }
    }
}