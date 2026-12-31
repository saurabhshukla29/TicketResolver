package com.supportIQ.ticket_service.Services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class TicketStreams {
    public record TicketChanged(Long ticketId) {}

    private final Map<Long, List<SseEmitter>> open = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long ticketId) {
        SseEmitter emitter = new SseEmitter(600_000L);
        var list = open.computeIfAbsent(ticketId, k -> new CopyOnWriteArrayList<>());
        list.add(emitter);
        emitter.onCompletion(() -> list.remove(emitter));
        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> list.remove(emitter));
        send(emitter);   // client loads current messages on connect
        return emitter;
    }

    @TransactionalEventListener
    public void onChange(TicketChanged event) {
        open.getOrDefault(event.ticketId(), List.of()).forEach(this::send);
    }

    private void send(SseEmitter emitter) {
        try {
            emitter.send(SseEmitter.event().name("changed").data("1"));
        } catch (IOException | IllegalStateException e) {
            emitter.completeWithError(e);
        }
    }
}
