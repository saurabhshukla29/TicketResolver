package com.supportIQ.user_service.Services;

import com.supportIQ.user_service.Dtos.LoginRequest;
import com.supportIQ.user_service.Dtos.UsersRequest;
import com.supportIQ.user_service.Entities.RefreshToken;
import com.supportIQ.user_service.Entities.Users;
import com.supportIQ.user_service.Repositories.RefreshTokenRepo;
import com.supportIQ.user_service.Repositories.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    public record Tokens(String accessToken, String refreshToken) {}

    private final UsersRepo usersRepo;
    private final RefreshTokenRepo refreshTokenRepo;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthService(UsersRepo usersRepo, RefreshTokenRepo refreshTokenRepo,
                       PasswordEncoder passwords, JwtEncoder jwt) {
        this.usersRepo = usersRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @Transactional
    public void register(UsersRequest req) {
        if (usersRepo.findByEmail(req.Email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        Users user = new Users();
        user.setEmail(req.Email());
        user.setPassword(passwords.encode(req.Password()));
        user.setFirstName(req.FirstName());
        user.setLastName(req.LastName());
        usersRepo.save(user);
    }

    @Transactional
    public Tokens login(LoginRequest req) {
        Users user = usersRepo.findByEmail(req.Email())
                .filter(u -> passwords.matches(req.Password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return issueTokens(user.getUserId());
    }

    @Transactional
    public Tokens refresh(String raw) {
        RefreshToken old = Optional.ofNullable(raw)
                .flatMap(r -> refreshTokenRepo.findById(hash(r)))
                .filter(t -> t.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        refreshTokenRepo.delete(old);
        return issueTokens(old.getUserId());
    }

    @Transactional
    public void logout(String raw) {
        if (raw != null) refreshTokenRepo.deleteById(hash(raw));
    }

    private Tokens issueTokens(Long userId) {
        String raw = UUID.randomUUID().toString();
        RefreshToken token = new RefreshToken();
        token.setTokenHash(hash(raw));
        token.setUserId(userId);
        token.setExpiresAt(Instant.now().plus(Duration.ofDays(7)));
        refreshTokenRepo.save(token);

        var claims = JwtClaimsSet.builder()
                .subject(String.valueOf(userId))
                .claim("role", "CUSTOMER")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String access = jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new Tokens(access, raw);
    }

    private String hash(String raw) {
        try {
            var digest = MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}