package com.codecollab.CodeCollabBackend.repository;

import com.codecollab.CodeCollabBackend.entity.RoomParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomParticipantRepository extends JpaRepository<RoomParticipant, Long> {

    @Query("SELECT rp FROM RoomParticipant rp WHERE rp.roomId = :roomId AND rp.isActive = true")
    List<RoomParticipant> findActiveParticipantsByRoomId(@Param("roomId") Long roomId);

    @Query("SELECT rp FROM RoomParticipant rp WHERE rp.userId = :userId AND rp.isActive = true")
    List<RoomParticipant> findActiveRoomsByUserId(@Param("userId") Long userId);

    Optional<RoomParticipant> findByRoomIdAndUserIdAndIsActive(Long roomId, Long userId, Boolean isActive);

    @Query("SELECT COUNT(rp) FROM RoomParticipant rp WHERE rp.roomId = :roomId AND rp.isActive = true")
    Integer countActiveParticipantsByRoomId(@Param("roomId") Long roomId);
}
