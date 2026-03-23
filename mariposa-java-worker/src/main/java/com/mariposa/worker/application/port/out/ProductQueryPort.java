package com.mariposa.worker.application.port.out;

import com.mariposa.worker.domain.model.ProductDetail;
import reactor.core.publisher.Mono;

/**
 * Driven port: fetch a single product from an external catalog.
 */
public interface ProductQueryPort {
    Mono<ProductDetail> findById(String productId);
}
