package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.dto.RegistrationResponse;
import com.ticketbooking.ticketbooking.entity.*;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.RegistrationRepository;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final TicketService ticketService;


    public RegistrationService(RegistrationRepository registrationRepository,
                               EventRepository eventRepository,
                               UserRepository userRepository,
                               TicketService ticketService)
    {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.ticketService = ticketService;
    }

    @Transactional   // keeps the event lock until this method finishes
    public RegistrationResponse register(Long eventId, Long userId) {
        // Lock the event row: other registrations for this event wait here
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is not open for registration");
        }
        if (event.getSeatingType() == SeatingType.ASSIGNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This event uses seat booking");
        }
        // Registration closes at the deadline, or when the event starts if there is no deadline
        LocalDateTime closesAt = event.getRegistrationDeadline() != null
                ? event.getRegistrationDeadline() : event.getStartTime();

        if (closesAt != null && !LocalDateTime.now().isBefore(closesAt)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration has closed"
            );
        }

        Registration registration = registrationRepository
                .findByUser_IdAndEvent_Id(userId, eventId)
                .orElse(null);

        if (registration != null && registration.getStatus() == RegistrationStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already registered");
        }

        // capacity == null means unlimited
        if (event.getCapacity() != null) {
            long taken = registrationRepository
                    .countByEvent_IdAndStatus(eventId, RegistrationStatus.CONFIRMED);
            if (taken >= event.getCapacity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Event is full");
            }
        }

        if (registration == null) {
            registration = new Registration();
            registration.setUser(userRepository.getReferenceById(userId));
            registration.setEvent(event);
        }
        registration.setStatus(RegistrationStatus.CONFIRMED);
        registration.setCreatedAt(LocalDateTime.now());

        Registration saved = registrationRepository.save(registration);
        ticketService.issueFor(saved);
        return toResponse(saved);
    }

    @Transactional
    public RegistrationResponse cancel(Long registrationId, Long userId) {
        Registration registration = registrationRepository.findById(registrationId)
                .filter(r -> r.getUser().getId().equals(userId))   // only your own
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registration not found"));
        ticketService.cancelFor(registration);
        registration.setStatus(RegistrationStatus.CANCELLED);
        return toResponse(registrationRepository.save(registration));
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> myRegistrations(Long userId) {
        return registrationRepository.findByUser_IdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    private RegistrationResponse toResponse(Registration r) {
        return new RegistrationResponse(r.getId(), r.getEvent().getId(),
                r.getEvent().getName(), r.getStatus(), r.getCreatedAt());
    }


}