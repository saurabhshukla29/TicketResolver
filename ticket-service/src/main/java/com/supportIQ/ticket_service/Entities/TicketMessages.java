package com.supportIQ.ticket_service.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
@Getter
@Setter
public class TicketMessages {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long ticketId;
    private String sender;            // CUSTOMER, AI, AGENT
    @Column(length = 4000)
    private String text;
    @CreationTimestamp
    private Instant createdAt;
}
