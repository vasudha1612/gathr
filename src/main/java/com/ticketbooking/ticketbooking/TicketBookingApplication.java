package com.ticketbooking.ticketbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class TicketBookingApplication {

    public static void main(String[] args) {
        // Event times have no time zone, so everyone uses the same one (Japan Standard Time).
        // Without this, a server running in UTC would close registrations hours too late.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
        SpringApplication.run(TicketBookingApplication.class, args);
    }

}
