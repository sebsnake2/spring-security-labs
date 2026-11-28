package com.example.lab1.audit;

import com.example.lab1.config.AuditIdentityContext;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class AuditRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        AuditRevisionEntity revision =
                (AuditRevisionEntity) revisionEntity;

        revision.setRevisedBy(resolveIdentity());
    }

    private String resolveIdentity() {
        String importIdentity = AuditIdentityContext
                .get()
                .orElse(null);

        if (importIdentity != null) {
            return importIdentity;
        }

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return "SYSTEM";
        }

        if (authentication instanceof JwtAuthenticationToken jwt) {
            String username = jwt.getToken()
                    .getClaimAsString("preferred_username");

            if (username != null && !username.isBlank()) {
                return username;
            }
        }

        return authentication.getName();
    }
}