package com.supportIQ.ticket_service.Entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Getter @Setter
public class Tickets {

    @Id
    private long TicketId;
    private long UserId;
    private String title;
    private String type;
    private String description;
    // auto update columns
    @CreationTimestamp @Column(updatable = false)
    private Instant CRDate;
    @UpdateTimestamp
    private Instant LModDate;
}
