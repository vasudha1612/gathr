package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.dto.*;
import com.ticketbooking.ticketbooking.entity.User;
import com.ticketbooking.ticketbooking.entity.UserRole;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        User user = users.findByEmail(request.getEmail().trim().toLowerCase())
                .filter(u -> passwords.matches(request.getPassword(), u.getPassword()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return tokenFor(user);
    }

    // Attendees can upgrade themselves. Admins are never created this way.
    @Transactional
    public TokenResponse becomeOrganiser(Long userId) {
        User user = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() == UserRole.ATTENDEE) {
            user.setRole(UserRole.ORGANISER);
            users.save(user);
        }
        return tokenFor(user);   // a fresh token, because the role is stored inside the token
    }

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