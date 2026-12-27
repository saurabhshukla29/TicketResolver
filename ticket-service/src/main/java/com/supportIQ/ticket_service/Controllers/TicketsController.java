package com.supportIQ.ticket_service.Controllers;

import com.supportIQ.ticket_service.Dtos.TicketRequest;
import com.supportIQ.ticket_service.Entities.Tickets;
import com.supportIQ.ticket_service.Services.TicketsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TicketsController {
    private final TicketsService service;

    public TicketsController(TicketsService service) {
        this.service = service;
    }

    private Long userId(Jwt jwt) {
        String jwtSubject = jwt.getSubject();
        assert jwtSubject != null;
        return Long.valueOf(jwtSubject);
    }

    @PostMapping("/api/tickets")
    public ResponseEntity<Tickets> CreateTickets(@RequestBody TicketRequest tickets, @AuthenticationPrincipal Jwt jwt) {

        Tickets TicketResp = service.createTickets(tickets, userId(jwt));

        if(TicketResp == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(TicketResp);
    }

    @GetMapping("api/tickets/{id}")
    public ResponseEntity<Tickets> getTickets(@PathVariable Long id) {

        Tickets TicketResp = service.getTickets(id);

        if(TicketResp == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(TicketResp);
    }

    @GetMapping("api/tickets")
    public ResponseEntity<List<Tickets>> getAllTickets(@AuthenticationPrincipal Jwt jwt) {

        List<Tickets> TicketResp = service.mine(userId(jwt));

//        if(TicketResp.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
//        }

        return ResponseEntity.status(HttpStatus.OK).body(TicketResp);
    }
}
