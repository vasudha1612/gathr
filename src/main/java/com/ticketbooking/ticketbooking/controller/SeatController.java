package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.dto.SeatRequest;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.service.SeatService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping("/{eventId}/seats")
    public Seat createSeat(@PathVariable Long eventId,
                           @Valid @RequestBody SeatRequest request,
                           @AuthenticationPrincipal Jwt jwt) {
        boolean isAdmin = "ADMIN".equals(jwt.getClaimAsString("role"));
        return seatService.createSeat(eventId, request.seatNumber(), Long.valueOf(jwt.getSubject()), isAdmin);
    }

    @GetMapping("/{eventId}/seats")
    public List<Seat> getSeatsForEvent(@PathVariable Long eventId) {
        return seatService.getSeatsForEvent(eventId);
    }
}
