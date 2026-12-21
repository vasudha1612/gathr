package com.ticketbooking.ticketbooking;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.repository.EventRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class BookingValidationApiTest{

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
    @Test
    void nonexistentEventReturnsNotFound() throws Exception{
        String requestJson="{\"eventId\":999999,\"seatId\":999999}";
        mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString()))).contentType(MediaType.APPLICATION_JSON).content(requestJson)).andExpect(status().isNotFound());

    }
    @Test
    void missingEventIdReturnsBadRequest() throws Exception {

        String requestJson = "{\"seatId\":1}";

        mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativeEventIdReturnsBadRequest() throws Exception {

        String requestJson =
                "{\"eventId\":-1,\"seatId\":1}";

        mockMvc.perform(post("/bookings").with(jwt().jwt(j -> j.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest());
    }
}


