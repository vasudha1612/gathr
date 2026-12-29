package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.Event;

import java.util.List;

// note explains why the AI was not used (null when it worked)
public record AiSearchResponse(boolean aiUsed, AiSearchFilters filters, List<Event> events, String note) {
}
