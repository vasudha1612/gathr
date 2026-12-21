
package com.ticketbooking.ticketbooking;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.Seat;
import com.ticketbooking.ticketbooking.repository.BookingRepository;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.SeatRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingConcurrencyApiTest {

    @Autowired
    private UserRepository userRepository;

    private Long userId;

    @org.junit.jupiter.api.BeforeEach
    void createUser() {
        userId = TestUsers.create(userRepository);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void bookingUnavailableSeatReturnsConflict() throws Exception {

        // Create a test event
        Event event = eventRepository.save(
                new Event("API Test Event", "Test Venue")
        );

        // Create an available seat for that event
        Seat seat = seatRepository.saveAndFlush(
                new Seat("API-TEST-1", false, event)
        );

        // Prepare the JSON request
        String requestJson = "{\"eventId\":" + event.getId()
                + ",\"seatId\":" + seat.getId() + "}";

        // First booking should succeed
        mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk());

        // Second booking for the same seat should fail
        mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isConflict());

        // Verify that only one booking exists for this seat
        assertEquals(
                1L,
                bookingRepository.countBySeat_Id(seat.getId())
        );
    }
    @Test
    void simultaneousApiBookingAllowsOnlyOneRequest() throws Exception {

        // Create an event
        Event event = eventRepository.save(
                new Event("Concurrent API Event", "Test Venue")
        );

        // Create one available seat
        Seat seat = seatRepository.saveAndFlush(
                new Seat("RACE-1", false, event)
        );

        // Prepare the booking request
        String requestJson = "{\"eventId\":" + event.getId()
                + ",\"seatId\":" + seat.getId() + "}";

        // Create two threads
        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            // Each thread sends the same HTTP request
            Future<Integer> firstRequest = executor.submit(() -> {
                ready.countDown();
                start.await();

                return mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString())))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson))
                        .andReturn()
                        .getResponse()
                        .getStatus();
            });

            Future<Integer> secondRequest = executor.submit(() -> {
                ready.countDown();
                start.await();

                return mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString())))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson))
                        .andReturn()
                        .getResponse()
                        .getStatus();
            });

            // Wait until both threads are ready
            ready.await();

            // Release both threads together
            start.countDown();

            int status1 = firstRequest.get();
            int status2 = secondRequest.get();

            System.out.println("First request status: " + status1);
            System.out.println("Second request status: " + status2);

            // Exactly one request should succeed
            assertTrue(
                    (status1 == 200 && status2 == 409)
                            || (status1 == 409 && status2 == 200)
            );

            // Only one booking should exist
            assertEquals(
                    1L,
                    bookingRepository.countBySeat_Id(seat.getId())
            );

        } finally {
            executor.shutdownNow();
        }
    }
}
