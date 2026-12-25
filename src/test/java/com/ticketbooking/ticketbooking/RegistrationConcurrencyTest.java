package com.ticketbooking.ticketbooking;

import com.ticketbooking.ticketbooking.dto.RegistrationResponse;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.EventStatus;
import com.ticketbooking.ticketbooking.entity.RegistrationStatus;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import com.ticketbooking.ticketbooking.repository.RegistrationRepository;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RegistrationConcurrencyTest {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private UserRepository userRepository;

    // Creates a published general-admission event with the given capacity
    private Long createEvent(int capacity) {
        Event event = new Event("Registration Test Event", "Test Venue");
        event.setStatus(EventStatus.PUBLISHED);
        event.setCapacity(capacity);
        return eventRepository.save(event).getId();
    }

    // Runs all tasks at the same moment and returns how many succeeded
    private int runSimultaneously(List<Callable<RegistrationResponse>> tasks) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        CountDownLatch ready = new CountDownLatch(tasks.size());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try {
            for (Callable<RegistrationResponse> task : tasks) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();            // everyone waits here...
                    try {
                        task.call();
                        return true;          // registration worked
                    } catch (ResponseStatusException e) {
                        return false;         // rejected (full / duplicate)
                    }
                }));
            }
            assertTrue(ready.await(10, TimeUnit.SECONDS), "Workers were not ready in time");
            start.countDown();                // ...and they all go at once

            int successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get(30, TimeUnit.SECONDS)) {
                    successes++;
                }
            }
            return successes;
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void neverRegistersMoreThanCapacity() throws Exception {
        Long eventId = createEvent(3);

        List<Callable<RegistrationResponse>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Long userId = TestUsers.create(userRepository);   // 10 different people
            tasks.add(() -> registrationService.register(eventId, userId));
        }

        int successes = runSimultaneously(tasks);

        assertEquals(3, successes);
        assertEquals(3, registrationRepository
                .countByEvent_IdAndStatus(eventId, RegistrationStatus.CONFIRMED));
    }

    @Test
    void sameUserCannotRegisterTwiceAtOnce() throws Exception {
        Long eventId = createEvent(100);
        Long userId = TestUsers.create(userRepository);       // one person, 10 clicks

        List<Callable<RegistrationResponse>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tasks.add(() -> registrationService.register(eventId, userId));
        }

        int successes = runSimultaneously(tasks);

        assertEquals(1, successes);
        assertEquals(1, registrationRepository
                .countByEvent_IdAndStatus(eventId, RegistrationStatus.CONFIRMED));
    }

    @Test
    void cancelRulesAndFreedSpot() {
        Long eventId = createEvent(1);
        Long alice = TestUsers.create(userRepository);
        Long bob = TestUsers.create(userRepository);

        RegistrationResponse aliceReg = registrationService.register(eventId, alice);

        // Event is full, so Bob is rejected
        assertThrows(ResponseStatusException.class,
                () -> registrationService.register(eventId, bob));

        // Bob cannot cancel Alice's registration
        ResponseStatusException notYours = assertThrows(ResponseStatusException.class,
                () -> registrationService.cancel(aliceReg.id(), bob));
        assertEquals(404, notYours.getStatusCode().value());

        // Alice cancels her own registration
        RegistrationResponse cancelled = registrationService.cancel(aliceReg.id(), alice);
        assertEquals(RegistrationStatus.CANCELLED, cancelled.status());

        // The freed spot can now go to Bob
        RegistrationResponse bobReg = registrationService.register(eventId, bob);
        assertEquals(RegistrationStatus.CONFIRMED, bobReg.status());
    }
}