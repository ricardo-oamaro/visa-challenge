package com.challenge.visa.controller;

import com.challenge.visa.auth.User;
import com.challenge.visa.auth.dto.AuthRequest;
import com.challenge.visa.auth.dto.AuthResponse;
import com.challenge.visa.auth.dto.RegisterRequest;
import com.challenge.visa.repository.UserRepository;
import com.challenge.visa.service.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;
    private final UserRepository repo;

    public AuthController(AuthenticationManager authManager, JwtService jwtService, PasswordEncoder encoder, UserRepository repo) {
        this.authManager = authManager; this.jwtService = jwtService; this.encoder = encoder; this.repo = repo;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        var user = new User(req.username(), encoder.encode(req.password()));
        repo.save(user);
        String token = jwtService.generateToken(user.getUsername(), Map.of("role", "USER"));
        return new AuthResponse(token);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest req) {
        var auth = new UsernamePasswordAuthenticationToken(req.username(), req.password());
        authManager.authenticate(auth);
        String token = jwtService.generateToken(req.username(), Map.of("role", "USER"));
        return new AuthResponse(token);
    }
}
