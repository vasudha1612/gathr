package com.ticketbooking.ticketbooking.controller;
import com.ticketbooking.ticketbooking.dto.BookingRequest;
import com.ticketbooking.ticketbooking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.ticketbooking.ticketbooking.dto.BookingResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/bookings")
public class BookingController{
    private final BookingService bookingService;
    public BookingController( BookingService bookingService){
        this.bookingService=bookingService;

    }
   @PostMapping
   public BookingResponse bookSeat(@Valid@RequestBody BookingRequest request) {
        return bookingService.bookSeat(
                request.getEventId(),
                request.getSeatId()
        );
   }
   @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId){
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.noContent().build();
   }

}
