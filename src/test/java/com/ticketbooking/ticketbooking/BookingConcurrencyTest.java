
package com.ticketbooking.ticketbooking;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.dto.BookingResponse;
import com.ticketbooking.ticketbooking.entity.Booking;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.repository.BookingRepository;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.SeatRepository;
import com.ticketbooking.ticketbooking.service.BookingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookingConcurrencyTest {

    @Autowired
    private UserRepository userRepository;

    private Long userId;

    @org.junit.jupiter.api.BeforeEach
    void createUser() {
        userId = TestUsers.create(userRepository);
    }

    @Autowired
    private BookingService bookingService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void shouldAllowOnlyOneBooking() throws Exception {

        // Create fresh test data
        Event event = eventRepository.save(
                new Event("Concurrency Test Event", "Test Venue")
        );

        Seat seat = new Seat("TEST-SEAT", false, event);
        seat = seatRepository.saveAndFlush(seat);

        Long eventId = event.getId();
        Long seatId = seat.getId();

        int numberOfUsers = 10;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfUsers);

        CountDownLatch readySignal =
                new CountDownLatch(numberOfUsers);

        CountDownLatch startSignal =
                new CountDownLatch(1);

        List<Future<BookingResponse>> results = new ArrayList<>();

        try {
            Callable<BookingResponse> bookingTask = () -> {
                readySignal.countDown();
                startSignal.await();

                return bookingService.bookSeat(eventId, seatId, userId);
            };

            for (int i = 0; i < numberOfUsers; i++) {
                results.add(executor.submit(bookingTask));
            }

            // Wait until all workers are ready
            assertTrue(
                    readySignal.await(10, TimeUnit.SECONDS),
                    "Workers did not become ready in time"
            );

            // Release all workers
            startSignal.countDown();

            int successfulBookings = 0;

            for (Future<BookingResponse> result : results) {
                try {
                    result.get(30, TimeUnit.SECONDS);
                    successfulBookings++;
                } catch (ExecutionException e) {
                    System.out.println(
                            "Booking failed: "
                                    + e.getCause().getClass().getSimpleName()
                    );
                }
            }

            long savedBookings =
                    bookingRepository.countBySeat_Id(seatId);

            System.out.println(
                    "Successful bookings: " + successfulBookings
            );
            System.out.println(
                    "Booking records for test seat: " + savedBookings
            );

            assertEquals(1, successfulBookings);
            assertEquals(1L, savedBookings);

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldHandleSimultaneousCancellationAndBooking() throws Exception{

        Event event = eventRepository.save(
                new Event("cancellation race event","test venue")
        );

        Seat seat = seatRepository.saveAndFlush(
                new Seat("RACE-SEAT", false, event)
        );
        Long eventId=event.getId();
        Long seatId = seat.getId();

        BookingResponse initialBooking = bookingService.bookSeat(eventId, seatId, userId);

        Long bookingId= initialBooking.getBookingId();

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch readySignal = new CountDownLatch(2);
        CountDownLatch startSignal = new CountDownLatch(1);

        try{
            Callable<Void> cancellationTask =() ->{
            readySignal.countDown();
            startSignal.await();
            bookingService.cancelBooking(bookingId, userId);
            return null;
            };

            Callable<BookingResponse> bookingTask =() ->{
                readySignal.countDown();
                startSignal.await();
                return bookingService.bookSeat(eventId, seatId, userId);
            };
            Future<Void> cancellationResult = executor.submit(cancellationTask);
            Future<BookingResponse> bookingResult = executor.submit(bookingTask);

            assertTrue(
                    readySignal.await(10,TimeUnit.SECONDS),
                    "workers did not become ready"
            );

            startSignal.countDown();

            try{
                cancellationResult.get(30, TimeUnit.SECONDS);

            }
            catch (ExecutionException e){
                System.out.println("Cancellation failed:" + e.getCause());

            }
            try{
                bookingResult.get(30,TimeUnit.SECONDS);
            }
            catch (ExecutionException e){
                System.out.println(
                        "Rebooking failed:" + e.getCause()
                );
            }

            long bookingCount = bookingRepository.countBySeat_Id(seatId);

            Seat finalSeat = seatRepository.findById( seatId).orElseThrow();

            System.out.println("Final booked status" + finalSeat.isBooked());
            System.out.println("Final booking count:" + bookingCount);

            assertTrue(bookingCount <= 1);

            assertEquals(
                    bookingCount==1,
                    finalSeat.isBooked(),
                    "seat status must match booking existence"

            );

        }
        finally {
            executor.shutdownNow();
        }

    }

}
