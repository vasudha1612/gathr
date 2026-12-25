package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.dto.RegistrationResponse;
import com.ticketbooking.ticketbooking.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/events/{eventId}/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(@PathVariable Long eventId,
                                         @AuthenticationPrincipal Jwt jwt) {
        return registrationService.register(eventId, Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/registrations/{id}")
    public RegistrationResponse cancel(@PathVariable Long id,
                                       @AuthenticationPrincipal Jwt jwt) {
        return registrationService.cancel(id, Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/registrations/me")
    public List<RegistrationResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return registrationService.myRegistrations(Long.valueOf(jwt.getSubject()));
    }
}