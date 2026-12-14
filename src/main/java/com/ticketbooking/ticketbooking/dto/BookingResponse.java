package com.ticketbooking.ticketbooking.dto;
import java.time.LocalDateTime;

public class BookingResponse {
    private Long bookingId;
    private String eventName;
    private String seatNumber;
    private LocalDateTime bookingTime;

    public BookingResponse(
            Long bookingId,
            String eventName,
            String seatNumber,
            LocalDateTime bookingTime
    ) {
        this.bookingId = bookingId;
        this.eventName = eventName;
        this.seatNumber = seatNumber;
        this.bookingTime = bookingTime;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public LocalDateTime getBookingTime() {
        return bookingTime;
    }
}