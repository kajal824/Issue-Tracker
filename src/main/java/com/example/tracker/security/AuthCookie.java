package com.example.tracker.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Builds the HTTP-only cookie that carries the JWT, so JavaScript can never read the token. */
@Component
public class AuthCookie {

    public static final String NAME = "token";

    private final boolean secure;
    private final Duration maxAge;

    public AuthCookie(@Value("${app.cookie-secure}") boolean secure,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.secure = secure;
        this.maxAge = Duration.ofMillis(expirationMs);
    }

    public String create(String token) {
        return build(token, maxAge);
    }

    public String clear() {
        return build("", Duration.ZERO);
    }

    private String build(String value, Duration age) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(age)
                .build()
                .toString();
    }
}
