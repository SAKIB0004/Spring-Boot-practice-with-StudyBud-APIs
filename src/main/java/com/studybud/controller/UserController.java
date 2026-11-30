package com.studybud.controller;

import com.studybud.dto.response.ParticipantResponse;
import com.studybud.dto.request.UpdateUserRequest;
import com.studybud.entity.User;
import com.studybud.service.UserService;
import com.studybud.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository userRepository;
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    // GET /users/
    @GetMapping({"/"})
    public ResponseEntity<List<ParticipantResponse>> getAllUsers() {

        List<ParticipantResponse> users = userService.getAllUserResponses();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}/")
    public ResponseEntity<ParticipantResponse> getUserById(@PathVariable Long id) {

        ParticipantResponse user = userService.getUserResponseById(id);

        return ResponseEntity.ok(user);
    }

    @PatchMapping("/{id}/update/")
    public ResponseEntity<ParticipantResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request,
            Authentication authentication
    ) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required."
            );
        }

        User authenticatedUser = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication required."
                ));

        if (!authenticatedUser.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update this profile."
            );
        }

        ParticipantResponse updatedUser =
                userService.updateUser(authenticatedUser, request);

        return ResponseEntity.ok(updatedUser);
    }
}