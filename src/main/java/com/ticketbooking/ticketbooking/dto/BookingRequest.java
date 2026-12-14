
package com.ticketbooking.ticketbooking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BookingRequest {

    @NotNull(message = "Event ID is required")
    @Positive(message = "Event ID must be greater than zero")
    private Long eventId;

    @NotNull(message = "Seat ID is required")
    @Positive(message = "Seat ID must be greater than zero")
    private Long seatId;

    public BookingRequest() {
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }
}
