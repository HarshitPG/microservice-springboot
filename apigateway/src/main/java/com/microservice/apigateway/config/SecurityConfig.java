package com.microservice.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {
    private final String[] freeResourceUrls = {
            "/swagger-ui.html","swagger-ui/**","/v3/api-docs/**","swagger-resources/**","/api-docs/**", "/aggregate/**","/actuator/prometheus"
    };
    
    @Bean
    public JwtDecoder jwtDecoder() {
        // Use the internal Keycloak service for JWT validation
        String jwkSetUri = "http://keycloak:8080/realms/spring-microservices-security-realm/protocol/openid-connect/certs";
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        
        // Configure to accept tokens from both localhost:8181 and keycloak:8080
        jwtDecoder.setJwtValidator(jwt -> {
            String issuer = jwt.getIssuer().toString();
            if (issuer.equals("http://localhost:8181/realms/spring-microservices-security-realm") ||
                issuer.equals("http://keycloak:8080/realms/spring-microservices-security-realm")) {
                return JwtValidators.createDefault().validate(jwt);
            }
            throw new JwtValidationException("Invalid issuer: " + issuer, 
                java.util.Collections.emptyList());
        });
        
        return jwtDecoder;
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{
        return httpSecurity.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(freeResourceUrls)
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.applyPermitDefaultValues();
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
