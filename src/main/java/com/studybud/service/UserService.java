package com.studybud.service;

import com.studybud.dto.response.ParticipantResponse;
import com.studybud.dto.request.UpdateUserRequest;
import com.studybud.entity.User;
import com.studybud.entity.Role;
import com.studybud.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    private ParticipantResponse mapToParticipantResponse(User user) {

        Role role = user.getRole();

        ParticipantResponse.RoleResponse roleResponse = role != null
                ? new ParticipantResponse.RoleResponse(
                role.getId(),
                role.getName()
        )
                : null;

        return new ParticipantResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getName(),
                user.getBio(),
                user.getAvatar(),
                roleResponse,
                Boolean.TRUE.equals(user.getSuperuser()),
                Boolean.TRUE.equals(user.getActive())
        );
    }


    @Transactional(readOnly = true)
    public List<ParticipantResponse> getAllUserResponses() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToParticipantResponse)
                .toList();
    }


    @Transactional(readOnly = true)
    public ParticipantResponse getUserResponseById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found."
                ));

        return mapToParticipantResponse(user);
    }

    @Transactional
    public ParticipantResponse updateUser(User authenticatedUser, UpdateUserRequest request) {
        Long userId = authenticatedUser.getId();

        // Update username
        if (request.isUsernameProvided()) {
            String username = request.getUsername();

            if (username == null || username.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Username cannot be empty."
                );
            }

            if (userRepository.existsByUsernameAndIdNot(username, userId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A user with this username already exists."
                );
            }

            authenticatedUser.setUsername(username);
        }

        // Update email
        if (request.isEmailProvided()) {
            String email = request.getEmail();

            if (email != null && !email.isBlank()
                    && userRepository.existsByEmailAndIdNot(email, userId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A user with this email already exists."
                );
            }

            authenticatedUser.setEmail(email);
        }

        // Update name
        if (request.isNameProvided()) {
            authenticatedUser.setName(request.getName());
        }

        // Update bio
        if (request.isBioProvided()) {
            authenticatedUser.setBio(request.getBio());
        }

        User updatedUser = userRepository.save(authenticatedUser);

        return mapToParticipantResponse(updatedUser);
    }
}
