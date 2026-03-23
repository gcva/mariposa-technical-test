package com.mariposa.worker.application.port.out;

import com.mariposa.worker.domain.model.CustomerDetail;
import reactor.core.publisher.Mono;

/**
 * Driven port: fetch customer data from an external service.
 */
public interface CustomerQueryPort {
    Mono<CustomerDetail> findById(String customerId);
}
