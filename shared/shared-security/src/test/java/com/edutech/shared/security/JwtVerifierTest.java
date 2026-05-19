package com.edutech.shared.security;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtVerifierTest {

    private JwtVerifier jwtVerifier;
    private PrivateKey privateKey;
    private UUID userId;

    @BeforeEach
    void setUp() throws Exception {
        Resource publicKey = new DefaultResourceLoader().getResource("classpath:jwt/public.key");
        Resource privateKeyResource = new DefaultResourceLoader().getResource("classpath:jwt/private.pem");
        jwtVerifier = new JwtVerifier(publicKey);
        jwtVerifier.init();
        privateKey = loadPrivateKey(privateKeyResource);
        userId = UUID.randomUUID();
    }

    @Test
    void verify_shouldReturnClaimsForValidToken() {
        String token = buildToken(userId, "student@fpt.edu.vn");

        Optional<JwtClaims> claims = jwtVerifier.verify(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().userId()).isEqualTo(userId);
        assertThat(claims.get().email()).isEqualTo("student@fpt.edu.vn");
        assertThat(claims.get().roles()).contains("STUDENT");
    }

    @Test
    void verify_shouldReturnEmptyForInvalidToken() {
        Optional<JwtClaims> claims = jwtVerifier.verify("invalid.token.value");

        assertThat(claims).isEmpty();
    }

    private String buildToken(UUID userId, String email) {
        Instant expiry = Instant.now().plusSeconds(3600);
        return Jwts.builder()
                .claim("userId", userId.toString())
                .claim("email", email)
                .claim("roles", Set.of("STUDENT"))
                .claim("permissions", Set.of("COURSE_READ"))
                .claim("deviceId", "device-1")
                .expiration(Date.from(expiry))
                .signWith(privateKey)
                .compact();
    }

    private PrivateKey loadPrivateKey(Resource resource) throws Exception {
        String pem = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        String sanitized = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decoded = Base64.getDecoder().decode(sanitized);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decoded);
        return KeyFactory.getInstance("RSA").generatePrivate(spec);
    }
}
