package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.service.SeatService;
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
    public Seat createSeat(
            @PathVariable Long eventId,
            @RequestBody Seat seat) {

        return seatService.createSeat(eventId, seat);
    }

    @GetMapping("/{eventId}/seats")
    public List<Seat> getSeatsForEvent(
            @PathVariable Long eventId) {

        return seatService.getSeatsForEvent(eventId);
    }
}