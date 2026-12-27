package com.supportIQ.user_service.Dtos;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String Email,
                           @NotBlank String Password) {}
