package com.supportIQ.ticket_service.Services;

import com.supportIQ.ticket_service.Dtos.TicketRequest;
import com.supportIQ.ticket_service.Entities.Tickets;
import com.supportIQ.ticket_service.Repositories.TicketsRepo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TicketsService {
    private final TicketsRepo ticketsRepo;

    public TicketsService(TicketsRepo ticketsRepo) {
        this.ticketsRepo = ticketsRepo;
    }

    public List<Tickets> mine(Long userId) {
        return ticketsRepo.findByUserIdOrderByLastModDateDesc(userId);
    }

    public Tickets createTickets(@Valid TicketRequest ticketReq, long userId) {
        Tickets ticket = new Tickets();
        ticket.setUserId(userId);
        ticket.setTitle(ticketReq.title());
        ticket.setCategory(ticketReq.category());
        ticket.setDescription(ticketReq.description());
        ticket.setPriority(ticketReq.priority());
        ticket.setStatus("OPEN");
        return ticketsRepo.save(ticket);
    }

    public Tickets getTickets(long id){
        Optional<Tickets> tickets =  ticketsRepo.findById(id);

        if(tickets.isPresent()) {
            return tickets.get();
        }
        return null;
    }

    public List<Tickets> getAllTickets(){
        return ticketsRepo.findAll();
    }

    public Tickets updateTickets(long id, TicketRequest ticketReq) {
        Tickets ticket = getTickets(id);
        ticket.setTitle(ticketReq.title());
        ticket.setDescription(ticketReq.description());
        ticket.setPriority(ticketReq.priority());
        ticket.setCategory(ticketReq.category());
        return ticketsRepo.save(ticket);
    }
}
