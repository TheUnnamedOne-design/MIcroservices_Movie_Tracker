package com.example.ApiGateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private List<PublicRoute> publicRoutes = new ArrayList<>();

    public List<PublicRoute> getPublicRoutes() {
        return publicRoutes;
    }

    public void setPublicRoutes(List<PublicRoute> publicRoutes) {
        this.publicRoutes = publicRoutes != null ? publicRoutes : new ArrayList<>();
    }

    public static class PublicRoute {
        private String method;
        private String pattern;

        public String getMethod() {
            return method;
        }

        public void setMethod(String method) {
            this.method = method;
        }

        public String getPattern() {
            return pattern;
        }

        public void setPattern(String pattern) {
            this.pattern = pattern;
        }
    }
}
