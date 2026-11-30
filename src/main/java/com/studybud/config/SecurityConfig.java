
package com.studybud.config;

import com.studybud.security.JwtAuthenticationFilter;
import com.studybud.security.RootAdminAuthorizationManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RootAdminAuthorizationManager rootAdminAuthorizationManager;
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, RootAdminAuthorizationManager rootAdminAuthorizationManager) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.rootAdminAuthorizationManager = rootAdminAuthorizationManager;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(
                                "/register",
                                "/register/"
                        ).permitAll()

                        .requestMatchers(
                                "/token",
                                "/token/",
                                "/token/refresh",
                                "/token/refresh/"
                        ).permitAll()

                        .requestMatchers("/admin/**")
                        .access(rootAdminAuthorizationManager)

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
