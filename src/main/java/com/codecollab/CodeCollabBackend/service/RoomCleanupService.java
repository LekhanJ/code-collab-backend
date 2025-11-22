package com.codecollab.CodeCollabBackend.service;

import com.codecollab.CodeCollabBackend.controller.WebSocketController;
import com.codecollab.CodeCollabBackend.entity.Room;
import com.codecollab.CodeCollabBackend.repository.RoomParticipantRepository;
import com.codecollab.CodeCollabBackend.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomCleanupService {

    private final RoomRepository roomRepository;
    private final RoomParticipantRepository roomParticipantRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final Logger log;

    private static final String ROOM_STATE_PREFIX = "room:state:";

    public RoomCleanupService(RoomRepository roomRepository, RoomParticipantRepository roomParticipantRepository, RedisTemplate<String, Object> redisTemplate) {
        this.roomRepository = roomRepository;
        this.roomParticipantRepository = roomParticipantRepository;
        this.redisTemplate = redisTemplate;
        log = LoggerFactory.getLogger(WebSocketController.class);
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    @Transactional
    public void cleanupInactiveRooms() {
        log.info("Starting room cleanup task");

        List<Room> activeRooms = roomRepository.findAllActiveRooms();
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);

        for (Room room : activeRooms) {
            // Check if room has any active participants
            Integer activeParticipants = roomParticipantRepository.countActiveParticipantsByRoomId(room.getId());

            // Check if room is old and has no participants
            if (activeParticipants == 0 && room.getUpdatedAt().isBefore(cutoffTime)) {
                room.setIsActive(false);
                roomRepository.save(room);

                // Clean up Redis state
                String redisKey = ROOM_STATE_PREFIX + room.getRoomCode();
                redisTemplate.delete(redisKey);

                log.info("Cleaned up inactive room: {} ({})", room.getRoomName(), room.getRoomCode());
            }
        }

        log.info("Room cleanup task completed");
    }
}
