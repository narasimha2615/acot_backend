package com.narasimha.ai.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationManager authenticationManager;
    private final JwtServerAuthenticationConverter authenticationConverter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(
            JwtAuthenticationManager authenticationManager,
            JwtServerAuthenticationConverter authenticationConverter,
            ObjectMapper objectMapper) {
        this.authenticationManager = authenticationManager;
        this.authenticationConverter = authenticationConverter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        AuthenticationWebFilter jwtWebFilter = new AuthenticationWebFilter(authenticationManager);
        jwtWebFilter.setServerAuthenticationConverter(authenticationConverter);
        // Apply JWT filter to all routes under /api/ except public auth endpoints
        jwtWebFilter.setRequiresAuthenticationMatcher(ServerWebExchangeMatchers.pathMatchers("/api/**"));

        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(new CustomServerAuthenticationEntryPoint(objectMapper))
                        .accessDeniedHandler(new CustomServerAccessDeniedHandler(objectMapper))
                )
                .authorizeExchange(exchanges -> exchanges
                        // Preflight OPTIONS requests
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        
                        // Public auth endpoints
                        .pathMatchers("/api/auth/register", "/api/auth/login", "/api/auth/refresh").permitAll()
                        
                        // Existing public AI / search API endpoints to prevent breaking changes
                        .pathMatchers("/api/search", "/api/chat/**", "/api/transactions/**", "/api/analytics/**", "/api/embedding/**").permitAll()
                        
                        // Secured auth & verification endpoints
                        .pathMatchers("/api/auth/logout", "/api/auth/me", "/api/auth/profile", "/api/auth/change-password", "/api/orchestrate", "/api/orchestrate/stream", "/api/orchestrate/history").authenticated()
                        .pathMatchers("/api/verification/submit").authenticated()
                        .pathMatchers("/api/verification/*/approve", "/api/verification/*/reject").hasRole("ADMIN")
                        
                        // Fallback: authenticate anything else under /api/**
                        .pathMatchers("/api/**").authenticated()
                        .anyExchange().permitAll()
                )
                .addFilterAt(jwtWebFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("http://localhost:3001");
        config.addAllowedOrigin("http://127.0.0.1:3000");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
