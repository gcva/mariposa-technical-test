package com.mariposa.worker.adapter.out.webclient;

import com.mariposa.worker.application.port.out.CustomerQueryPort;
import com.mariposa.worker.domain.exception.CustomerNotFoundException;
import com.mariposa.worker.domain.model.CustomerDetail;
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
public class CustomerWebClientAdapter implements CustomerQueryPort {

    private final WebClient webClient;

    public CustomerWebClientAdapter(@Qualifier("customerWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    @CircuitBreaker(name = "customerApi")
    @Retry(name = "customerApi")
    @RateLimiter(name = "customerApi")
    public Mono<CustomerDetail> findById(String customerId) {
        return webClient.get()
                .uri("/customers/{id}", customerId)
                .retrieve()
                .bodyToMono(CustomerDetail.class)
                .onErrorMap(
                        ex -> ex instanceof WebClientResponseException wcre
                                && wcre.getStatusCode() == HttpStatus.NOT_FOUND,
                        ex -> new CustomerNotFoundException(customerId)
                );
    }
}
