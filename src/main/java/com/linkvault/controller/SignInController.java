package com.linkvault.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.linkvault.dto.SignInRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.service.UserRegistrationService;

import jakarta.validation.Valid;

@RestController
public class SignInController {

    private final UserRegistrationService userRegistrationService;

    public SignInController(UserRegistrationService userRegistrationService) {
        this.userRegistrationService = userRegistrationService;
    }

    @PostMapping("/signin")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody SignInRequest request) {
        UserResponse user = userRegistrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }
}
