package com.edutech.shared.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component("roleAuthorizationChecker")
public class RoleAuthorizationChecker {

    public boolean hasAnyRole(Authentication authentication, String[] roles) {
        if (authentication == null || !authentication.isAuthenticated() || roles == null || roles.length == 0) {
            return false;
        }
        return Arrays.stream(roles)
                .anyMatch(role -> authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(authority -> matchesRole(authority, role)));
    }

    private boolean matchesRole(String authority, String role) {
        String normalized = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return authority.equals(normalized) || authority.equals(role);
    }
}
