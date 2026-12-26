package com.ticketbooking.ticketbooking;

import com.ticketbooking.ticketbooking.dto.CheckInResponse;
import com.ticketbooking.ticketbooking.dto.RegistrationResponse;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.EventStatus;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.TicketRepository;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.service.RegistrationService;
import com.ticketbooking.ticketbooking.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CheckInTest {

    @Autowired private TicketService ticketService;
    @Autowired private RegistrationService registrationService;
    @Autowired private EventRepository eventRepository;
    @Autowired private TicketRepository ticketRepository;
    @Autowired private UserRepository userRepository;

    // Creates a published event owned by the given organiser
    private Long createEvent(Long organiserId) {
        Event event = new Event("Check-in Test Event", "Test Venue");
        event.setStatus(EventStatus.PUBLISHED);
        event.setCapacity(50);
        event.setOrganiser(userRepository.getReferenceById(organiserId));
        return eventRepository.save(event).getId();
    }

    // Registers a new attendee and returns their ticket code
    private String newTicketCode(Long eventId) {
        Long attendee = TestUsers.create(userRepository);
        RegistrationResponse reg = registrationService.register(eventId, attendee);
        return ticketRepository.findByRegistration_Id(reg.id()).orElseThrow().getCode();
    }

    private int statusOf(Runnable action) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, action::run);
        return e.getStatusCode().value();
    }

    @Test
    void checkInRules() {
        Long owner = TestUsers.create(userRepository);
        Long otherOrganiser = TestUsers.create(userRepository);
        Long eventId = createEvent(owner);
        String code = newTicketCode(eventId);

        // A different organiser cannot check this ticket in
        assertEquals(403, statusOf(() -> ticketService.checkIn(code, otherOrganiser, false)));

        // An unknown code is rejected
        assertEquals(404, statusOf(() -> ticketService.checkIn("not-a-real-code", owner, false)));

        // The event's organiser can check in
        CheckInResponse ok = ticketService.checkIn(code, owner, false);
        assertEquals("Checked in", ok.message());

        // A second scan is rejected
        assertEquals(409, statusOf(() -> ticketService.checkIn(code, owner, false)));

        // An admin may check in tickets for any event
        String code2 = newTicketCode(eventId);
        assertEquals("Checked in", ticketService.checkIn(code2, otherOrganiser, true).message());
    }

    @Test
    void cancelledAndCheckedInTicketsCannotBeUsedOrCancelled() {
        Long owner = TestUsers.create(userRepository);
        Long eventId = createEvent(owner);

        // Cancelled ticket cannot be checked in
        Long attendee = TestUsers.create(userRepository);
        RegistrationResponse reg = registrationService.register(eventId, attendee);
        String code = ticketRepository.findByRegistration_Id(reg.id()).orElseThrow().getCode();
        registrationService.cancel(reg.id(), attendee);
        assertEquals(409, statusOf(() -> ticketService.checkIn(code, owner, false)));

        // A checked-in ticket cannot be cancelled afterwards
        Long attendee2 = TestUsers.create(userRepository);
        RegistrationResponse reg2 = registrationService.register(eventId, attendee2);
        String code2 = ticketRepository.findByRegistration_Id(reg2.id()).orElseThrow().getCode();
        ticketService.checkIn(code2, owner, false);
        assertEquals(409, statusOf(() -> registrationService.cancel(reg2.id(), attendee2)));
    }

    @Test
    void simultaneousScansOfOneTicketAllowOnlyOne() throws Exception {
        Long owner = TestUsers.create(userRepository);
        Long eventId = createEvent(owner);
        String code = newTicketCode(eventId);

        int scanners = 10;
        ExecutorService executor = Executors.newFixedThreadPool(scanners);
        CountDownLatch ready = new CountDownLatch(scanners);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (int i = 0; i < scanners; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();            // all scanners wait here, then go at once
                    try {
                        ticketService.checkIn(code, owner, false);
                        return true;
                    } catch (ResponseStatusException e) {
                        return false;
                    }
                }));
            }
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();

            int successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get(30, TimeUnit.SECONDS)) {
                    successes++;
                }
            }
            assertEquals(1, successes);
        } finally {
            executor.shutdownNow();
        }
    }
}