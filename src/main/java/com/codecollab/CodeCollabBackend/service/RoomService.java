package com.codecollab.CodeCollabBackend.service;

import com.codecollab.CodeCollabBackend.dto.*;
import com.codecollab.CodeCollabBackend.entity.Room;
import com.codecollab.CodeCollabBackend.entity.RoomParticipant;
import com.codecollab.CodeCollabBackend.entity.User;
import com.codecollab.CodeCollabBackend.data.RoomState;
import com.codecollab.CodeCollabBackend.repository.RoomParticipantRepository;
import com.codecollab.CodeCollabBackend.repository.RoomRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomParticipantRepository roomParticipantRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String ROOM_STATE_PREFIX = "room:state:";
    private static final String ROOM_CODE_CURSORS_PREFIX = "room:code:cursors:";
    private static final String ROOM_CODE_SELECTIONS_PREFIX = "room:code:selections:";
    private static final String ROOM_GLOBAL_CURSORS_PREFIX = "room:global:cursors:";
    private static final String ROOM_WHITEBOARD_PREFIX = "room:whiteboard:";
    private static final String ROOM_CHAT_PREFIX = "room:chat:";
    private static final String ROOM_VOICE_STATUS_PREFIX = "room:voice:status:";
    private static final long ROOM_STATE_TTL = 24; // 24 hours
    private static final int MAX_CHAT_MESSAGES = 100; // Maximum chat messages to store

    private final Logger log = LoggerFactory.getLogger(RoomService.class);

    public RoomService(RoomRepository roomRepository, RoomParticipantRepository roomParticipantRepository,
                       UserService userService, PasswordEncoder passwordEncoder,
                       RedisTemplate<String, Object> redisTemplate) {
        this.roomRepository = roomRepository;
        this.roomParticipantRepository = roomParticipantRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.redisTemplate = redisTemplate;
    }

    @Transactional
    public RoomResponse createRoom(CreateRoomRequest request, String username) {
        // Check if room name already exists
        if (roomRepository.existsByRoomName(request.getRoomName())) {
            throw new RuntimeException("Room name already exists");
        }

        User creator = userService.findByUsername(username);

        // Generate unique room code
        String roomCode;
        do {
            roomCode = generateRoomCode();
        } while (roomRepository.existsByRoomCode(roomCode));

        // Create room
        Room room = Room.builder()
                .roomName(request.getRoomName())
                .password(passwordEncoder.encode(request.getPassword()))
                .roomCode(roomCode)
                .createdBy(creator.getId())
                .maxParticipants(request.getMaxParticipants())
                .isActive(true)
                .build();

        room = roomRepository.save(room);

        // Add creator as participant
        RoomParticipant participant = RoomParticipant.builder()
                .roomId(room.getId())
                .userId(creator.getId())
                .isActive(true)
                .build();

        roomParticipantRepository.save(participant);

        // Initialize room state in Redis
        initializeRoomState(room);

        log.info("Room created: {} by user: {}", room.getRoomName(), username);

        return mapToRoomResponse(room, creator.getUsername(), 1);
    }

    @Transactional
    public RoomResponse joinRoom(JoinRoomRequest request, String username) {
        // Find room by name
        Room room = roomRepository.findByRoomName(request.getRoomName())
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.getIsActive()) {
            throw new RuntimeException("Room is not active");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), room.getPassword())) {
            throw new RuntimeException("Invalid room password");
        }

        User user = userService.findByUsername(username);

        // Check if user is already in the room
        Optional<RoomParticipant> existingParticipant = roomParticipantRepository
                .findByRoomIdAndUserIdAndIsActive(room.getId(), user.getId(), true);

        if (existingParticipant.isPresent()) {
            throw new RuntimeException("User is already in the room");
        }

        // Check room capacity
        Integer currentParticipants = roomParticipantRepository.countActiveParticipantsByRoomId(room.getId());
        if (currentParticipants >= room.getMaxParticipants()) {
            throw new RuntimeException("Room is full");
        }

        // Add user as participant
        RoomParticipant participant = RoomParticipant.builder()
                .roomId(room.getId())
                .userId(user.getId())
                .isActive(true)
                .build();

        roomParticipantRepository.save(participant);

        User creator = userService.findById(room.getCreatedBy());

        log.info("User {} joined room: {}", username, room.getRoomName());

        return mapToRoomResponse(room, creator.getUsername(), currentParticipants + 1);
    }

    @Transactional
    public void leaveRoom(String roomCode, String username) {
        Room room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        User user = userService.findByUsername(username);

        // Find and deactivate participation
        RoomParticipant participant = roomParticipantRepository
                .findByRoomIdAndUserIdAndIsActive(room.getId(), user.getId(), true)
                .orElseThrow(() -> new RuntimeException("User is not in the room"));

        participant.setIsActive(false);
        roomParticipantRepository.save(participant);

        // Remove user from room state in Redis
        removeUserFromRoom(roomCode, user.getId());

        // Check if room should be deactivated (no active participants)
        Integer activeParticipants = roomParticipantRepository.countActiveParticipantsByRoomId(room.getId());
        if (activeParticipants == 0) {
            room.setIsActive(false);
            roomRepository.save(room);

            // Remove room state from Redis
            deleteRoomState(roomCode);
        }

        log.info("User {} left room: {}", username, room.getRoomName());
    }

    // ============ CODE EDITOR METHODS ============

    public void updateCode(String roomCode, String code, String language) {
        RoomState roomState = getRoomState(roomCode);
        roomState.setCurrentCode(code);
        roomState.setLanguage(language);
        updateRoomState(roomCode, roomState);
    }

    public void updateCodeCursor(String roomCode, Long userId, Map<String, Object> cursorData) {
        String key = ROOM_CODE_CURSORS_PREFIX + roomCode;
        redisTemplate.opsForHash().put(key, userId.toString(), cursorData);
        redisTemplate.expire(key, ROOM_STATE_TTL, TimeUnit.HOURS);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    public void updateCodeSelection(String roomCode, Long userId, Map<String, Object> selection) {
        String key = ROOM_CODE_SELECTIONS_PREFIX + roomCode;
        redisTemplate.opsForHash().put(key, userId.toString(), selection);
        redisTemplate.expire(key, ROOM_STATE_TTL, TimeUnit.HOURS);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    public void setCodeRunning(String roomCode, boolean isRunning, String result, String error) {
        RoomState roomState = getRoomState(roomCode);
        roomState.setCodeRunning(isRunning);
        if (result != null) {
            roomState.setLastExecutionResult(result);
        }
        if (error != null) {
            roomState.setLastExecutionError(error);
        }
        updateRoomState(roomCode, roomState);
    }

    // ============ WHITEBOARD METHODS ============

    public void updateWhiteboardDraw(String roomCode, Map<String, Object> drawData) {
        String key = ROOM_WHITEBOARD_PREFIX + roomCode;

        // Get current whiteboard data
        List<Object> whiteboardData = redisTemplate.opsForList().range(key, 0, -1);
        if (whiteboardData == null) {
            whiteboardData = new ArrayList<>();
        }

        // Add new draw data
        redisTemplate.opsForList().rightPush(key, drawData);
        redisTemplate.expire(key, ROOM_STATE_TTL, TimeUnit.HOURS);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    public void clearWhiteboard(String roomCode) {
        String key = ROOM_WHITEBOARD_PREFIX + roomCode;
        redisTemplate.delete(key);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    // ============ GLOBAL CURSOR METHODS ============

    public void updateGlobalCursor(String roomCode, Long userId, Map<String, Object> position) {
        String key = ROOM_GLOBAL_CURSORS_PREFIX + roomCode;
        redisTemplate.opsForHash().put(key, userId.toString(), position);
        redisTemplate.expire(key, ROOM_STATE_TTL, TimeUnit.HOURS);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    // ============ CHAT METHODS ============

    public void addChatMessage(String roomCode, Long userId, String username, String message) {
        String key = ROOM_CHAT_PREFIX + roomCode;

        Map<String, Object> chatMessage = Map.of(
                "userId", userId,
                "username", username,
                "message", message,
                "timestamp", System.currentTimeMillis()
        );

        // Add message to list
        redisTemplate.opsForList().rightPush(key, chatMessage);

        // Keep only last MAX_CHAT_MESSAGES messages
        redisTemplate.opsForList().trim(key, -MAX_CHAT_MESSAGES, -1);
        redisTemplate.expire(key, ROOM_STATE_TTL, TimeUnit.HOURS);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    // ============ VOICE CHAT METHODS ============

    public void updateVoiceStatus(String roomCode, Long userId, Boolean isMuted, Boolean isDeafened) {
        String key = ROOM_VOICE_STATUS_PREFIX + roomCode;

        Map<String, Object> voiceStatus = Map.of(
                "isMuted", isMuted != null ? isMuted : false,
                "isDeafened", isDeafened != null ? isDeafened : false,
                "timestamp", System.currentTimeMillis()
        );

        redisTemplate.opsForHash().put(key, userId.toString(), voiceStatus);
        redisTemplate.expire(key, ROOM_STATE_TTL, TimeUnit.HOURS);

        // Update room activity
        updateRoomActivity(roomCode);
    }

    // ============ USER PRESENCE METHODS ============

    public void addUserToRoom(String roomCode, Long userId) {
        RoomState roomState = getRoomState(roomCode);
        roomState.getActiveUsers().add(userId);
        updateRoomState(roomCode, roomState);
    }

    public void removeUserFromRoom(String roomCode, Long userId) {
        try {
            RoomState roomState = getRoomState(roomCode);
            roomState.getActiveUsers().remove(userId);
            roomState.getUserCursors().remove(userId);
            updateRoomState(roomCode, roomState);

            // Clean up user-specific data
            cleanupUserData(roomCode, userId);
        } catch (Exception e) {
            log.warn("Could not remove user {} from room state {}: {}", userId, roomCode, e.getMessage());
        }
    }

    private void cleanupUserData(String roomCode, Long userId) {
        // Remove code cursor
        String codeCursorsKey = ROOM_CODE_CURSORS_PREFIX + roomCode;
        redisTemplate.opsForHash().delete(codeCursorsKey, userId.toString());

        // Remove code selection
        String codeSelectionsKey = ROOM_CODE_SELECTIONS_PREFIX + roomCode;
        redisTemplate.opsForHash().delete(codeSelectionsKey, userId.toString());

        // Remove global cursor
        String globalCursorsKey = ROOM_GLOBAL_CURSORS_PREFIX + roomCode;
        redisTemplate.opsForHash().delete(globalCursorsKey, userId.toString());

        // Remove voice status
        String voiceStatusKey = ROOM_VOICE_STATUS_PREFIX + roomCode;
        redisTemplate.opsForHash().delete(voiceStatusKey, userId.toString());
    }

    // ============ ROOM STATE METHODS ============

    public RoomState getRoomState(String roomCode) {
        String key = ROOM_STATE_PREFIX + roomCode;
        Object rawValue = redisTemplate.opsForValue().get(key);

        RoomState roomState = null;

        if (rawValue != null) {
            if (rawValue instanceof LinkedHashMap) {
                // Convert LinkedHashMap to RoomState using ObjectMapper
                ObjectMapper mapper = new ObjectMapper();
                mapper.registerModule(new JavaTimeModule());
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

                try {
                    String json = mapper.writeValueAsString(rawValue);
                    roomState = mapper.readValue(json, RoomState.class);
                } catch (Exception e) {
                    System.err.println("Error converting LinkedHashMap to RoomState: " + e.getMessage());
                    // Fall back to recreating from database
                    roomState = null;
                }
            } else if (rawValue instanceof RoomState) {
                roomState = (RoomState) rawValue;
            }
        }

        System.out.println("**");
        if (roomState != null) {
            System.out.println(roomState.toString());
        } else {
            System.out.println("RoomState is null, will recreate from database");
        }
        System.out.println("**");

        if (roomState == null) {
            // If not in Redis, try to recreate from database
            Room room = roomRepository.findByRoomCode(roomCode)
                    .orElseThrow(() -> new RuntimeException("Room not found"));

            if (room.getIsActive()) {
                roomState = initializeRoomState(room);
            } else {
                throw new RuntimeException("Room is not active");
            }
        }

        return roomState;
    }

    public Map<String, Object> getRoomStateForUser(String roomCode) {
        // Validate input
        if (roomCode == null || roomCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Room code cannot be null or empty");
        }

        RoomState roomState = getRoomState(roomCode);
        if (roomState == null) {
            throw new IllegalStateException("Room state not found for code: " + roomCode);
        }

        // Get additional state data from Redis with error handling
        Map<Object, Object> codeCursors = safeGetHashEntries(ROOM_CODE_CURSORS_PREFIX + roomCode);
        Map<Object, Object> codeSelections = safeGetHashEntries(ROOM_CODE_SELECTIONS_PREFIX + roomCode);
        Map<Object, Object> globalCursors = safeGetHashEntries(ROOM_GLOBAL_CURSORS_PREFIX + roomCode);
        List<Object> whiteboardData = safeGetListRange(ROOM_WHITEBOARD_PREFIX + roomCode);
        List<Object> chatMessages = safeGetListRange(ROOM_CHAT_PREFIX + roomCode);
        Map<Object, Object> voiceStatuses = safeGetHashEntries(ROOM_VOICE_STATUS_PREFIX + roomCode);

        // Build response map
        Map<String, Object> response = new HashMap<>();
        response.put("roomId", roomState.getRoomId());
        response.put("roomCode", roomState.getRoomCode());
        response.put("roomName", roomState.getRoomName());
        response.put("currentCode", roomState.getCurrentCode());
        response.put("language", roomState.getLanguage());
        response.put("activeUsers", new ArrayList<>(roomState.getActiveUsers()));
        response.put("codeRunning", roomState.getCodeRunning());
        response.put("lastExecutionResult", roomState.getLastExecutionResult());
        response.put("lastExecutionError", roomState.getLastExecutionError() != null ?
                roomState.getLastExecutionError() : "");
        response.put("codeCursors", codeCursors);
        response.put("codeSelections", codeSelections);
        response.put("globalCursors", globalCursors);
        response.put("whiteboardData", whiteboardData);
        response.put("chatMessages", chatMessages);
        response.put("voiceStatuses", voiceStatuses);
        response.put("lastActivity", roomState.getLastActivity());

        return response;
    }

    // Helper methods for safe Redis operations
    private Map<Object, Object> safeGetHashEntries(String key) {
        try {
            Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
            return entries != null ? entries : new HashMap<>();
        } catch (Exception e) {
            // Log the error (use your logging framework)
            // logger.warn("Failed to retrieve hash entries for key: " + key, e);
            return new HashMap<>();
        }
    }

    private List<Object> safeGetListRange(String key) {
        try {
            List<Object> list = redisTemplate.opsForList().range(key, 0, -1);
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            // Log the error (use your logging framework)
            // logger.warn("Failed to retrieve list range for key: " + key, e);
            return new ArrayList<>();
        }
    }

    public void updateRoomState(String roomCode, RoomState roomState) {
        String key = ROOM_STATE_PREFIX + roomCode;
        roomState.setLastActivity(LocalDateTime.now());
        redisTemplate.opsForValue().set(key, roomState, ROOM_STATE_TTL, TimeUnit.HOURS);
    }

    private void updateRoomActivity(String roomCode) {
        try {
            RoomState roomState = getRoomState(roomCode);
            roomState.setLastActivity(LocalDateTime.now());
            String key = ROOM_STATE_PREFIX + roomCode;
            redisTemplate.opsForValue().set(key, roomState, ROOM_STATE_TTL, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Could not update room activity for {}: {}", roomCode, e.getMessage());
        }
    }

    // ============ EXISTING METHODS ============

    public List<RoomParticipantResponse> getRoomParticipants(String roomCode) {
        Room room = roomRepository.findByRoomCode(roomCode)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        List<RoomParticipant> participants = roomParticipantRepository
                .findActiveParticipantsByRoomId(room.getId());

        return participants.stream()
                .map(participant -> {
                    User user = userService.findById(participant.getUserId());
                    return RoomParticipantResponse.builder()
                            .userId(user.getId())
                            .username(user.getUsername())
                            .fullName(user.getFullName())
                            .joinedAt(participant.getJoinedAt())
                            .isActive(participant.getIsActive())
                            .build();
                })
                .collect(Collectors.toList());
    }

    public List<RoomResponse> getUserRooms(String username) {
        User user = userService.findByUsername(username);
        List<RoomParticipant> participants = roomParticipantRepository
                .findActiveRoomsByUserId(user.getId());

        return participants.stream()
                .map(participant -> {
                    Room room = roomRepository.findById(participant.getRoomId()).orElse(null);
                    if (room != null && room.getIsActive()) {
                        User creator = userService.findById(room.getCreatedBy());
                        Integer currentParticipants = roomParticipantRepository
                                .countActiveParticipantsByRoomId(room.getId());
                        return mapToRoomResponse(room, creator.getUsername(), currentParticipants);
                    }
                    return null;
                })
                .filter(room -> room != null)
                .collect(Collectors.toList());
    }

    // ============ UTILITY METHODS ============

    private String generateRoomCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private RoomState initializeRoomState(Room room) {
        RoomState roomState = RoomState.builder()
                .roomId(room.getId())
                .roomCode(room.getRoomCode())
                .roomName(room.getRoomName())
                .currentCode("")
                .language("java")
                .whiteboardData(new HashMap<>())
                .activeUsers(ConcurrentHashMap.newKeySet())
                .userCursors(new ConcurrentHashMap<>())
                .lastActivity(LocalDateTime.now())
                .codeRunning(false)
                .lastExecutionResult("")
                .lastExecutionError("")
                .build();

        String key = ROOM_STATE_PREFIX + room.getRoomCode();
        redisTemplate.opsForValue().set(key, roomState, ROOM_STATE_TTL, TimeUnit.HOURS);

        return roomState;
    }

    private void deleteRoomState(String roomCode) {
        // Delete main room state
        String stateKey = ROOM_STATE_PREFIX + roomCode;
        redisTemplate.delete(stateKey);

        // Delete all associated data
        String codeCursorsKey = ROOM_CODE_CURSORS_PREFIX + roomCode;
        String codeSelectionsKey = ROOM_CODE_SELECTIONS_PREFIX + roomCode;
        String globalCursorsKey = ROOM_GLOBAL_CURSORS_PREFIX + roomCode;
        String whiteboardKey = ROOM_WHITEBOARD_PREFIX + roomCode;
        String chatKey = ROOM_CHAT_PREFIX + roomCode;
        String voiceStatusKey = ROOM_VOICE_STATUS_PREFIX + roomCode;

        redisTemplate.delete(Arrays.asList(
                codeCursorsKey, codeSelectionsKey, globalCursorsKey,
                whiteboardKey, chatKey, voiceStatusKey
        ));
    }

    private RoomResponse mapToRoomResponse(Room room, String creatorUsername, Integer currentParticipants) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomName(room.getRoomName())
                .roomCode(room.getRoomCode())
                .createdBy(room.getCreatedBy())
                .createdByUsername(creatorUsername)
                .maxParticipants(room.getMaxParticipants())
                .currentParticipants(currentParticipants)
                .isActive(room.getIsActive())
                .createdAt(room.getCreatedAt())
                .build();
    }

    // ============ LEGACY METHODS (for backward compatibility) ============

    @Deprecated
    public void updateWhiteboard(String roomCode, Map<String, Object> whiteboardData) {
        updateWhiteboardDraw(roomCode, whiteboardData);
    }

    @Deprecated
    public void updateUserCursor(String roomCode, Long userId, String cursorPosition) {
        Map<String, Object> position = Map.of("position", cursorPosition);
        updateGlobalCursor(roomCode, userId, position);
    }
}