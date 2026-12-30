
package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.dto.ApplicationReviewRequest;
import com.ticketbooking.ticketbooking.dto.OrganiserApplicationRequest;
import com.ticketbooking.ticketbooking.dto.OrganiserApplicationResponse;
import com.ticketbooking.ticketbooking.service.OrganiserApplicationService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organiser-applications")
public class OrganiserApplicationController {

    private final OrganiserApplicationService applicationService;

    public OrganiserApplicationController(
            OrganiserApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Attendee submits an application
    @PostMapping
    public OrganiserApplicationResponse apply(
            Authentication authentication,
            @Valid @RequestBody OrganiserApplicationRequest request) {

        Long userId = Long.valueOf(authentication.getName());

        return applicationService.apply(userId, request.reason());
    }

    // Admin views pending applications
    @GetMapping("/pending")
    public List<OrganiserApplicationResponse> getPendingApplications() {

        return applicationService.getPendingApplications();
    }

    // Admin approves or rejects an application
    @PatchMapping("/{id}/review")
    public OrganiserApplicationResponse review(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationReviewRequest request,
            Authentication authentication) {

        return applicationService.review(id, request.decision(),
                Long.valueOf(authentication.getName()));
    }
}
