package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.Event;
import java.util.List;

public record AiSearchResponse(boolean aiUsed, AiSearchFilters filters, List<Event> events) {
}
