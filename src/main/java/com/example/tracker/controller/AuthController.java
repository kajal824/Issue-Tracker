package com.example.tracker.controller;

import com.example.tracker.dto.AuthDtos.LoginRequest;
import com.example.tracker.dto.AuthDtos.RegisterRequest;
import com.example.tracker.dto.AuthDtos.UserResponse;
import com.example.tracker.entity.User;
import com.example.tracker.security.AuthCookie;
import com.example.tracker.security.JwtService;
import com.example.tracker.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AuthCookie authCookie;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return withSession(authService.register(req), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest req) {
        return withSession(authService.login(req), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authCookie.clear())
                .body(Map.of("message", "Logged out"));
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Long userId) {
        return UserResponse.from(authService.getById(userId));
    }

    private ResponseEntity<UserResponse> withSession(User user, HttpStatus status) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, authCookie.create(jwtService.generate(user.getId())))
                .body(UserResponse.from(user));
    }
}
