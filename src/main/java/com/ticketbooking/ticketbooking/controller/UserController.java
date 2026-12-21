package com.ticketbooking.ticketbooking.controller;
import com.ticketbooking.ticketbooking.dto.LoginRequest;
import com.ticketbooking.ticketbooking.dto.TokenResponse;
import com.ticketbooking.ticketbooking.service.AuthService;
import com.ticketbooking.ticketbooking.dto.RegisterRequest;
import com.ticketbooking.ticketbooking.dto.RegisterResponse;
import com.ticketbooking.ticketbooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")

public class UserController {
    private final UserService userService;
    private final AuthService authService;

    public UserController(AuthService authService,  UserService userService){
        this.userService=userService;
        this.authService=authService;

    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request)
    {
        RegisterResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
