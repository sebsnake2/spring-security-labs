package com.example.lab1.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("securityAuditorAware")
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Optional<String> importIdentity = AuditIdentityContext.get();

        if (importIdentity.isPresent()) {
            return importIdentity;
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.of("SYSTEM");
        }

        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            String username = jwtAuthentication
                    .getToken()
                    .getClaimAsString("preferred_username");

            if (username != null && !username.isBlank()) {
                return Optional.of(username);
            }
        }

        return Optional.of(authentication.getName());
    }
}