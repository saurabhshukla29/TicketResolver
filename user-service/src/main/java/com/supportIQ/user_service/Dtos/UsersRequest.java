package com.supportIQ.user_service.Dtos;

import jakarta.validation.constraints.NotBlank;

public record UsersRequest(
        @NotBlank String Email,
        @NotBlank String Password,
        @NotBlank String FirstName,
        @NotBlank String LastName) {}
