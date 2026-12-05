package com.linkvault.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.linkvault.dto.LoginResponse;
import com.linkvault.dto.SignInRequest;
import com.linkvault.service.UserAuthenticationService;

import jakarta.validation.Valid;

@RestController
public class LoginController {

    private final UserAuthenticationService userAuthenticationService;

    public LoginController(UserAuthenticationService userAuthenticationService) {
        this.userAuthenticationService = userAuthenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody SignInRequest request) {
        return ResponseEntity.ok(userAuthenticationService.login(request));
    }
}
