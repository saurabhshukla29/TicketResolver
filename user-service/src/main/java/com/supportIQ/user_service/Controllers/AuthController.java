package com.supportIQ.user_service.Controllers;

import com.supportIQ.user_service.Dtos.LoginRequest;
import com.supportIQ.user_service.Dtos.UsersRequest;
import com.supportIQ.user_service.Entities.Users;
import com.supportIQ.user_service.Repositories.UsersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {


    private final UsersRepo repo;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(UsersRepo repo, PasswordEncoder passwords, JwtEncoder jwt) {
        this.repo = repo;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody UsersRequest req) {
        if (repo.findByEmail(req.Email()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        Users user = new Users();
        user.setEmail(req.Email());
        user.setPassword(passwords.encode(req.Password()));
        user.setFirstName(req.FirstName());
        user.setLastName(req.LastName());
        repo.save(user);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest req) {
        Users user = repo.findByEmail(req.Email())
                .filter(u -> passwords.matches(req.Password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        var claims = JwtClaimsSet.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("role", "CUSTOMER")   // store roles in the entity later
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return Map.of("accessToken", token);
    }
}
