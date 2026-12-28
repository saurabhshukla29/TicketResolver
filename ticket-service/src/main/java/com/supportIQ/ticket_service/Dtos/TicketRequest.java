package com.supportIQ.ticket_service.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.supportIQ.ticket_service.Dtos.Enums.Category;

public record TicketRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Category category,
        @NotBlank String priority) {}

