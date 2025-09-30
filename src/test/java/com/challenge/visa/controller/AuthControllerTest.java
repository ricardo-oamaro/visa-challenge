package com.challenge.visa.controller;

import com.challenge.visa.auth.User;
import com.challenge.visa.auth.dto.AuthRequest;
import com.challenge.visa.auth.dto.AuthResponse;
import com.challenge.visa.auth.dto.RegisterRequest;
import com.challenge.visa.repository.UserRepository;
import com.challenge.visa.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private AuthenticationManager authManager;
    private JwtService jwtService;
    private PasswordEncoder encoder;
    private UserRepository repo;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        authManager = mock(AuthenticationManager.class);
        jwtService = mock(JwtService.class);
        encoder = mock(PasswordEncoder.class);
        repo = mock(UserRepository.class);
        controller = new AuthController(authManager, jwtService, encoder, repo);
    }

    @Test
    void shouldRegisterUserAndReturnToken() {
        RegisterRequest req = new RegisterRequest("user", "pass");
        when(encoder.encode("pass")).thenReturn("encodedPass");
        when(jwtService.generateToken(eq("user"), anyMap())).thenReturn("jwtToken");

        AuthResponse resp = controller.register(req);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(repo).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("user", savedUser.getUsername());
        assertEquals("encodedPass", savedUser.getPassword());
        assertEquals("jwtToken", resp.token());
    }

    @Test
    void shouldAuthenticateAndReturnTokenOnLogin() {
        AuthRequest req = new AuthRequest("user", "pass");
        when(jwtService.generateToken(eq("user"), anyMap())).thenReturn("jwtToken");

        AuthResponse resp = controller.login(req);

        verify(authManager).authenticate(
                eq(new UsernamePasswordAuthenticationToken("user", "pass"))
        );
        assertEquals("jwtToken", resp.token());
    }

}