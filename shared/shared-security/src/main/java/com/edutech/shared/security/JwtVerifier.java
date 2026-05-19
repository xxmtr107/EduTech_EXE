package com.edutech.shared.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Component
public class JwtVerifier {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_EMAIL = "email";
    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_PERMISSIONS = "permissions";
    private static final String CLAIM_DEVICE_ID = "deviceId";

    private final Resource publicKeyResource;
    private PublicKey publicKey;

    public JwtVerifier(@Value("classpath:jwt/public.key") Resource publicKeyResource) {
        this.publicKeyResource = publicKeyResource;
    }

    @PostConstruct
    void init() throws Exception {
        this.publicKey = loadPublicKey(publicKeyResource);
    }

    public Optional<JwtClaims> verify(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String rawToken = token.startsWith("Bearer ") ? token.substring(7).trim() : token.trim();
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(publicKey)
                    .build()
                    .parseSignedClaims(rawToken)
                    .getPayload();

            return Optional.of(mapClaims(claims));
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("JWT verification failed: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    private JwtClaims mapClaims(Claims claims) {
        UUID userId = UUID.fromString(claims.get(CLAIM_USER_ID, String.class));
        String email = claims.get(CLAIM_EMAIL, String.class);
        Set<String> roles = toStringSet(claims.get(CLAIM_ROLES));
        Set<String> permissions = toStringSet(claims.get(CLAIM_PERMISSIONS));
        String deviceId = claims.get(CLAIM_DEVICE_ID, String.class);
        Date expiration = claims.getExpiration();
        Instant expiresAt = expiration != null ? expiration.toInstant() : null;
        return new JwtClaims(userId, email, roles, permissions, deviceId, expiresAt);
    }

    @SuppressWarnings("unchecked")
    private Set<String> toStringSet(Object value) {
        if (value == null) {
            return Set.of();
        }
        if (value instanceof Set<?> set) {
            return set.stream().map(String::valueOf).collect(Collectors.toUnmodifiableSet());
        }
        if (value instanceof Iterable<?> iterable) {
            return StreamSupport.stream(iterable.spliterator(), false)
                    .map(String::valueOf)
                    .collect(Collectors.toUnmodifiableSet());
        }
        return Set.of(String.valueOf(value));
    }

    private PublicKey loadPublicKey(Resource resource) throws Exception {
        try (InputStream inputStream = resource.getInputStream()) {
            String pem = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            String sanitized = pem
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(sanitized);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
            return KeyFactory.getInstance("RSA").generatePublic(spec);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read JWT public key from classpath:jwt/public.key", ex);
        }
    }
}
