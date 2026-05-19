package com.edutech.auth.adapter.in.web.filter;

import com.edutech.auth.domain.port.out.TokenBlacklistPort;
import com.edutech.shared.security.JwtClaims;
import com.edutech.shared.security.JwtVerifier;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.PublicKey;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String TOKEN_ID_ATTRIBUTE = "jwtTokenId";

    private final JwtVerifier jwtVerifier;
    private final TokenBlacklistPort tokenBlacklistPort;
    private final PublicKey jwtPublicKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            Optional<JwtClaims> claims = jwtVerifier.verify(token);
            if (claims.isPresent()) {
                String tokenId = extractTokenId(token);
                if (tokenId != null && tokenBlacklistPort.isBlacklisted(tokenId)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }
                JwtClaims jwtClaims = claims.get();
                List<SimpleGrantedAuthority> authorities = jwtClaims.roles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role))
                        .toList();
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(jwtClaims, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
                if (tokenId != null) {
                    request.setAttribute(TOKEN_ID_ATTRIBUTE, tokenId);
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private String extractTokenId(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(jwtPublicKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getId();
        } catch (Exception ex) {
            return null;
        }
    }
}
