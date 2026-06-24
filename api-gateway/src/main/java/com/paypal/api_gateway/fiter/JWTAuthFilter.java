package com.paypal.api_gateway.fiter;

import com.paypal.api_gateway.util.JWTUtil;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
@Component
@Slf4j
public class JWTAuthFilter implements GlobalFilter, Ordered {

    private static final List<String> PUBLIC_PATHS = List.of(
        "/auth/signup",
        "/auth/login"
    );
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path= exchange.getRequest().getPath().value();
        String normalizedPath= path.replaceAll("/+$","");
        if(PUBLIC_PATHS.contains(normalizedPath)){
            return chain.filter(exchange)
                    .doOnSubscribe(s->log.info("Proceeding without check"))
                    .doOnSuccess(s->log.info("Proceeded without check"))
                    .doOnError(e->log.error("Error Occurred"));
        }

        String jwt = exchange.getRequest().getHeaders().getFirst("Authorization");
        if(jwt==null || !jwt.startsWith("Bearer ")){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        try {
            String token = jwt.substring(7);
            Claims claims = JWTUtil.validateToken(token);
            exchange.getRequest().mutate()
                    .header("X-User-Email", claims.getSubject())
                    .header("X-User-Role", claims.get("role",String.class))
                    .header("X-User-Id", claims.get("userId",String.class))
                    .build();

            return chain.filter(exchange)
                    .doOnSubscribe(s->log.info("Proceeding with check"))
                    .doOnSuccess(s->log.info("Proceeded with check"))
                    .doOnError(e->log.error("Error Occurred"));
        }catch (Exception e){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
