package com.ticketbooking.ticketbooking.service;
import com.ticketbooking.ticketbooking.entity.Booking;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.exception.ResourceNotFoundException;
import com.ticketbooking.ticketbooking.exception.SeatAlreadyBookedException;
import com.ticketbooking.ticketbooking.repository.BookingRepository;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.SeatRepository;
import  org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import com.ticketbooking.ticketbooking.dto.BookingResponse;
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
    public BookingResponse bookSeat(Long eventId, Long seatId){
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        Seat seat = seatRepository.findByIdWithLock(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        if(!seat.getEvent().getId().equals(eventId)){
            throw new IllegalArgumentException(" seat does not belong to the specified event");
        }

        if (seat.isBooked()) {
            throw new SeatAlreadyBookedException("Seat is already booked");
        }

        seat.setBooked(true);

        Booking booking = new Booking();
        booking.setEvent(event);
        booking.setSeat(seat);
        booking.setBookingTime(LocalDateTime.now());

        seatRepository.save(seat);
        Booking savedBooking=bookingRepository.save(booking);
        return new BookingResponse(
                savedBooking.getId(),savedBooking.getEvent().getName(),savedBooking.getSeat().getSeatNumber(),savedBooking.getBookingTime()
        );
    }
    @Transactional
    public void cancelBooking(Long bookingId){

        Booking booking = bookingRepository.findByIdWithLock(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking Not Found"));
        Long seatId = booking.getSeat().getId();
        Seat seat = seatRepository.findByIdWithLock(seatId).orElseThrow(()-> new ResourceNotFoundException("seat not found"));

        seat.setBooked(false);
        bookingRepository.delete(booking);
    }
}