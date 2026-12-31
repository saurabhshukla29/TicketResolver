package com.supportIQ.ticket_service.Repositories;

import com.supportIQ.ticket_service.Entities.TicketMessages;
import com.supportIQ.ticket_service.Entities.Tickets;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface TicketMessageRepo extends JpaRepository<TicketMessages, Long> {
    List<TicketMessages> findByTicketIdOrderById(Long ticketId);
    long countByTicketIdInAndSenderAndCreatedAtGreaterThanEqual(
            List<Long> ticketIds,
            String sender,
            Instant start
    );
}
