package com.edutech.shared.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SecurityContextHelper {

    public Optional<UUID> getCurrentUserId() {
        return currentPrincipal().map(JwtClaims::userId);
    }

    public Optional<String> getCurrentUserEmail() {
        return currentPrincipal().map(JwtClaims::email);
    }

    public boolean hasRole(String role) {
        String normalized = normalizeRole(role);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> authority.equals(normalized) || authority.equals(role));
    }

    public boolean hasPermission(String permission) {
        return currentPrincipal()
                .map(claims -> claims.permissions().contains(permission))
                .orElse(false);
    }

    private Optional<JwtClaims> currentPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtClaims jwtClaims) {
            return Optional.of(jwtClaims);
        }
        return Optional.empty();
    }

    private String normalizeRole(String role) {
        return role.startsWith("ROLE_") ? role : "ROLE_" + role;
    }
}
