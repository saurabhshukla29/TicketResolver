package com.supportIQ.ticket_service.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;

@Entity
public class Tickets {

    @Id
    private long TicketId;
    private long UserId;
    private String Remarks;
}
