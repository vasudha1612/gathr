package com.ticketbooking.ticketbooking.service;
import com.ticketbooking.ticketbooking.repository.UserRepository;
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

    private final UserRepository userRepository;

    public BookingService(UserRepository userRepository,  BookingRepository bookingRepository, EventRepository eventRepository, SeatRepository seatRepository){
        this.userRepository=userRepository;
        this.bookingRepository=bookingRepository;
        this.eventRepository=eventRepository;
        this.seatRepository=seatRepository;
    }
    @Transactional
    public BookingResponse bookSeat(Long eventId, Long seatId, Long userId){
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        if (event.getStatus() == com.ticketbooking.ticketbooking.entity.EventStatus.CANCELLED
                || (event.getStartTime() != null && !event.getStartTime().isAfter(LocalDateTime.now()))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "Booking is closed for this event");
        }

        Seat seat = seatRepository.findByIdWithLock(seatId)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        if(!seat.getEvent().getId().equals(eventId)){
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Seat does not belong to this event");
        }

        if (seat.isBooked()) {
            throw new SeatAlreadyBookedException("Seat is already booked");
        }

        seat.setBooked(true);

        Booking booking = new Booking();
        booking.setUser(userRepository.getReferenceById(userId));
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
    public void cancelBooking(Long bookingId, Long userId){

        Booking booking = bookingRepository.findByIdWithLock(bookingId).orElseThrow(()->new ResourceNotFoundException("Booking Not Found"));
        // 404 rather than 403, so other people's booking IDs are not revealed
        if (booking.getUser() == null || !booking.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Booking Not Found");
        }
        Long seatId = booking.getSeat().getId();
        Seat seat = seatRepository.findByIdWithLock(seatId).orElseThrow(()-> new ResourceNotFoundException("seat not found"));

        seat.setBooked(false);
        bookingRepository.delete(booking);
    }

    @Transactional(readOnly = true)
    public java.util.List<BookingResponse> getBookings(Long userId) {
        return bookingRepository.findByUser_IdOrderByBookingTimeDesc(userId).stream()
                .map(b -> new BookingResponse(b.getId(), b.getEvent().getName(),
                        b.getSeat().getSeatNumber(), b.getBookingTime()))
                .toList();
    }
}
