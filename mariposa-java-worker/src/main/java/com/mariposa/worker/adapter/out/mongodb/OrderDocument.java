package com.mariposa.worker.adapter.out.mongodb;

import com.mariposa.worker.domain.model.ProductDetail;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "orders")
record OrderDocument(
        @Id String id,
        @Indexed(unique = true) String orderId,
        String customerId,
        List<ProductDetail> products
) {}
