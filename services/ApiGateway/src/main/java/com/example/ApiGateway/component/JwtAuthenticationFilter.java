package com.example.ApiGateway.component;

import com.example.ApiGateway.config.SecurityProperties;
import com.example.ApiGateway.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.stream.Collectors;

@Component
@Order(2)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final SecurityProperties securityProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Value("${gateway.shared-secret}")
    private String gatewaySecret;

    public JwtAuthenticationFilter(JwtService jwtService, SecurityProperties securityProperties) {
        this.jwtService = jwtService;
        this.securityProperties = securityProperties;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. Allow CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();
        String method = request.getMethod();
        String token = extractBearerToken(request);

        HeaderMapRequestWrapper requestWrapper = new HeaderMapRequestWrapper(request);
        requestWrapper.addHeader("X-Gateway-Token", gatewaySecret);

        // 2. Public routes (configured in application.yml) bypass mandatory JWT check
        if (isPublicEndpoint(method, path)) {
            if (token != null && jwtService.isTokenValid(token)) {
                attachUserHeaders(requestWrapper, token);
            }
            filterChain.doFilter(requestWrapper, response);
            return;
        }

        // 3. Protected routes require a valid Bearer JWT
        if (token == null) {
            sendUnauthorized(response, "Missing or invalid Authorization header");
            return;
        }

        if (!jwtService.isTokenValid(token)) {
            sendUnauthorized(response, "Token is expired or invalid");
            return;
        }

        // 4. Inject verified identity headers and forward downstream
        attachUserHeaders(requestWrapper, token);
        filterChain.doFilter(requestWrapper, response);
    }

    private boolean isPublicEndpoint(String method, String path) {
        return securityProperties.getPublicRoutes().stream().anyMatch(route -> {
            boolean methodMatches = route.getMethod() == null
                    || route.getMethod().isBlank()
                    || route.getMethod().equalsIgnoreCase(method);
            boolean patternMatches = route.getPattern() != null
                    && pathMatcher.match(route.getPattern(), path);
            return methodMatches && patternMatches;
        });
    }

    private String extractBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private void attachUserHeaders(HeaderMapRequestWrapper wrapper, String token) {
        String username = jwtService.extractUsername(token);
        if (username != null) {
            wrapper.addHeader("X-User-Email", username);
        }

        Object userId = jwtService.extractClaim(token, claims -> claims.get("userId"));
        if (userId != null) {
            wrapper.addHeader("X-User-Id", String.valueOf(userId));
        }

        Object roles = jwtService.extractClaim(token, claims -> claims.get("roles"));
        if (roles instanceof Collection<?> roleCollection) {
            String joined = roleCollection.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));
            if (!joined.isEmpty()) {
                wrapper.addHeader("X-User-Roles", joined);
            }
        } else if (roles != null) {
            wrapper.addHeader("X-User-Roles", String.valueOf(roles));
        }
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
