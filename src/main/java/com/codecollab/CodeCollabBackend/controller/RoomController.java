package com.codecollab.CodeCollabBackend.controller;

import com.codecollab.CodeCollabBackend.data.RoomState;
import com.codecollab.CodeCollabBackend.dto.CreateRoomRequest;
import com.codecollab.CodeCollabBackend.dto.JoinRoomRequest;
import com.codecollab.CodeCollabBackend.dto.RoomParticipantResponse;
import com.codecollab.CodeCollabBackend.dto.RoomResponse;
import com.codecollab.CodeCollabBackend.entity.User;
import com.codecollab.CodeCollabBackend.service.RoomService;
import com.codecollab.CodeCollabBackend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final UserService userService;

    public RoomController(RoomService roomService, UserService userService) {
        this.roomService = roomService;
        this.userService = userService;
    }

    @PostMapping("/create")
    public ResponseEntity<RoomResponse> createRoom(
            @Valid @RequestBody CreateRoomRequest request,
            Authentication authentication) {

        RoomResponse response = roomService.createRoom(request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/join")
    public ResponseEntity<RoomResponse> joinRoom(
            @Valid @RequestBody JoinRoomRequest request,
            Authentication authentication) {

        RoomResponse response = roomService.joinRoom(request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{roomCode}/leave")
    public ResponseEntity<Void> leaveRoom(
            @PathVariable String roomCode,
            Authentication authentication) {

        roomService.leaveRoom(roomCode, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{roomCode}/participants")
    public ResponseEntity<List<RoomParticipantResponse>> getRoomParticipants(
            @PathVariable String roomCode) {

        List<RoomParticipantResponse> participants = roomService.getRoomParticipants(roomCode);
        return ResponseEntity.ok(participants);
    }

    @GetMapping("/{roomCode}/state")
    public ResponseEntity<RoomState> getRoomState(@PathVariable String roomCode) {
        RoomState roomState = roomService.getRoomState(roomCode);
        return ResponseEntity.ok(roomState);
    }

    @PutMapping("/{roomCode}/code")
    public ResponseEntity<Void> updateCode(
            @PathVariable String roomCode,
            @RequestBody Map<String, String> request) {

        String code = request.get("code");
        String language = request.getOrDefault("language", "java");

        roomService.updateCode(roomCode, code, language);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{roomCode}/whiteboard")
    public ResponseEntity<Void> updateWhiteboard(
            @PathVariable String roomCode,
            @RequestBody Map<String, Object> whiteboardData) {

        roomService.updateWhiteboard(roomCode, whiteboardData);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{roomCode}/cursor")
    public ResponseEntity<Void> updateCursor(
            @PathVariable String roomCode,
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        String cursorPosition = request.get("position");
        Long userId = getCurrentUserId(authentication);

        roomService.updateUserCursor(roomCode, userId, cursorPosition);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{roomCode}/execute")
    public ResponseEntity<Void> setCodeExecution(
            @PathVariable String roomCode,
            @RequestBody Map<String, Object> request) {

        Boolean isRunning = (Boolean) request.get("isRunning");
        String result = (String) request.get("result");
        String error = (String) request.get("error");

        roomService.setCodeRunning(roomCode, isRunning, result, error);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-rooms")
    public ResponseEntity<List<RoomResponse>> getUserRooms(Authentication authentication) {
        List<RoomResponse> rooms = roomService.getUserRooms(authentication.getName());
        return ResponseEntity.ok(rooms);
    }

    private Long getCurrentUserId(Authentication authentication) {
        User user = userService.findByUsername(authentication.getName());
        return user.getId();
    }
}
