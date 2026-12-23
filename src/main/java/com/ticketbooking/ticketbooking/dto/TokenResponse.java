package com.ticketbooking.ticketbooking.dto;

public record TokenResponse(String token, LoginResponse user) {
}
