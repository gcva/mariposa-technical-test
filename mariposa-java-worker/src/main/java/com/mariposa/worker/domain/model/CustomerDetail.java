package com.mariposa.worker.domain.model;

public record CustomerDetail(
        String customerId,
        String name,
        String email,
        boolean active
) {}
