package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.entity.SeatingType;
import com.ticketbooking.ticketbooking.exception.ResourceNotFoundException;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;

    public SeatService(SeatRepository seatRepository, EventRepository eventRepository) {
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public Seat createSeat(Long eventId, String seatNumber, Long userId, boolean isAdmin) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        boolean isOwner = event.getOrganiser() != null && event.getOrganiser().getId().equals(userId);
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this event");
        }
        if (event.getSeatingType() != SeatingType.ASSIGNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Seats can only be added to events with assigned seating");
        }

        String number = seatNumber.trim();
        if (seatRepository.existsByEventIdAndSeatNumber(eventId, number)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "That seat number already exists for this event");
        }

        // The client only supplies the seat number: id and booked are always set by the server
        Seat seat = new Seat();
        seat.setEvent(event);
        seat.setSeatNumber(number);
        return seatRepository.save(seat);
    }

    public List<Seat> getSeatsForEvent(Long eventId) {
        return seatRepository.findByEventId(eventId);
    }
}
