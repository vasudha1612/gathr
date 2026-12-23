package com.ticketbooking.ticketbooking;

import com.ticketbooking.ticketbooking.entity.User;
import com.ticketbooking.ticketbooking.entity.UserRole;
import com.ticketbooking.ticketbooking.repository.UserRepository;

import java.util.UUID;

final class TestUsers {
    static Long create(UserRepository users) {
        User user = new User("Test", UUID.randomUUID() + "@test.com", "unused");
        user.setRole(UserRole.ATTENDEE);
        return users.save(user).getId();
    }
}
