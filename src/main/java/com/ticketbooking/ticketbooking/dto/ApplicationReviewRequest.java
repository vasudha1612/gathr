
package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationReviewRequest(

        @NotNull(message = "Please choose APPROVED or REJECTED")
        ApplicationStatus decision

) {
}
