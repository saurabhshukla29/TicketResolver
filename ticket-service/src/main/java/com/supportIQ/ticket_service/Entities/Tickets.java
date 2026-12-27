package com.supportIQ.ticket_service.Entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Getter @Setter
public class Tickets {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ticketId;
    private Long userId;
    private String title;
    @Column(length = 4000)
    private String description;
    private String category;
    private String priority;
    private String status = "OPEN";
    // auto update columns
    @CreationTimestamp @Column(updatable = false)
    private Instant crDate;
    @UpdateTimestamp
    private Instant lastModDate;
}
