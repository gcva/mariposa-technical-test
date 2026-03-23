package com.mariposa.worker.adapter.config;

import com.mariposa.worker.domain.model.OrderMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.Map;

@Configuration
class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${worker.kafka.group-id}")
    private String groupId;

    @Bean
    ConsumerFactory<String, OrderMessage> orderConsumerFactory() {
        var deserializer = new JsonDeserializer<>(OrderMessage.class);
        deserializer.addTrustedPackages("com.mariposa.worker.domain.model");

        return new DefaultKafkaConsumerFactory<>(
                Map.of(
                        ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                        ConsumerConfig.GROUP_ID_CONFIG, groupId,
                        ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"
                ),
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, OrderMessage> kafkaListenerContainerFactory(
            ConsumerFactory<String, OrderMessage> consumerFactory) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, OrderMessage>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}
