package com.mariposa.worker.application.service;

import com.mariposa.worker.application.port.out.CustomerQueryPort;
import com.mariposa.worker.application.port.out.ProductQueryPort;
import com.mariposa.worker.domain.exception.InactiveCustomerException;
import com.mariposa.worker.domain.model.EnrichedOrder;
import com.mariposa.worker.domain.model.OrderMessage;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

class OrderEnrichmentService {

    private final CustomerQueryPort customerQueryPort;
    private final ProductQueryPort productQueryPort;

    OrderEnrichmentService(CustomerQueryPort customerQueryPort, ProductQueryPort productQueryPort) {
        this.customerQueryPort = customerQueryPort;
        this.productQueryPort = productQueryPort;
    }

    Mono<EnrichedOrder> enrich(OrderMessage message) {
        var customerMono = customerQueryPort.findById(message.customerId())
                .flatMap(customer -> {
                    if (!customer.active()) {
                        return Mono.error(new InactiveCustomerException(message.customerId()));
                    }
                    return Mono.just(customer);
                });

        var productsMono = Flux.fromIterable(message.productIds())
                .flatMap(productQueryPort::findById)
                .collectList();

        return Mono.zip(customerMono, productsMono)
                .map(tuple -> new EnrichedOrder(
                        message.orderId(),
                        tuple.getT1().customerId(),
                        tuple.getT2()
                ));
    }
}
