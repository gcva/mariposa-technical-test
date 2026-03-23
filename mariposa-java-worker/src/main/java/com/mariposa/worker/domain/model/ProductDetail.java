package com.mariposa.worker.domain.model;

import java.math.BigDecimal;

public record ProductDetail(
        String productId,
        String name,
        String description,
        BigDecimal price
) {}
