
package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.ApplicationStatus;
import java.time.LocalDateTime;

public record OrganiserApplicationResponse(
        Long id,
        Long userId,
        String applicantName,
        String applicantEmail,
        String reason,
        ApplicationStatus status,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt
) {
}
