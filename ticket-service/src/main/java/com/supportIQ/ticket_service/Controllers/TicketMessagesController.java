package com.supportIQ.ticket_service.Controllers;

import com.supportIQ.ticket_service.Dtos.Enums;
import com.supportIQ.ticket_service.Dtos.DailyMessageLimit;
import com.supportIQ.ticket_service.Dtos.TicketMessageRequest;
import com.supportIQ.ticket_service.Entities.TicketMessages;
import com.supportIQ.ticket_service.Entities.Tickets;
import com.supportIQ.ticket_service.Repositories.TicketMessageRepo;
import com.supportIQ.ticket_service.Repositories.TicketsRepo;
import com.supportIQ.ticket_service.Services.TicketEvents;
import com.supportIQ.ticket_service.Services.TicketStreams;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@RestController
@RequestMapping("/api/tickets/{id}")
public class TicketMessagesController {
    private static final long DAILY_MESSAGE_LIMIT = 50;
    private final TicketsRepo tickets;
    private final TicketMessageRepo messages;
    private final TicketEvents events;
    private final TicketStreams streams;

    public TicketMessagesController(TicketsRepo tickets, TicketMessageRepo messages, TicketEvents events,
                                    TicketStreams ticketStreams) {
        this.tickets = tickets;
        this.messages = messages;
        this.events = events;
        this.streams = ticketStreams;
    }

    @GetMapping("/messages")
    public List<TicketMessages> list(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        own(id, jwt);
        return messages.findByTicketIdOrderById(id);
    }

    @GetMapping("/messages/limit")
    public DailyMessageLimit limit(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Long userId = userId(jwt);
        own(id, jwt);
        long sent = sentToday(userId);
        return new DailyMessageLimit(DAILY_MESSAGE_LIMIT, sent, Math.max(0, DAILY_MESSAGE_LIMIT - sent));
    }

    @PostMapping("/messages")
    public TicketMessages send(
            @PathVariable Long id,
            @RequestBody @Valid TicketMessageRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        Long userId = userId(jwt);
        own(id, jwt);
        if (sentToday(userId) >= DAILY_MESSAGE_LIMIT) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Daily message limit reached");
        }
        TicketMessages message = new TicketMessages();
        message.setTicketId(id);
        message.setSender("CUSTOMER");
        message.setText(request.text().trim());
        TicketMessages saved = messages.save(message);
        events.publishMessage(saved);
        return saved;
    }

    @PostMapping("/resolve")
    public void resolve(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        setStatus(own(id, jwt), Enums.Status.RESOLVED);
    }

    private void setStatus(Tickets ticket, Enums.Status status) {
        ticket.setStatus(status);
        tickets.save(ticket);
    }

    private Tickets own(Long id, Jwt jwt) {
        return tickets.findByTicketIdAndUserId(id, Long.valueOf(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }

    private long sentToday(Long userId) {
        Instant start = Instant.now().atOffset(ZoneOffset.UTC)
                .toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant();
        List<Long> ticketIds = tickets.findByUserIdOrderByLastModDateDesc(userId).stream()
                .map(Tickets::getTicketId)
                .toList();
        if (ticketIds.isEmpty()) return 0;
        return messages.countByTicketIdInAndSenderAndCreatedAtGreaterThanEqual(
                ticketIds, "CUSTOMER", start);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        own(id, jwt);
        return streams.subscribe(id);
    }
}