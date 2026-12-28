package com.supportIQ.ticket_service.Services;

import com.supportIQ.ticket_service.Dtos.Enums;
import com.supportIQ.ticket_service.Dtos.TicketRequest;
import com.supportIQ.ticket_service.Dtos.Enums.Category;
import com.supportIQ.ticket_service.Dtos.Enums.Status;
import com.supportIQ.ticket_service.Dtos.TicketSummary;
import com.supportIQ.ticket_service.Entities.Tickets;
import com.supportIQ.ticket_service.Repositories.TicketsRepo;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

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
        ticket.setStatus(Status.OPEN);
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

    public TicketSummary summary(Long userId) {
        List<Tickets> tickets = mine(userId);
        long open = countStatus(tickets, Status.OPEN);
        long pending = tickets.stream()
                .filter(ticket -> List.of(
                        Status.AI_ANSWERED,
                        Status.ESCALATED,
                        Status.IN_PROGRESS,
                        Status.WAITING_CUSTOMER
                ).contains(ticket.getStatus()))
                .count();
        long resolved = countStatus(tickets, Status.RESOLVED);
        return new TicketSummary(tickets.size(), open, pending, resolved);
    }

    public Tickets updateStatus(long id, long userId, String status) {
        Tickets ticket = ticketsRepo.findById(id)
                .filter(existing -> existing.getUserId() == userId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Ticket not found"));
        Status normalized;
        try {
            normalized = Status.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException("Invalid ticket status");
        }
        ticket.setStatus(normalized);
        return ticketsRepo.save(ticket);
    }

    public List<String> categories() {
        return java.util.Arrays.stream(Category.values())
                .map(Enum::name)
                .toList();
    }

    public List<String> priorities() {
        return java.util.Arrays.stream(Enums.Priority.values())
                .map(Enum::name)
                .toList();
    }

    public List<String> statuses() {
        return java.util.Arrays.stream(Status.values())
                .map(Enum::name)
                .toList();
    }

    private long countStatus(List<Tickets> tickets, Status status) {
        return tickets.stream()
                .filter(ticket -> status == ticket.getStatus())
                .count();
    }



}
