package com.supportIQ.ticket_service.Dtos;

import jakarta.validation.constraints.NotBlank;

public record TicketRequest(
        @NotBlank String title,
        @NotBlank String Type,
        @NotBlank String description) {}

