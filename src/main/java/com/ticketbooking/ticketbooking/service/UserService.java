package com.ticketbooking.ticketbooking.service;

import com.ticketbooking.ticketbooking.dto.RegisterRequest;
import com.ticketbooking.ticketbooking.dto.RegisterResponse;
import com.ticketbooking.ticketbooking.entity.User;
import com.ticketbooking.ticketbooking.entity.UserRole;
import com.ticketbooking.ticketbooking.exception.EmailAlreadyRegisteredException;
import com.ticketbooking.ticketbooking.repository.UserRepository;
import com.ticketbooking.ticketbooking.exception.EmailAlreadyRegisteredException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository= userRepository;
        this.passwordEncoder= passwordEncoder;
    }

    public RegisterResponse register(RegisterRequest request){
        String email = request.getEmail().trim().toLowerCase();

        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyRegisteredException("Email is already registered");

        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getName().trim(),
                email,
                hashedPassword
        );

        user.setRole(UserRole.ATTENDEE);

        User savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }
}
