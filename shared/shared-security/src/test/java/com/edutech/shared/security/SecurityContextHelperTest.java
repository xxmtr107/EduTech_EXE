package com.edutech.shared.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityContextHelperTest {

    private final SecurityContextHelper helper = new SecurityContextHelper();

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReadJwtClaimsPrincipal() {
        UUID userId = UUID.randomUUID();
        JwtClaims claims = new JwtClaims(
                userId,
                "lecturer@fpt.edu.vn",
                Set.of("LECTURER"),
                Set.of("GRADE_WRITE"),
                "device-1",
                Instant.now().plusSeconds(60)
        );
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                claims,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_LECTURER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        assertThat(helper.getCurrentUserId()).contains(userId);
        assertThat(helper.getCurrentUserEmail()).contains("lecturer@fpt.edu.vn");
        assertThat(helper.hasRole("LECTURER")).isTrue();
        assertThat(helper.hasPermission("GRADE_WRITE")).isTrue();
    }
}
