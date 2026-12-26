package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.TicketStatus;
import java.time.LocalDateTime;

public record TicketResponse (
    Long id,
    String code,
    Long eventId,
    String eventName,
    TicketStatus status,
    LocalDateTime issuedAt,
    LocalDateTime checkedInAt)
{

}
