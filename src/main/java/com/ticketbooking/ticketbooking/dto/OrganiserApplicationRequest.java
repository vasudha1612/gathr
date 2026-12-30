
package com.ticketbooking.ticketbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganiserApplicationRequest(

        @NotBlank(message = "Please explain why you want organiser access")
        @Size(max = 1000, message = "Your explanation must be at most 1000 characters")
        String reason

) {
}
