package com.mariposa.worker.application.service;

import com.mariposa.worker.application.port.out.CustomerQueryPort;
import com.mariposa.worker.application.port.out.ProductQueryPort;
import com.mariposa.worker.domain.exception.InactiveCustomerException;
import com.mariposa.worker.domain.exception.ProductNotFoundException;
import com.mariposa.worker.domain.model.CustomerDetail;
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

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderEnrichmentServiceTest {

    @Mock
    private CustomerQueryPort customerQueryPort;

    @Mock
    private ProductQueryPort productQueryPort;

    private OrderEnrichmentService service;

    @BeforeEach
    void setUp() {
        service = new OrderEnrichmentService(customerQueryPort, productQueryPort);
    }

    @Test
    void enrich_withActiveCustomerAndValidProducts_returnsEnrichedOrder() {
        var message = new OrderMessage("order-1", "customer-1", List.of("product-1"));
        var customer = new CustomerDetail("customer-1", "Alice", "alice@example.com", true);
        var product = new ProductDetail("product-1", "Laptop", "A laptop", new BigDecimal("999.00"));

        when(customerQueryPort.findById("customer-1")).thenReturn(Mono.just(customer));
        when(productQueryPort.findById("product-1")).thenReturn(Mono.just(product));

        StepVerifier.create(service.enrich(message))
                .expectNextMatches(order ->
                        order.orderId().equals("order-1") &&
                        order.customerId().equals("customer-1") &&
                        order.products().size() == 1 &&
                        order.products().get(0).name().equals("Laptop"))
                .verifyComplete();
    }

    @Test
    void enrich_withInactiveCustomer_throwsInactiveCustomerException() {
        var message = new OrderMessage("order-2", "customer-2", List.of("product-1"));
        var inactiveCustomer = new CustomerDetail("customer-2", "Bob", "bob@example.com", false);

        when(customerQueryPort.findById("customer-2")).thenReturn(Mono.just(inactiveCustomer));

        StepVerifier.create(service.enrich(message))
                .expectErrorMatches(ex -> ex instanceof InactiveCustomerException ice
                        && ice.getCustomerId().equals("customer-2"))
                .verify();
    }

    @Test
    void enrich_withUnknownProduct_propagatesProductNotFoundException() {
        var message = new OrderMessage("order-3", "customer-1", List.of("product-unknown"));
        var customer = new CustomerDetail("customer-1", "Alice", "alice@example.com", true);

        when(customerQueryPort.findById("customer-1")).thenReturn(Mono.just(customer));
        when(productQueryPort.findById("product-unknown"))
                .thenReturn(Mono.error(new ProductNotFoundException("product-unknown")));

        StepVerifier.create(service.enrich(message))
                .expectErrorMatches(ex -> ex instanceof ProductNotFoundException pnf
                        && pnf.getProductId().equals("product-unknown"))
                .verify();
    }
}
