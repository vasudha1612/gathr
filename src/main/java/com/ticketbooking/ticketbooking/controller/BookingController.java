package com.ticketbooking.ticketbooking.controller;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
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
   public BookingResponse bookSeat(@Valid @RequestBody BookingRequest request,
                                   @AuthenticationPrincipal Jwt jwt) {
        return bookingService.bookSeat(
                request.getEventId(),
                request.getSeatId(),
                userId(jwt)
        );
   }
   @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal Jwt jwt){
        bookingService.cancelBooking(bookingId, userId(jwt));
        return ResponseEntity.noContent().build();
   }


    @GetMapping("/me")
    public java.util.List<BookingResponse> myBookings(@AuthenticationPrincipal Jwt jwt) {
        return bookingService.getBookings(userId(jwt));
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
