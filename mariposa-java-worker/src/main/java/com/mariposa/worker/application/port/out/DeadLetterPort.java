package com.mariposa.worker.application.port.out;

import reactor.core.publisher.Mono;

/**
 * Driven port: dead-letter tracking for failed order messages.
 * Maintains a per-order attempt counter so processing can be
 * permanently abandoned after a configurable threshold.
 */
public interface DeadLetterPort {
    Mono<Long> recordFailure(String orderId);
    Mono<Integer> getAttempts(String orderId);
    Mono<Boolean> isExhausted(String orderId);
    Mono<Void> clear(String orderId);
}
