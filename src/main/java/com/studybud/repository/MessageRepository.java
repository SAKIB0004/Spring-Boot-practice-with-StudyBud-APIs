
package com.studybud.repository;

import com.studybud.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    long countByRoomId(Long roomId);
    void deleteByRoomId(Long roomId);
    List<Message> findByRoomIdOrderByCreatedDesc(Long roomId);

    List<Message> findTop10ByOrderByCreatedDesc();
}
