package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.EventCategory;
import java.time.LocalDate;

public record AiSearchFilters(String q, EventCategory category, String location,
                              LocalDate from, LocalDate to) {
}