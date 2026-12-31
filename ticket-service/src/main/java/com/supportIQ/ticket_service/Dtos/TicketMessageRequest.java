package com.supportIQ.ticket_service.Dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TicketMessageRequest(
        @NotBlank @Size(max = 4000) String text
) {
}
