
package com.studybud.repository;

import com.studybud.entity.Room;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    @EntityGraph(attributePaths = {"host", "topics", "participants"})
    Optional<Room> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"host", "topics", "participants"})

    List<Room> findAllByOrderByCreatedDesc();
    List<Room> findTop5ByOrderByCreatedDesc();
}
