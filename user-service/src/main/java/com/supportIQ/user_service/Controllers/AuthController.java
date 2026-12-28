package com.supportIQ.user_service.Controllers;

import com.supportIQ.user_service.Dtos.LoginRequest;
import com.supportIQ.user_service.Dtos.UsersRequest;
import com.supportIQ.user_service.Services.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody UsersRequest req) {
        authService.register(req);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest req) {
        return session(authService.login(req));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(
            @CookieValue(name = "refresh", required = false) String raw) {
        return session(authService.refresh(raw));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = "refresh", required = false) String raw) {
        authService.logout(raw);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", 0))
                .build();
    }

    private ResponseEntity<Map<String, String>> session(AuthService.Tokens tokens) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(tokens.refreshToken(), 604800))
                .body(Map.of("accessToken", tokens.accessToken()));
    }

    private String cookie(String value, long seconds) {
        return ResponseCookie.from("refresh", value)
                .httpOnly(true)
                .secure(false)   // true in production with HTTPS
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(seconds)
                .build()
                .toString();
    }
}