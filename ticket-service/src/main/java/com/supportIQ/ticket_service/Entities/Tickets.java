package com.supportIQ.ticket_service.Entities;

import com.supportIQ.ticket_service.Dtos.Enums.Category;
import com.supportIQ.ticket_service.Dtos.Enums.Status;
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
    @Enumerated(EnumType.STRING)
    private Category category;
    private String priority;
    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;
    // auto update columns
    @CreationTimestamp @Column(updatable = false)
    private Instant crDate;
    @UpdateTimestamp
    private Instant lastModDate;

    public Tickets orElseThrow(Object o) {
        return null;
    }
}
