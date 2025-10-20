package tech.hariprasath.apigateway.config;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tech.hariprasath.apigateway.filter.JwtFilter;

@Configuration
@RequiredArgsConstructor
public class RouteConfig {
    private final JwtFilter jwtFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder
                .routes()
                .route("auth-service", r -> r.path("/auth/**", "/user/**")
                        .filters(f -> f.filters(jwtFilter))
                        .uri("lb://AUTH-SERVICE")
                )
                .route("quiz-service", r -> r.path("/quiz/**")
                        .filters(f -> f.filters(jwtFilter))
                        .uri("lb://QUIZ-SERVICE")
                )
                .route("exam-service", r -> r.path("/exam/**")
                        .filters(f -> f.filters(jwtFilter))
                        .uri("lb://EXAM-SERVICE")
                )
                .build();
    }
}
