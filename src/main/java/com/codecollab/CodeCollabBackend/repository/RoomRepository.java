package com.codecollab.CodeCollabBackend.repository;

import com.codecollab.CodeCollabBackend.entity.Room;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomName(String roomName);
    Optional<Room> findByRoomCode(String roomCode);
    boolean existsByRoomName(String roomName);
    boolean existsByRoomCode(String roomCode);

    @Query("SELECT r FROM Room r WHERE r.isActive = true")
    List<Room> findAllActiveRooms();

    @Query("SELECT r FROM Room r WHERE r.createdBy = :userId AND r.isActive = true")
    List<Room> findActiveRoomsByCreator(@Param("userId") Long userId);
}
