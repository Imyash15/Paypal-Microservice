package com.paypal.api_gateway.config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;

@Configuration
public class GlobalRateLimiterConfig {

    // Configure rate limiter (tokens per second, burst capacity)
    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(10, 20); // 10 requests/sec, burst 20
    }

    // ✅ Global Filter using updated API
    @Bean
    public GlobalFilter globalRateLimiterFilter(RedisRateLimiter redisRateLimiter, KeyResolver userKeyResolver) {
        return (exchange, chain) ->
                userKeyResolver.resolve(exchange)
                        .defaultIfEmpty("anonymous")
                        .flatMap(userKey ->
                                redisRateLimiter.isAllowed("global", userKey) // ✅ only 2 arguments now
                                        .flatMap(response -> {
                                            if (!response.isAllowed()) {
                                                exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                                                return exchange.getResponse().setComplete();
                                            }
                                            return chain.filter(exchange);
                                        })
                        );
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if(userId !=null){
                return Mono.just(userId);
            }
            //fallback to ip
            return Mono.just(exchange.getRequest().getRemoteAddress().getAddress().getHostAddress());
        };
    }
}
