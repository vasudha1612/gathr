package com.ticketbooking.ticketbooking.service;
import com.ticketbooking.ticketbooking.entity.Booking;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.repository.BookingRepository;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.SeatRepository;
import  org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class BookingService{
    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public BookingService( BookingRepository bookingRepository, EventRepository eventRepository, SeatRepository seatRepository){
        this.bookingRepository=bookingRepository;
        this.eventRepository=eventRepository;
        this.seatRepository=seatRepository;
    }
    @Transactional
    public Booking bookSeat(Long eventId, Long seatId){
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (seat.isBooked()) {
            throw new RuntimeException("Seat is already booked");
        }

        seat.setBooked(true);

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setSeat(seat);
        booking.setBookingTime(LocalDateTime.now());

        seatRepository.save(seat);

        return bookingRepository.save(booking);
    }
}