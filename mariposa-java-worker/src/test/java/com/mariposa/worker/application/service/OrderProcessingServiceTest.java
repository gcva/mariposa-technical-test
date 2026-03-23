package com.mariposa.worker.application.service;

import com.mariposa.worker.application.port.out.CustomerQueryPort;
import com.mariposa.worker.application.port.out.DeadLetterPort;
import com.mariposa.worker.application.port.out.OrderLockPort;
import com.mariposa.worker.application.port.out.OrderPersistencePort;
import com.mariposa.worker.application.port.out.ProductQueryPort;
import com.mariposa.worker.domain.exception.OrderAlreadyProcessingException;
import com.mariposa.worker.domain.exception.OrderExhaustedException;
import com.mariposa.worker.domain.model.CustomerDetail;
import com.mariposa.worker.domain.model.EnrichedOrder;
import com.mariposa.worker.domain.model.OrderMessage;
import com.mariposa.worker.domain.model.ProductDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderProcessingServiceTest {

    @Mock private OrderLockPort lockPort;
    @Mock private DeadLetterPort deadLetterPort;
    @Mock private OrderPersistencePort persistencePort;
    @Mock private CustomerQueryPort customerQueryPort;
    @Mock private ProductQueryPort productQueryPort;

    private OrderProcessingService service;

    @BeforeEach
    void setUp() {
        service = new OrderProcessingService(
                lockPort, deadLetterPort, persistencePort, customerQueryPort, productQueryPort);
    }

    @Test
    void process_happyPath_savesOrderAndClearsDlq() {
        var message = new OrderMessage("order-1", "customer-1", List.of("product-1"));
        var customer = new CustomerDetail("customer-1", "Alice", "alice@test.com", true);
        var product = new ProductDetail("product-1", "Laptop", "desc", BigDecimal.TEN);

        when(deadLetterPort.isExhausted("order-1")).thenReturn(Mono.just(false));
        when(lockPort.acquire("order-1")).thenReturn(Mono.just(true));
        when(customerQueryPort.findById("customer-1")).thenReturn(Mono.just(customer));
        when(productQueryPort.findById("product-1")).thenReturn(Mono.just(product));
        when(persistencePort.save(any(EnrichedOrder.class))).thenReturn(Mono.empty());
        when(deadLetterPort.clear("order-1")).thenReturn(Mono.empty());
        when(lockPort.release("order-1")).thenReturn(Mono.empty());

        StepVerifier.create(service.process(message))
                .verifyComplete();

        verify(persistencePort).save(any(EnrichedOrder.class));
        verify(deadLetterPort).clear("order-1");
        verify(lockPort).release("order-1");
    }

    @Test
    void process_whenExhausted_throwsOrderExhaustedException() {
        var message = new OrderMessage("order-1", "customer-1", List.of());

        when(deadLetterPort.isExhausted("order-1")).thenReturn(Mono.just(true));
        when(deadLetterPort.getAttempts("order-1")).thenReturn(Mono.just(5));

        StepVerifier.create(service.process(message))
                .expectError(OrderExhaustedException.class)
                .verify();

        verifyNoInteractions(lockPort, persistencePort);
    }

    @Test
    void process_whenLockNotAcquired_throwsOrderAlreadyProcessingException() {
        var message = new OrderMessage("order-1", "customer-1", List.of());

        when(deadLetterPort.isExhausted("order-1")).thenReturn(Mono.just(false));
        when(lockPort.acquire("order-1")).thenReturn(Mono.just(false));

        StepVerifier.create(service.process(message))
                .expectError(OrderAlreadyProcessingException.class)
                .verify();

        verifyNoInteractions(persistencePort);
    }

    @Test
    void process_whenPersistenceFails_recordsFailureAndReleasesLock() {
        var message = new OrderMessage("order-1", "customer-1", List.of("product-1"));
        var customer = new CustomerDetail("customer-1", "Alice", "alice@test.com", true);
        var product = new ProductDetail("product-1", "Laptop", "desc", BigDecimal.TEN);

        when(deadLetterPort.isExhausted("order-1")).thenReturn(Mono.just(false));
        when(lockPort.acquire("order-1")).thenReturn(Mono.just(true));
        when(customerQueryPort.findById("customer-1")).thenReturn(Mono.just(customer));
        when(productQueryPort.findById("product-1")).thenReturn(Mono.just(product));
        when(persistencePort.save(any())).thenReturn(Mono.error(new RuntimeException("DB down")));
        when(deadLetterPort.recordFailure("order-1")).thenReturn(Mono.just(1L));
        when(lockPort.release("order-1")).thenReturn(Mono.empty());

        StepVerifier.create(service.process(message))
                .expectError(RuntimeException.class)
                .verify();

        verify(deadLetterPort).recordFailure("order-1");
        verify(lockPort).release("order-1");
    }
}
