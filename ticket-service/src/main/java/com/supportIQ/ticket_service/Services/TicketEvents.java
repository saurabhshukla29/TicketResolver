package com.supportIQ.ticket_service.Services;

import com.supportIQ.ticket_service.Dtos.Enums;
import com.supportIQ.ticket_service.Entities.TicketMessages;
import com.supportIQ.ticket_service.Entities.Tickets;
import com.supportIQ.ticket_service.Repositories.TicketMessageRepo;
import com.supportIQ.ticket_service.Repositories.TicketsRepo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
public class TicketEvents {
    record Created(Long ticketId, String title, String description, String category) {}
    record Message(Long ticketId, String text, String category) {}
    record Analyzed(Long ticketId, String reply, boolean escalate) {}

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final TicketsRepo tickets;
    private final TicketMessageRepo messages;
    private final ApplicationEventPublisher publisher;

    public TicketEvents(KafkaTemplate<String, String> kafka, JsonMapper json, TicketsRepo tickets,
                        TicketMessageRepo messages, ApplicationEventPublisher publisher) {
        this.kafka = kafka;
        this.json = json;
        this.tickets = tickets;
        this.messages = messages;
        this.publisher = publisher;
    }

    public void publish(Tickets t) {
        kafka.send("ticket.created", t.getTicketId().toString(), json.writeValueAsString(
                new Created(t.getTicketId(), t.getTitle(), t.getDescription(), t.getCategory().name())));
    }

    public void publishMessage(TicketMessages message) {
        tickets.findById(message.getTicketId()).ifPresent(ticket ->
                kafka.send("ticket.message", message.getTicketId().toString(), json.writeValueAsString(
                        new Message(message.getTicketId(), message.getText(), ticket.getCategory().name()))));
    }

    @KafkaListener(topics = "ticket.analyzed")
    @Transactional
    public void onAnalyzed(String payload) {
        Analyzed a = json.readValue(payload, Analyzed.class);
        tickets.findById(a.ticketId())
                .filter(t -> t.getStatus() == Enums.Status.OPEN
                        || t.getStatus() == Enums.Status.AI_ANSWERED
                        || t.getStatus() == Enums.Status.WAITING_CUSTOMER)
                .ifPresent(t -> {
                    TicketMessages m = new TicketMessages();
                    m.setTicketId(t.getTicketId());
                    m.setSender("AI");
                    m.setText(a.reply());
                    messages.save(m);
                    t.setStatus(a.escalate() ? Enums.Status.ESCALATED : Enums.Status.AI_ANSWERED);
                });
        publisher.publishEvent(new TicketStreams.TicketChanged(a.ticketId()));
    }
}