package com.supportIQ.ticket_service.Repositories;

import com.supportIQ.ticket_service.Entities.Tickets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketsRepo extends JpaRepository<Tickets, Long> {

}
