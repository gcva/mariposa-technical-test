package com.mariposa.worker.application.port.out;

import com.mariposa.worker.domain.model.EnrichedOrder;
import reactor.core.publisher.Mono;

/**
 * Driven port: persist an enriched order to a durable store.
 */
public interface OrderPersistencePort {
    Mono<Void> save(EnrichedOrder order);
}
