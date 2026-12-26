package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.dto.TicketResponse;
import com.ticketbooking.ticketbooking.service.TicketService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.ticketbooking.ticketbooking.dto.CheckInRequest;
import com.ticketbooking.ticketbooking.dto.CheckInResponse;
import jakarta.validation.Valid;

import java.util.List;

@RestController
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/tickets/me")
    public List<TicketResponse> myTickets(@AuthenticationPrincipal Jwt jwt) {
        return ticketService.myTickets(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/tickets/{id}/qr")
    public ResponseEntity<byte[]> qr(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        byte[] png = ticketService.qrPng(id, Long.valueOf(jwt.getSubject()));
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }
    @PostMapping("/tickets/check-in")
    public CheckInResponse checkIn(@Valid @RequestBody CheckInRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        boolean isAdmin = "ADMIN".equals(jwt.getClaimAsString("role"));
        return ticketService.checkIn(request.code(), Long.valueOf(jwt.getSubject()), isAdmin);
    }
}