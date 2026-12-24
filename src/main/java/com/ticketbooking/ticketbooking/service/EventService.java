package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.ticketbooking.ticketbooking.dto.EventRequest;
import com.ticketbooking.ticketbooking.entity.EventStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getEvents() {
        return eventRepository.findByStatus(EventStatus.PUBLISHED);
    }


    public Event publishEvent(Long id){
        Event event = findEvent(id);
        if(event.getStatus() == EventStatus.CANCELLED){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"A cancelled event cannot be published");
        }
        event.setStatus(EventStatus.PUBLISHED);
        return eventRepository.save(event);
    }
    public Event cancelEvent(Long id){
        Event event = findEvent(id);
        event.setStatus(EventStatus.CANCELLED);
        return eventRepository.save(event);
    }

    private Event findEvent(Long id){
        return eventRepository.findById(id).orElseThrow(() ->new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found "));
    }
    public Event createEvent(EventRequest request) {
        Event event = new Event();
        event.setName(request.getName());
        event.setVenue(request.getVenue());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setRegistrationDeadline(request.getRegistrationDeadline());
        event.setCapacity(request.getCapacity());
        event.setStatus(EventStatus.DRAFT);   // always starts as a draft
        return eventRepository.save(event);
    }
}