package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.dto.EventRequest;
import com.ticketbooking.ticketbooking.entity.*;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.RegistrationRepository;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    public EventService(EventRepository eventRepository,
                        UserRepository userRepository,
                        RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<Event> getEvents() {
        return eventRepository.findByStatus(EventStatus.PUBLISHED);
    }

    public Event getPublishedEvent(Long id) {
        return eventRepository.findById(id)
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));
    }

    public List<Event> searchEvents(String q,
                                    EventCategory category,
                                    String location,
                                    LocalDate from,
                                    LocalDate to,
                                    String sort) {

        Specification<Event> spec = (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();

            conditions.add(cb.equal(
                    root.get("status"), EventStatus.PUBLISHED));

            if (q != null && !q.isBlank()) {
                String term = q.trim().toLowerCase();
                var name = cb.lower(root.<String>get("name"));
                // Match the start of a word only, so "art" does not find "Startup"
                Predicate match = cb.or(
                        cb.like(name, term + "%"),
                        cb.like(name, "% " + term + "%"));
                // Typing a category ("art", "arts", "tech") also shows that category
                for (EventCategory c : EventCategory.values()) {
                    String label = c.name().toLowerCase();
                    if (term.equals(label) || (term + "s").equals(label)) {
                        match = cb.or(match, cb.equal(root.get("category"), c));
                    }
                }
                conditions.add(match);
            }

            if (category != null) {
                conditions.add(cb.equal(
                        root.get("category"), category));
            }

            if (location != null && !location.isBlank()) {
                conditions.add(cb.like(
                        cb.lower(root.get("venue")),
                        "%" + location.trim().toLowerCase() + "%"
                ));
            }

            if (from != null) {
                conditions.add(cb.greaterThanOrEqualTo(
                        root.get("startTime"), from.atStartOfDay()));
            }

            if (to != null) {
                conditions.add(cb.lessThan(
                        root.get("startTime"),
                        to.plusDays(1).atStartOfDay()));
            }

            return cb.and(conditions.toArray(new Predicate[0]));
        };

        Sort order = "name".equalsIgnoreCase(sort)
                ? Sort.by("name").ascending()
                : Sort.by("startTime").ascending();

        return eventRepository.findAll(spec, order);
    }

    @Transactional
    public Event createEvent(EventRequest request, Long userId) {

        checkTimes(request, null);

        Event event = new Event();

        applyFields(event, request);

        event.setSeatingType(request.getSeatingType() != null
                ? request.getSeatingType()
                : SeatingType.GENERAL_ADMISSION);

        event.setStatus(EventStatus.DRAFT);
        event.setOrganiser(userRepository.getReferenceById(userId));

        return eventRepository.save(event);
    }

    @Transactional
    public Event updateEvent(Long id,
                             EventRequest request,
                             Long userId,
                             boolean isAdmin) {

        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        requireOwner(event, userId, isAdmin);

        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A cancelled event cannot be edited");
        }

        checkTimes(request, event);

        if (request.getCapacity() != null) {
            long registered = registrationRepository
                    .countByEvent_IdAndStatus(
                            id, RegistrationStatus.CONFIRMED);

            if (request.getCapacity() < registered) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Capacity cannot be lower than the "
                                + registered + " current registrations");
            }
        }

        // Seating type is deliberately not editable.
        applyFields(event, request);

        return eventRepository.save(event);
    }

    @Transactional
    public Event publishEvent(Long id,
                              Long userId,
                              boolean isAdmin) {

        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        requireOwner(event, userId, isAdmin);

        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A cancelled event cannot be published");
        }

        if (event.getStatus() == EventStatus.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event is already published");
        }

        if (event.getStartTime() == null ||
                !event.getStartTime().isAfter(LocalDateTime.now())) {
            throw badRequest(
                    "Event start time must be in the future");
        }

        if (event.getEndTime() == null ||
                !event.getEndTime().isAfter(event.getStartTime())) {
            throw badRequest(
                    "Event end time must be after start time");
        }

        if (event.getCapacity() != null && event.getCapacity() <= 0) {
            throw badRequest(
                    "Event capacity must be greater than zero");
        }

        event.setStatus(EventStatus.PUBLISHED);

        return eventRepository.save(event);
    }

    @Transactional
    public Event cancelEvent(Long id,
                             Long userId,
                             boolean isAdmin) {

        Event event = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        requireOwner(event, userId, isAdmin);

        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event is already cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);

        return eventRepository.save(event);
    }

    private void applyFields(Event event, EventRequest request) {

        event.setName(request.getName());
        event.setVenue(request.getVenue());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setRegistrationDeadline(
                request.getRegistrationDeadline());
        event.setCapacity(request.getCapacity());
    }

    private void checkTimes(EventRequest request, Event existing) {

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime start = request.getStartTime();
        LocalDateTime end = request.getEndTime();
        LocalDateTime deadline = request.getRegistrationDeadline();

        if (start == null || end == null) {
            throw badRequest("Event start and end times are required");
        }

        if (!end.isAfter(start)) {
            throw badRequest(
                    "The end time must be after the start time");
        }

        if (deadline != null && !deadline.isBefore(start)) {
            throw badRequest(
                    "The registration deadline must be before the event starts");
        }

        boolean startChanged = existing == null
                || !start.equals(existing.getStartTime());

        if (startChanged && !start.isAfter(now)) {
            throw badRequest(
                    "The start time must be in the future");
        }

        boolean deadlineChanged = existing == null
                || !Objects.equals(
                deadline, existing.getRegistrationDeadline());

        if (deadline != null
                && deadlineChanged
                && !deadline.isAfter(now)) {
            throw badRequest(
                    "The registration deadline must be in the future");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message);
    }

    private void requireOwner(Event event,
                              Long userId,
                              boolean isAdmin) {

        boolean isOwner = event.getOrganiser() != null
                && event.getOrganiser().getId().equals(userId);

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this event");
        }
    }
}