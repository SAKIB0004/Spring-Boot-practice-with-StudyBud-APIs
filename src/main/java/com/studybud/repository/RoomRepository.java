
package com.studybud.repository;

import com.studybud.entity.Room;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    @EntityGraph(attributePaths = {"host", "topics", "participants"})
    Optional<Room> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"host", "topics", "participants"})

    List<Room> findAllByOrderByCreatedDesc();
    List<Room> findTop5ByOrderByCreatedDesc();


    @Query("""
    SELECT DISTINCT r
    FROM Room r
    LEFT JOIN FETCH r.host
    LEFT JOIN FETCH r.topics
    LEFT JOIN FETCH r.participants
    WHERE r.id = :id
    """)
    Optional<Room> findAdminRoomById(@Param("id") Long id);


    @Query("""
    SELECT DISTINCT r
    FROM Room r
    LEFT JOIN r.topics t
    LEFT JOIN r.host h
    WHERE
        (:roomId IS NULL OR r.id = :roomId)
        AND (:roomName IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :roomName, '%')))
        AND (:topicId IS NULL OR t.id = :topicId)
        AND (:topicName IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :topicName, '%')))
        AND (:hostId IS NULL OR h.id = :hostId)
        AND (:hostUsername IS NULL OR LOWER(h.username) LIKE LOWER(CONCAT('%', :hostUsername, '%')))
    ORDER BY r.created DESC, r.id DESC
    """)
    List<Room> findAdminRooms(
            @Param("roomId") Long roomId,
            @Param("roomName") String roomName,
            @Param("topicId") Long topicId,
            @Param("topicName") String topicName,
            @Param("hostId") Long hostId,
            @Param("hostUsername") String hostUsername
    );

    @Query("""
    SELECT DISTINCT r
    FROM Room r
    LEFT JOIN r.topics t
    LEFT JOIN r.host h
    WHERE
        (:roomId IS NULL OR r.id = :roomId)
        AND (:roomName IS NULL OR LOWER(r.name) LIKE LOWER(CONCAT('%', :roomName, '%')))
        AND (:topicId IS NULL OR t.id = :topicId)
        AND (:topicName IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :topicName, '%')))
        AND (:hostId IS NULL OR h.id = :hostId)
        AND (:hostUsername IS NULL OR LOWER(h.username) LIKE LOWER(CONCAT('%', :hostUsername, '%')))
        AND (
            :cursorCreated IS NULL
            OR r.created < :cursorCreated
            OR (r.created = :cursorCreated AND r.id < :cursorId)
        )
    ORDER BY r.created DESC, r.id DESC
    """)
    List<Room> findAdminRoomsAfterCursor(
            @Param("roomId") Long roomId,
            @Param("roomName") String roomName,
            @Param("topicId") Long topicId,
            @Param("topicName") String topicName,
            @Param("hostId") Long hostId,
            @Param("hostUsername") String hostUsername,
            @Param("cursorCreated") LocalDateTime cursorCreated,
            @Param("cursorId") Long cursorId,
            Pageable pageable
    );
}
