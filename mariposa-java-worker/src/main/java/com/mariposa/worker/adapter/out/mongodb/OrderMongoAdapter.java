package com.mariposa.worker.adapter.out.mongodb;

import com.mariposa.worker.application.port.out.OrderPersistencePort;
import com.mariposa.worker.domain.model.EnrichedOrder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class OrderMongoAdapter implements OrderPersistencePort {

    private final OrderMongoRepository repository;

    public OrderMongoAdapter(OrderMongoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<Void> save(EnrichedOrder order) {
        OrderDocument document = new OrderDocument(
                null,
                order.orderId(),
                order.customerId(),
                order.products()
        );
        return repository.save(document).then();
    }
}
