package com.mariposa.worker.adapter.in.kafka;

import com.mariposa.worker.application.port.in.ProcessOrderUseCase;
import com.mariposa.worker.domain.exception.OrderAlreadyProcessingException;
import com.mariposa.worker.domain.exception.OrderExhaustedException;
import com.mariposa.worker.domain.model.OrderMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderKafkaConsumer.class);

    private final ProcessOrderUseCase processOrderUseCase;

    public OrderKafkaConsumer(ProcessOrderUseCase processOrderUseCase) {
        this.processOrderUseCase = processOrderUseCase;
    }

    @KafkaListener(topics = "${worker.kafka.topic}", groupId = "${worker.kafka.group-id}")
    public void consume(OrderMessage message) {
        log.info("Received Kafka message for order: {}", message.orderId());
        processOrderUseCase.process(message)
                .subscribe(
                        null,
                        ex -> handleError(message.orderId(), ex)
                );
    }

    private void handleError(String orderId, Throwable ex) {
        if (ex instanceof OrderExhaustedException) {
            log.warn("Order {} permanently skipped: {}", orderId, ex.getMessage());
        } else if (ex instanceof OrderAlreadyProcessingException) {
            log.info("Order {} skipped (lock contention): {}", orderId, ex.getMessage());
        } else {
            log.error("Unexpected error processing order {}: {}", orderId, ex.getMessage());
        }
    }
}
