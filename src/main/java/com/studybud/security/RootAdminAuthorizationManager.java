package com.studybud.security;

import com.studybud.entity.User;
import com.studybud.repository.UserRepository;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class RootAdminAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private static final String ROOT_ADMIN = "ROOT_ADMIN";

    private final UserRepository userRepository;

    public RootAdminAuthorizationManager(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public AuthorizationDecision authorize(
            Supplier<? extends Authentication> authenticationSupplier,
            RequestAuthorizationContext context
    ) {
        Authentication authentication = authenticationSupplier.get();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return new AuthorizationDecision(false);
        }

        String email = authentication.getName();

        User user = userRepository.findWithRoleByEmail(email).orElse(null);

        boolean isRootAdmin = user != null
                && Boolean.TRUE.equals(user.getActive())
                && user.getRole() != null
                && ROOT_ADMIN.equals(user.getRole().getName());

        return new AuthorizationDecision(isRootAdmin);
    }
}