package com.mariposa.worker.domain.exception;

public class OrderAlreadyProcessingException extends RuntimeException {

    private final String orderId;

    public OrderAlreadyProcessingException(String orderId) {
        super("Order '%s' is already being processed by another instance".formatted(orderId));
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }
}
