package com.linkvault;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.linkvault.controller.LoginController;
import com.linkvault.dto.LoginResponse;
import com.linkvault.dto.SignInRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.exception.InvalidCredentialsException;
import com.linkvault.service.UserAuthenticationService;

@WebMvcTest(LoginController.class)
class LoginControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserAuthenticationService userAuthenticationService;

    @Test
    void returnsSuccessForCorrectCredentials() throws Exception {
        when(userAuthenticationService.login(any(SignInRequest.class)))
                .thenReturn(new LoginResponse(
                        true,
                        "Login successful",
                        new UserResponse(1L, "link_user", LocalDateTime.parse("2026-12-04T00:00:00"))
                ));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "link_user",
                                  "password": "secure-pass-123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.user.username").value("link_user"))
                .andExpect(jsonPath("$.user.password").doesNotExist())
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());
    }

    @Test
    void returnsUnauthorizedForIncorrectCredentials() throws Exception {
        when(userAuthenticationService.login(any(SignInRequest.class)))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "link_user",
                                  "password": "wrong-password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }

    @Test
    void validatesLoginRequestBeforeCallingService() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "link_user",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(userAuthenticationService, never()).login(any(SignInRequest.class));
    }
}
