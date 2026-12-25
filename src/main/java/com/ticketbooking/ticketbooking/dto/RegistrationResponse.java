package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.RegistrationStatus;
import java.time.LocalDateTime;

public record RegistrationResponse(
        Long id,
        Long eventId,
        String eventName,
        RegistrationStatus status,
        LocalDateTime createdAt) {
}