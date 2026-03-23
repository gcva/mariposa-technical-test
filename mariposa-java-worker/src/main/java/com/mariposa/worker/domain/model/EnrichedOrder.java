package com.mariposa.worker.domain.model;

import java.util.List;

public record EnrichedOrder(
        String orderId,
        String customerId,
        List<ProductDetail> products
) {}
