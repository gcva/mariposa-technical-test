package com.mariposa.worker.adapter.out.mongodb;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

interface OrderMongoRepository extends ReactiveMongoRepository<OrderDocument, String> {}
