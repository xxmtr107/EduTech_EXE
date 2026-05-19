package com.edutech.auth.adapter.in.web;

import com.edutech.auth.adapter.in.web.filter.JwtAuthFilter;
import com.edutech.auth.common.exception.GlobalExceptionHandler;
import com.edutech.auth.common.exception.UnauthorizedException;
import com.edutech.auth.config.SecurityConfig;
import com.edutech.auth.domain.model.enums.Role;
import com.edutech.auth.domain.model.vo.AuthTokens;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.auth.domain.port.in.LoginUseCase;
import com.edutech.auth.domain.port.in.LogoutUseCase;
import com.edutech.auth.domain.port.in.RefreshTokenUseCase;
import com.edutech.auth.domain.port.in.RegisterUseCase;
import com.edutech.shared.security.JwtVerifier;
import com.edutech.shared.security.SecurityContextHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.security.PublicKey;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthFilter.class}
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoginUseCase loginUseCase;
    @MockBean
    private RegisterUseCase registerUseCase;
    @MockBean
    private RefreshTokenUseCase refreshTokenUseCase;
    @MockBean
    private LogoutUseCase logoutUseCase;
    @MockBean
    private SecurityContextHelper securityContextHelper;
    @MockBean
    private JwtVerifier jwtVerifier;
    @MockBean
    private PublicKey jwtPublicKey;

    @Test
    void login_shouldReturn200() throws Exception {
        when(loginUseCase.login(any())).thenReturn(AuthTokens.bearer("access", "refresh", 900));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"student@fpt.edu.vn","password":"Password1!","deviceId":"dev-1"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("access"));
    }

    @Test
    void login_shouldReturn401WhenUnauthorized() throws Exception {
        when(loginUseCase.login(any())).thenThrow(new UnauthorizedException("Invalid credentials"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"student@fpt.edu.vn","password":"WrongPass1!","deviceId":"dev-1"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_shouldReturn400OnValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"bad-email","password":"short","fullName":"","role":"STUDENT"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void me_shouldReturn401WithoutAuthentication() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_shouldReturn200() throws Exception {
        when(registerUseCase.register(any())).thenReturn(UserId.of(UUID.randomUUID()));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterPayload(
                                "new@fpt.edu.vn",
                                "Password1!",
                                "New User",
                                Role.STUDENT
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    private record RegisterPayload(String email, String password, String fullName, Role role) {
    }
}
