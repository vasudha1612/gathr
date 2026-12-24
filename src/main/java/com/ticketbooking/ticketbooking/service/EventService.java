package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.SeatingType;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.ticketbooking.ticketbooking.dto.EventRequest;
import com.ticketbooking.ticketbooking.entity.EventStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public EventService(EventRepository eventRepository, UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    public List<Event> getEvents() {
        return eventRepository.findByStatus(EventStatus.PUBLISHED);
    }

    public Event createEvent(EventRequest request, Long userId) {
        Event event = new Event();
        event.setName(request.getName());
        event.setVenue(request.getVenue());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setRegistrationDeadline(request.getRegistrationDeadline());
        event.setCapacity(request.getCapacity());
        event.setStatus(EventStatus.DRAFT);
        event.setOrganiser(userRepository.getReferenceById(userId));
        event.setSeatingType(request.getSeatingType()!=null? request.getSeatingType(): SeatingType.GENERAL_ADMISSION);
        return eventRepository.save(event);
    }

    public Event publishEvent(Long id, Long userId, boolean isAdmin) {
        Event event = findOwnedEvent(id, userId, isAdmin);
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A cancelled event cannot be published");
        }
        event.setStatus(EventStatus.PUBLISHED);
        return eventRepository.save(event);
    }

    public Event cancelEvent(Long id, Long userId, boolean isAdmin) {
        Event event = findOwnedEvent(id, userId, isAdmin);
        event.setStatus(EventStatus.CANCELLED);
        return eventRepository.save(event);
    }

    // Finds the event, then checks the caller is its organiser (or an admin)
    private Event findOwnedEvent(Long id, Long userId, boolean isAdmin) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found"));
        boolean isOwner = event.getOrganiser() != null
                && event.getOrganiser().getId().equals(userId);
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this event");
        }
        return event;
    }
}
