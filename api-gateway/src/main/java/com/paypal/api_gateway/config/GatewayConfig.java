package com.paypal.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()

            .route("user-service-auth", r -> r
                .path("/auth/**")
                .uri("http://localhost:8080"))

            .route("user-service", r -> r
                .path("/api/users/**")
                .uri("http://localhost:8080"))

            .route("transaction-service", r -> r
                .path("/api/transactions/**")
                .uri("http://localhost:8081"))

            .route("reward-service", r -> r
                .path("/api/rewards/**")
                .uri("http://localhost:8083"))

            .route("notification-service", r -> r
                .path("/api/notifications/**")
                .uri("http://localhost:8082"))

            .build();
    }
}
