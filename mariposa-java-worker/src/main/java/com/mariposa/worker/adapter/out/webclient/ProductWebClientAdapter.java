package com.mariposa.worker.adapter.out.webclient;

import com.mariposa.worker.application.port.out.ProductQueryPort;
import com.mariposa.worker.domain.exception.ProductNotFoundException;
import com.mariposa.worker.domain.model.ProductDetail;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Component
public class ProductWebClientAdapter implements ProductQueryPort {

    private final WebClient webClient;

    public ProductWebClientAdapter(@Qualifier("productWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    @CircuitBreaker(name = "productApi")
    @Retry(name = "productApi")
    @RateLimiter(name = "productApi")
    public Mono<ProductDetail> findById(String productId) {
        return webClient.get()
                .uri("/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDetail.class)
                .onErrorMap(
                        ex -> ex instanceof WebClientResponseException wcre
                                && wcre.getStatusCode() == HttpStatus.NOT_FOUND,
                        ex -> new ProductNotFoundException(productId)
                );
    }
}
