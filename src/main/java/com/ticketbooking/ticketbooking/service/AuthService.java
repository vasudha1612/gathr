package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.dto.*;
import com.ticketbooking.ticketbooking.entity.User;
import com.ticketbooking.ticketbooking.entity.UserRole;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.repository.UserCredentialView;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    public TokenResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        User user = users.findByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));

        UserCredentialView credentials = users.findCredentialByEmail(email)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));

        if (!passwords.matches(request.getPassword(), credentials.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        return tokenFor(user);
    }

    // Attendees can upgrade themselves. Admins are never created this way.


    private TokenResponse tokenFor(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(2)))
                .build();
        String token = jwt.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        return new TokenResponse(token, new LoginResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }
}