
package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.entity.*;
import com.ticketbooking.ticketbooking.dto.OrganiserApplicationResponse;
import com.ticketbooking.ticketbooking.repository.OrganiserApplicationRepository;
import com.ticketbooking.ticketbooking.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganiserApplicationService {

    private final OrganiserApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public OrganiserApplicationService(
            OrganiserApplicationRepository applicationRepository,
            UserRepository userRepository) {

        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrganiserApplicationResponse apply(Long userId, String reason) {

        User user = userRepository.findByIdWithLock(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != UserRole.ATTENDEE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only attendees can apply for organiser access");
        }

        if (reason == null || reason.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application reason cannot be empty");
        }

        if (applicationRepository.existsByUser_IdAndStatus(
                userId, ApplicationStatus.PENDING)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a pending application");
        }

        OrganiserApplication application = new OrganiserApplication();

        application.setUser(user);
        application.setReason(reason.trim());
        application.setStatus(ApplicationStatus.PENDING);
        application.setSubmittedAt(LocalDateTime.now());

        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<OrganiserApplicationResponse> getPendingApplications() {

        return applicationRepository
                .findByStatusOrderBySubmittedAtAsc(ApplicationStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrganiserApplicationResponse review(
            Long applicationId,
            ApplicationStatus decision,
            Long adminId) {

        if (decision == null || decision == ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Decision must be APPROVED or REJECTED");
        }

        OrganiserApplication application = applicationRepository.findByIdWithLock(applicationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Application not found"));

        if (application.getUser().getId().equals(adminId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot review your own application"
            );
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This application has already been reviewed");
        }

        application.setStatus(decision);
        application.setReviewedAt(LocalDateTime.now());

        if (decision == ApplicationStatus.APPROVED) {
            User user = application.getUser();
            user.setRole(UserRole.ORGANISER);
            userRepository.save(user);
        }

        return toResponse(applicationRepository.save(application));
    }

    private OrganiserApplicationResponse toResponse(
            OrganiserApplication application) {

        User user = application.getUser();

        return new OrganiserApplicationResponse(
                application.getId(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                application.getReason(),
                application.getStatus(),
                application.getSubmittedAt(),
                application.getReviewedAt()
        );
    }
}
