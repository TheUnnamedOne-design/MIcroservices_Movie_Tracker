package com.example.ApiGateway.component;

import com.example.ApiGateway.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(2)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Value("${gateway.shared-secret}")
    private String gatewaySecret;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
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

        // 2. Allow public endpoints to pass through without mandatory token
        if (isPublicEndpoint(method, path)) {
            HeaderMapRequestWrapper requestWrapper = new HeaderMapRequestWrapper(request);
            requestWrapper.addHeader("X-Gateway-Token", gatewaySecret);

            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtService.isTokenValid(token)) {
                    requestWrapper.addHeader("X-User-Email", jwtService.extractUsername(token));
                    Object userId = jwtService.extractClaim(token, claims -> claims.get("userId"));
                    if (userId != null) {
                        requestWrapper.addHeader("X-User-Id", String.valueOf(userId));
                    }
                }
            }
            filterChain.doFilter(requestWrapper, response);
            return;
        }

        // 3. Protected endpoints require Authorization header
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Missing or invalid Authorization header\"}");
            return;
        }

        String token = authHeader.substring(7);

        // 4. Validate token
        if (!jwtService.isTokenValid(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Token is expired or invalid\"}");
            return;
        }

        // 5. Extract claims and inject into headers for downstream microservices
        String username = jwtService.extractUsername(token);

        HeaderMapRequestWrapper requestWrapper = new HeaderMapRequestWrapper(request);
        requestWrapper.addHeader("X-Gateway-Token", gatewaySecret);
        requestWrapper.addHeader("X-User-Email", username);

        Object userId = jwtService.extractClaim(token, claims -> claims.get("userId"));
        if (userId != null) {
            requestWrapper.addHeader("X-User-Id", String.valueOf(userId));
        }

        // 6. Forward request with enriched headers
        filterChain.doFilter(requestWrapper, response);
    }

    private boolean isPublicEndpoint(String method, String path) {
        // Auth and health probes are always public
        if (path.startsWith("/auth/") || path.equals("/health") || path.equals("/user/health")) {
            return true;
        }

        // Public GET endpoints under /user/ (except /user/profile which is private to account owner)
        if ("GET".equalsIgnoreCase(method) && path.startsWith("/user/") && !path.equals("/user/profile")) {
            return true;
        }

        return false;
    }
}
