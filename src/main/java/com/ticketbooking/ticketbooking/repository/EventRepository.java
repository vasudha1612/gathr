package com.ticketbooking.ticketbooking.repository;

import com.ticketbooking.ticketbooking.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository
        extends JpaRepository<Event, Long> {

}