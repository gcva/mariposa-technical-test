package com.mariposa.worker.domain.exception;

public class ProductNotFoundException extends RuntimeException {

    private final String productId;

    public ProductNotFoundException(String productId) {
        super("Product '%s' not found in catalog".formatted(productId));
        this.productId = productId;
    }

    public String getProductId() {
        return productId;
    }
}
