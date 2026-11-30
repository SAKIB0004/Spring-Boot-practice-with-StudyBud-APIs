
package com.studybud.controller;

import com.studybud.dto.request.CreateTopicRequest;
import com.studybud.dto.response.ApiResponse;
import com.studybud.dto.response.TopicResponse;
import com.studybud.entity.Topic;
import com.studybud.service.TopicService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;



@RestController
@RequestMapping("/topics")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    // GET /topics/
    @GetMapping("/")
    public ResponseEntity<ApiResponse<List<TopicResponse>>> getAllTopics() {

        List<TopicResponse> topics = topicService.getAllTopics();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Topics retrieved successfully.",
                        topics
                )
        );
    }

    // GET /topics/{id}/
    @GetMapping("/{id}/")
    public ResponseEntity<ApiResponse<TopicResponse>> getTopic(
            @PathVariable Long id
    ) {

        TopicResponse topic = topicService.getTopicById(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Topic retrieved successfully.",
                        topic
                )
        );
    }

    // Topic Creating
    @PostMapping("/")
    public ResponseEntity<ApiResponse<TopicResponse>> createTopic(
            @Valid @RequestBody CreateTopicRequest request,
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required."
            );
        }

        TopicResponse topic = topicService.createTopic(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Topic created successfully.", topic));
    }
}
