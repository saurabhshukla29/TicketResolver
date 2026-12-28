package com.supportIQ.user_service.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter @Setter
public class RefreshToken {
    @Id
    private String tokenHash;   // never store the raw token
    private Long userId;
    private Instant expiresAt;
}
