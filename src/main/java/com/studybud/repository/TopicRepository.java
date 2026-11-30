package com.studybud.repository;

import com.studybud.entity.Topic;
import com.studybud.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

    // Get unique hosts associated with a topic
    @Query("""
            SELECT DISTINCT r.host
            FROM Room r
            JOIN r.topics t
            WHERE t.id = :topicId
            AND r.host IS NOT NULL
            """)
    List<User> findDistinctHostsByTopicId(@Param("topicId") Long topicId);

    // Count rooms associated with a topic
    @Query("""
            SELECT COUNT(r)
            FROM Room r
            JOIN r.topics t
            WHERE t.id = :topicId
            """)
    long countRoomsByTopicId(@Param("topicId") Long topicId);
}