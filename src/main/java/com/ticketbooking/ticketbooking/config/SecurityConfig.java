package com.ticketbooking.ticketbooking.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            @org.springframework.beans.factory.annotation.Qualifier("handlerExceptionResolver")
            org.springframework.web.servlet.HandlerExceptionResolver resolver) throws Exception {
        // 401 and 403 go through GlobalExceptionHandler so they carry a readable message
        org.springframework.security.web.AuthenticationEntryPoint unauthorized =
                (req, res, ex) -> resolver.resolveException(req, res, null, ex);
        org.springframework.security.web.access.AccessDeniedHandler forbidden =
                (req, res, ex) -> resolver.resolveException(req, res, null, ex);

        http
                // Safe to disable: the token travels in a header, not a cookie
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public
                        .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/events/ai-search").authenticated()   // must come before /events/*
                        .requestMatchers(HttpMethod.GET, "/hello", "/events", "/events/*", "/events/*/seats").permitAll()
                        .requestMatchers("/error").permitAll()

                        // Organisers and admins only
                        .requestMatchers(HttpMethod.POST, "/events", "/events/*/seats").hasAnyRole("ORGANISER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/events/*").hasAnyRole("ORGANISER", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/events/*/publish", "/events/*/cancel").hasAnyRole("ORGANISER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/tickets/check-in").hasAnyRole("ORGANISER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/events/*/attendees", "/events/*/stats", "/organiser/**").hasAnyRole("ORGANISER", "ADMIN")

                        // Organiser application workflow
                        .requestMatchers(HttpMethod.POST, "/organiser-applications")
                        .hasRole("ATTENDEE")

                        .requestMatchers(HttpMethod.GET, "/organiser-applications/pending")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/organiser-applications/*/review")
                        .hasRole("ADMIN")

                        // Everything else needs a login (register for events, tickets, bookings, profile...)
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden))
                .oauth2ResourceServer(o -> o
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden)
                        .jwt(j -> j.jwtAuthenticationConverter(roleConverter())));
        return http.build();
    }

    private JwtAuthenticationConverter roleConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("role");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        return converter;
    }

    @Bean
    SecretKey jwtKey(@Value("${app.jwt.secret}") String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key) {
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }
}