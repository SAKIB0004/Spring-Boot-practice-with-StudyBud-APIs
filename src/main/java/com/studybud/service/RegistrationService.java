
package com.studybud.service;

import com.studybud.dto.request.RegisterRequest;
import com.studybud.dto.response.RegisterResponse;
import com.studybud.entity.Role;
import com.studybud.entity.User;
import com.studybud.repository.RoleRepository;
import com.studybud.repository.UserRepository;
import com.studybud.security.DjangoPasswordEncoder;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DjangoPasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            DjangoPasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String username = request.username().trim();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email is already registered"
            );
        }

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Username is already taken"
            );
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException(
                        "USER role does not exist in the database"
                ));

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setName(request.name().trim());
        user.setBio(request.bio());

        user.setPassword(passwordEncoder.encode(request.password()));

        user.setRole(userRole);

        user.setSuperuser(false);
        user.setStaff(false);
        user.setActive(true);

        user.setFirstName("");
        user.setLastName("");

        user.setDateJoined(LocalDateTime.now());
        user.setLastLogin(null);
        user.setAvatar("avatar.svg");

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getName(),
                savedUser.getRole().getName()
        );
    }
}
