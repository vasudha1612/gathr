package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;

    public SeatService(SeatRepository seatRepository,
                       EventRepository eventRepository) {
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
    }

    public Seat createSeat(Long eventId, Seat seat) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        seat.setEvent(event);

        return seatRepository.save(seat);
    }

    public List<Seat> getSeatsForEvent(Long eventId) {
        return seatRepository.findByEventId(eventId);
    }
}