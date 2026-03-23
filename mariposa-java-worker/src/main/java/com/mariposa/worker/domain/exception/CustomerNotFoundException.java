package com.mariposa.worker.domain.exception;

public class CustomerNotFoundException extends RuntimeException {

    private final String customerId;

    public CustomerNotFoundException(String customerId) {
        super("Customer '%s' not found".formatted(customerId));
        this.customerId = customerId;
    }

    public String getCustomerId() {
        return customerId;
    }
}
