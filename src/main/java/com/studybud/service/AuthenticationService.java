
package com.studybud.service;

import com.studybud.entity.User;
import com.studybud.repository.UserRepository;
import com.studybud.security.DjangoPasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final DjangoPasswordEncoder passwordEncoder;

    public AuthenticationService(
            UserRepository userRepository,
            DjangoPasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User authenticate(String email, String rawPassword) {

        if (email == null || email.isBlank()
                || rawPassword == null || rawPassword.isEmpty()) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password")
                );

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return user;
    }
}
