package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.dto.AiSearchResponse;
import com.ticketbooking.ticketbooking.service.AiSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiSearchController {

    private final AiSearchService aiSearchService;

    public AiSearchController(AiSearchService aiSearchService) {
        this.aiSearchService = aiSearchService;
    }

    @GetMapping("/events/ai-search")
    public AiSearchResponse search(@RequestParam String query) {
        return aiSearchService.search(query);
    }
}