package com.mariposa.worker.domain.exception;

public class OrderExhaustedException extends RuntimeException {

    private final String orderId;
    private final int attempts;

    public OrderExhaustedException(String orderId, int attempts) {
        super("Order '%s' has exhausted all %d retry attempts".formatted(orderId, attempts));
        this.orderId = orderId;
        this.attempts = attempts;
    }

    public String getOrderId() {
        return orderId;
    }

    public int getAttempts() {
        return attempts;
    }
}
