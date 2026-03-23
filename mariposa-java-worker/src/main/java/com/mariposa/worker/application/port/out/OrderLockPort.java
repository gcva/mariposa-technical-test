package com.mariposa.worker.application.port.out;

import reactor.core.publisher.Mono;

/**
 * Driven port: distributed lock lifecycle for an order.
 * Prevents concurrent processing of the same orderId across instances.
 */
public interface OrderLockPort {
    /** Returns {@code true} if the lock was acquired, {@code false} if already held. */
    Mono<Boolean> acquire(String orderId);

    Mono<Void> release(String orderId);
}
