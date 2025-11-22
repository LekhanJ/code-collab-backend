package com.codecollab.CodeCollabBackend.controller;

import com.codecollab.CodeCollabBackend.service.RoomService;
import com.codecollab.CodeCollabBackend.service.UserService;
import com.codecollab.CodeCollabBackend.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class WebSocketController {

    private final RoomService roomService;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;
    private final Logger log;

    // Track user sessions and their rooms
    private final Map<String, String> sessionToRoom = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionToUser = new ConcurrentHashMap<>();

    public WebSocketController(RoomService roomService, UserService userService, SimpMessagingTemplate messagingTemplate) {
        this.roomService = roomService;
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
        this.log = LoggerFactory.getLogger(WebSocketController.class);
    }

    // ============ CODE EDITOR RELATED ============

    @MessageMapping("/room/{roomCode}/code-change")
    @SendTo("/topic/room/{roomCode}/code")
    public Map<String, Object> handleCodeChange(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            String code = (String) message.get("code");
            String language = (String) message.getOrDefault("language", "java");
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            roomService.updateCode(roomCode, code, language);

            return Map.of(
                    "type", "code-change",
                    "code", code,
                    "language", language,
                    "userId", userId,
                    "username", username,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling code change: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/code-cursor")
    @SendTo("/topic/room/{roomCode}/code-cursors")
    public Map<String, Object> handleCodeCursorMove(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);
            Map<String, Object> cursorData = (Map<String, Object>) message.get("cursor");

            roomService.updateCodeCursor(roomCode, userId, cursorData);

            return Map.of(
                    "type", "code-cursor-move",
                    "userId", userId,
                    "username", username,
                    "cursor", cursorData,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling code cursor move: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/code-selection")
    @SendTo("/topic/room/{roomCode}/code-selections")
    public Map<String, Object> handleCodeSelection(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);
            Map<String, Object> selection = (Map<String, Object>) message.get("selection");

            roomService.updateCodeSelection(roomCode, userId, selection);

            return Map.of(
                    "type", "code-selection",
                    "userId", userId,
                    "username", username,
                    "selection", selection,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling code selection: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    // ============ CODE EXECUTION ============

    @MessageMapping("/room/{roomCode}/code-execution")
    @SendTo("/topic/room/{roomCode}/execution")
    public Map<String, Object> handleCodeExecution(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Boolean isRunning = (Boolean) message.get("isRunning");
            String result = (String) message.get("result");
            String error = (String) message.get("error");
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            roomService.setCodeRunning(roomCode, isRunning, result, error);

            return Map.of(
                    "type", "code-execution",
                    "isRunning", isRunning,
                    "result", result != null ? result : "",
                    "error", error != null ? error : "",
                    "executedBy", userId,
                    "executedByUsername", username,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling code execution: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    // ============ WHITEBOARD RELATED ============

    @MessageMapping("/room/{roomCode}/whiteboard-draw")
    @SendTo("/topic/room/{roomCode}/whiteboard")
    public Map<String, Object> handleWhiteboardDraw(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Map<String, Object> drawData = (Map<String, Object>) message.get("drawData");
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            roomService.updateWhiteboardDraw(roomCode, drawData);

            return Map.of(
                    "type", "whiteboard-draw",
                    "drawData", drawData,
                    "userId", userId,
                    "username", username,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling whiteboard draw: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/whiteboard-clear")
    @SendTo("/topic/room/{roomCode}/whiteboard")
    public Map<String, Object> handleWhiteboardClear(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            roomService.clearWhiteboard(roomCode);

            return Map.of(
                    "type", "whiteboard-clear",
                    "clearedBy", userId,
                    "clearedByUsername", username,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling whiteboard clear: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    // ============ GLOBAL CURSOR TRACKING ============

    @MessageMapping("/room/{roomCode}/global-cursor")
    @SendTo("/topic/room/{roomCode}/global-cursors")
    public Map<String, Object> handleGlobalCursorMove(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);
            Map<String, Object> position = (Map<String, Object>) message.get("position");

            roomService.updateGlobalCursor(roomCode, userId, position);

            return Map.of(
                    "type", "global-cursor-move",
                    "userId", userId,
                    "username", username,
                    "position", position,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling global cursor move: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    // ============ TEXT CHAT ============

    @MessageMapping("/room/{roomCode}/chat")
    @SendTo("/topic/room/{roomCode}/chat")
    public Map<String, Object> handleChatMessage(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            String chatMessage = (String) message.get("message");
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            // Store chat message in room state
            roomService.addChatMessage(roomCode, userId, username, chatMessage);

            return Map.of(
                    "type", "chat-message",
                    "userId", userId,
                    "username", username,
                    "message", chatMessage,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling chat message: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    // ============ VOICE CHAT SIGNALING ============

    @MessageMapping("/room/{roomCode}/voice-offer")
    public void handleVoiceOffer(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long fromUserId = getUserIdFromSession(headerAccessor);
            String fromUsername = getUsernameFromSession(headerAccessor);
            Long toUserId = ((Number) message.get("toUserId")).longValue();
            Map<String, Object> offer = (Map<String, Object>) message.get("offer");

            messagingTemplate.convertAndSendToUser(
                    toUserId.toString(),
                    "/queue/voice-offer",
                    Map.of(
                            "type", "voice-offer",
                            "fromUserId", fromUserId,
                            "fromUsername", fromUsername,
                            "roomCode", roomCode,
                            "offer", offer,
                            "timestamp", System.currentTimeMillis()
                    )
            );
        } catch (Exception e) {
            log.error("Error handling voice offer: {}", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/voice-answer")
    public void handleVoiceAnswer(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long fromUserId = getUserIdFromSession(headerAccessor);
            String fromUsername = getUsernameFromSession(headerAccessor);
            Long toUserId = ((Number) message.get("toUserId")).longValue();
            Map<String, Object> answer = (Map<String, Object>) message.get("answer");

            messagingTemplate.convertAndSendToUser(
                    toUserId.toString(),
                    "/queue/voice-answer",
                    Map.of(
                            "type", "voice-answer",
                            "fromUserId", fromUserId,
                            "fromUsername", fromUsername,
                            "roomCode", roomCode,
                            "answer", answer,
                            "timestamp", System.currentTimeMillis()
                    )
            );
        } catch (Exception e) {
            log.error("Error handling voice answer: {}", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/voice-ice-candidate")
    public void handleVoiceIceCandidate(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long fromUserId = getUserIdFromSession(headerAccessor);
            Long toUserId = ((Number) message.get("toUserId")).longValue();
            Map<String, Object> candidate = (Map<String, Object>) message.get("candidate");

            messagingTemplate.convertAndSendToUser(
                    toUserId.toString(),
                    "/queue/voice-ice-candidate",
                    Map.of(
                            "type", "voice-ice-candidate",
                            "fromUserId", fromUserId,
                            "roomCode", roomCode,
                            "candidate", candidate,
                            "timestamp", System.currentTimeMillis()
                    )
            );
        } catch (Exception e) {
            log.error("Error handling voice ICE candidate: {}", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/voice-status")
    @SendTo("/topic/room/{roomCode}/voice-status")
    public Map<String, Object> handleVoiceStatus(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);
            Boolean isMuted = (Boolean) message.get("isMuted");
            Boolean isDeafened = (Boolean) message.get("isDeafened");

            roomService.updateVoiceStatus(roomCode, userId, isMuted, isDeafened);

            return Map.of(
                    "type", "voice-status",
                    "userId", userId,
                    "username", username,
                    "isMuted", isMuted,
                    "isDeafened", isDeafened,
                    "timestamp", System.currentTimeMillis()
            );
        } catch (Exception e) {
            log.error("Error handling voice status: {}", e.getMessage());
            return Map.of("type", "error", "message", e.getMessage());
        }
    }

    // ============ USER PRESENCE ============

    @MessageMapping("/room/{roomCode}/user-join")
    public void handleUserJoin(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            String sessionId = headerAccessor.getSessionId();
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            // Track session
            sessionToRoom.put(sessionId, roomCode);
            sessionToUser.put(sessionId, userId);

            // Add user to room state
            roomService.addUserToRoom(roomCode, userId);

            // Notify room about new user
            messagingTemplate.convertAndSend("/topic/room/" + roomCode + "/users",
                    Map.of(
                            "type", "user-joined",
                            "userId", userId,
                            "username", username,
                            "timestamp", System.currentTimeMillis()
                    ));

            // Send current room state to the joining user
            sendRoomStateToUser(roomCode, userId);

        } catch (Exception e) {
            log.error("Error handling user join: {}", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomCode}/user-leave")
    public void handleUserLeave(
            @DestinationVariable String roomCode,
            Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {

        try {
            String sessionId = headerAccessor.getSessionId();
            Long userId = getUserIdFromSession(headerAccessor);
            String username = getUsernameFromSession(headerAccessor);

            handleUserDisconnect(sessionId, userId, username, roomCode);

        } catch (Exception e) {
            log.error("Error handling user leave: {}", e.getMessage());
        }
    }

    // ============ CONNECTION EVENTS ============

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        log.info("WebSocket connection established: {}", sessionId);
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        String roomCode = sessionToRoom.get(sessionId);
        Long userId = sessionToUser.get(sessionId);

        if (roomCode != null && userId != null) {
            try {
                User user = userService.findById(userId);
                handleUserDisconnect(sessionId, userId, user.getUsername(), roomCode);
            } catch (Exception e) {
                log.error("Error handling disconnect for session {}: {}", sessionId, e.getMessage());
            }
        }

        log.info("WebSocket connection closed: {}", sessionId);
    }

    // ============ UTILITY METHODS ============

    private Long getUserIdFromSession(SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        if (principal != null) {
            User user = userService.findByUsername(principal.getName());
            return user.getId();
        }
        throw new RuntimeException("User not authenticated");
    }

    private String getUsernameFromSession(SimpMessageHeaderAccessor headerAccessor) {
        Principal principal = headerAccessor.getUser();
        if (principal != null) {
            return principal.getName();
        }
        throw new RuntimeException("User not authenticated");
    }

    private void handleUserDisconnect(String sessionId, Long userId, String username, String roomCode) {
        // Remove user from room state
        roomService.removeUserFromRoom(roomCode, userId);

        // Clean up session tracking
        sessionToRoom.remove(sessionId);
        sessionToUser.remove(sessionId);

        // Notify room about user leaving
        messagingTemplate.convertAndSend("/topic/room/" + roomCode + "/users",
                Map.of(
                        "type", "user-left",
                        "userId", userId,
                        "username", username,
                        "timestamp", System.currentTimeMillis()
                ));

        log.info("User {} disconnected from room: {}", username, roomCode);
    }

    private void sendRoomStateToUser(String roomCode, Long userId) {
        try {
            Map<String, Object> roomState = roomService.getRoomStateForUser(roomCode);
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/room-state",
                    Map.of(
                            "type", "room-state",
                            "roomCode", roomCode,
                            "state", roomState,
                            "timestamp", System.currentTimeMillis()
                    )
            );
        } catch (Exception e) {
            log.error("Error sending room state to user {}: {}", userId, e.getMessage());
        }
    }
}