package com.supportIQ.user_service.Repositories;

import com.supportIQ.user_service.Entities.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, String> {}