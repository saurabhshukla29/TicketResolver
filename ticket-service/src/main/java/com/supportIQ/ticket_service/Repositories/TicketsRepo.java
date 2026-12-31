package com.supportIQ.ticket_service.Repositories;

import com.supportIQ.ticket_service.Entities.Tickets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketsRepo extends JpaRepository<Tickets, Long> {
    List<Tickets> findByUserIdOrderByLastModDateDesc(Long userId);

    Optional<Tickets> findByTicketIdAndUserId(Long ticketId, Long userId);
}
