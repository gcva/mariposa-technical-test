package com.mariposa.worker.application.service;

import com.mariposa.worker.application.port.in.ProcessOrderUseCase;
import com.mariposa.worker.application.port.out.CustomerQueryPort;
import com.mariposa.worker.application.port.out.DeadLetterPort;
import com.mariposa.worker.application.port.out.OrderLockPort;
import com.mariposa.worker.application.port.out.OrderPersistencePort;
import com.mariposa.worker.application.port.out.ProductQueryPort;
import com.mariposa.worker.domain.exception.OrderAlreadyProcessingException;
import com.mariposa.worker.domain.exception.OrderExhaustedException;
import com.mariposa.worker.domain.model.OrderMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Implements the {@link ProcessOrderUseCase} driving port.
 *
 * <p>Orchestrates the full processing pipeline:
 * <ol>
 *   <li>Guard: skip permanently if DLQ attempts are exhausted.</li>
 *   <li>Guard: skip if another instance already holds the lock.</li>
 *   <li>Enrich the order via {@link OrderEnrichmentService}.</li>
 *   <li>Persist the enriched order.</li>
 *   <li>On success: clear the DLQ counter.</li>
 *   <li>On failure: record the failure in the DLQ tracker.</li>
 *   <li>Always: release the distributed lock.</li>
 * </ol>
 *
 * <p>The only Spring annotation here is {@code @Service} for component
 * scanning. All external I/O happens through port interfaces.
 */
@Service
class OrderProcessingService implements ProcessOrderUseCase {

    private static final Logger log = LoggerFactory.getLogger(OrderProcessingService.class);

    private final OrderLockPort lockPort;
    private final DeadLetterPort deadLetterPort;
    private final OrderEnrichmentService enrichmentService;
    private final OrderPersistencePort persistencePort;

    OrderProcessingService(OrderLockPort lockPort,
                           DeadLetterPort deadLetterPort,
                           OrderPersistencePort persistencePort,
                           CustomerQueryPort customerQueryPort,
                           ProductQueryPort productQueryPort) {
        this.lockPort = lockPort;
        this.deadLetterPort = deadLetterPort;
        this.persistencePort = persistencePort;
        this.enrichmentService = new OrderEnrichmentService(customerQueryPort, productQueryPort);
    }

    @Override
    public Mono<Void> process(OrderMessage message) {
        String orderId = message.orderId();

        return guardExhausted(orderId)
                .then(Mono.defer(() -> acquireAndProcess(message)));
    }

    private Mono<Void> guardExhausted(String orderId) {
        return deadLetterPort.isExhausted(orderId)
                .flatMap(exhausted -> {
                    if (exhausted) {
                        return deadLetterPort.getAttempts(orderId)
                                .flatMap(attempts -> Mono.error(
                                        new OrderExhaustedException(orderId, attempts)));
                    }
                    return Mono.empty();
                });
    }

    private Mono<Void> acquireAndProcess(OrderMessage message) {
        String orderId = message.orderId();

        return lockPort.acquire(orderId)
                .flatMap(acquired -> {
                    if (!acquired) {
                        return Mono.error(new OrderAlreadyProcessingException(orderId));
                    }
                    return enrichAndPersist(message)
                            .doOnSuccess(v -> {
                                log.info("Order {} processed successfully", orderId);
                                deadLetterPort.clear(orderId).subscribe();
                            })
                            .onErrorResume(ex -> {
                                log.error("Failed to process order {}: {}", orderId, ex.getMessage());
                                return deadLetterPort.recordFailure(orderId).then(Mono.error(ex));
                            })
                            .doFinally(signal -> lockPort.release(orderId).subscribe());
                });
    }

    private Mono<Void> enrichAndPersist(OrderMessage message) {
        return enrichmentService.enrich(message)
                .flatMap(persistencePort::save);
    }
}
