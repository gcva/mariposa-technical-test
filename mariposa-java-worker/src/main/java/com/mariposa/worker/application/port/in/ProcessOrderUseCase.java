package com.mariposa.worker.application.port.in;

import com.mariposa.worker.domain.model.OrderMessage;
import reactor.core.publisher.Mono;

/**
 * Driving port: the single entry point for order processing.
 * Inbound adapters (e.g. Kafka) depend only on this interface.
 */
public interface ProcessOrderUseCase {
    Mono<Void> process(OrderMessage message);
}
