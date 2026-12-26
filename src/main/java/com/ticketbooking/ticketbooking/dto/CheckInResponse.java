package com.ticketbooking.ticketbooking.dto;

import java.time.LocalDateTime;

public record CheckInResponse(String message, String attendeeName,
                              String eventName, LocalDateTime checkedInAt) {
}