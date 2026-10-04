package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.entity.Booking;
import com.ticketbooking.ticketbooking.service.BookingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/events")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/{eventId}/seats/{seatId}/book")
    public Booking bookSeat(
            @PathVariable Long eventId,
            @PathVariable Long seatId) {

        return bookingService.bookSeat(eventId, seatId);
    }
}