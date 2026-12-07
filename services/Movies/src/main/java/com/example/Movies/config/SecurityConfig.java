package com.example.Movies.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final GatewaySecurityFilter gatewaySecurityFilter;

    public SecurityConfig(GatewaySecurityFilter gatewaySecurityFilter) {
        this.gatewaySecurityFilter = gatewaySecurityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .addFilterBefore(gatewaySecurityFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public FilterRegistrationBean<GatewaySecurityFilter> gatewayFilterRegistration(GatewaySecurityFilter gatewaySecurityFilter) {
        FilterRegistrationBean<GatewaySecurityFilter> registration = new FilterRegistrationBean<>(gatewaySecurityFilter);
        registration.setEnabled(false);
        return registration;
    }
}
