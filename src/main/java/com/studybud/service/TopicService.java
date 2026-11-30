
package com.studybud.service;

import com.studybud.dto.request.CreateTopicRequest;
import com.studybud.dto.response.TopicResponse;
import com.studybud.entity.Topic;
import com.studybud.entity.User;
import com.studybud.repository.TopicRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TopicService {

    private final TopicRepository topicRepository;

    public TopicService(TopicRepository topicRepository) {
        this.topicRepository = topicRepository;
    }

    // GET all topics
    @Transactional(readOnly = true)
    public List<TopicResponse> getAllTopics() {
        return topicRepository.findAll()
                .stream()
                .map(this::mapToTopicResponse)
                .toList();
    }

    // GET topic by ID
    @Transactional(readOnly = true)
    public TopicResponse getTopicById(Long topicId) {

        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Topic not found."
                ));

        return mapToTopicResponse(topic);
    }

    // POST create topic
    @Transactional
    public TopicResponse createTopic(CreateTopicRequest request) {

        Topic topic = new Topic();
        topic.setName(request.name());

        Topic savedTopic = topicRepository.save(topic);

        return mapToTopicResponse(savedTopic);
    }

    // Convert Topic entity to TopicResponse
    private TopicResponse mapToTopicResponse(Topic topic) {

        List<TopicResponse.HostResponse> hosts =
                topicRepository.findDistinctHostsByTopicId(topic.getId())
                        .stream()
                        .map(this::mapToHostResponse)
                        .toList();

        long roomCount =
                topicRepository.countRoomsByTopicId(topic.getId());

        return new TopicResponse(
                topic.getId(),
                topic.getName(),
                hosts,
                roomCount
        );
    }

    // Convert User entity to HostResponse
    private TopicResponse.HostResponse mapToHostResponse(User user) {

        String displayName = user.getName() != null
                && !user.getName().isBlank()
                ? user.getName()
                : user.getUsername();

        return new TopicResponse.HostResponse(
                user.getId(),
                displayName
        );
    }
}
