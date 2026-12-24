package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.service.EventService;
import org.springframework.web.bind.annotation.*;
import com.ticketbooking.ticketbooking.dto.EventRequest;
import jakarta.validation.Valid;
import java.util.List;

@RestController
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/events")
    public List<Event> getEvents() {
        return eventService.getEvents();
    }

    @PostMapping("/events")
    public Event createEvent(@Valid @RequestBody EventRequest request) {
        return eventService.createEvent(request);
    }

    @PatchMapping("/events/{id}/publish")
    public Event publishEvent(@PathVariable Long id){
        return eventService.publishEvent(id);
    }
    @PatchMapping("/events/{id}/cancel")
    public Event cancelEvent(@PathVariable Long id){
        return eventService.cancelEvent(id);
    }
}