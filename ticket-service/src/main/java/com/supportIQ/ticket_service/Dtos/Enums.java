package com.supportIQ.ticket_service.Dtos;

public class Enums {
    public enum Category { BOOKING, PNR_STATUS, CANCELLATION, REFUND, PAYMENT, ACCOUNT, TRAIN_SERVICE, OTHER }

    public enum Status { OPEN, AI_ANSWERED, ESCALATED, IN_PROGRESS, WAITING_CUSTOMER, RESOLVED }

    public enum Priority {LOW, MEDIUM, HIGH};
}
