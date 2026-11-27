package com.opportunitytracker.studentopportunitytracker.service;

import com.opportunitytracker.studentopportunitytracker.dto.UserResponse;
import com.opportunitytracker.studentopportunitytracker.entity.User;
import com.opportunitytracker.studentopportunitytracker.exception.BadRequestException;
import com.opportunitytracker.studentopportunitytracker.exception.ResourceNotFoundException;
import com.opportunitytracker.studentopportunitytracker.exception.UnauthorizedException;
import com.opportunitytracker.studentopportunitytracker.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse login(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new BadRequestException("Email cannot be empty.");
        }
        if (password == null || password.isBlank()) {
            throw new BadRequestException("Password cannot be empty.");
        }

        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .or(() -> userRepository.findByEmail(email.trim()))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!password.equals(user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        return UserResponse.from(user);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return UserResponse.from(user);
    }

    public User getUserEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }
}
