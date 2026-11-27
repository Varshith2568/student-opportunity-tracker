package com.opportunitytracker.studentopportunitytracker.controller;

import com.opportunitytracker.studentopportunitytracker.dto.LoginRequest;
import com.opportunitytracker.studentopportunitytracker.dto.UserResponse;
import com.opportunitytracker.studentopportunitytracker.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(
                request == null ? null : request.getEmail(),
                request == null ? null : request.getPassword()
        ));
    }
}
