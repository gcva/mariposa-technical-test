package com.mariposa.worker.adapter.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class WebClientConfig {

    @Bean("productWebClient")
    WebClient productWebClient(
            WebClient.Builder builder,
            @Value("${go.api.product.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }

    @Bean("customerWebClient")
    WebClient customerWebClient(
            WebClient.Builder builder,
            @Value("${go.api.customer.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}
