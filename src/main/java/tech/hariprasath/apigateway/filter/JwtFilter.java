package tech.hariprasath.apigateway.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tech.hariprasath.apigateway.customException.RoleMismatchException;
import tech.hariprasath.apigateway.customException.TokenNotPresentException;
import tech.hariprasath.apigateway.service.JwtService;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JwtFilter implements GatewayFilter {
    private final JwtService jwtService;
    private final Set<String> publicUrls = new HashSet<>(Arrays.asList("/user/register", "/auth/login"));

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        if (publicUrls.contains(exchange.getRequest().getPath().toString())) {
            return chain.filter(exchange);
        }

        final String token = extractToken(exchange.getRequest());

        if(!jwtService.isValidToken(token)){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        final String email = jwtService.extractSubject(token);
        final String role = jwtService.extractClaim(token, "role"); // ROLE_STAFF, ROLE_STUDENT, ROLE_ADMIN
        final String requestPath = exchange.getRequest().getPath().toString();

        if (!"ROLE_ADMIN".equals(role)) {
            if (requestPath.startsWith("/quiz") && !"ROLE_STAFF".equals(role)) {
                throw new RoleMismatchException("Only STAFF roles can access this resource");
            }
            if (requestPath.startsWith("/exam") && !"ROLE_STUDENT".equals(role)) {
                throw new RoleMismatchException("Only STUDENT can access this resource");
            }
        }

        ServerHttpRequest modifiedRequest = exchange.getRequest()
                .mutate()
                .header("X-user-email", email)
                .header("X-user-role", role)
                .build();

        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    private String extractToken(ServerHttpRequest request) {

        if (request.getCookies().containsKey("token")) {
            String tokenFromCookie = Objects.requireNonNull(request.getCookies().getFirst("token")).getValue();
            if (!tokenFromCookie.isBlank()) {
                return tokenFromCookie;
            }
        }

        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        throw new TokenNotPresentException("Token not present");
    }
}
