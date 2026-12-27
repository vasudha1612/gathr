package com.ticketbooking.ticketbooking.controller;

import com.ticketbooking.ticketbooking.dto.LoginResponse;
import com.ticketbooking.ticketbooking.dto.ProfileUpdateRequest;
import com.ticketbooking.ticketbooking.dto.TokenResponse;
import com.ticketbooking.ticketbooking.service.AuthService;
import com.ticketbooking.ticketbooking.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;


@RestController
public class ProfileController {

    private final ProfileService profileService;
    private final AuthService authService;

    public ProfileController(ProfileService profileService, AuthService authService) {
        this.profileService = profileService;
        this.authService= authService;
    }
    @PostMapping("/users/me/become-organiser")
    public TokenResponse becomeOrganiser(@AuthenticationPrincipal Jwt jwt) {
        return authService.becomeOrganiser(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/users/me")
    public LoginResponse me(@AuthenticationPrincipal Jwt jwt) {
        return profileService.get(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/users/me")
    public LoginResponse update(@Valid @RequestBody ProfileUpdateRequest request,
                                @AuthenticationPrincipal Jwt jwt) {
        return profileService.updateName(Long.valueOf(jwt.getSubject()), request.name());
    }
}