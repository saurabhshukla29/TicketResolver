package com.supportIQ.ticket_service.Dtos;

import jakarta.validation.constraints.NotBlank;

public record TicketRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String category,
        @NotBlank String priority,
        @NotBlank String status) {}

