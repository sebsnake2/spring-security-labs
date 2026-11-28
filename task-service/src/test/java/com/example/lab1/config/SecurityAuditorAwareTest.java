package com.example.lab1.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

class SecurityAuditorAwareTest {

    private final SecurityAuditorAware auditorAware =
            new SecurityAuditorAware();

    @AfterEach
    void cleanUp() {
        SecurityContextHolder.clearContext();
        AuditIdentityContext.clear();
    }

    @Test
    void returnsSystemWhenUserIsMissing() {
        assertEquals(
                "SYSTEM",
                auditorAware.getCurrentAuditor().orElseThrow()
        );
    }

    @Test
    void importIdentityHasPriority() {
        AuditIdentityContext.set("IMPORT");

        assertEquals(
                "IMPORT",
                auditorAware.getCurrentAuditor().orElseThrow()
        );
    }

    @Test
    void returnsPreferredUsernameFromJwt() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("preferred_username", "lab-user")
                .build();

        JwtAuthenticationToken authentication =
                new JwtAuthenticationToken(
                        jwt,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_USER")
                        )
                );

        SecurityContextHolder
                .getContext()
                .setAuthentication(authentication);

        assertEquals(
                "lab-user",
                auditorAware.getCurrentAuditor().orElseThrow()
        );
    }
}