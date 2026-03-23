package com.mariposa.worker.adapter.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
class MongoIndexConfig {

    private final ReactiveMongoTemplate mongoTemplate;

    MongoIndexConfig(ReactiveMongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @PostConstruct
    void createIndexes() {
        mongoTemplate.indexOps("orders")
                .ensureIndex(new Index().on("orderId", Sort.Direction.ASC).unique())
                .subscribe();
    }
}
