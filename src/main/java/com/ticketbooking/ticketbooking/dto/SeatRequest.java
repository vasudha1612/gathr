package com.ticketbooking.ticketbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SeatRequest(
        @NotBlank(message = "Seat number is required")
        @Size(max = 50, message = "Seat number must be at most 50 characters") String seatNumber) {
}
