
package com.studybud.controller;

import com.studybud.dto.response.ApiResponse;
import com.studybud.dto.response.MessageResponse;
import com.studybud.dto.request.CreateMessageRequest;
import com.studybud.entity.User;
import com.studybud.repository.UserRepository;
import com.studybud.service.MessageService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class MessageController {

    private final MessageService messageService;
    private final UserRepository userRepository;

    public MessageController(
            MessageService messageService,
            UserRepository userRepository
    ) {
        this.messageService = messageService;
        this.userRepository = userRepository;
    }

    @GetMapping("/messages/")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getRecentActivities() {

        List<MessageResponse> activities = messageService.getRecentActivities();

        return ResponseEntity.ok(
                new ApiResponse<>("Recent activities retrieved successfully.", activities)
        );
    }

    // GET /rooms/{id}/messages/
    @GetMapping("/{id}/messages/")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getMessages(
            @PathVariable Long id
    ) {
        List<MessageResponse> messages = messageService.getMessagesByRoomId(id);

        return ResponseEntity.ok(
                new ApiResponse<>("Messages retrieved successfully.", messages)
        );
    }

    // POST /rooms/{id}/messages/create/
    @PostMapping("/{id}/messages/create/")
    public ResponseEntity<ApiResponse<MessageResponse>> createMessage(
            @PathVariable Long id,
            @Valid @RequestBody CreateMessageRequest request,
            Authentication authentication
    ) {

        User authenticatedUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authentication required."
                ));

        MessageResponse message = messageService.createMessage(
                id,
                request,
                authenticatedUser
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("Message created successfully.", message));
    }

    // DELETE /rooms/{id}/messages/{message_id}/delete/
    @DeleteMapping("/{id}/messages/{messageId}/delete/")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(
            @PathVariable Long id,
            @PathVariable Long messageId,
            Authentication authentication
    ) {

        User authenticatedUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authentication required."
                ));

        messageService.deleteMessage(id, messageId, authenticatedUser);

        return ResponseEntity.ok(new ApiResponse<>("Message deleted successfully.", null));
    }

}
